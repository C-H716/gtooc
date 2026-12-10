package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.machines.MultiBlockB;
import com.gtocore.common.data.machines.MultiBlockD;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.LanthanideRefiningHub;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class LanthanideRefiningRecipes {
    private static final ResourceLocation TYPE_ID = GtoocMod.id("lanthanide_refining");
    private static final int DUST_AMOUNT = 128;
    private static final int BASTNASITE_DUST = 128;
    private static final int BASTNASITE_SALTPETER = 96;
    private static final int SAMARIUM_REFINED_DUST = 128;
    private static final int SAMARIUM_REFINED_CARBON = 256;
    private static GTRecipeType type;

    private LanthanideRefiningRecipes() {}

    static void registerType() {
        type = GTOOCRecipeTypes.register(TYPE_ID, 3, 16, 6, 0);
    }

    public static GTRecipeType type() {
        return type;
    }

    public static void register() {
        registerMonazite();
        registerBastnasite();
        registerSamariumRefined();
        registerController();
    }

    private static void registerMonazite() {
        GTRecipeBuilder builder = new GTRecipeBuilder(GtoocMod.id("monazite"), type)
                .inputItems(TagPrefix.dust, GTMaterials.Monazite, DUST_AMOUNT)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, DUST_AMOUNT)
                .inputFluids(GTMaterials.Water, 100_000)
                .inputFluids(GTMaterials.SulfuricAcid, 100_000)
                .EUt(GTValues.VA[GTValues.LuV]).tier(GTValues.LuV)
                .duration(1_200);
        // 固定输出用于中枢批量配方；独居石旧线的低产率来自多段概率筛选与脱水。
        for (Material output : rareEarthOutputs()) {
            if (output == GTMaterials.Samarium) {
                builder.outputItems(TagPrefix.dust, output, 16);
            } else {
                builder.outputItems(TagPrefix.dust, output, 8);
            }
        }
        GTOOCRecipeTypes.save(builder);
    }

    private static void registerBastnasite() {
        GTRecipeBuilder builder = new GTRecipeBuilder(GtoocMod.id("bastnasite"), type)
                .inputItems(TagPrefix.dust, GTMaterials.Bastnasite, BASTNASITE_DUST)
                .inputItems(TagPrefix.dust, GTMaterials.Saltpeter, BASTNASITE_SALTPETER)
                .inputFluids(GTMaterials.HydrochloricAcid, 35_000)
                .inputFluids(GTMaterials.NitricAcid, 45_000)
                .EUt(GTValues.VA[GTValues.LuV]).tier(GTValues.LuV)
                .duration(1_200);
        // 按旧线期望产率缩放并取整为8的倍数；各元素输出固定，不输出副产物。
        for (Material output : rareEarthOutputs()) {
            if (output == GTMaterials.Neodymium) {
                builder.outputItems(TagPrefix.dust, output, 56);
            } else if (output == GTMaterials.Holmium) {
                builder.outputItems(TagPrefix.dust, output, 24);
            } else if (output == GTMaterials.Samarium) {
                builder.outputItems(TagPrefix.dust, output, 32);
            } else {
                builder.outputItems(TagPrefix.dust, output, 8);
            }
        }
        GTOOCRecipeTypes.save(builder);
    }

    private static void registerSamariumRefined() {
        // 每批固定输出32份常规稀土粉与256份钐粉，体现钐氧化物专属支线的额外产量。
        // 硝酸按旧线每16份钐精粉消耗200mB浸出液的配方比例折算。
        GTRecipeBuilder builder = new GTRecipeBuilder(GtoocMod.id("samarium_refined"), type)
                .inputItems(requiredItem(ResourceLocation.fromNamespaceAndPath("gtocore", "samarium_refined_dust")), SAMARIUM_REFINED_DUST)
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, SAMARIUM_REFINED_CARBON)
                .inputFluids(GTMaterials.Chlorine, 400_000)
                .inputFluids(GTMaterials.NitricAcid, 1_600)
                .EUt(GTValues.VA[GTValues.LuV]).tier(GTValues.LuV)
                .duration(1_200);
        for (Material output : rareEarthOutputs()) {
            int amount = output == GTMaterials.Samarium ? 256 : 32;
            builder.outputItems(TagPrefix.dust, output, amount);
        }
        GTOOCRecipeTypes.save(builder);
    }

    private static List<Material> rareEarthOutputs() {
        return List.of(
                GTMaterials.Lanthanum, GTMaterials.Praseodymium, GTMaterials.Neodymium, GTMaterials.Cerium,
                GTMaterials.Europium, GTMaterials.Gadolinium, GTMaterials.Samarium, GTMaterials.Terbium,
                GTMaterials.Dysprosium, GTMaterials.Holmium, GTMaterials.Erbium, GTMaterials.Thulium,
                GTMaterials.Ytterbium, GTMaterials.Lutetium, GTMaterials.Scandium, GTMaterials.Yttrium);
    }

    private static Item requiredItem(ResourceLocation id) {
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException("Missing lanthanide refining recipe item " + id);
        }
        return item;
    }

    private static void registerController() {
        GTRecipeBuilder builder = new GTRecipeBuilder(
                GtoocMod.id("equipment/" + LanthanideRefiningHub.ID), GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .inputItems(MultiBlockB.DIGESTION_TANK)
                .inputItems(MultiBlockD.DISSOLVING_TANK)
                .inputItems(GTMachines.HULL[GTValues.LuV])
                .inputItems(TagPrefix.plateDouble, GTMaterials.TungstenSteel, 4)
                .inputItems(TagPrefix.plateDouble, GTMaterials.StainlessSteel, 4)
                .inputItems(TagPrefix.foil, GTMaterials.Europium, 32)
                .inputItems(CustomTags.LuV_CIRCUITS, 4)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV, 2)
                .inputItems(GTItems.SENSOR_LuV)
                .inputItems(GTItems.EMITTER_LuV)
                .inputItems(TagPrefix.pipeLargeFluid, GTMaterials.Polytetrafluoroethylene, 4)
                .inputItems(TagPrefix.cableGtQuadruple, GTMaterials.NiobiumTitanium, 2)
                .inputFluids(GTMaterials.Europium, 1_152)
                .inputFluids(GTMaterials.SolderingAlloy, 2_304)
                .inputFluids(GTMaterials.Polytetrafluoroethylene, 1_152)
                .outputItems(GTOOCMachines.lanthanideRefiningHubDefinition())
                .EUt(GTValues.VA[GTValues.LuV]).tier(GTValues.LuV)
                .duration(2_400);
        GTOOCRecipeTypes.save(builder);
    }
}
