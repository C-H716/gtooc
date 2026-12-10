package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Chance;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gtocore.api.data.tag.GTOTagPrefix;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.GTORecipeTypes;
import com.gtocore.common.data.machines.MultiBlockD;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.item.AstralArrayItem;
import com.gtooc.common.machine.multiblock.ArcanicAstrographMachine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ArcanicAstrographRecipes {
    private static final int COMPRESSION_DURATION = 1200;
    private static final long MAX_EUT = GTValues.VA[GTValues.MAX];
    private static GTRecipeType compressionType;
    private static GTRecipeType compressionGuideType;
    private static ResourceLocation compressionCycleId;

    private ArcanicAstrographRecipes() {}

    static void registerTypes() {
        compressionType = GTOOCRecipeTypes.register(GtoocMod.id("compressed_astral_array_cycle"), 0, 0, 0, 0)
                .setXEIVisible(false);
        compressionGuideType = GTOOCRecipeTypes.register(GtoocMod.id("astral_array_compression"), 1, 1, 0, 0)
                .setIconSupplier(() -> new ItemStack(AstralArrayItem.COMPRESSED.get()));
    }

    public static GTRecipeType compressionType() {
        return compressionType;
    }

    @Nullable
    public static GTRecipeDefinition compressionCycle() {
        return compressionCycleId == null ? null : compressionType.recipes.get(compressionCycleId);
    }

    public static void register() {
        var cycle = new GTRecipeBuilder(GtoocMod.id("compression_cycle"), compressionType)
                .duration(COMPRESSION_DURATION);
        compressionCycleId = GTOOCRecipeTypes.save(cycle).id;

        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("compression_guide"), compressionGuideType)
                .inputItems(AstralArrayItem.ORDINARY.get(), AstralArrayItem.COMPRESSION_RATIO)
                .chancedOutput(new ItemStack(AstralArrayItem.COMPRESSED.get()), Chance.of(3000))
                .duration(COMPRESSION_DURATION));

        GTOOCRecipeTypes.save(compressedArrayRecipe("quantum_manipulator",
                GTORecipeTypes.QUANTUM_FORCE_TRANSFORMER_RECIPES, 1)
                .chancedOutput(new ItemStack(AstralArrayItem.COMPRESSED.get()), Chance.of(500)));

        GTOOCRecipeTypes.save(compressedArrayRecipe("suprachronal_assembly_line",
                GTORecipeTypes.SUPRACHRONAL_ASSEMBLY_LINE_RECIPES, 5)
                .notConsumable(GTOItems.SPACETIME_CATALYST.get())
                .outputItems(AstralArrayItem.COMPRESSED.get()));

        var eye = MultiBlockD.EYE_OF_HARMONY;
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id(ArcanicAstrographMachine.ID),
                GTORecipeTypes.SUPRACHRONAL_ASSEMBLY_LINE_RECIPES)
                .inputItems(TagPrefix.block, GTOMaterials.MagnetohydrodynamicallyConstrainedStarMatter, 64)
                .inputItems(TagPrefix.block, GTOMaterials.Cosmic, 64)
                .inputItems(TagPrefix.block, GTOMaterials.TranscendentMetal, 64)
                .inputItems(GTOBlocks.CREATE_CASING, 64)
                .inputItems(eye.asStack(64))
                .inputItems(GTOBlocks.CREATE_AGGREGATIONE_CORE, 16)
                .inputItems(GTOItems.CHAOTIC_ENERGY_CORE, 16)
                .inputItems(GTOItems.CREATE_ULTIMATE_BATTERY, 16)
                .inputItems(GTOItems.SUPRACHRONAL_MAINFRAME_COMPLEX, 128)
                .inputItems(GTOItems.COSMIC_PROCESSING_CORE, 64)
                .inputItems(GTOItems.QUANTUM_ANOMALY, 64)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.TranscendentMetal, 64)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.SpaceTime, 64)
                .inputItems(GTOItems.GIGA_CHAD, 64)
                .inputItems(GTOItems.COSMIC_SINGULARITY, 64)
                .inputItems(GTOItems.INFINITY_SINGULARITY, 64)
                .inputFluids(GTOMaterials.MagnetohydrodynamicallyConstrainedStarMatter, 6_553_600)
                .inputFluids(GTOMaterials.TemporalFluid, 6_553_600)
                .inputFluids(GTOMaterials.Chaos, 6_553_600)
                .inputFluids(GTOMaterials.DimensionallyTranscendentResidue, Integer.MAX_VALUE)
                .outputItems(GTOOCMachines.arcanicAstrographDefinition().asStack())
                .researchStation(research -> research.researchStack(eye.asStack())
                        .dataStack(new ItemStack(GTOItems.MICROCOSM.get()))
                        .researchId("gtooc_arcanic_astrograph")
                        .EUt(MAX_EUT).CWUt(131_072, 288_000))
                .tier(GTValues.MAX)
                .EUt(262_144L * MAX_EUT)
                .duration(288_000));
    }

    private static GTRecipeBuilder compressedArrayRecipe(String route, GTRecipeType type, int batches) {
        return new GTRecipeBuilder(GtoocMod.id("compressed_astral_array/" + route), type)
                .inputItems(GTOItems.COSMIC_SINGULARITY, batches)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.Eternity, 64 * batches)
                .inputItems(GTOTagPrefix.NANITES, GTOMaterials.SpaceTime, 64 * batches)
                .inputItems(GTOItems.HYPERCUBE, batches)
                .inputFluids(GTOMaterials.SpatialFluid, 576 * batches)
                .EUt(MAX_EUT)
                .duration(24_000);
    }
}
