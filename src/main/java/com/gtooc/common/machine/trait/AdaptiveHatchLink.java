package com.gtooc.common.machine.trait;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import com.hepdd.gtmthings.utils.TeamUtil;
import com.suried.gtoutils.schedule.Task;
import com.gtooc.common.data.AdaptiveHatchKind;
import com.gtooc.common.item.AdaptiveHatchLinkItem;
import com.gtooc.common.machine.multiblock.part.AdaptiveHatchTerminalMachine;
import com.gtooc.common.machine.multiblock.part.AdaptiveIntegralFrameworkMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.event.CurioEquipEvent;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class AdaptiveHatchLink extends MachineTrait {
    private static final String LINK_KEY = "GtoocAdaptiveHatchLink";
    private static final int REFRESH_INTERVAL = 10;

    private final MultiblockPartMachine part;
    private final AdaptiveHatchKind kind;
    private Task subscription;
    private Binding binding;
    private boolean terminalAvailable;
    private volatile long value;
    private int templateTier = -1;
    private volatile int templateCount;

    public AdaptiveHatchLink(MultiblockPartMachine part, AdaptiveHatchKind kind) {
        super(part);
        this.part = part;
        this.kind = kind;
        value = kind.fallback();
    }

    public static AdaptiveHatchLink find(MetaMachine machine) {
        if (!(machine instanceof MultiblockPartMachine)) return null;
        for (MachineTrait trait : machine.getTraits()) {
            if (trait instanceof AdaptiveHatchLink link) return link;
        }
        return null;
    }

    @Override
    public void onMachineLoad() {
        if (part.getLevel() instanceof ServerLevel) {
            refresh();
            subscription = part.subscribeServerTick(subscription, this::refresh, REFRESH_INTERVAL);
        }
    }

    @Override
    public void onMachineUnLoad() {
        subscription = Task.cancel(subscription);
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        if (!forDrop && binding != null) tag.put(LINK_KEY, binding.serialize());
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        binding = Binding.read(tag.getCompound(LINK_KEY));
    }

    private void bind(Binding newBinding) {
        binding = newBinding;
        part.onChanged();
        refresh();
    }

    public long value() {
        return value;
    }

    public int templateTier() {
        return templateTier;
    }

    public int templateCount() {
        return templateCount;
    }

    public AdaptiveHatchKind kind() {
        return kind;
    }

    public boolean isBound() {
        return binding != null;
    }

    public boolean isTerminalAvailable() {
        return terminalAvailable;
    }

    public GlobalPos terminalPos() {
        return binding == null ? null : binding.terminal();
    }

    public Component status() {
        if (binding == null) return Component.translatable("gtooc.adaptive_hatch.unbound");
        if (!terminalAvailable) return Component.translatable("gtooc.adaptive_hatch.offline");
        return Component.translatable("gtooc.adaptive_hatch.template", kind.label(), kind.displayValue(value));
    }

    private void refresh() {
        if (!(part.getLevel() instanceof ServerLevel world)) return;
        long previousValue = value;
        if (!updateValue(world)) return;
        boolean frameworkTierChanged = kind == AdaptiveHatchKind.INTEGRAL_FRAMEWORK && value != previousValue;
        for (var controller : part.getControllers()) {
            if (frameworkTierChanged) {
                // 在重检前更新同一结构中的框架，避免逐个轮询时短暂出现等级不一致。
                for (var framework : controller.getParts(AdaptiveIntegralFrameworkMachine.class)) {
                    AdaptiveHatchLink link = find(framework);
                    if (link != null && link != this) link.updateValue(world);
                }
                controller.requestCheck();
            }
            if (controller.isFormed() && controller instanceof IRecipeLogicMachine machine) {
                machine.getRecipeLogic().markLastRecipeDirty();
                machine.getRecipeLogic().updateTickSubscription();
            }
        }
    }

    private boolean updateValue(ServerLevel world) {
        AdaptiveHatchTerminalMachine terminal = binding == null ? null : binding.resolve(world);
        terminalAvailable = terminal != null && sameTeam(part.getOwnerUUID(), terminal.getOwnerUUID());
        long nextValue = terminalAvailable ? terminal.value(kind) : kind.fallback();
        int nextTier = terminalAvailable ? terminal.tier(kind) : -1;
        int nextTemplateCount = terminalAvailable ? terminal.templateCount(kind) : 0;
        boolean nativeValueChanged = (kind == AdaptiveHatchKind.OVERCLOCK
                || kind == AdaptiveHatchKind.THREAD) && NativeAmount.apply(part, nextValue);
        if (value == nextValue && templateTier == nextTier && templateCount == nextTemplateCount
                && !nativeValueChanged) return false;
        value = nextValue;
        templateTier = nextTier;
        templateCount = nextTemplateCount;
        return true;
    }

    public static boolean sameTeam(UUID first, UUID second) {
        return first != null && second != null && (first.equals(second)
                || TeamUtil.getTeamUUID(first).equals(TeamUtil.getTeamUUID(second)));
    }

    public static void registerInteractions() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, AdaptiveHatchLink::onRightClickBlock);
        if (ModList.get().isLoaded("curios")) {
            EquippedFlash.register();
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseItem() == Event.Result.DENY || event.getUseBlock() == Event.Result.DENY) return;
        ItemStack stack = event.getItemStack();
        if (!stack.is(AdaptiveHatchLinkItem.LINK_FLASH.get())) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        MetaMachine target = MetaMachine.getMachine(level, pos);
        AdaptiveHatchLink link = find(target);
        if (!(target instanceof AdaptiveHatchTerminalMachine) && link == null) return;

        Player player = event.getEntity();
        if (player.isSpectator() || (!player.getAbilities().mayBuild && !stack.hasAdventureModePlaceTagForBlock(
                level.registryAccess().registryOrThrow(Registries.BLOCK), new BlockInWorld(level, pos, false)))) return;

        InteractionResult result = InteractionResult.SUCCESS;
        if (!level.isClientSide) {
            if (!(player instanceof ServerPlayer serverPlayer)) return;
            result = useFlash(stack, serverPlayer, pos, target, link);
        }
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    private static InteractionResult useFlash(ItemStack stack, ServerPlayer player, BlockPos pos,
                                              MetaMachine target, AdaptiveHatchLink link) {
        ServerLevel level = player.serverLevel();
        if (!canConfigure(player, pos, target)) return InteractionResult.FAIL;
        boolean clear = player.isShiftKeyDown();
        if (target instanceof AdaptiveHatchTerminalMachine terminal) {
            if (clear) {
                stack.removeTagKey(LINK_KEY);
            } else {
                Binding address = new Binding(GlobalPos.of(level.dimension(), pos), terminal.terminalId());
                stack.getOrCreateTag().put(LINK_KEY, address.serialize());
            }
            message(player, clear ? "flash_cleared" : "flash_written");
            return InteractionResult.CONSUME;
        }
        if (clear) {
            link.bind(null);
            message(player, "unbound");
            return InteractionResult.CONSUME;
        }
        link.bindFromFlash(player, readAddress(stack));
        return InteractionResult.CONSUME;
    }

    private static boolean canConfigure(ServerPlayer player, BlockPos pos, MetaMachine target) {
        return player.serverLevel().mayInteract(player, pos) && MachineOwner.canOpenOwnerMachine(player, target)
                && sameTeam(player.getUUID(), target.getOwnerUUID());
    }

    private static Binding readAddress(ItemStack stack) {
        CompoundTag address = stack.getTagElement(LINK_KEY);
        return address == null ? null : Binding.read(address);
    }

    private void bindFromFlash(ServerPlayer player, Binding saved) {
        var terminal = saved == null ? null : saved.resolve(player.serverLevel());
        if (terminal == null || !sameTeam(player.getUUID(), terminal.getOwnerUUID())) {
            message(player, "invalid_link");
            return;
        }
        if (!Objects.equals(binding, saved)) bind(saved);
        player.displayClientMessage(status(), true);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable("gtooc.adaptive_hatch." + key), true);
    }

    public static void appendFlashTooltip(ItemStack stack, List<Component> tooltip) {
        Binding address = readAddress(stack);
        tooltip.add(Tips.summary(Component.translatable("tooltip.gtooc.adaptive_hatch.flash_summary")));
        tooltip.add(Tips.rightClick(Component.translatable("tooltip.gtooc.adaptive_hatch.flash_record")));
        tooltip.add(Tips.rightClick(Component.translatable("tooltip.gtooc.adaptive_hatch.flash_use")));
        tooltip.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_hatch.flash_equipped")));
        if (address == null) {
            tooltip.add(Tips.stat(Component.translatable("tooltip.gtooc.adaptive_hatch.flash_empty")));
        } else {
            BlockPos pos = address.terminal().pos();
            tooltip.add(Tips.stat(Component.translatable("tooltip.gtooc.adaptive_hatch.flash_address",
                    address.terminal().dimension().location().toString(), pos.getX(), pos.getY(), pos.getZ())));
        }
    }

    private static final class EquippedFlash {
        private static void register() {
            MinecraftForge.EVENT_BUS.addListener(EquippedFlash::onEquip);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, EquippedFlash::onHatchPlaced);
        }

        private static void onEquip(CurioEquipEvent event) {
            if (event.getResult() == Event.Result.DEFAULT
                    && event.getStack().is(AdaptiveHatchLinkItem.LINK_FLASH.get())) {
                // 兼容 dev33 已序列化的物品标签缓存。
                event.setResult(Event.Result.ALLOW);
            }
        }

        private static void onHatchPlaced(BlockEvent.EntityPlaceEvent event) {
            if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                    || !(event.getLevel() instanceof ServerLevel level)) return;
            BlockPos pos = event.getPos();
            MetaMachine target = MetaMachine.getMachine(level, pos);
            AdaptiveHatchLink link = find(target);
            if (link == null || link.binding != null) return;

            CuriosApi.getCuriosInventory(player).resolve()
                    .flatMap(inventory -> inventory.findFirstCurio(stack ->
                            stack.is(AdaptiveHatchLinkItem.LINK_FLASH.get()) && readAddress(stack) != null))
                    .map(SlotResult::stack)
                    .map(AdaptiveHatchLink::readAddress)
                    .ifPresent(address -> {
                        var server = level.getServer();
                        server.tell(new TickTask(server.getTickCount(), () -> {
                            if (player.serverLevel() == level && link.binding == null
                                    && MetaMachine.getMachine(level, pos) == target
                                    && canConfigure(player, pos, target)) {
                                link.bindFromFlash(player, address);
                            }
                        }));
                    });
        }
    }

    private record Binding(GlobalPos terminal, UUID terminalId) {
        CompoundTag serialize() {
            CompoundTag tag = new CompoundTag();
            tag.putString("Dimension", terminal.dimension().location().toString());
            tag.putLong("Position", terminal.pos().asLong());
            tag.putUUID("Terminal", terminalId);
            return tag;
        }

        static Binding read(CompoundTag tag) {
            ResourceLocation dimension = ResourceLocation.tryParse(tag.getString("Dimension"));
            if (dimension == null || !tag.contains("Position", Tag.TAG_LONG) || !tag.hasUUID("Terminal")) return null;
            return new Binding(GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension),
                    BlockPos.of(tag.getLong("Position"))), tag.getUUID("Terminal"));
        }

        AdaptiveHatchTerminalMachine resolve(ServerLevel from) {
            ServerLevel level = from.getServer().getLevel(terminal.dimension());
            if (level == null) return null;
            BlockPos pos = terminal.pos();
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) return null;
            return MetaMachine.getMachine(chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK))
                    instanceof AdaptiveHatchTerminalMachine target
                    && terminalId.equals(target.terminalId()) ? target : null;
        }
    }

    private static final class NativeAmount {
        private static final ClassValue<Field> CURRENT = new ClassValue<>() {
            @Override
            protected Field computeValue(Class<?> type) {
                // dev33 的两个原生仓均直接继承数量配置部件。该部件保留持久字段 current。
                try {
                    Field field = type.getSuperclass().getDeclaredField("current");
                    if (field.getType() != long.class || !field.trySetAccessible()) {
                        throw new IllegalStateException("Incompatible GTOLib amount configuration field");
                    }
                    return field;
                } catch (NoSuchFieldException e) {
                    throw new IllegalStateException("Missing GTOLib amount configuration field", e);
                }
            }
        };

        static boolean apply(MultiblockPartMachine machine, long value) {
            Field current = CURRENT.get(machine.getClass());
            try {
                if (current.getLong(machine) == value) return false;
                current.setLong(machine, value);
                machine.onChanged();
                return true;
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Unable to update the adaptive hatch amount", e);
            }
        }
    }
}
