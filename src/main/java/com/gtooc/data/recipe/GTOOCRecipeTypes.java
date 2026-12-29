package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gtocore.api.research.techtree.TechNode;
import com.gtooc.common.recipe.RecipeDurationRules;
import com.gtolib.\u3164\u08f6\u08f2\u08e6;
import com.gtolib.\u3164\u08f3\u08f6\u08f6;
import com.gtolib.\u3164\u08e6\u08fa\u08ee;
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
        var type = new \u3164\u08e6\u08fa\u08ee(id, "multiblock")
                .setMaxIOSize(itemInputs, itemOutputs, fluidInputs, fluidOutputs)
                .setEUIO(IO.IN);
        GTRegistries.RECIPE_TYPES.register(id, type);
        return type;
    }

    static GTRecipeDefinition save(GTRecipeBuilder builder) {
        if (!(builder instanceof \u3164\u08f6\u08f2\u08e6)) {
            applyRecipeDurationMultiplier(builder);
        }
        // GTCEu 保存配方索引与分类，GTOLib 使用同一配方定义登记控制器执行所需的运行时数据。
        GTRecipeDefinition recipe = builder.save();
        \u3164\u08f3\u08f6\u08f6.\u3164\u08f0\u08fb\u08fe(recipe);
        return recipe;
    }

    static \u3164\u08f6\u08f2\u08e6 builder(GTRecipeType type, ResourceLocation id) {
        // 标准与自定义 GT 配方在 dev38 运行时均为 GTOLib RecipeType 实例。
        return ((\u3164\u08e6\u08fa\u08ee) type).\u3164\u08f6\u08fd\u08f0(id);
    }

    static GTRecipeBuilder researchNode(GTRecipeBuilder builder, TechNode node) {
        // dev38 取消独立研究站配方，统一改用 TechNode 解锁并登记配方奖励。
        return ((\u3164\u08f6\u08f2\u08e6) builder).\u3164\u08f6\u08fd\u08f0(node);
    }

    private static void applyRecipeDurationMultiplier(GTRecipeBuilder builder) {
        // GTOLib 的 RecipeBuilder.save 会读取 GTORules.RECIPE_DURATION；GTCEu 构建器不经过该实现。
        // 此处按同一规则缩放，避免附属配方绕过全局配方时间乘数。
        var multiplier = RecipeDurationRules.recipeDurationMultiplier();
        long duration = (long) (builder.getDuration() * multiplier);
        builder.duration((int) Math.clamp(duration, 1L, Integer.MAX_VALUE));
    }
}
