package com.gtooc.data.recipe;

import appeng.core.definitions.AEParts;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOMachines;
import com.gtocore.common.data.GTOMaterials;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.AdaptiveHatchKind;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.item.pattern.PatternGeneratorItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;

public final class AdaptiveHatchRecipes {
    private AdaptiveHatchRecipes() {}

    public static void register() {
        // 组装机配方经 GTOOCRecipeTypes.save 登记 GTOLib 运行时副本，增强配方逻辑按该副本执行。
        GTOOCRecipeTypes.save(assembler("adaptive_hatch_terminal", GTValues.IV, 400)
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.IV])
                .inputItems(GTItems.EMITTER_IV, 4)
                .inputItems(GTItems.SENSOR_IV, 4)
                .inputItems(GTBlocks.COIL_HSSG.get().asItem())
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .outputItems(GTOOCMachines.terminalDefinition().asStack()));

        GTOOCRecipeTypes.save(assembler(AdaptiveHatchKind.PARALLEL.id(), GTValues.IV, 400)
                .inputItems(new ItemStack(Objects.requireNonNull(
                        ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("gtceu", "iv_parallel_hatch")),
                        "IV parallel hatch is not registered")))
                .inputItems(GTItems.SENSOR_IV, 4)
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.IV])
                .inputItems(GTBlocks.COIL_HSSG.get().asItem())
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .outputItems(AdaptiveHatchKind.PARALLEL.definition().asStack()));

        GTOOCRecipeTypes.save(uvHatch(AdaptiveHatchKind.OVERCLOCK)
                .inputItems(GTOMachines.OVERCLOCK_HATCH[GTValues.UV]));
        // dev33 原生 UV 线程仓的制造配方消耗 UHV 电路。
        GTOOCRecipeTypes.save(uvHatch(AdaptiveHatchKind.THREAD)
                .inputItems(GTOMachines.THREAD_HATCH[GTValues.UV]));
        GTOOCRecipeTypes.save(uvHatch(AdaptiveHatchKind.ACCELERATE)
                .inputItems(GTOMachines.ACCELERATE_HATCH[GTValues.UV]));
        GTOOCRecipeTypes.save(assembler(AdaptiveHatchKind.INTEGRAL_FRAMEWORK.id(), GTValues.LuV, 600)
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.LuV])
                .inputItems(GTMachines.HULL[GTValues.LuV])
                .inputItems(GTItems.SENSOR_LuV, 4)
                .inputItems(CustomTags.LuV_CIRCUITS, 4)
                .inputItems(GTOBlocks.INTEGRAL_FRAMEWORK_LUV)
                .inputFluids(GTOMaterials.MutatedLivingSolder, 576)
                .outputItems(AdaptiveHatchKind.INTEGRAL_FRAMEWORK.definition().asStack()));

        registerMaintenanceHatch();
        registerCircuitEncoder();
        registerPatternGenerator();
    }

    private static GTRecipeBuilder uvHatch(AdaptiveHatchKind kind) {
        return assembler(kind.id(), GTValues.UV, 600)
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.UV])
                .inputItems(GTMachines.HULL[GTValues.UV])
                .inputItems(GTItems.SENSOR_UV, 4)
                .inputItems(CustomTags.UV_CIRCUITS, 4)
                .inputFluids(GTOMaterials.MutatedLivingSolder, 1152)
                .outputItems(kind.definition().asStack());
    }

    private static void registerMaintenanceHatch() {
        MachineDefinition hatch = GTOOCMachines.adaptiveMaintenanceHatchDefinition();
        int tier = GTValues.MAX;
        GTOOCRecipeTypes.save(new GTRecipeBuilder(hatch.getId(), GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .EUt(GTValues.VA[tier]).tier(tier).duration(12_000)
                .inputItems(GTMachines.HULL[tier])
                .inputItems(GTOMachines.LAW_CLEANING_MAINTENANCE_HATCH)
                .inputItems(GTOMachines.GRAVITY_HATCH)
                .inputItems(GTOItems.MAX_ROBOT_ARM, 2)
                .inputItems(GTOItems.MAX_SENSOR, 2)
                .inputItems(GTOItems.MAX_EMITTER, 2)
                .inputItems(GTOItems.INTEGRATED_CONTROL_CORE_MAX)
                .inputItems(CustomTags.MAX_CIRCUITS, 4)
                .inputFluids(GTOMaterials.MutatedLivingSolder, 2_304)
                .inputFluids(GTOMaterials.Polyetheretherketone, 1_152)
                .outputItems(hatch.asStack()));
    }

    private static void registerPatternGenerator() {
        GTOOCRecipeTypes.save(assembler("pattern_generator", GTValues.EV, 600)
                .inputItems(GTItems.TERMINAL)
                .inputItems(AEParts.PATTERN_ENCODING_TERMINAL.asItem())
                .inputItems(GTItems.TOOL_DATA_STICK, 4)
                .inputItems(CustomTags.EV_CIRCUITS, 4)
                .inputItems(GTItems.SENSOR_EV, 2)
                .inputItems(GTItems.EMITTER_EV, 2)
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .outputItems(PatternGeneratorItem.ITEM.get()));
    }

    private static void registerCircuitEncoder() {
        GTOOCRecipeTypes.save(assembler("circuit_encoder_hatch", GTValues.HV, 600)
                .inputItems(GTMachines.ITEM_IMPORT_BUS[GTValues.HV])
                .inputItems(CustomTags.HV_CIRCUITS, 4)
                .inputItems(GTItems.ROBOT_ARM_HV, 2)
                .inputItems(GTItems.SENSOR_HV, 2)
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .outputItems(GTOOCMachines.circuitEncoderDefinition().asStack()));
    }

    private static GTRecipeBuilder assembler(String name, int tier, int duration) {
        return new GTRecipeBuilder(GtoocMod.id(name), GTRecipeTypes.ASSEMBLER_RECIPES)
                .EUt(GTValues.VA[tier]).tier(tier)
                .duration(duration);
    }
}
