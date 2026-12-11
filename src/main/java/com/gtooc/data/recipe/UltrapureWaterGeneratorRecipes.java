package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Chance;
import com.gregtechceu.gtceu.api.recipe.content.ContentList;
import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.machines.MultiBlockB;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.UltrapureWaterGeneratorMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class UltrapureWaterGeneratorRecipes {
    private static final int DRAWS = 3;
    private static final int MILLIBUCKETS = 1_000;
    private static final int PERCENT_SCALE = 100;
    private static final int WATER_CHANCE = 12;
    private static final int BYPRODUCT_CHANCE = 4;
    public static final int ROLL_COMBINATIONS = PERCENT_SCALE * PERCENT_SCALE * PERCENT_SCALE;

    private static GTRecipeType type;

    private UltrapureWaterGeneratorRecipes() {}

    static void registerType() {
        type = GTOOCRecipeTypes.register(GtoocMod.id("ultrapure_water_generation"), 0, 0, 1, 9)
                .addDataInfo((recipe, info) -> info.sentence(
                        Component.translatable("gtooc.ultrapure_water_generator.draw_odds", DRAWS)));
    }

    public static GTRecipeType type() {
        return type;
    }

    private static List<Material> outputPool() {
        return List.of(GTOMaterials.FilteredSater, GTOMaterials.OzoneWater, GTOMaterials.FlocculentWater,
                GTOMaterials.PHNeutralWater, GTOMaterials.ExtremeTemperatureWater, GTOMaterials.ElectricEquilibriumWater,
                GTOMaterials.DegassedWater, GTOMaterials.BaryonicPerfectionWater, GTOMaterials.StableBaryonicMatter);
    }

    public static ContentList rolledOutputs(int encodedRoll) {
        List<Material> pool = outputPool();
        int last = pool.size() - 1;
        int[] draws = new int[pool.size()];
        for (int i = 0; i < DRAWS; i++) {
            draws[Math.min(encodedRoll % PERCENT_SCALE / WATER_CHANCE, last)]++;
            encodedRoll /= PERCENT_SCALE;
        }
        var outputs = new ContentList.Builder(DRAWS);
        for (int i = 0; i < draws.length; i++) {
            if (draws[i] != 0) {
                outputs.add(KeyIngredient.fluid(pool.get(i).getFluid()), (long) draws[i] * MILLIBUCKETS);
            }
        }
        return outputs.build();
    }

    public static void register() {
        var operation = new GTRecipeBuilder(GtoocMod.id("uu_matter"), type)
                .inputFluids(GTMaterials.UUMatter, MILLIBUCKETS)
                .tier(GTValues.UXV).EUt(GTValues.VA[GTValues.UXV]).duration(1_200);
        List<Material> pool = outputPool();
        for (int i = 0; i < pool.size(); i++) {
            int chance = i == pool.size() - 1 ? BYPRODUCT_CHANCE : WATER_CHANCE;
            operation.chancedOutput(pool.get(i).getFluid(MILLIBUCKETS), Chance.of(chance * PERCENT_SCALE));
        }
        // 配方定义展示单次抽取的产物和权重，实际批次使用三次抽取的合并结果。
        GTOOCRecipeTypes.save(operation);
        registerController();
    }

    private static void registerController() {
        var finalUnit = MultiBlockB.ABSOLUTE_BARYONIC_PERFECTION_PURIFICATION_UNIT;
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("equipment/" + UltrapureWaterGeneratorMachine.ID),
                GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .inputItems(MultiBlockB.CLARIFIER_PURIFICATION_UNIT)
                .inputItems(MultiBlockB.OZONATION_PURIFICATION_UNIT)
                .inputItems(MultiBlockB.FLOCCULATION_PURIFICATION_UNIT)
                .inputItems(MultiBlockB.PH_NEUTRALIZATION_PURIFICATION_UNIT)
                .inputItems(MultiBlockB.EXTREME_TEMPERATURE_FLUCTUATION_PURIFICATION_UNIT)
                .inputItems(MultiBlockB.HIGH_ENERGY_LASER_PURIFICATION_UNIT)
                .inputItems(MultiBlockB.RESIDUAL_DECONTAMINANT_DEGASSER_PURIFICATION_UNIT)
                .inputItems(finalUnit)
                .inputItems(GTOBlocks.STABILIZED_NAQUADAH_WATER_PLANT_CASING, 16)
                .inputItems(GTItems.ELECTRIC_PUMP_UIV, 4)
                .inputItems(CustomTags.UXV_CIRCUITS, 4)
                .inputFluids(GTOMaterials.DegassedWater, 64_000)
                .inputFluids(GTOMaterials.BaryonicPerfectionWater, 64_000)
                .inputFluids(GTOMaterials.StableBaryonicMatter, 8_000)
                .inputFluids(GTMaterials.SolderingAlloy, 2_304)
                .outputItems(GTOOCMachines.ultrapureWaterGeneratorDefinition())
                .researchStation(research -> research.researchStack(finalUnit.asStack())
                        .dataStack(new ItemStack(GTItems.TOOL_DATA_MODULE.get()))
                        .researchId("gtooc_ultrapure_water_generator")
                        .EUt(GTValues.VA[GTValues.UIV]).CWUt(32_768, 4_194_304))
                .tier(GTValues.UXV).EUt(GTValues.VA[GTValues.UXV]).duration(7_200));
    }
}
