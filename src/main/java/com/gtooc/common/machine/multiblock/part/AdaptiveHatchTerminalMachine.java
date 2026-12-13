package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gtooc.common.data.AdaptiveHatchKind;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.misc.ItemStackTransfer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;

public final class AdaptiveHatchTerminalMachine extends MetaMachine implements IMachineLife, IFancyUIMachine {
    @SaveToDisk
    private UUID terminalId = UUID.randomUUID();
    @SaveToDisk
    private final ItemStackTransfer templates = new ItemStackTransfer(AdaptiveHatchKind.values().length) {
        @Override
        public void setSize(int size) {
            // 旧存档仅记录四个槽位，按当前槽位数读取并保留原有物品索引。
            super.setSize(AdaptiveHatchKind.values().length);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return AdaptiveHatchKind.values()[slot].templateTier(stack) >= 0;
        }

        @Override
        public int getSlotLimit(int slot) {
            return AdaptiveHatchKind.values()[slot].templateCount();
        }
    };

    public AdaptiveHatchTerminalMachine(MetaMachineBlockEntity holder) {
        super(holder);
        templates.setOnContentsChanged(this::onChanged);
    }

    public UUID terminalId() {
        return terminalId;
    }

    public int tier(AdaptiveHatchKind kind) {
        return kind.templateTier(templates.getStackInSlot(kind.ordinal()));
    }

    public long value(AdaptiveHatchKind kind) {
        return kind.value(templates.getStackInSlot(kind.ordinal()), tier(kind));
    }

    public int templateCount(AdaptiveHatchKind kind) {
        return templates.getStackInSlot(kind.ordinal()).getCount();
    }

    @Override
    public boolean shouldOpenUI(Player player, InteractionHand hand, BlockHitResult hit) {
        return (isRemote() || AdaptiveHatchLink.sameTeam(player.getUUID(), getOwnerUUID()))
                && IFancyUIMachine.super.shouldOpenUI(player, hand, hit);
    }

    @Override
    public WidgetGroup createUIWidget() {
        WidgetGroup group = new WidgetGroup(0, 0, 176, 13 + AdaptiveHatchKind.values().length * 25);
        group.setBackground(GuiTextures.BACKGROUND);
        for (AdaptiveHatchKind kind : AdaptiveHatchKind.values()) {
            int y = 7 + kind.ordinal() * 25;
            group.addWidget(new SlotWidget(templates, kind.ordinal(), 8, y, true, true)
                    .setBackground(GuiTextures.SLOT)
                    .setHoverTooltips(kind.labelKey()));
            group.addWidget(new ComponentPanelWidget(32, y + 5, lines -> lines.add(
                    Component.translatable("gtooc.adaptive_hatch.template", kind.label(),
                            kind.displayValue(value(kind))))));
        }
        return group;
    }

    @Override
    public void onMachineRemoved() {
        if (!(getLevel() instanceof ServerLevel level)) return;
        for (int slot = 0; slot < templates.getSlots(); slot++) {
            ItemStack stack = templates.getStackInSlot(slot);
            templates.setStackInSlot(slot, ItemStack.EMPTY);
            Block.popResource(level, getPos(), stack);
        }
    }
}
