package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOMachines;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.GTOItems;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCBlocks;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.LightningSpireMachine;
import net.minecraft.network.chat.Component;

public final class LightningSpireRecipes {
    public static final int COOLANT_PER_STRIKE = 128;
    public static final int IRON_PER_ROD = 72;

    private static GTRecipeType type;

    private LightningSpireRecipes() {}

    static void registerType() {
        type = GTOOCRecipeTypes.register(GtoocMod.id("lightning_spire_generation"), 0, 0, 2, 0)
                .setEUIO(IO.OUT)
                .addDataInfo((recipe, info) -> info.sentence(
                        Component.translatable("gtooc.lightning_spire.recipe_scaling")));
    }

    public static GTRecipeType type() {
        return type;
    }

    public static MachineDefinition rod() {
        return GTOMachines.LIGHTNING_ROD[GTValues.EV];
    }

    public static MachineDefinition rod(int tier) {
        return GTOMachines.LIGHTNING_ROD[tier];
    }

    public static void register() {
        registerTeslaCasings();
        // 展示单支避雷针的流体用量和等效输出，运行时仅按安装数增加熔融铁用量。
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("discharge"), type)
                .inputFluids(GTOMaterials.LiquidNitrogen, COOLANT_PER_STRIKE)
                .inputFluids(GTMaterials.Iron, IRON_PER_ROD)
                .EUt(-LightningSpireMachine.EU_PER_ROD_PER_STRIKE / LightningSpireMachine.CYCLE_TICKS).tier(GTValues.IV)
                .duration(LightningSpireMachine.CYCLE_TICKS));

        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("equipment/" + LightningSpireMachine.ID),
                GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(GTOOCBlocks.teslaBase().asItem(), 4)
                .inputItems(rod())
                .inputItems(GTItems.FIELD_GENERATOR_EV, 2)
                .inputItems(GTItems.ELECTRIC_PUMP_EV, 2)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputFluids(GTMaterials.SolderingAlloy, 576)
                .outputItems(GTOOCMachines.lightningSpireDefinition())
                .tier(GTValues.IV).EUt(GTValues.VA[GTValues.IV]).duration(2_400));
    }

    private static void registerTeslaCasings() {
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id(GTOOCBlocks.TESLA_BASE_ID),
                GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(TagPrefix.dust, GTMaterials.NickelZincFerrite, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Steel)
                .outputItems(GTOOCBlocks.teslaBase().asItem())
                .EUt(15).duration(50));
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id(GTOOCBlocks.TESLA_TOROID_ID),
                GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(TagPrefix.foil, GTMaterials.Aluminium, 6)
                .inputItems(TagPrefix.frameGt, GTMaterials.Aluminium)
                .outputItems(GTOOCBlocks.teslaToroid().asItem())
                .EUt(15).duration(50));
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id(GTOOCBlocks.TESLA_SECONDARY_ID),
                GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(TagPrefix.wireFine, GTMaterials.Electrum, 8)
                .inputItems(TagPrefix.ring, GTMaterials.NickelZincFerrite, 8)
                .inputItems(GTOItems.MICA_INSULATOR_FOIL, 12)
                .inputFluids(GTMaterials.Silver, 144)
                .outputItems(GTOOCBlocks.teslaSecondary().asItem())
                .EUt(GTValues.VA[GTValues.MV]).duration(200));
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id(GTOOCBlocks.TESLA_PRIMARY_ID),
                GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(TagPrefix.wireGtDouble, GTMaterials.NiobiumTitanium, 8)
                .inputItems(GTOItems.MICA_INSULATOR_FOIL, 24)
                .inputFluids(GTMaterials.Vanadium, 144)
                .outputItems(GTOOCBlocks.teslaPrimary().asItem())
                .EUt(GTValues.VA[GTValues.IV]).duration(200));
    }
}
