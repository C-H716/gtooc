package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureCellPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.common.block.LampBlock;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gtocore.common.data.GTOBlocks;
import com.gtooc.GtoocMod;
import com.gtooc.data.recipe.MineralLiberationFlotationRecipes;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;
import static com.gregtechceu.gtceu.api.pattern.Predicates.custom;

/**
 * 结构和控制器注册改编自 GTL-Enhancedcore，许可与来源见 META-INF/NOTICE-GTOOC.txt。
 */
public final class MineralLiberationFlotationMachine {
    public static final String ID = "mineral_liberation_flotation_complex";
    private static final int WIDTH = 65;
    private static final int HEIGHT = 37;
    private static final int DEPTH = 85;
    private static final String BLUEPRINT = "/data/gtooc/structures/" + ID + ".pattern.gz";

    private MineralLiberationFlotationMachine() {}

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, WorkableElectricMultiblockMachine::new)
                .langValue("Mineral Liberation-Flotation Complex")
                .tier(GTValues.UHV)
                .nonYAxisRotation()
                .appearanceBlock(GTOBlocks.PIKYONIUM_MACHINE_CASING::get)
                .recipeType(MineralLiberationFlotationRecipes.type())
                .recipeModifiers((holder, unit, recipe) -> {
                    var hatch = ((IWorkableMultiController) holder).getParallelHatch();
                    return hatch == null ? recipe : ParallelLogic.accurateParallel(
                            holder, unit, recipe, Math.max(1, hatch.getCurrentParallel()));
                }, RecipeModifier.OVERCLOCKING)
                .structure(MineralLiberationFlotationMachine::structure)
                .workableCasingRenderer(ResourceLocation.fromNamespaceAndPath("gtocore", "block/casings/pikyonium_machine_casing"),
                        GtoocMod.id("block/multiblock/" + ID))
                .tips(
                        Tips.summary(Component.translatable("tooltip.gtooc." + ID + ".intro")),
                        Tips.heading(Component.translatable("tooltip.gtooc." + ID + ".process_heading")),
                        Tips.stat(Component.translatable("tooltip.gtooc." + ID + ".batch")),
                        Tips.detail(Component.translatable("tooltip.gtooc." + ID + ".reagents")),
                        Tips.heading(Component.translatable("tooltip.gtooc." + ID + ".operation_heading")),
                        Tips.requirement(Component.translatable("tooltip.gtooc." + ID + ".duration")),
                        Tips.detail(Component.translatable("tooltip.gtooc." + ID + ".hatches")))
                .register();
    }

    private static StructureDefinition structure(MultiblockMachineDefinition definition) {
        var casing = GTOBlocks.PIKYONIUM_MACHINE_CASING.get();
        var parts = blocks(casing)
                .or(abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2).setPreviewCount(1))
                .or(abilities(PartAbility.INPUT_LASER).setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1));
        return StructureDefinition.root(readBlueprint())
                .constraints(StructureConstraints.create()
                        .where(' ', any())
                        .where('C', controller(definition))
                        .where('X', parts)
                        .where('A', litLamp(DyeColor.CYAN))
                        .where('B', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                        .where('D', blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
                        .where('E', litLamp(DyeColor.WHITE))
                        .where('F', blocks(GTOBlocks.ANTIFREEZE_HEATPROOF_MACHINE_CASING.get()))
                        .where('G', blocks(GTOBlocks.HYPER_MECHANICAL_CASING.get()))
                        .where('I', blocks(GTOBlocks.IRIDIUM_CASING.get()))
                        .where('J', blocks(casing))
                        .where('K', blocks(GTOBlocks.HASTELLOY_N_75_CASING.get())))
                .build();
    }

    private static StructureCellPredicate litLamp(DyeColor color) {
        LampBlock lamp = GTBlocks.LAMPS.get(color).get();
        var litState = lamp.defaultBlockState()
                .setValue(LampBlock.BLOOM, false)
                .setValue(LampBlock.INVERTED, true)
                .setValue(LampBlock.LIGHT, true)
                .setValue(LampBlock.POWERED, false);
        var previewStack = new ItemStack(lamp);
        previewStack.setTag(lamp.getTagFromState(litState));
        // 预览与自动摆放使用蓝图灯态，成型判定仅核对灯方块种类。
        return custom(state -> state.getBlockState().is(lamp),
                () -> new BlockInfo(litState, false, previewStack.copy(), null), () -> new Block[]{lamp});
    }

    private static StructureShape readBlueprint() {
        InputStream resource = MineralLiberationFlotationMachine.class.getResourceAsStream(BLUEPRINT);
        if (resource == null) {
            throw new IllegalStateException("Missing multiblock blueprint " + BLUEPRINT);
        }
        var builder = StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT);
        try (resource; var reader = new BufferedReader(
                new InputStreamReader(new GZIPInputStream(resource), StandardCharsets.US_ASCII))) {
            if (!(WIDTH + " " + HEIGHT + " " + DEPTH).equals(reader.readLine())) {
                throw new IOException("Invalid blueprint dimensions");
            }
            for (int z = 0; z < DEPTH; z++) {
                String[] aisle = new String[HEIGHT];
                for (int y = 0; y < HEIGHT; y++) {
                    String row = reader.readLine();
                    if (row == null || row.length() != WIDTH) {
                        throw new IOException("Invalid blueprint row at " + z + ", " + y);
                    }
                    aisle[y] = row;
                }
                builder.aisle(aisle);
            }
            if (reader.readLine() != null) {
                throw new IOException("Unexpected extra blueprint rows");
            }
            return builder.build();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load multiblock blueprint " + BLUEPRINT, e);
        }
    }
}
