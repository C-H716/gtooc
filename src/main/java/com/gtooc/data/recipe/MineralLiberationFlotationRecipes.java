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
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.machines.MultiBlockA;
import com.gtocore.common.data.machines.MultiBlockD;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.MineralLiberationFlotationMachine;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import java.util.List;

/**
 * 批次规格与装配线配方改编自 GTL-Enhancedcore，许可与来源见 META-INF/NOTICE-GTOOC.txt。
 */
public final class MineralLiberationFlotationRecipes {
    private static final ResourceLocation TYPE_ID = GtoocMod.id("mineral_liberation_flotation");
    private static GTRecipeType type;

    private MineralLiberationFlotationRecipes() {}

    static void registerType() {
        type = GTOOCRecipeTypes.register(TYPE_ID, 2, 0, 2, 1);
    }

    public static GTRecipeType type() {
        return type;
    }

    public static void register() {
        Material sodium = GTOMaterials.SodiumEthylxanthate;
        Material potassium = GTOMaterials.PotassiumEthylxanthate;
        List<Ore> ores = List.of(
                new Ore(GTMaterials.Almandine, GTOMaterials.AlmandineFront, sodium, 18_000),
                new Ore(GTMaterials.Chalcopyrite, GTOMaterials.ChalcopyriteFront, potassium, 12_000),
                new Ore(GTMaterials.Grossular, GTOMaterials.GrossularFront, potassium, 28_000),
                new Ore(GTMaterials.Monazite, GTOMaterials.MonaziteFront, sodium, 30_000),
                new Ore(GTMaterials.Nickel, GTOMaterials.NickelFront, potassium, 25_000),
                new Ore(GTMaterials.Pentlandite, GTOMaterials.PentlanditeFront, potassium, 14_000),
                new Ore(GTMaterials.Platinum, GTOMaterials.PlatinumFront, sodium, 35_000),
                new Ore(GTMaterials.Pyrope, GTOMaterials.PyropeFront, sodium, 8_000),
                new Ore(GTMaterials.Redstone, GTOMaterials.RedstoneFront, sodium, 13_000),
                new Ore(GTMaterials.Spessartine, GTOMaterials.SpessartineFront, potassium, 35_000),
                new Ore(GTMaterials.Sphalerite, GTOMaterials.SphaleriteFront, sodium, 14_000),
                new Ore(GTMaterials.NaquadahEnriched, GTOMaterials.EnrichedNaquadahFront, potassium, 280_000));
        // 按 dev33 艾萨研磨机的皂石研磨球配方折算，64 个粗矿和 2 个矿石方块均产出 192 个研磨矿。
        for (Ore ore : ores) {
            String name = ore.material().getName();
            // 附属模组配方通过 GTCEu 构建器写入 dev33 重建索引所读取的配方表。
            registerBatch(new GTRecipeBuilder(GtoocMod.id("raw/" + name), type)
                    .inputItems(TagPrefix.rawOre, ore.material(), 64), ore);
            registerBatch(new GTRecipeBuilder(GtoocMod.id("ore/" + name), type)
                    .inputItems(TagKey.create(Registries.ITEM, new ResourceLocation("c", "ores/" + name)), 2), ore);
        }
        registerController();
    }

    private static void registerBatch(GTRecipeBuilder builder, Ore ore) {
        boolean enriched = ore.material() == GTMaterials.NaquadahEnriched;
        // 每批产出相当于三批 dev33 原生浮选，捕收剂与松节油消耗相应用量的 25%。
        GTOOCRecipeTypes.save(builder.inputItems(TagPrefix.dust, ore.collector(), enriched ? 48 : 24)
                .inputFluids(GTMaterials.DistilledWater, 1_000)
                .inputFluids(GTOMaterials.Turpentine, ore.singleBatchTurpentine() * 3 / 4)
                .outputFluids(ore.froth().getFluid(3_000))
                .EUt(GTValues.VA[GTValues.UHV]).tier(GTValues.UHV)
                .duration(enriched ? 2_400 : 1_200));
    }

    private static void registerController() {
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("equipment/" + MineralLiberationFlotationMachine.ID),
                GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .inputItems(MultiBlockD.ISA_MILL, 4)
                .inputItems(MultiBlockA.INDUSTRIAL_FLOTATION_CELL, 4)
                .inputItems(GTMachines.HULL[GTValues.UHV], 4)
                .inputItems(GTOBlocks.PIKYONIUM_MACHINE_CASING.asItem(), 16)
                .inputItems(GTItems.ELECTRIC_MOTOR_UHV, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_UHV, 8)
                .inputItems(GTItems.ROBOT_ARM_UHV, 4)
                .inputItems(GTItems.SENSOR_UHV, 4)
                .inputItems(GTItems.FIELD_GENERATOR_UHV, 2)
                .inputItems(CustomTags.UHV_CIRCUITS, 8)
                .inputItems(TagPrefix.plate, GTOMaterials.Amprosium, 32)
                .inputFluids(GTMaterials.SolderingAlloy, 9_216)
                .inputFluids(GTMaterials.Lubricant, 8_000)
                .inputFluids(GTMaterials.Polytetrafluoroethylene, 4_608)
                .outputItems(GTOOCMachines.mineralLiberationFlotationDefinition())
                .EUt(GTValues.VA[GTValues.UHV]).tier(GTValues.UHV)
                .duration(2_400));
    }

    private record Ore(Material material, Material froth, Material collector, int singleBatchTurpentine) {}
}
