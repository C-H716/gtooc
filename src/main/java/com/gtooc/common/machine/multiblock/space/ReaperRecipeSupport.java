package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentList;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;

final class ReaperRecipeSupport {
    private final ThreadLocal<Long> singleRecipeVoltage = new ThreadLocal<>();

    long parallel(long base) {
        return singleRecipeVoltage.get() == null ? base : 1;
    }

    long overclockVoltage(long base) {
        Long voltage = singleRecipeVoltage.get();
        return voltage == null ? base : voltage;
    }

    GTRecipe prepare(SpaceElevatorModule module, RecipeHandlerUnit unit, GTRecipe recipe) {
        long voltage = module.baseOverclockVoltage();
        if (recipe.eut < 0 || recipe.eut > voltage) return null;

        long available = ParallelLogic.getMaxContentParallelAmount(module, unit, recipe, capacity(recipe));
        long parallel = ParallelLogic.getMaxParallelAmount(module, unit, recipe,
                Math.min(module.baseParallel(), available));
        if (parallel <= 0) return null;

        // 单份配方的超频功率必须为最终并行数预留空间。
        boolean noEnergy = recipe.eut == 0;
        long nextVoltage = noEnergy ? 1 : RecipeScaleBudget.safeOverclockVoltage(recipe.eut, voltage / parallel);
        if (nextVoltage == 0) return null;

        long originalCapacity = recipe.contentParallel;
        Long previousVoltage = singleRecipeVoltage.get();
        if (noEnergy) recipe.eut = 1;
        recipe.contentParallel = RecipeScaleBudget.reserve(available, parallel, recipe.parallels);
        singleRecipeVoltage.set(nextVoltage);
        GTRecipe modified;
        try {
            modified = module.baseRecipe(unit, recipe);
        } finally {
            if (noEnergy) recipe.eut = 0;
            recipe.contentParallel = originalCapacity;
            if (previousVoltage == null) {
                singleRecipeVoltage.remove();
            } else {
                singleRecipeVoltage.set(previousVoltage);
            }
        }
        if (modified == null) return null;
        if (noEnergy) {
            modified.eut = 0;
        } else if (modified.eut <= 0 || modified.eut > voltage / parallel) {
            return null;
        }

        long limit = RecipeScaleBudget.limit(capacity(modified), modified.eut, Long.MAX_VALUE);
        available = ParallelLogic.getMaxContentParallelAmount(module, unit, modified, limit);
        parallel = ParallelLogic.getMaxParallelAmount(module, unit, modified, Math.min(parallel, available));
        if (parallel <= 0) return null;

        modified.contentParallel = RecipeScaleBudget.reserve(available, 1, modified.parallels);
        modified.modifier(parallel, true);
        return modified;
    }

    private static long capacity(GTRecipe recipe) {
        if (recipe.parallels <= 0 || recipe.scale <= 0) return 0;
        long limit = Math.min(ParallelLogic.MAX_PARALLEL / recipe.parallels,
                Math.min(Math.min(recipe.itemInputs.maxScalable(), recipe.itemOutputs.maxScalable()),
                        Math.min(recipe.fluidInputs.maxScalable(), recipe.fluidOutputs.maxScalable())) / recipe.scale);
        limit = chanceLimit(limit, recipe, recipe.itemOutputs);
        return chanceLimit(limit, recipe, recipe.fluidOutputs);
    }

    private static long chanceLimit(long limit, GTRecipe recipe, ContentList contents) {
        for (int i = 0; i < contents.size(); i++) {
            int chance = contents.chance(i);
            if (chance > 0 && chance < ContentList.MAX_CHANCE) {
                int boosted = recipe.definition.chanceFunction.getBoostedChance(
                        chance, contents.boost(i), recipe.tier, recipe.tier + recipe.ocLevel);
                limit = RecipeScaleBudget.limitChancedOutput(limit,
                        RecipeScaleBudget.saturatedMultiply(contents.amount(i), recipe.scale), contents.rollUnit(i), boosted);
            }
        }
        return limit;
    }
}
