package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.handler.IRecipeHandlerHolder;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.common.machine.multiblock.part.CleaningMaintenanceHatchPartMachine;
import com.gregtechceu.gtceu.uiwidgets.display.MachineDisplay;
import com.gregtechceu.gtceu.uiwidgets.maintenance.MaintenanceReadouts;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gtocore.common.block.CleanroomFilterType;
import com.gtolib.api.machine.feature.IGravityPartMachine;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.network.chat.Component;

public final class AdaptiveMaintenanceHatchMachine extends CleaningMaintenanceHatchPartMachine
        implements IGravityPartMachine, IWorkableMultiPart {
    private static final int MIN_DURATION_PERCENT = 20;
    private static final int MAX_DURATION_PERCENT = 120;

    @SaveToDisk
    private int durationPercent = MIN_DURATION_PERCENT;
    private RecipeHandlerUnit handlerUnit;

    public AdaptiveMaintenanceHatchMachine(MetaMachineBlockEntity holder) {
        super(holder, CleanroomFilterType.FILTER_CASING_LAW.getCleanroomTier());
    }

    @Override
    public int getTier() {
        return GTValues.MAX;
    }

    @Override
    public int getCurrentGravity() {
        return 100;
    }

    public static boolean satisfiesGravity(IRecipeHandlerHolder holder) {
        return holder instanceof MultiblockControllerMachine controller && controller.isFormed()
                && controller.getParts(AdaptiveMaintenanceHatchMachine.class).length != 0;
    }

    @Override
    public RecipeHandlerUnit getRecipeHandlerUnit() {
        return handlerUnit;
    }

    @Override
    public void setRecipeHandlerUnit(RecipeHandlerUnit unit) {
        handlerUnit = unit;
    }

    @Override
    public float getDurationMultiplier() {
        return durationPercent / 100.0F;
    }

    @Override
    public GTRecipe modifyRecipe(IWorkableMultiController controller, RecipeHandlerUnit unit, GTRecipe recipe) {
        int duration = (int) Math.clamp((long) recipe.duration * durationPercent / 100, 1, Integer.MAX_VALUE);
        if (duration == recipe.duration) return recipe;
        // 配方可能已由其他部件修改，复制时保留并行、超频和输出状态。
        GTRecipe adjusted = recipe.copy();
        adjusted.parallels = recipe.parallels;
        adjusted.contentParallel = recipe.contentParallel;
        adjusted.batchParallels = recipe.batchParallels;
        adjusted.ocLevel = recipe.ocLevel;
        adjusted.outputColor = recipe.outputColor;
        adjusted.perfect = recipe.perfect;
        adjusted.duration = duration;
        return adjusted;
    }

    @Override
    public Widget createUIWidget() {
        return MachineDisplay.screenPage(this, screen -> {
            MaintenanceReadouts.addState(screen, this);
            MaintenanceReadouts.addDuration(screen, this::getDurationMultiplier);
        }, panel -> panel.addDecimal(Component.translatable("gtceu.maintenance.configurable_duration.label"),
                () -> durationPercent / 100.0, this::setDurationMultiplier,
                MIN_DURATION_PERCENT / 100.0, MAX_DURATION_PERCENT / 100.0, 0.01));
    }

    private void setDurationMultiplier(double multiplier) {
        if (!Double.isFinite(multiplier)) return;
        int percent = (int) Math.clamp(Math.round(multiplier * 100), MIN_DURATION_PERCENT, MAX_DURATION_PERCENT);
        if (percent == durationPercent) return;
        durationPercent = percent;
        onChanged();
        for (IMultiController controller : getControllers()) {
            if (controller instanceof IRecipeLogicMachine recipeMachine) {
                recipeMachine.getRecipeLogic().markLastRecipeDirty();
                recipeMachine.getRecipeLogic().updateTickSubscription();
            }
        }
    }
}
