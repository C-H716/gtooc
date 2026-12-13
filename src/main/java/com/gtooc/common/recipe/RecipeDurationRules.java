package com.gtooc.common.recipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.common.data.GTRecipeDataKeys;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gtooc.GtoocMod;
import com.gtocore.config.GTORules;

import java.lang.reflect.Field;

public final class RecipeDurationRules {
    private RecipeDurationRules() {}

    private static boolean researchRecipesScaled;

    // GTOCore 将规则读取器保留为混淆成员；集中在此封装，避免调用点重复依赖同一签名。
    public static double recipeDurationMultiplier() {
        return GTORules.RECIPE_DURATION.\u3164\u08f5\u08e5\u08e6();
    }

    public static int scaleResearchStationTotal(int totalCWU, int cwut) {
        // 研究站以 totalCWU 作为配方时长；仅缩放合法配置，CWU/t 与数据物品等级保持不变。
        if (cwut <= 0 || totalCWU < cwut) {
            return totalCWU;
        }
        long scaledTotal = (long) (totalCWU * recipeDurationMultiplier());
        return (int) Math.clamp(scaledTotal, (long) cwut, (long) Integer.MAX_VALUE);
    }

    public static void scaleAllResearchStationRecipes() {
        if (researchRecipesScaled) {
            return;
        }
        researchRecipesScaled = true;
        try {
            Field duration = GTRecipeDefinition.class.getDeclaredField("duration");
            duration.setAccessible(true);
            for (GTRecipeDefinition recipe : GTRecipeTypes.RESEARCH_STATION_RECIPES.recipes.values()) {
                long cwutValue = recipe.data.getLong(GTRecipeDataKeys.CWUT);
                int cwut = cwutValue > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.max(0L, cwutValue);
                int nextDuration = scaleResearchStationTotal(recipe.duration, cwut);
                if (nextDuration != recipe.duration) {
                    duration.setInt(recipe, nextDuration);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            GtoocMod.LOGGER.error("Failed to scale research station durations", error);
        }
    }
}