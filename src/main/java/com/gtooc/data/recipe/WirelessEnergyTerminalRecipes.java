package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOMachines;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.GTORecipeTypes;
import com.gtocore.common.data.machines.MultiBlockA;
import com.gtooc.common.data.GTOOCMachines;

public final class WirelessEnergyTerminalRecipes {
    private WirelessEnergyTerminalRecipes() {}

    public static void register() {
        register(GTOOCMachines.wirelessEnergyInputTerminal(), GTOMachines.WIRELESS_INPUT_HATCH_16777216[GTValues.MAX]);
        register(GTOOCMachines.wirelessEnergyOutputTerminal(), GTOMachines.WIRELESS_OUTPUT_HATCH_16777216[GTValues.MAX]);
    }

    private static void register(MachineDefinition terminal, MachineDefinition hatch) {
        GTOOCRecipeTypes.save(new GTRecipeBuilder(terminal.getId(), GTORecipeTypes.SUPRACHRONAL_ASSEMBLY_LINE_RECIPES)
                .inputItems(hatch, 16)
                .inputItems(GTOBlocks.QUANTUM_FORCE_TRANSFORMER_COIL, 64)
                .inputItems(GTOItems.MEGA_MAX_BATTERY, 64)
                .inputItems(MultiBlockA.ADVANCED_MASS_FABRICATOR, 24)
                .inputItems(GTOBlocks.SPACETIME_BENDING_CORE, 64)
                .inputItems(TagPrefix.wireGtHex, GTOMaterials.SpaceTime, 64)
                .inputItems(TagPrefix.wireGtHex, GTOMaterials.Eternity, 32)
                .inputItems(TagPrefix.plateDouble, GTOMaterials.MagnetohydrodynamicallyConstrainedStarMatter, 16)
                .inputItems(GTOItems.SUPRACHRONAL_MAINFRAME_COMPLEX, 16)
                .inputItems(GTOItems.HYPERCUBE, 64)
                .inputFluids(GTOMaterials.SuperMutatedLivingSolder, 132_710_400)
                .inputFluids(GTOMaterials.ExcitedDtsc, 128_000_000)
                .inputFluids(GTOMaterials.Infinity, 46_080_000)
                .outputItems(terminal)
                .EUt(GTValues.VA[GTValues.MAX]).tier(GTValues.MAX).duration(2400)
                .researchStation(research -> research.researchStack(hatch.asStack())
                        .dataStack(GTItems.TOOL_DATA_MODULE.asStack())
                        .researchId(terminal.getId().toString().replace(':', '_'))
                        .EUt(GTValues.VA[GTValues.MAX]).CWUt(67_108_864, Integer.MAX_VALUE)));
    }
}
