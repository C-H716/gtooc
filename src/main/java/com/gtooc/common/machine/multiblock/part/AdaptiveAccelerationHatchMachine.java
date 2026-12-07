package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;

public final class AdaptiveAccelerationHatchMachine extends AdaptiveHatchPartMachine implements IWorkableMultiPart {
    private RecipeHandlerUnit handlerUnit;

    public AdaptiveAccelerationHatchMachine(MetaMachineBlockEntity holder) {
        super(holder);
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
    public GTRecipe modifyRecipe(IWorkableMultiController controller, RecipeHandlerUnit unit, GTRecipe recipe) {
        AdaptiveHatchLink link = AdaptiveHatchLink.find(this);
        if (!(controller instanceof WorkableElectricMultiblockMachine) || link == null || link.value() >= 100) {
            return recipe;
        }
        long percent = Math.min(100, link.value() + 20L * Math.max(0, recipe.tier - link.templateTier()));
        if (percent >= 100) return recipe;
        GTRecipe accelerated = recipe.copy();
        accelerated.parallels = recipe.parallels;
        accelerated.contentParallel = recipe.contentParallel;
        accelerated.batchParallels = recipe.batchParallels;
        accelerated.ocLevel = recipe.ocLevel;
        accelerated.outputColor = recipe.outputColor;
        accelerated.perfect = recipe.perfect;
        accelerated.duration = (int) Math.max(1, (long) recipe.duration * percent / 100);
        return accelerated;
    }
}
