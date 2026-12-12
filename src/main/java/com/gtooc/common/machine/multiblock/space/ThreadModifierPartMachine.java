package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gtolib.api.machine.feature.multiblock.ICrossRecipeMachine;
import com.gtooc.common.item.AstralArrayItem;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.misc.ItemStackTransfer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class ThreadModifierPartMachine extends MultiblockPartMachine implements IMachineLife {
    private static final int THREADS_PER_ARRAY = 64;

    @SaveToDisk
    @SyncToClient
    private final ItemStackTransfer astralArrayInventory = new ItemStackTransfer(1);

    ThreadModifierPartMachine(MetaMachineBlockEntity holder) {
        super(holder);
        astralArrayInventory.setFilter(stack -> stack != null && stack.is(AstralArrayItem.ORDINARY.get()));
    }

    public int getThreadCount() {
        return astralArrayInventory.getStackInSlot(0).getCount() * THREADS_PER_ARRAY;
    }

    public static int getThreadBudget(WorkableMultiblockMachine machine) {
        if (!(machine instanceof ICrossRecipeMachine controller)) return 1;
        // GTOLib 26.11.10 的默认线程数由 CrossRecipeTrait 提供。
        int nativeThreads = controller.getCrossRecipeTrait().\u3164\u08e6\u08e8\u08fb();
        if (!controller.isFormed()) return nativeThreads;
        var modifiers = controller.getParts(ThreadModifierPartMachine.class);
        if (modifiers.length == 0) return nativeThreads;
        int bonus = modifiers[0].getThreadCount();
        if (bonus == 0) return nativeThreads;
        long parallel = controller.getParallel();
        if (parallel <= 0) return nativeThreads;
        // GTOLib 将并行数与配方线程数相乘，附加线程不得使乘积超出 long 的范围。
        long limit = Math.min(Integer.MAX_VALUE, Long.MAX_VALUE / parallel);
        return (int) Math.min(limit, (long) nativeThreads + bonus);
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
