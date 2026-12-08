package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gtooc.GtoocMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

public final class SpaceElevatorRecipes {
    private SpaceElevatorRecipes() {}

    public static void register() {
        assembly("astral_convergence_nexus", 33_554_432L, 7200, GTValues.UIV, 16_384,
                "space_elevator", GTValues.OpV, 4096, 4096)
                .inputItems(gto("space_elevator"), 16)
                .inputItems(gto("assembler_module"), 16)
                .inputItems(gto("space_elevator_power_module_5"), 16)
                .inputItems(gto("space_elevator_module_base"), 16)
                .inputItems(gto("module_connector"), 16)
                .inputItems(gto("space_elevator_mechanical_casing"), 64)
                .inputItems(gto("space_elevator_support"), 64)
                .save();

        assembly("nebula_reaper", 134_217_728L, 2400, GTValues.UXV, 10_000,
                "advanced_infinite_driller", GTValues.UXV, 1024, 1024)
                .inputItems(gto("space_elevator"), 8)
                .inputItems(gto("resource_collection_module"), 16)
                .inputItems(gto("advanced_infinite_driller"), 16)
                .inputItems(gto("large_void_miner"), 16)
                .inputItems(gto("space_elevator_power_module_5"), 8)
                .inputItems(gto("space_elevator_module_base"), 16)
                .inputItems(gto("module_connector"), 8)
                .inputItems(gto("space_elevator_internal_support"), 64)
                .save();

        upgrade("giant_nebula_reaper", "nebula_reaper", "mega_se_mining");
        upgrade("giant_astral_convergence_nexus", "astral_convergence_nexus", "mega_se_assembler");

        assembly("thread_modifier_hatch", 536_870_912L, 12_000, GTValues.OpV, 32_768,
                "space_elevator_power_module_5", GTValues.MAX, 67_108_864, Integer.MAX_VALUE)
                .inputItems(gto("eye_of_harmony"), 2)
                .inputItems(gto("advanced_infinite_driller"), 8)
                .inputItems(gto("space_elevator_power_module_5"), 8)
                .inputItems(gto("space_elevator_module_base"), 32)
                .inputItems(gto("module_connector"), 32)
                .inputItems(gto("space_elevator_mechanical_casing"), 64)
                .inputItems(gto("space_elevator_support"), 32)
                .save();

        assembly("astral_array", 2_147_483_648L, 12_000, GTValues.MAX, 65_536,
                "eye_of_harmony", GTValues.MAX, 67_108_864, Integer.MAX_VALUE)
                .inputItems(gto("eye_of_harmony"), 16)
                .inputItems(gto("space_elevator"))
                .inputItems(gto("space_elevator_power_module_5"), 16)
                .inputItems(gto("assembler_module"), 16)
                .inputItems(gto("space_elevator_module_base"), 64)
                .inputItems(gto("module_connector"), 64)
                .inputItems(gto("space_elevator_mechanical_casing"), 64)
                .inputItems(gto("space_elevator_support"), 64)
                .save();
    }

    private static void upgrade(String result, String module, String nativeModule) {
        assembly(result, 536_870_912L, 4800, GTValues.OpV, 16_384,
                nativeModule, GTValues.OpV, 4096, 4096)
                .inputItems(item(GtoocMod.id(module)))
                .inputItems(gto(nativeModule))
                .inputItems(gto("space_elevator_power_module_5"), 8)
                .inputItems(gto("space_elevator_module_base"), 16)
                .inputItems(gto("module_connector"), 8)
                .inputItems(gto("space_elevator_internal_support"), 64)
                .save();
    }

    private static GTRecipeBuilder assembly(String result, long eut, int duration, int tier, int solder,
                                            String researchItem, int researchTier, int cwu, int totalCwu) {
        return new GTRecipeBuilder(GtoocMod.id(result), GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .EUt(eut).duration(duration).tier(tier)
                .inputFluids(GTMaterials.SolderingAlloy, solder)
                .outputItems(item(GtoocMod.id(result)))
                .researchStation(research -> research.researchStack(new ItemStack(gto(researchItem)))
                        .researchId(GtoocMod.MOD_ID + "_" + result)
                        .EUt(GTValues.VA[researchTier]).CWUt(cwu, totalCwu));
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
