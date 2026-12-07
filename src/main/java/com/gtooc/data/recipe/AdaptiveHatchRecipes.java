package com.gtooc.data.recipe;

import appeng.core.definitions.AEParts;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOMachines;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.AdaptiveHatchKind;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.item.pattern.PatternGeneratorItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

public final class AdaptiveHatchRecipes {
    private static volatile List<GTRecipeDefinition> adaptiveRecipes = List.of();
    private static GTRecipeDefinition circuitEncoderRecipe;
    private static GTRecipeDefinition patternGeneratorRecipe;

    private AdaptiveHatchRecipes() {}

    public static synchronized void install() {
        if (!adaptiveRecipes.isEmpty()) return;
        MachineDefinition terminal = GTOOCMachines.terminalDefinition();
        if (terminal == null) return;
        var recipes = List.of(
                assembler("adaptive_hatch_terminal")
                        .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.IV])
                        .inputItems(GTItems.EMITTER_IV, 4)
                        .inputItems(GTItems.SENSOR_IV, 4)
                        .inputItems(GTBlocks.COIL_HSSG.get().asItem())
                        .outputItems(terminal.asStack()).save(),
                hatch(AdaptiveHatchKind.PARALLEL, new ItemStack(Objects.requireNonNull(
                        ForgeRegistries.ITEMS.getValue(new ResourceLocation("gtceu", "iv_parallel_hatch")),
                        "IV parallel hatch is not registered"))),
                hatch(AdaptiveHatchKind.OVERCLOCK, first(GTOMachines.OVERCLOCK_HATCH)),
                hatch(AdaptiveHatchKind.THREAD, first(GTOMachines.THREAD_HATCH)),
                hatch(AdaptiveHatchKind.ACCELERATE, first(GTOMachines.ACCELERATE_HATCH)));
        adaptiveRecipes = recipes;
        GtoocMod.LOGGER.info("Registered {} adaptive hatch assembler recipes", recipes.size());
    }

    public static synchronized void prepareSearchIndex(GTRecipeType type) {
        if (type != GTRecipeTypes.ASSEMBLER_RECIPES) return;
        // GTOLib 在生成索引前重建配方表，重建后需按配方定义的实际 ID 恢复条目。
        if (circuitEncoderRecipe == null) {
            circuitEncoderRecipe = registerCircuitEncoder();
        }
        type.recipes.putIfAbsent(circuitEncoderRecipe.id, circuitEncoderRecipe);
        if (patternGeneratorRecipe == null) {
            patternGeneratorRecipe = registerPatternGenerator();
        }
        type.recipes.putIfAbsent(patternGeneratorRecipe.id, patternGeneratorRecipe);
        for (GTRecipeDefinition recipe : adaptiveRecipes) {
            type.recipes.putIfAbsent(recipe.id, recipe);
        }
    }

    public static boolean findRecipe(IRecipeLogicMachine machine, GTRecipeType type,
                                     BiPredicate<RecipeHandlerUnit, GTRecipeDefinition> check,
                                     GTRecipeDefinition lockedRecipe) {
        return machine.findRecipe(type, check, lockedRecipe)
                || (lockedRecipe == null && findAdaptiveRecipe(machine, type, check));
    }

    private static boolean findAdaptiveRecipe(IRecipeLogicMachine machine, GTRecipeType type,
                                              BiPredicate<RecipeHandlerUnit, GTRecipeDefinition> check) {
        if (type != GTRecipeTypes.ASSEMBLER_RECIPES) return false;
        for (RecipeHandlerUnit unit : machine.getInputUnits()) {
            for (GTRecipeDefinition recipe : adaptiveRecipes) {
                if (machine.matchRecipeInput(unit, recipe.toRuntime()) && check.test(unit, recipe)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static ItemStack first(MachineDefinition[] machines) {
        for (MachineDefinition machine : machines) {
            if (machine != null) return machine.asStack();
        }
        throw new IllegalStateException("No native hatch is registered for the adaptive hatch recipe");
    }

    private static GTRecipeDefinition hatch(AdaptiveHatchKind kind, ItemStack part) {
        return assembler(kind.id()).inputItems(part)
                .inputItems(GTItems.SENSOR_IV, 4)
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.IV])
                .inputItems(GTBlocks.COIL_HSSG.get().asItem())
                .outputItems(kind.definition().asStack()).save();
    }

    private static GTRecipeDefinition registerPatternGenerator() {
        // GTOLib 的构建器在配方加载结束后返回占位配方。索引重建阶段使用 GTCEu 的基础构建器登记。
        return new GTRecipeBuilder(GtoocMod.id("pattern_generator"), GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(GTItems.TERMINAL)
                .inputItems(AEParts.PATTERN_ENCODING_TERMINAL.asItem())
                .inputItems(GTItems.TOOL_DATA_STICK, 4)
                .inputItems(CustomTags.EV_CIRCUITS, 4)
                .inputItems(GTItems.SENSOR_EV, 2)
                .inputItems(GTItems.EMITTER_EV, 2)
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .outputItems(PatternGeneratorItem.ITEM.get())
                .EUt(1920)
                .tier(GTValues.EV)
                .duration(600)
                .save();
    }

    private static GTRecipeDefinition registerCircuitEncoder() {
        return GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(GtoocMod.id("circuit_encoder_hatch"))
                .inputItems(GTMachines.ITEM_IMPORT_BUS[GTValues.MV])
                .inputItems(CustomTags.MV_CIRCUITS, 4)
                .inputItems(GTItems.ROBOT_ARM_MV, 2)
                .inputItems(GTItems.ELECTRONIC_CIRCUIT_MV, 2)
                .inputFluids(GTMaterials.SolderingAlloy, 288)
                .outputItems(GTOOCMachines.circuitEncoderDefinition().asStack())
                .EUt(GTValues.V[GTValues.MV])
                .duration(400)
                .save();
    }

    private static GTRecipeBuilder assembler(String name) {
        return GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(GtoocMod.id(name))
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .EUt(GTValues.VA[GTValues.IV])
                .duration(400);
    }
}
