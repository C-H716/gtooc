package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.misc.ItemStackTransfer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

final class ThreadModifierPartMachine extends MultiblockPartMachine implements IMachineLife {
    private static final int THREADS_PER_ARRAY = 128;

    @SaveToDisk
    @SyncToClient
    private final ItemStackTransfer astralArrayInventory = new ItemStackTransfer(1);

    ThreadModifierPartMachine(MetaMachineBlockEntity holder) {
        super(holder);
        astralArrayInventory.setFilter(stack -> stack != null && stack.is(SpaceElevatorMachines.ASTRAL_ARRAY.get()));
    }

    int getThreadCount() {
        return astralArrayInventory.getStackInSlot(0).getCount() * THREADS_PER_ARRAY;
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup group = new WidgetGroup(0, 0, 120, 48);
        group.setBackground(GuiTextures.BACKGROUND);
        group.addWidget(new LabelWidget(6, 7, Component.translatable("gtooc.thread_modifier.gui.title")));
        group.addWidget(new SlotWidget(astralArrayInventory, 0, 48, 23, true, true)
                .setChangeListener(this::onAstralArrayChanged)
                .setBackground(GuiTextures.SLOT)
                .setHoverTooltips("gtooc.thread_modifier.gui.slot"));
        return group;
    }

    @Override
    public void addedToController(IMultiController controller) {
        super.addedToController(controller);
        onAstralArrayChanged();
    }

    @Override
    public void removedFromController(IMultiController controller) {
        super.removedFromController(controller);
        refreshRecipeLogic(controller);
    }

    @Override
    public void onMachineRemoved() {
        if (!(getLevel() instanceof ServerLevel level)) return;
        ItemStack stack = astralArrayInventory.getStackInSlot(0);
        astralArrayInventory.setStackInSlot(0, ItemStack.EMPTY);
        Block.popResource(level, getPos(), stack);
    }

    @Override
    public boolean canShared() {
        return false;
    }

    private void onAstralArrayChanged() {
        markFieldsForSync("astralArrayInventory");
        requestSync();
        for (IMultiController controller : getControllers()) {
            refreshRecipeLogic(controller);
        }
    }

    private void refreshRecipeLogic(IMultiController controller) {
        if (controller instanceof IRecipeLogicMachine recipeMachine) {
            recipeMachine.getRecipeLogic().markLastRecipeDirty();
            recipeMachine.getRecipeLogic().updateTickSubscription();
        }
    }
}
