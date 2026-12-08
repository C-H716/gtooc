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
import com.gtocore.common.data.GTOMachines;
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
        MachineDefinition terminal = GTOOCMachines.terminalDefinition();
        assembler("adaptive_hatch_terminal")
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.IV])
                .inputItems(GTItems.EMITTER_IV, 4)
                .inputItems(GTItems.SENSOR_IV, 4)
                .inputItems(GTBlocks.COIL_HSSG.get().asItem())
                .outputItems(terminal.asStack()).save();
        hatch(AdaptiveHatchKind.PARALLEL, new ItemStack(Objects.requireNonNull(
                ForgeRegistries.ITEMS.getValue(new ResourceLocation("gtceu", "iv_parallel_hatch")),
                "IV parallel hatch is not registered")));
        hatch(AdaptiveHatchKind.OVERCLOCK, first(GTOMachines.OVERCLOCK_HATCH));
        hatch(AdaptiveHatchKind.THREAD, first(GTOMachines.THREAD_HATCH));
        hatch(AdaptiveHatchKind.ACCELERATE, first(GTOMachines.ACCELERATE_HATCH));
        registerCircuitEncoder();
        registerPatternGenerator();
    }

    private static ItemStack first(MachineDefinition[] machines) {
        for (MachineDefinition machine : machines) {
            if (machine != null) return machine.asStack();
        }
        throw new IllegalStateException("No native hatch is registered for the adaptive hatch recipe");
    }

    private static void hatch(AdaptiveHatchKind kind, ItemStack part) {
        assembler(kind.id()).inputItems(part)
                .inputItems(GTItems.SENSOR_IV, 4)
                .inputItems(GTOMachines.WIRELESS_INPUT_HATCH_2[GTValues.IV])
                .inputItems(GTBlocks.COIL_HSSG.get().asItem())
                .outputItems(kind.definition().asStack()).save();
    }

    private static void registerPatternGenerator() {
        recipe("pattern_generator")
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

    private static void registerCircuitEncoder() {
        recipe("circuit_encoder_hatch")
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
        return recipe(name)
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .EUt(GTValues.VA[GTValues.IV])
                .duration(400);
    }

    private static GTRecipeBuilder recipe(String name) {
        return new GTRecipeBuilder(GtoocMod.id(name), GTRecipeTypes.ASSEMBLER_RECIPES);
    }
}
