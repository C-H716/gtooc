/*
 * 结构布局移植自 Twist Space Technology 的 GTCM_LightningSpire，适用 GPL-3.0。
 * 来源提交：f198254006f6e684fb2a4e5703ad20ea5d4da0e9。
 */
package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gtooc.common.data.GTOOCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.ability;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;

final class LightningSpireStructure {
    private static final int WIDTH = 11;
    private static final int HEIGHT = 23;
    private static final int CONTROLLER_HEIGHT = 2;
    private static final int CONTROLLER_OFFSET = 2;

    // 上游以塔顶至塔底排列层，结构 API 要求按底部至顶部传入。
    private static final String[][] TST_LAYERS = {
            {"           ", "           ", "           ", "           ", "    CCC    ", "    CCC    ", "    CCC    ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "    CCC    ", "   CCCCC   ", "   CCCCC   ", "   CCCCC   ", "    CCC    ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "    CCC    ", "   CCCCC   ", "   CCCCC   ", "   CCCCC   ", "    CCC    ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "    CCC    ", "   CCCCC   ", "   CCCCC   ", "   CCCCC   ", "    CCC    ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "    CCC    ", "    CCC    ", "    CCC    ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "    CCC    ", "   C C C   ", "   CCDCC   ", "   C C C   ", "    CCC    ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "   CCCCC   ", "  C  C  C  ", "  C  C  C  ", "  CCCDCCC  ", "  C  C  C  ", "  C  C  C  ", "   CCCCC   ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "   CCCCC   ", "  C  C  C  ", " C   C   C ", " C   C   C ", " CCCCDCCCC ", " C   C   C ", " C   C   C ", "  C  C  C  ", "   CCCCC   ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "           ", "     D     ", "           ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "           ", "    BBB    ", "    BDB    ", "    BBB    ", "           ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "    BBB    ", "   BCCCB   ", "   BCDCB   ", "   BCCCB   ", "    BBB    ", "           ", "           ", "           "},
            {"           ", "           ", "           ", "    B~B    ", "   BCCCB   ", "   BCDCB   ", "   BCCCB   ", "    BBB    ", "           ", "           ", "           "},
            {"           ", "           ", "    BBB    ", "   BBBBB   ", "  BBAAABB  ", "  BBADABB  ", "  BBAAABB  ", "   BBBBB   ", "    BBB    ", "           ", "           "},
            {"   BBBBB   ", "  BBBBBBB  ", " BBBBBBBBB ", "BBBBBBBBBBB", "BBBBAAABBBB", "BBBBABABBBB", "BBBBAAABBBB", "BBBBBBBBBBB", " BBBBBBBBB ", "  BBBBBBB  ", "   BBBBB   "}
    };

    private LightningSpireStructure() {}

    static StructureDefinition create(MultiblockMachineDefinition definition) {
        var ports = blocks(GTOOCBlocks.teslaBase())
                .or(abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_FLUIDS).setMinGlobalLimited(1).setPreviewCount(2))
                .or(ability(PartAbility.OUTPUT_ENERGY).setExactLimit(1).setPreviewCount(1));
        return StructureDefinition.root(createTower())
                .constraints(StructureConstraints.create()
                        .where('~', controller(definition))
                        .where('A', blocks(GTOOCBlocks.teslaPrimary()))
                        .where('B', ports)
                        .where('C', blocks(GTOOCBlocks.teslaToroid()))
                        .where('D', blocks(GTOOCBlocks.teslaSecondary()))
                        .where(' ', any()))
                .build();
    }

    static BlockPos dischargePoint(BlockPos controller, Direction front) {
        return controller.relative(front.getOpposite(), CONTROLLER_OFFSET).above(HEIGHT - CONTROLLER_HEIGHT);
    }

    private static StructureShape createTower() {
        var builder = StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.BACK);
        for (int z = 0; z < WIDTH; z++) {
            String[] rows = new String[HEIGHT];
            for (int y = 0; y < HEIGHT; y++) {
                rows[y] = TST_LAYERS[HEIGHT - y - 1][z];
            }
            builder.aisle(rows);
        }
        return builder.build();
    }
}
