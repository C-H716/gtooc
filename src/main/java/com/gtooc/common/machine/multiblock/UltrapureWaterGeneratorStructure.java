package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureCellPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.common.block.LampBlock;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gtocore.common.data.GTOBlocks;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.air;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;
import static com.gregtechceu.gtceu.api.pattern.Predicates.custom;

final class UltrapureWaterGeneratorStructure {
    private static final int WIDTH = 31;
    private static final int HEIGHT = 33;
    private static final int DEPTH = 31;
    private static final String BLUEPRINT = "/data/gtooc/structures/ultrapure_water_generator.pattern.gz";

    private UltrapureWaterGeneratorStructure() {}

    static StructureDefinition create(MultiblockMachineDefinition definition) {
        var casing = GTOBlocks.STABILIZED_NAQUADAH_WATER_PLANT_CASING.get();
        var ports = blocks(casing)
                .or(abilities(PartAbility.IMPORT_FLUIDS).setMinGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_FLUIDS).setMinGlobalLimited(1).setPreviewCount(1));
        return StructureDefinition.root(readBlueprint())
                .constraints(StructureConstraints.create()
                        .where('C', controller(definition))
                        .where('P', ports)
                        .where('S', blocks(casing))
                        .where('R', blocks(GTOBlocks.REINFORCED_STERILE_WATER_PLANT_CASING.get()))
                        .where('G', blocks(GTOBlocks.ENDERIUM_BOROSILICATE_GLASS.get()))
                        .where('Q', blocks(GTOBlocks.COOLANT_PIPE_CASING.get()))
                        .where('A', blocks(GTOBlocks.STERILE_WATER_PLANT_CASING.get()))
                        .where('F', blocks(GTBlocks.FILTER_CASING.get()))
                        .where('O', blocks(GTOBlocks.OZONE_CASING.get()))
                        .where('H', blocks(GTOBlocks.HIGH_PRESSURE_RESISTANT_CASING.get()))
                        .where('g', blocks(GTOBlocks.CHEMICAL_GRADE_GLASS.get()))
                        .where('L', blocks(GTOBlocks.FLOCCULATION_CASING.get()))
                        .where('N', blocks(GTOBlocks.INERT_NEUTRALIZATION_WATER_PLANT_CASING.get()))
                        .where('T', blocks(GTOBlocks.PLASMA_HEATER_CASING.get()))
                        .where('U', blocks(GTOBlocks.IMPROVED_SUPERCONDUCTOR_COIL.get()))
                        .where('K', blocks(GTOBlocks.NAQUADAH_REINFORCED_PLANT_CASING.get()))
                        .where('e', blocks(GTOBlocks.ELECTRON_PERMEABLE_AMPROSIUM_COATED_GLASS.get()))
                        .where('M', blocks(GTOBlocks.HIGH_ENERGY_ULTRAVIOLET_EMITTER_CASING.get()))
                        .where('D', blocks(GTOBlocks.OMNI_PURPOSE_INFINITY_FUSED_GLASS.get()))
                        .where('B', blocks(GTOBlocks.QUARK_EXCLUSION_CASING.get()))
                        .where('V', blocks(GTOBlocks.TARANIUM_BOROSILICATE_GLASS.get()))
                        .where('I', litLamp(DyeColor.LIGHT_BLUE))
                        .where('W', litLamp(DyeColor.WHITE))
                        .where('w', waterSource())
                        .where('~', waterfall())
                        .where('#', air())
                        .where(' ', any()))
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
        // 蓝图预览与自动摆放采用常亮灯态，成型条件匹配灯方块及其颜色。
        return custom(state -> state.getBlockState().is(lamp),
                () -> new BlockInfo(litState, false, previewStack.copy(), null), () -> new Block[]{lamp});
    }

    private static StructureCellPredicate waterSource() {
        return custom(state -> {
            var block = state.getBlockState();
            return block.is(Blocks.WATER) && block.getFluidState().isSource();
        }, () -> BlockInfo.fromBlock(Blocks.WATER), () -> new Block[]{Blocks.WATER});
    }

    private static StructureCellPredicate waterfall() {
        // 仅将入水格列为建造材料，落水段由原版流体更新填充。
        return custom(state -> {
            var block = state.getBlockState();
            return block.isAir() || block.is(Blocks.WATER);
        }, () -> BlockInfo.EMPTY, () -> new Block[]{Blocks.AIR});
    }

    private static StructureShape readBlueprint() {
        InputStream resource = UltrapureWaterGeneratorStructure.class.getResourceAsStream(BLUEPRINT);
        if (resource == null) {
            throw new IllegalStateException("Missing multiblock blueprint " + BLUEPRINT);
        }
        var builder = StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.BACK);
        try (resource; var reader = new BufferedReader(
                new InputStreamReader(new GZIPInputStream(resource), StandardCharsets.US_ASCII))) {
            if (!(WIDTH + " " + HEIGHT + " " + DEPTH).equals(reader.readLine())) {
                throw new IOException("Invalid blueprint dimensions");
            }
            for (int z = 0; z < DEPTH; z++) {
                String[] rows = new String[HEIGHT];
                for (int y = 0; y < HEIGHT; y++) {
                    String row = reader.readLine();
                    if (row == null || row.length() != WIDTH) {
                        throw new IOException("Invalid blueprint row at " + z + ", " + y);
                    }
                    rows[y] = row;
                }
                builder.aisle(rows);
            }
            if (reader.readLine() != null) {
                throw new IOException("Unexpected extra blueprint rows");
            }
            return builder.build();
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot load multiblock blueprint " + BLUEPRINT, error);
        }
    }
}
