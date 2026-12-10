package com.gtooc.common.item.pattern;

import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gtooc.GtoocMod;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PatternBufferCutItem extends Item {
    private static final String CUT_DATA = "PatternBufferCut";
    private static final String TOOLTIP = "tooltip.gtooc.me_pattern_buffer_cut.";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GtoocMod.MOD_ID);
    public static final RegistryObject<PatternBufferCutItem> ITEM =
            ITEMS.register("me_pattern_buffer_cut", PatternBufferCutItem::new);

    private PatternBufferCutItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var buffer = PatternBufferTransfer.find(context.getLevel(), context.getClickedPos());
        if (buffer == null) return InteractionResult.PASS;
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayer player) || player.isSpectator()
                || !context.getLevel().mayInteract(player, context.getClickedPos())) {
            return InteractionResult.FAIL;
        }

        String message;
        CompoundTag data = stack.getTagElement(CUT_DATA);
        if (player.isShiftKeyDown()) {
            if (data != null) {
                message = "already_loaded";
            } else {
                data = new CompoundTag();
                message = buffer.cut(player.serverLevel(), data);
                if (message.equals("cut")) {
                    stack.addTagElement(CUT_DATA, data);
                    player.getInventory().setChanged();
                }
            }
        } else if (data == null) {
            message = "empty_tool";
        } else {
            var payloadId = data.hasUUID(PatternBufferCutStorage.PAYLOAD_ID)
                    ? data.getUUID(PatternBufferCutStorage.PAYLOAD_ID) : null;
            var storage = payloadId == null ? null : PatternBufferCutStorage.get(player.serverLevel());
            CompoundTag payload = storage == null ? data : storage.find(payloadId);
            message = payload == null ? "missing" : buffer.paste(payload);
            if (message.equals("pasted")) {
                if (storage != null) storage.remove(payloadId);
                stack.removeTagKey(CUT_DATA);
                player.getInventory().setChanged();
            }
        }
        player.displayClientMessage(Component.translatable("message.gtooc.me_pattern_buffer_cut." + message), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public Component getName(ItemStack stack) {
        Component name = super.getName(stack);
        return stack.getTagElement(CUT_DATA) == null ? name
                : name.copy().withStyle(ChatFormatting.GOLD);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Tips.summary(Component.translatable(TOOLTIP + "summary")));
        tooltip.add(Tips.rightClick(Component.translatable(TOOLTIP + "cut")));
        tooltip.add(Tips.rightClick(Component.translatable(TOOLTIP + "paste")));
        CompoundTag data = stack.getTagElement(CUT_DATA);
        if (data == null) return;

        int count = data.contains("patternCount", Tag.TAG_INT) ? data.getInt("patternCount")
                : data.getList("patterns", Tag.TAG_COMPOUND).size();
        tooltip.add(Tips.stat(Component.translatable(TOOLTIP + "patterns", count).withStyle(ChatFormatting.GOLD)));
        String name = data.getString("name");
        Component source = name.isEmpty() ? Component.translatable(data.getString("source")) : Component.literal(name);
        tooltip.add(Tips.stat(Component.translatable(TOOLTIP + "source", source).withStyle(ChatFormatting.AQUA)));
        BlockPos pos = BlockPos.of(data.getLong("position"));
        tooltip.add(Tips.detail(Component.translatable(TOOLTIP + "position",
                pos.getX(), pos.getY(), pos.getZ(), data.getString("dimension")).withStyle(ChatFormatting.GREEN)));
    }
}
