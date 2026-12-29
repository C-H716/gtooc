package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gtocore.api.pattern.GTOPredicates;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOMaterials;
import net.minecraft.world.level.block.Block;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.autoAbilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;
import static com.gregtechceu.gtceu.api.pattern.Predicates.heatingCoils;

/**
 * 改编自 GTLAdditions 的星穹聚合枢纽与星云收割者实现，源作者为 Adonis、疏影。
 * 派生实现遵循 LGPL-3.0，许可文本见 META-INF/LICENSE-GTLAdditions.txt。
 */
final class SpaceElevatorStructures {
    private SpaceElevatorStructures() {}

    static StructureDefinition pattern(MultiblockMachineDefinition definition) {
        Block casing = GTOBlocks.SPACE_ELEVATOR_MECHANICAL_CASING.get();
        Block moduleBase = GTOBlocks.SPACE_ELEVATOR_MODULE_BASE.get();
        Block moduleConnector = GTOBlocks.MODULE_CONNECTOR.get();
        var energy = abilities(PartAbility.INPUT_ENERGY);
        var laser = abilities(PartAbility.INPUT_LASER);
        var power = abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER)
                .setMinGlobalLimited(1).setPreviewCount(1);
        var casingOrParts = blocks(casing)
                .or(autoAbilities(definition.getRecipeTypes(), false, true, true, true, true, true))
                .or(energy).or(laser).or(power)
                .or(abilities(SpaceElevatorMachines.THREAD_MODIFIER).setMaxGlobalLimited(1));
        return StructureDefinition.root(StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT)
                .aisle("a", "b", "b", "b", "b")
                .aisle("a", "b", "b", "b", "b")
                .aisle("c", "b", "b", "~", "b").build()).constraints(StructureConstraints.create()
                .where('~', controller(definition))
                .where('a', blocks(moduleBase))
                .where('c', blocks(moduleConnector))
                .wherePart('b', casingOrParts))
                .limit(energy, size -> 2)
                .limit(laser, size -> 1)
                .build();
    }

    static StructureDefinition megaReaperPattern(MultiblockMachineDefinition definition) {
        var casingOrParts = blocks(GTOBlocks.SPACE_ELEVATOR_MECHANICAL_CASING.get())
                .or(GTOPredicates.autoLaserAbilities(definition.getRecipeTypes()))
                .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                .or(abilities(SpaceElevatorMachines.THREAD_MODIFIER).setMaxGlobalLimited(1));
        return StructureDefinition.root(StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP,
                        RelativeDirection.FRONT)
                .aisle("ABBBA", "CCCCC", "CFFFC", "CFJFC", "CFFFC", "CCCCC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("ABBBA", "CCCCC", "CG GC", "CHJHC", "CGKGC", "CCCCC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "EHJHE", "DGKGD", "CDDDC")
                .aisle("ABBBA", "CCICC", "CFFFC", "CFJFC", "CFFFC", "CCCCC").build()).constraints(StructureConstraints.create()
                .where('A', blocks(GTOBlocks.MODULE_CONNECTOR.get()))
                .where('B', blocks(GTOBlocks.SPACE_ELEVATOR_MODULE_BASE.get()))
                .wherePart('C', casingOrParts)
                .where('D', blocks(GTOBlocks.MOLECULAR_CASING.get()))
                .where('E', blocks(GTBlocks.FUSION_GLASS.get()))
                .where('F', blocks(GTOBlocks.AMPROSIUM_GEARBOX.get()))
                .where('G', heatingCoils())
                .where('H', GTOPredicates.frame(GTOMaterials.Amprosium))
                .where('I', controller(definition))
                .where('J', blocks(GTOBlocks.HIGH_STRENGTH_SUPPORT_SPINDLE.get()))
                .where('K', blocks(GTOBlocks.HOLLOW_CASING.get()))
                .where(' ', any())
                ).build();
    }

    static StructureDefinition megaAstralConvergenceNexusPattern(MultiblockMachineDefinition definition) {
        var casingOrParts = blocks(GTOBlocks.SPACE_ELEVATOR_MECHANICAL_CASING.get())
                .or(GTOPredicates.autoLaserAbilities(definition.getRecipeTypes()))
                .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                .or(abilities(SpaceElevatorMachines.THREAD_MODIFIER).setMaxGlobalLimited(1));
        return StructureDefinition.root(StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP,
                        RelativeDirection.FRONT)
                .aisle("ABBBA", "CCCCC", "CFFFC", "CFFFC", "CFFFC", "CCCCC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "EG GE", "EHJHE", "EG GE", "CDDDC")
                .aisle("BBBBB", "CDDDC", "EG GE", "EHJHE", "EG GE", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("ABBBA", "CCCCC", "CG GC", "CHJHC", "CG GC", "CCCCC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "EG GE", "EHJHE", "EG GE", "CDDDC")
                .aisle("BBBBB", "CDDDC", "EG GE", "EHJHE", "EG GE", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("BBBBB", "CDDDC", "DG GD", "DHJHD", "DG GD", "CDDDC")
                .aisle("ABBBA", "CCICC", "CFFFC", "CFFFC", "CFFFC", "CCCCC").build()).constraints(StructureConstraints.create()
                .where('A', blocks(GTOBlocks.MODULE_CONNECTOR.get()))
                .where('B', blocks(GTOBlocks.SPACE_ELEVATOR_MODULE_BASE.get()))
                .wherePart('C', casingOrParts)
                .where('D', blocks(GTOBlocks.MOLECULAR_CASING.get()))
                .where('E', GTOPredicates.glass())
                .where('F', blocks(GTOBlocks.PRECISION_PROCESSING_MECHANICAL_CASING.get()))
                .where('G', blocks(GTOBlocks.ADVANCED_ASSEMBLY_LINE_UNIT.get()))
                .where('H', blocks(GTOBlocks.SPACETIME_ASSEMBLY_LINE_UNIT.get()))
                .where('I', controller(definition))
                .where('J', blocks(GTOBlocks.HOLLOW_CASING.get()))
                .where(' ', any())
                ).build();
    }
}
