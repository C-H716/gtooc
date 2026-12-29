package com.gtooc.common.item.pattern;

import appeng.api.inventories.InternalInventory;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.transfer.key.KeyInventory;
import com.gtocore.common.machine.multiblock.part.ae.MEPatternPartMachine;
import com.gtocore.common.machine.multiblock.part.ae.MEPatternBufferPartMachineV2;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** 使用 dev33 的样板终端库存通知，将 GTOCore 的混淆访问器集中在同一适配类。 */
final class PatternBufferTransfer {
    private static final ResourceLocation WILDCARD = ResourceLocation.tryParse("gtocore:me_wildcard_pattern_buffer");
    private static final Field PROXIES = ObfuscationReflectionHelper.findField(MEPatternBufferPartMachineV2.class, "proxies");
    private static final Method HAS_INCOMPLETE_PATTERN = ObfuscationReflectionHelper.findMethod(
            MEPatternPartMachine.class, "hasIncompleteEditorPattern", int.class);

    private final MEPatternBufferPartMachineV2 buffer;
    private final InternalInventory patterns;

    private PatternBufferTransfer(MEPatternBufferPartMachineV2 buffer) {
        this.buffer = buffer;
        this.patterns = buffer.getTerminalPatternInventory();
    }

    static PatternBufferTransfer find(Level level, BlockPos pos) {
        if (MetaMachine.getMachine(level, pos) instanceof MEPatternBufferPartMachineV2 buffer
                && !WILDCARD.equals(buffer.getDefinition().getId())) {
            return new PatternBufferTransfer(buffer);
        }
        return null;
    }

    String cut(ServerLevel level, CompoundTag preview) {
        if (hasProxies()) return "linked";
        if (!isIdle()) return "busy";
        if (hasUnfinishedPattern()) return "unfinished";
        var slots = buffer.getInternalInventory();
        var savedPatterns = new ListTag();
        for (int i = 0; i < patterns.size(); i++) {
            ItemStack pattern = patterns.getStackInSlot(i);
            var slot = slots[i];
            var stock = slot.isLock() ? new CompoundTag() : saveStock(slotStock(i));
            if (pattern.isEmpty()) {
                if (!stock.isEmpty()) return "stock_without_pattern";
                continue;
            }
            var saved = new CompoundTag();
            saved.putInt("slot", i);
            saved.put("pattern", pattern.save(new CompoundTag()));
            saved.putBoolean("enabled", slot.isRecipeProcessingEnabled());
            saved.put("stock", stock);
            savedPatterns.add(saved);
        }
        var shared = saveStock(sharedStock());
        if (savedPatterns.isEmpty() && shared.isEmpty()) return "empty_source";

        String name = buffer.getCustomName();
        var payload = new CompoundTag();
        payload.put("patterns", savedPatterns);
        payload.put("shared", shared);
        payload.putString("name", name);
        preview.putUUID(PatternBufferCutStorage.PAYLOAD_ID, PatternBufferCutStorage.get(level).store(payload));
        preview.putInt("patternCount", savedPatterns.size());
        preview.putString("name", name);
        preview.putString("source", buffer.getDefinition().asItem().getDescriptionId());
        preview.putString("dimension", level.dimension().location().toString());
        preview.putLong("position", buffer.getPos().asLong());

        for (int i = 0; i < savedPatterns.size(); i++) {
            int index = savedPatterns.getCompound(i).getInt("slot");
            patterns.setItemDirect(index, ItemStack.EMPTY);
            clearStock(slotStock(index));
            setSlotEnabled(index, true);
        }
        clearStock(sharedStock());
        setName("");
        buffer.onChanged();
        return "cut";
    }

    String paste(CompoundTag data) {
        if (hasProxies()) return "linked";
        if (!isIdle()) return "busy";
        if (hasUnfinishedPattern()) return "unfinished";
        if (!isEmpty()) return "occupied";
        if (!(data.get("patterns") instanceof ListTag savedPatterns)
                || (!savedPatterns.isEmpty() && savedPatterns.getElementType() != Tag.TAG_COMPOUND)
                || !data.contains("shared", Tag.TAG_COMPOUND)) {
            return "incompatible";
        }
        if (savedPatterns.size() > patterns.size()) return "too_small";
        boolean compact = !savedPatterns.isEmpty()
                && savedPatterns.getCompound(savedPatterns.size() - 1).getInt("slot") >= patterns.size();
        var placed = new ArrayList<PatternWrite>();
        var shared = new ArrayList<StockWrite>();
        if (!readStock(data.getCompound("shared"), sharedStock(), shared)) return "incompatible";

        int lastSlot = -1;
        for (int i = 0; i < savedPatterns.size(); i++) {
            CompoundTag saved = savedPatterns.getCompound(i);
            int originalSlot = saved.getInt("slot");
            if (!saved.contains("slot", Tag.TAG_INT) || originalSlot <= lastSlot
                    || !saved.contains("stock", Tag.TAG_COMPOUND)) {
                return "incompatible";
            }
            lastSlot = originalSlot;
            int index = compact ? i : originalSlot;
            ItemStack pattern = ItemStack.of(saved.getCompound("pattern").copy());
            if (pattern.isEmpty() || pattern.getCount() > patterns.getSlotLimit(index)
                    || !patterns.isItemValid(index, pattern)) {
                return "incompatible";
            }
            var stock = new ArrayList<StockWrite>();
            if (!readStock(saved.getCompound("stock"), slotStock(index), stock)) return "incompatible";
            boolean enabled = !saved.contains("enabled") || saved.getBoolean("enabled");
            placed.add(new PatternWrite(index, pattern, enabled, stock));
        }

        // GTOCore 在更新样板时重新判定虚拟输入。写入物理催化剂前须检查槽位锁定状态。
        for (var entry : placed) {
            patterns.setItemDirect(entry.slot(), entry.pattern());
        }
        var slots = buffer.getInternalInventory();
        if (placed.stream().anyMatch(entry -> !entry.stock().isEmpty() && slots[entry.slot()].isLock())) {
            for (var entry : placed) patterns.setItemDirect(entry.slot(), ItemStack.EMPTY);
            return "incompatible";
        }
        for (var entry : placed) {
            entry.stock().forEach(StockWrite::apply);
            setSlotEnabled(entry.slot(), entry.enabled());
        }
        shared.forEach(StockWrite::apply);
        setName(data.getString("name"));
        buffer.onChanged();
        return "pasted";
    }

