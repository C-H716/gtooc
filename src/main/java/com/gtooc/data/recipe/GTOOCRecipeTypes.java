package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gtooc.common.recipe.RecipeDurationRules;
import com.gtolib.\u3164\u08ed\u08e8\u08f7;
import com.gtolib.\u3164\u08fe\u08eb\u08e8;
import net.minecraft.resources.ResourceLocation;

public final class GTOOCRecipeTypes {
    private GTOOCRecipeTypes() {}

    public static void register() {
        MineralLiberationFlotationRecipes.registerType();
        LanthanideRefiningRecipes.registerType();
        ArcanicAstrographRecipes.registerTypes();
        UltrapureWaterGeneratorRecipes.registerType();
        LightningSpireRecipes.registerType();
        BiologicalSimulationRecipes.registerType();
        EyeOfWoodRecipes.registerType();
    }

    static GTRecipeType register(ResourceLocation id, int itemInputs, int itemOutputs, int fluidInputs, int fluidOutputs) {
        // dev33 配方索引要求注册表条目使用 GTOLib 的配方类型实现。
        var type = new \u3164\u08fe\u08eb\u08e8(id, "multiblock")
                .setMaxIOSize(itemInputs, itemOutputs, fluidInputs, fluidOutputs)
                .setEUIO(IO.IN);
        GTRegistries.RECIPE_TYPES.register(id, type);
        return type;
    }

    static GTRecipeDefinition save(GTRecipeBuilder builder) {
        applyRecipeDurationMultiplier(builder);
        // GTCEu 保存配方索引与分类，GTOLib 使用同一配方定义登记控制器执行所需的运行时数据。
        GTRecipeDefinition recipe = builder.save();
        \u3164\u08ed\u08e8\u08f7.\u3164\u08ec\u08fe\u08fa(recipe);
        return recipe;
    }

    private static void applyRecipeDurationMultiplier(GTRecipeBuilder builder) {
        // GTOLib 的 RecipeBuilder.save 会读取 GTORules.RECIPE_DURATION；GTCEu 构建器不经过该实现。
        // 此处按同一规则缩放，避免附属配方绕过全局配方时间乘数。
        var multiplier = RecipeDurationRules.recipeDurationMultiplier();
        long duration = (long) (builder.getDuration() * multiplier);
        builder.duration((int) Math.clamp(duration, 1L, Integer.MAX_VALUE));
    }
}
