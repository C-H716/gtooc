package com.gtooc.compat.jade;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.AdaptiveHatchKind;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public final class AdaptiveHatchJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    private static final ResourceLocation UID = GtoocMod.id("adaptive_hatch");
    private static final String KIND = "kind";
    private static final String VALUE = "value";
    private static final String BOUND = "bound";
    private static final String ONLINE = "online";
    private static final String DIMENSION = "dimension";
    private static final String POSITION = "position";
    private static final String TEMPLATE_TIER = "template_tier";
    private static final String TEMPLATE_COUNT = "template_count";
    private static final String REQUIRED_TEMPLATE_COUNT = "required_template_count";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof MetaMachineBlockEntity blockEntity)) return;
        AdaptiveHatchLink link = AdaptiveHatchLink.find(blockEntity.getMetaMachine());
        if (link == null) return;

        data.putString(KIND, link.kind().kindName());
        data.putLong(VALUE, link.value());
        data.putBoolean(BOUND, link.isBound());
        data.putBoolean(ONLINE, link.isTerminalAvailable());
        data.putInt(TEMPLATE_TIER, link.templateTier());
        data.putInt(TEMPLATE_COUNT, link.templateCount());
        data.putInt(REQUIRED_TEMPLATE_COUNT, link.kind().templateCount());
        GlobalPos terminal = link.terminalPos();
        if (terminal != null) {
            data.putString(DIMENSION, terminal.dimension().location().toString());
            data.putLong(POSITION, terminal.pos().asLong());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KIND, Tag.TAG_STRING)) return;
        AdaptiveHatchKind kind = AdaptiveHatchKind.byName(data.getString(KIND));
        if (kind == null) return;

        boolean bound = data.getBoolean(BOUND);
        boolean online = data.getBoolean(ONLINE);
        if (!bound) {
            tooltip.add(Component.translatable("gtooc.adaptive_hatch.unbound").withStyle(ChatFormatting.RED));
        } else {
            BlockPos terminal = BlockPos.of(data.getLong(POSITION));
            tooltip.add(Component.translatable("gtooc.adaptive_hatch.jade_terminal",
                            data.getString(DIMENSION), terminal.getX(), terminal.getY(), terminal.getZ())
                    .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
            if (!online) {
                tooltip.add(Component.translatable("gtooc.adaptive_hatch.offline").withStyle(ChatFormatting.RED));
            }
        }

        Component value = kind.displayValue(data.getLong(VALUE));
        int templateCount = data.getInt(TEMPLATE_COUNT);
        int requiredTemplateCount = data.getInt(REQUIRED_TEMPLATE_COUNT);
        boolean templateReady = online && data.getInt(TEMPLATE_TIER) >= 0
                && templateCount >= requiredTemplateCount;
        if (templateReady) {
            tooltip.add(Component.translatable("gtooc.adaptive_hatch.template", kind.label(), value));
        } else {
            if (bound && online) {
                tooltip.add(Component.translatable("gtooc.adaptive_hatch.jade_template_count",
                        templateCount, requiredTemplateCount).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("gtooc.adaptive_hatch.jade_template_incomplete")
                        .withStyle(ChatFormatting.GRAY));
            }
            tooltip.add(Component.translatable("gtooc.adaptive_hatch.jade_fallback", kind.label(), value)
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
