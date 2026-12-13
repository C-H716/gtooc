package com.gtooc.compat.jade;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.AdaptiveHatchKind;
import com.gtooc.common.machine.multiblock.part.AdaptiveHatchTerminalMachine;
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
    private static final String ROOT = "gtooc_adaptive_hatch";
    private static final String KIND = "kind";
    private static final String VALUE = "value";
    private static final String BOUND = "bound";
    private static final String ONLINE = "online";
    private static final String DIMENSION = "dimension";
    private static final String POSITION = "position";
    private static final String TEMPLATE_TIER = "template_tier";
    private static final String TEMPLATE_COUNT = "template_count";
    private static final String REQUIRED_TEMPLATE_COUNT = "required_template_count";
    private static final String TERMINAL = "terminal";
    private static final String TERMINAL_TIER = "terminal_tier_";
    private static final String TERMINAL_COUNT = "terminal_count_";
    private static final String TERMINAL_VALUE = "terminal_value_";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof MetaMachineBlockEntity blockEntity)) return;
        MetaMachine machine = blockEntity.getMetaMachine();
        CompoundTag hatchData = new CompoundTag();
        if (machine instanceof AdaptiveHatchTerminalMachine terminal) {
            hatchData.putBoolean(TERMINAL, true);
            for (AdaptiveHatchKind kind : AdaptiveHatchKind.values()) {
                hatchData.putInt(TERMINAL_TIER + kind.kindName(), terminal.tier(kind));
                hatchData.putInt(TERMINAL_COUNT + kind.kindName(), terminal.templateCount(kind));
                hatchData.putLong(TERMINAL_VALUE + kind.kindName(), terminal.value(kind));
            }
            data.put(ROOT, hatchData);
            return;
        }

        AdaptiveHatchLink link = AdaptiveHatchLink.find(machine);
        if (link == null) return;

        hatchData.putString(KIND, link.kind().kindName());
        hatchData.putLong(VALUE, link.value());
        hatchData.putBoolean(BOUND, link.isBound());
        hatchData.putBoolean(ONLINE, link.isTerminalAvailable());
        hatchData.putInt(TEMPLATE_TIER, link.templateTier());
        hatchData.putInt(TEMPLATE_COUNT, link.templateCount());
        hatchData.putInt(REQUIRED_TEMPLATE_COUNT, link.kind().templateCount());
        GlobalPos terminalPos = link.terminalPos();
        if (terminalPos != null) {
            hatchData.putString(DIMENSION, terminalPos.dimension().location().toString());
            hatchData.putLong(POSITION, terminalPos.pos().asLong());
        }
        data.put(ROOT, hatchData);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag serverData = accessor.getServerData();
        if (!serverData.contains(ROOT, Tag.TAG_COMPOUND)) return;
        CompoundTag data = serverData.getCompound(ROOT);
        if (data.getBoolean(TERMINAL)) {
            appendTerminalTooltip(tooltip, data);
            return;
        }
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

    private static void appendTerminalTooltip(ITooltip tooltip, CompoundTag data) {
        for (AdaptiveHatchKind kind : AdaptiveHatchKind.values()) {
            int tier = data.getInt(TERMINAL_TIER + kind.kindName());
            int templateCount = data.getInt(TERMINAL_COUNT + kind.kindName());
            Component value = kind.displayValue(data.getLong(TERMINAL_VALUE + kind.kindName()));
            boolean templateReady = tier >= 0 && templateCount >= kind.templateCount();
            Component line = Component.translatable("gtooc.adaptive_hatch.jade_terminal_entry",
                    kind.label(), value, templateCount, kind.templateCount());
            tooltip.add(templateReady ? line : line.copy().withStyle(ChatFormatting.GRAY));
        }
    }
}