    private boolean isIdle() {
        for (var controller : buffer.getControllers()) {
            if (controller instanceof IRecipeLogicMachine machine && !machine.getRecipeLogic().isIdle()) return false;
        }
        for (var slot : buffer.getInternalInventory()) {
            if (!slot.itemInventory.isEmpty() || !slot.fluidInventory.isEmpty()) return false;
        }
        return true;
    }

    private boolean hasUnfinishedPattern() {
        // 样板库存的变更回调会重置编辑器状态，剪切前须检查独立保存的未完成模板。
        try {
            for (int index = 0; index < patterns.size(); index++) {
                if ((boolean) HAS_INCOMPLETE_PATTERN.invoke(buffer, index)) return true;
            }
            return false;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unable to inspect the pattern buffer's editor state", error);
        }
    }

    private boolean hasProxies() {
        // 绑定位置包含未加载的镜像，其控制器也可能使用总成的配方与库存。
        try {
            return !((Set<?>) PROXIES.get(buffer)).isEmpty();
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Unable to inspect the pattern buffer's proxy bindings", error);
        }
    }

    private boolean isEmpty() {
        if (!patterns.isEmpty() || sharedStock().values().stream().anyMatch(stock -> !stock.isEmpty())) return false;
        for (int i = 0; i < patterns.size(); i++) {
            if (slotStock(i).values().stream().anyMatch(stock -> !stock.isEmpty())) return false;
        }
        return true;
    }

    private void setSlotEnabled(int slot, boolean enabled) {
        MEPatternPartMachine<?> base = buffer;
        base.setPatternSlotActive(slot, enabled);
    }

    private void setName(String name) {
        MEPatternPartMachine<?> base = buffer;
        base.setCustomName(name);
    }

    private Map<String, KeyInventory<?>> sharedStock() {
        return Map.of("items", buffer.shareInventory.storage, "fluids", buffer.shareTank.storage,
                "circuit", buffer.circuitInventorySimulated.storage);
    }

    private Map<String, KeyInventory<?>> slotStock(int index) {
        var slot = buffer.getInternalInventory()[index];
        return Map.of("items", slot.shareInventory.storage, "fluids", slot.shareTank.storage,
                "circuit", slot.circuitInventory.storage);
    }

    private static CompoundTag saveStock(Map<String, KeyInventory<?>> stores) {
        var saved = new CompoundTag();
        for (var entry : stores.entrySet()) {
            var storage = entry.getValue();
            var contents = new ListTag();
            for (int i = 0; i < storage.size(); i++) {
                var key = storage.keyAt(i);
                long amount = storage.amountAt(i);
                if (key == null || amount <= 0) continue;
                var stack = GenericStack.writeTag(new GenericStack(key, amount));
                stack.putInt("slot", i);
                contents.add(stack);
            }
            if (!contents.isEmpty()) saved.put(entry.getKey(), contents);
        }
        return saved;
    }

    private static boolean readStock(CompoundTag saved, Map<String, KeyInventory<?>> stores, List<StockWrite> writes) {
        for (String key : saved.getAllKeys()) {
            var storage = stores.get(key);
            if (storage == null || !(saved.get(key) instanceof ListTag contents)
                    || contents.getElementType() != Tag.TAG_COMPOUND) {
                return false;
            }
            var slots = new HashSet<Integer>();
            var keys = new HashSet<AEKey>();
            for (int i = 0; i < contents.size(); i++) {
                var tag = contents.getCompound(i);
                int slot = tag.getInt("slot");
                var stack = GenericStack.readTag(tag.copy());
                if (!tag.contains("slot", Tag.TAG_INT) || slot < 0 || slot >= storage.size() || !slots.add(slot)
                        || stack == null || stack.amount() <= 0 || !storage.acceptsEmpty(slot, stack.what())
                        || stack.amount() > Math.min(storage.slotLimit(slot), storage.limitFor(stack.what()))
                        || (storage.isUniqueKeys() && !keys.add(stack.what()))) {
                    return false;
                }
                writes.add(new StockWrite(storage, slot, stack.what(), stack.amount()));
            }
        }
        return true;
    }

    private static void clearStock(Map<String, KeyInventory<?>> stores) {
        stores.values().forEach(KeyInventory::clear);
    }

    private record PatternWrite(int slot, ItemStack pattern, boolean enabled, List<StockWrite> stock) {}

    private record StockWrite(KeyInventory<?> storage, int slot, AEKey key, long amount) {
        void apply() {
            storage.set(slot, key, amount);
        }
    }
}
