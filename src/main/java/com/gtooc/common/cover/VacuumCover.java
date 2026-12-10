package com.gtooc.common.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.recipe.handler.IRecipeHandlerHolder;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class VacuumCover extends CoverBehavior {
    public static final int TIER = 4;

    public VacuumCover(CoverDefinition definition, ICoverable holder, Direction side) {
        super(definition, holder, side);
    }

    @Override
    public boolean canAttach() {
        MetaMachine machine = MetaMachine.getMachine(coverHolder.holder());
        if (machine instanceof IMaintenanceMachine) return true;
        return machine != null && !(machine instanceof IMultiController)
                && !(machine instanceof IMultiPart) && super.canAttach();
    }

    @Override
    public void onAttached(ItemStack stack, ServerPlayer player) {
        super.onAttached(stack, player);
        refreshHost();
    }

    @Override
    public void onRemoved() {
        refreshHost();
    }

    private void refreshHost() {
        MetaMachine host = MetaMachine.getMachine(coverHolder.holder());
        if (host instanceof IRecipeLogicMachine machine) refreshRecipe(machine);
        if (host instanceof IMultiPart part) {
            for (IMultiController controller : part.getControllers()) {
                if (controller.isFormed() && controller instanceof IRecipeLogicMachine machine) {
                    refreshRecipe(machine);
                }
            }
        }
    }

    private static void refreshRecipe(IRecipeLogicMachine machine) {
        var logic = machine.getRecipeLogic();
        logic.markLastRecipeDirty();
        logic.updateTickSubscription();
    }

    public static boolean satisfies(int requiredTier, IRecipeHandlerHolder holder) {
        if (requiredTier < 1 || requiredTier > TIER) return false;
        MetaMachine host = holder.self();
        if (host instanceof MultiblockControllerMachine controller) {
            if (!controller.isFormed()) return false;
            for (IMultiPart part : controller.getParts()) {
                if (part instanceof IMaintenanceMachine && hasCover(part.self())) return true;
            }
            return false;
        }
        return hasCover(host);
    }

    private static boolean hasCover(MetaMachine machine) {
        if (machine == null) return false;
        for (CoverBehavior cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof VacuumCover) return true;
        }
        return false;
    }
}
