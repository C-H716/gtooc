package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.GTORecipeTypes;
import com.gtocore.api.data.tag.GTOTagPrefix;
import com.gtooc.GtoocMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class SpaceElevatorRecipes {
    private SpaceElevatorRecipes() {}

    public static void register() {
        assembly("astral_foundry_nexus", GTValues.OpV, 9600, 32_768, "assembler_module", 4096)
                .inputItems(gto("space_elevator"), 8)
                .inputItems(gto("assembler_module"), 16)
                .inputItems(CustomTags.OpV_CIRCUITS, 16)
                .inputItems(GTItems.ROBOT_ARM_OpV, 8)
                .inputItems(GTItems.FIELD_GENERATOR_OpV, 8)
                .inputItems(GTItems.EMITTER_OpV, 8)
                .inputItems(GTItems.SENSOR_OpV, 8)
                .inputItems(GTOItems.COSMIC_PROCESSING_CORE, 16)
                .inputItems(GTOItems.COSMIC_PROCESSING_UNIT_CORE, 8)
                .inputItems(GTOItems.RELATIVISTIC_SPINORIAL_MEMORY_SYSTEM, 16)
                .inputItems(GTOItems.NUCLEAR_CLOCK, 8)
                .inputItems(GTOItems.CLOSED_TIMELIKE_CURVE_COMPUTATIONAL_UNIT, 8)
                .inputItems(GTOItems.INTEGRATED_CONTROL_CORE_OpV, 4)
                .inputItems(TagPrefix.plateDouble, GTOMaterials.Chaos, 32)
                .inputItems(TagPrefix.plateDouble, GTOMaterials.CosmicNeutronium, 32)
                .inputItems(GTOItems.COSMIC_RAM_CHIP, 16)
                .inputFluids(GTOMaterials.Radox, 2048)
                .inputFluids(GTOMaterials.CosmicComputingMixture, 2048)
                .inputFluids(GTOMaterials.Echoite, 2048)
                .inputFluids(GTMaterials.Lubricant, 5760)
                .save();

        assembly("stellar_prospecting_nexus", GTValues.UIV, 3600, 20_480, "resource_collection_module", 1024)
                .inputItems(gto("space_elevator"), 8)
                .inputItems(gto("resource_collection_module"), 32)
                .inputItems(gto("advanced_infinite_driller"), 16)
                .inputItems(gto("large_void_miner"), 16)
                .inputItems(GTMultiMachines.FLUID_DRILLING_RIG[GTValues.HV], 16)
                .inputItems(GTMultiMachines.FLUID_DRILLING_RIG[GTValues.EV], 16)
                .inputItems(GTOItems.SPACE_DRONE_MK4, 32)
                .inputItems(GTOItems.SPACE_PROBE_MK1, 16)
                .inputItems(CustomTags.UIV_CIRCUITS, 16)
                .inputItems(GTItems.FIELD_GENERATOR_UIV, 8)
                .inputItems(GTItems.SENSOR_UIV, 8)
                .inputItems(GTItems.ROBOT_ARM_UIV, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_UIV, 8)
                .inputItems(GTItems.ELECTRIC_PISTON_UIV, 8)
                .inputItems(GTItems.ELECTRIC_MOTOR_UIV, 8)
                .inputItems(GTOItems.INTEGRATED_CONTROL_CORE_UIV, 4)
                .inputFluids(GTOMaterials.RocketFuelCn3h7o3, 10_000)
                .inputFluids(GTOMaterials.RocketFuelH8n4c2o4, 6000)
                .inputFluids(GTMaterials.SolderingAlloy, 2880)
                .inputFluids(GTMaterials.Bohrium, 2880)
                .inputFluids(GTMaterials.TungstenCarbide, 2880)
                .inputFluids(GTMaterials.RhodiumPlatedPalladium, 1000)
                .inputFluids(GTOMaterials.Echoite, 2048)
                .save();

        upgrade("mega_stellar_prospecting_nexus", "stellar_prospecting_nexus", "mega_se_mining",
                GTValues.OpV, 10_000)
                .inputItems(CustomTags.OpV_CIRCUITS, 32)
                .inputItems(GTItems.FIELD_GENERATOR_OpV, 16)
                .inputItems(GTItems.ROBOT_ARM_OpV, 8)
                .inputItems(GTItems.SENSOR_OpV, 8)
                .inputItems(GTOItems.INTEGRATED_CONTROL_CORE_OpV, 4)
                .inputItems(GTOItems.SPACE_DRONE_MK6, 16)
                .inputItems(GTOItems.SPACE_PROBE_MK3, 32)
                .inputItems(GTItems.BATTERY_LuV_VANADIUM, 16)
                .inputItems(gto("advanced_infinite_driller"), 16)
                .inputItems(gto("large_void_miner"), 16)
                .inputItems(GTMultiMachines.FLUID_DRILLING_RIG[GTValues.EV], 32)
                .inputItems(GTOItems.BEDROCK_DRILL, 64)
                .inputItems(GTOItems.COSMIC_PROCESSING_CORE, 32)
                .inputItems(GTOItems.COSMIC_PROCESSING_UNIT_CORE, 16)
                .inputFluids(new FluidStack(fluid(ResourceLocation.fromNamespaceAndPath("ad_astra", "cryo_fuel")), 10_000))
                .inputFluids(GTOMaterials.StellarEnergyRocketFuel, 6000)
                .inputFluids(GTMaterials.SolderingAlloy, 2880)
                .inputFluids(GTMaterials.Livermorium, 2880)
                .inputFluids(GTMaterials.SterlingSilver, 2880)
                .inputFluids(GTMaterials.TitaniumTungstenCarbide, 2880)
                .inputFluids(GTMaterials.Lubricant, 5000)
                .inputFluids(GTOMaterials.Echoite, 8320)
                .save();

        upgrade("mega_astral_foundry_nexus", "astral_foundry_nexus", "mega_se_assembler",
                GTValues.MAX, 16_384)
                .inputItems(CustomTags.MAX_CIRCUITS, 32)
                .inputItems(GTOItems.MAX_FIELD_GENERATOR, 16)
                .inputItems(GTOItems.INTEGRATED_CONTROL_CORE_MAX, 8)
                .inputItems(GTOItems.SUPRACAUSAL_MAINFRAME, 16)
                .inputItems(GTOItems.SUPRACAUSAL_PROCESSING_CORE, 32)
                .inputItems(GTOItems.SUPRACHRONAL_MAINFRAME_COMPLEX, 8)
                .inputItems(GTOItems.HYPERCUBE, 64)
                .inputItems(GTOItems.DARK_MATTER, 64)
                .inputItems(GTOItems.STABILIZED_WORMHOLE_GENERATOR, 16)
                .inputItems(GTOItems.MEGA_MAX_BATTERY, 4)
                .inputItems(GTOItems.COSMIC_PROCESSING_UNIT_CORE, 64)
                .inputItems(GTOItems.SPACETIME_CATALYST, 32)
                .inputItems(TagPrefix.plateDouble, GTOMaterials.Infinity, 32)
                .inputItems(TagPrefix.plateDouble, GTOMaterials.Chaos, 64)
                .inputFluids(GTOMaterials.Radox, 16_384)
                .inputFluids(GTOMaterials.ExcitedDtsc, 8192)
                .inputFluids(GTOMaterials.SpatialFluid, 8192)
                .inputFluids(GTOMaterials.TemporalFluid, 8192)
                .inputFluids(GTOMaterials.CosmicComputingMixture, 16_384)
                .inputFluids(GTOMaterials.Eternity, 4096)
                .save();

        supraAssembly("astral_array", GTValues.MAX, 12_000, gto("eye_of_harmony"), 16_384)
                .inputItems(gto("eye_of_harmony"), 128)
                .inputItems(GTOItems.STABILIZED_WORMHOLE_GENERATOR, 128)
                .inputItems(GTOItems.COSMIC_PROCESSING_CORE, 64)
                .inputItems(GTOItems.COSMIC_PROCESSING_UNIT_CORE, 128)
                .inputItems(GTOItems.SUPRACAUSAL_MAINFRAME, 32)
                .inputItems(GTOItems.SUPRACHRONAL_MAINFRAME_COMPLEX, 16)
                .inputItems(GTOItems.SPACETIME_CATALYST, 128)
                .inputItems(GTOItems.CHAOTIC_ENERGY_CORE, 16)
                .inputFluids(GTOMaterials.SuperMutatedLivingSolder, 65_536)
                .inputFluids(GTOMaterials.CosmicComputingMixture, 32_768)
                .inputFluids(GTOMaterials.SpatialFluid, 32_768)
                .inputFluids(GTOMaterials.TemporalFluid, 32_768)
                .inputFluids(GTOMaterials.Eternity, 16_384)
                .save();

        supraAssembly("thread_modifier_hatch", GTValues.MAX, 12_000,
                item(GtoocMod.id("astral_array")), 16_384)
                .inputItems(GTOItems.SUPRACAUSAL_MAINFRAME, 4096)
                .inputItems(GTOItems.SUPRACHRONAL_MAINFRAME_COMPLEX, 4)
                .inputItems(GTOItems.MAX_FIELD_GENERATOR, 4096)
                .inputItems(TagPrefix.frameGt, GTOMaterials.Eternity, 6144)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.CosmicNeutronium, 8192)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.Eternity, 8192)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.BlackDwarfMatter, 8192)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.WhiteDwarfMatter, 8192)
                .inputItems(GTOItems.SPACETIME_CATALYST, 4096)
                .inputItems(CustomTags.MAX_CIRCUITS, 131_072)
                .inputFluids(GTOMaterials.Radox, 589_000_000)
                .inputFluids(GTOMaterials.SpaceTime, 46_080_000)
                .inputFluids(GTOMaterials.Shirabon, 92_160_000)
                .inputFluids(GTOMaterials.CosmicElement, 1_887_436_800)
                .save();
    }

    private static GTRecipeBuilder upgrade(String result, String module, String nativeModule, int tier, int solder) {
        GTRecipeBuilder recipe = assembly(result, tier, 7200, solder, nativeModule, 4096)
                .inputItems(item(GtoocMod.id(module)))
                .inputItems(gto(nativeModule));
        return recipe;
    }

    private static GTRecipeBuilder assembly(String result, int tier, int duration, int solder,
                                            String researchItem, int cwu) {
        return new GTRecipeBuilder(GtoocMod.id(result), GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .EUt(GTValues.VA[tier]).duration(duration).tier(tier)
                .inputFluids(GTOMaterials.SuperMutatedLivingSolder, solder)
                .outputItems(item(GtoocMod.id(result)))
                .researchStation(research -> research.researchStack(new ItemStack(gto(researchItem)))
                        .researchId(GtoocMod.MOD_ID + "_" + result)
                        .EUt(GTValues.VA[tier]).CWUt(cwu));
    }

    private static GTRecipeBuilder supraAssembly(String result, int tier, int duration,
                                                 Item researchItem, int cwu) {
        return new GTRecipeBuilder(GtoocMod.id(result), GTORecipeTypes.SUPRACHRONAL_ASSEMBLY_LINE_RECIPES)
                .EUt(GTValues.VA[tier]).duration(duration).tier(tier)
                .outputItems(item(GtoocMod.id(result)))
                .researchStation(research -> research.researchStack(new ItemStack(researchItem))
                        .dataStack(new ItemStack(GTItems.TOOL_DATA_MODULE.get()))
                        .researchId(GtoocMod.MOD_ID + "_" + result)
                        .EUt(GTValues.VA[tier]).CWUt(cwu));
    }

    private static Item gto(String path) {
        return item(ResourceLocation.fromNamespaceAndPath("gtocore", path));
    }

    private static Item item(ResourceLocation id) {
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException("Missing space elevator recipe item " + id);
        }
        return item;
    }

    private static Fluid fluid(ResourceLocation id) {
        Fluid fluid = ForgeRegistries.FLUIDS.getValue(id);
        if (fluid == null) {
            throw new IllegalStateException("Missing space elevator recipe fluid " + id);
        }
        return fluid;
    }
}
