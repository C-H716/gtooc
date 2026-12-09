package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOMaterials;
import com.gtooc.GtoocMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

public final class SpaceElevatorRecipes {
    private SpaceElevatorRecipes() {}

    public static void register() {
        assembly("astral_foundry_nexus", GTValues.OpV, 9600, 32_768, "assembler_module", 4096)
                .inputItems(gto("space_elevator"), 32)
                .inputItems(gto("assembler_module"), 32)
                .inputItems(gto("space_elevator_power_module_5"), 32)
                .inputItems(gto("space_elevator_module_base"), 32)
                .inputItems(gto("module_connector"), 32)
                .inputItems(gto("space_elevator_mechanical_casing"), 64)
                .inputItems(gto("space_elevator_support"), 64)
                .inputItems(CustomTags.OpV_CIRCUITS, 16)
                .inputItems(GTItems.ROBOT_ARM_OpV, 8)
                .save();

        assembly("stellar_prospecting_nexus", GTValues.UXV, 3600, 20_480, "resource_collection_module", 1024)
                .inputItems(gto("space_elevator"), 16)
                .inputItems(gto("resource_collection_module"), 32)
                .inputItems(gto("advanced_infinite_driller"), 32)
                .inputItems(gto("large_void_miner"), 32)
                .inputItems(gto("space_elevator_power_module_5"), 16)
                .inputItems(gto("space_elevator_module_base"), 32)
                .inputItems(gto("module_connector"), 16)
                .inputItems(gto("space_elevator_internal_support"), 64)
                .inputItems(CustomTags.UXV_CIRCUITS, 16)
                .inputItems(GTItems.FIELD_GENERATOR_UXV, 8)
                .save();

        upgrade("mega_stellar_prospecting_nexus", "stellar_prospecting_nexus", "mega_se_mining");
        upgrade("mega_astral_foundry_nexus", "astral_foundry_nexus", "mega_se_assembler");

        assembly("thread_modifier_hatch", GTValues.MAX, 14_400, 65_536, "max_field_generator", 16_384)
                .inputItems(gto("eye_of_harmony"), 4)
                .inputItems(gto("advanced_infinite_driller"), 16)
                .inputItems(gto("space_elevator_power_module_5"), 16)
                .inputItems(gto("space_elevator_module_base"), 64)
                .inputItems(gto("module_connector"), 64)
                .inputItems(gto("space_elevator_mechanical_casing"), 64)
                .inputItems(gto("space_elevator_support"), 64)
                .inputItems(CustomTags.MAX_CIRCUITS, 8)
                .inputItems(GTOItems.MAX_FIELD_GENERATOR, 4)
                .save();

        assembly("astral_array", GTValues.MAX, 14_400, 131_072, "eye_of_harmony", 16_384)
                .inputItems(gto("eye_of_harmony"), 32)
                .inputItems(gto("space_elevator"), 2)
                .inputItems(gto("space_elevator_power_module_5"), 32)
                .inputItems(gto("assembler_module"), 32)
                .inputItems(gto("space_elevator_module_base"), 64)
                .inputItems(gto("module_connector"), 64)
                .inputItems(gto("space_elevator_mechanical_casing"), 64)
                .inputItems(gto("space_elevator_support"), 64)
                .inputItems(CustomTags.MAX_CIRCUITS, 16)
                .inputItems(GTOItems.STABILIZED_WORMHOLE_GENERATOR, 16)
                .inputItems(GTOBlocks.SPACETIME_COMPRESSION_FIELD_GENERATOR.asItem(), 16)
                .save();
    }

    private static void upgrade(String result, String module, String nativeModule) {
        assembly(result, GTValues.OpV, 7200, 32_768, nativeModule, 4096)
                .inputItems(item(GtoocMod.id(module)))
                .inputItems(gto(nativeModule))
                .inputItems(gto("space_elevator_power_module_5"), 16)
                .inputItems(gto("space_elevator_module_base"), 32)
                .inputItems(gto("module_connector"), 16)
                .inputItems(gto("space_elevator_internal_support"), 64)
                .inputItems(CustomTags.OpV_CIRCUITS, 32)
                .inputItems(GTItems.FIELD_GENERATOR_OpV, 16)
                .save();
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

    private static Item gto(String path) {
        return item(new ResourceLocation("gtocore", path));
    }

    private static Item item(ResourceLocation id) {
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException("Missing space elevator recipe item " + id);
        }
        return item;
    }
}
