package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.LanthanideRefiningHub;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** 批次规格与装配线配方改编自 GTL-Enhancedcore，来源及许可见 META-INF/NOTICE-GTOOC.txt。 */
public final class LanthanideRefiningRecipes {
    private static final ResourceLocation TYPE_ID = GtoocMod.id("lanthanide_refining");
    private static final int DUST_AMOUNT = 128;
    private static GTRecipeType type;

    private LanthanideRefiningRecipes() {}

    static void registerType() {
        type = GTOOCRecipeTypes.register(TYPE_ID, 2, 16, 2, 0);
    }

    public static GTRecipeType type() {
        return type;
    }

    public static void register() {
        registerMonazite();
        registerController();
    }

    private static void registerMonazite() {
        List<Material> outputs = List.of(
                GTMaterials.Lanthanum, GTMaterials.Praseodymium, GTMaterials.Neodymium, GTMaterials.Cerium,
                GTMaterials.Europium, GTMaterials.Gadolinium, GTMaterials.Samarium, GTMaterials.Terbium,
                GTMaterials.Dysprosium, GTMaterials.Holmium, GTMaterials.Erbium, GTMaterials.Thulium,
                GTMaterials.Ytterbium, GTMaterials.Lutetium, GTMaterials.Scandium, GTMaterials.Yttrium);
        GTRecipeBuilder builder = new GTRecipeBuilder(GtoocMod.id("monazite"), type)
                .inputItems(TagPrefix.dust, GTMaterials.Monazite, DUST_AMOUNT)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, DUST_AMOUNT)
                .inputFluids(GTMaterials.Water, 1_000)
                .inputFluids(GTMaterials.SulfuricAcid, 1_000)
                .EUt(GTValues.VA[GTValues.LuV]).tier(GTValues.LuV)
                .duration(1_200);
        for (Material output : outputs) {
            builder.outputItems(TagPrefix.dust, output, DUST_AMOUNT);
        }
        GTOOCRecipeTypes.save(builder);
    }

    private static void registerController() {
        GTRecipeBuilder builder = new GTRecipeBuilder(
                GtoocMod.id("equipment/" + LanthanideRefiningHub.ID), GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .inputItems(GTMachines.HULL[GTValues.LuV])
                .inputItems(GTBlocks.COMPUTER_CASING.get().asItem(), 8)
                .inputItems(TagPrefix.foil, GTMaterials.Europium, 64)
                .inputItems(CustomTags.LuV_CIRCUITS, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV, 4)
                .inputItems(GTItems.SENSOR_LuV, 2)
                .inputItems(GTItems.EMITTER_LuV, 2)
                .inputItems(TagPrefix.pipeLargeFluid, GTMaterials.Polytetrafluoroethylene, 8)
                .inputItems(TagPrefix.cableGtQuadruple, GTMaterials.NiobiumTitanium, 4)
                .inputFluids(GTMaterials.Europium, 2_304)
                .inputFluids(GTMaterials.SolderingAlloy, 4_608)
                .inputFluids(GTMaterials.Polytetrafluoroethylene, 2_304)
                .outputItems(GTOOCMachines.lanthanideRefiningHubDefinition())
                .EUt(GTValues.VA[GTValues.LuV]).tier(GTValues.LuV)
                .duration(2_400);
        GTOOCRecipeTypes.save(builder);
    }
}
