/*
 * 结构规则移植自 Twist Space Technology 的 TST_CleanRoom，适用 GPL-3.0。
 * 来源提交：f198254006f6e684fb2a4e5703ad20ea5d4da0e9。
 */
package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.ICleanroomReceiver;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructurePortKey;
import com.gregtechceu.gtceu.api.machine.multiblockpro.composition.StructureSize;
import com.gregtechceu.gtceu.api.machine.multiblockpro.composition.StructureSlot;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.assembly.StructureIssue;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureCellPredicate;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.machine.electric.HullMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DiodePartMachine;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gto.datasynclib.datastream.DataComponentKey;
import com.gtocore.common.block.BlockMap;
import com.gtooc.GtoocMod;
import com.gtooc.common.config.GTOOCCommonConfig;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.suried.gtoutils.level.LoadedChunks;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.function.Predicate;

import static com.gregtechceu.gtceu.api.pattern.util.RelativeDirection.BACK;
import static com.gregtechceu.gtceu.api.pattern.util.RelativeDirection.DOWN;
import static com.gregtechceu.gtceu.api.pattern.util.RelativeDirection.FRONT;
import static com.gregtechceu.gtceu.api.pattern.util.RelativeDirection.LEFT;
import static com.gregtechceu.gtceu.api.pattern.util.RelativeDirection.RIGHT;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.BACK_DIST;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.DEPTH;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.FRONT_DIST;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.LEFT_DIST;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.RIGHT_DIST;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.RINGS;
import static com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine.WIDTH;

final class MatrixCleanroomStructure {
    private static final int MAX_RADIUS = 31;
    static final DataComponentKey<Boolean> OPEN_DOOR = DataComponentKey.createNoCodec("gtooc.cleanroom.open_door");
    private static final TagKey<Block> ADDITIONAL_BLOCKS =
            TagKey.create(Registries.BLOCK, GtoocMod.id("matrix_cleanroom_replacements"));
    private static final PartAbility[] ALLOWED_PARTS = {
            PartAbility.INPUT_ENERGY, PartAbility.OUTPUT_ENERGY, PartAbility.INPUT_LASER, PartAbility.OUTPUT_LASER,
            PartAbility.IMPORT_ITEMS, PartAbility.EXPORT_ITEMS, PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS,
            PartAbility.DUAL_INPUT, PartAbility.DUAL_OUTPUT, PartAbility.MAINTENANCE, PartAbility.PASSTHROUGH_HATCH
    };

    private static final StructureCellPredicate INTERIOR = interior(state -> true);
    private static final StructureCellPredicate INTERIOR_CENTER = interior(state -> {
        BlockPos controller = state.controllerPos;
        if (state.getPos().getY() > controller.getY() - 3) return true;
        return !isFloorInterior(state, edge(state, controller, -1, 0), edge(state, controller, 1, 0),
                edge(state, controller, 0, -1), edge(state, controller, 0, 1), state.getPos().getY());
    });

    private static StructureCellPredicate interior(Predicate<MultiblockState> predicate) {
        return new StructureCellPredicate(predicate, null, null) {
            @Override
            public boolean testOnly() {
                return true;
            }

            @Override
            public boolean isAny() {
                return false;
            }

            @Override
            public boolean isAir() {
                return false;
            }
        };
    }

    private MatrixCleanroomStructure() {}

    static StructureDefinition create(MultiblockMachineDefinition definition) {
        var shell = new StructureCellPredicate(MatrixCleanroomStructure::isShell,
                () -> BlockInfo.fromBlockState(GTBlocks.PLASTCRETE.getDefaultState()),
                () -> new Block[] {GTBlocks.PLASTCRETE.get(), GTBlocks.CLEANROOM_GLASS.get()});
        var wall = new StructureCellPredicate(state -> isShell(state) || isDoor(state.getBlockState()),
                () -> BlockInfo.fromBlockState(GTBlocks.PLASTCRETE.getDefaultState()),
                () -> new Block[] {GTBlocks.PLASTCRETE.get(), GTBlocks.CLEANROOM_GLASS.get()});
        var floorCenter = new StructureCellPredicate(state -> isShell(state) && validateShell(state),
                () -> BlockInfo.fromBlockState(GTBlocks.PLASTCRETE.getDefaultState()),
                () -> new Block[] {GTBlocks.PLASTCRETE.get()});
        var symbols = StructureConstraints.create()
                .where('C', Predicates.controller(definition))
                .where('F', Predicates.cleanroomFilters())
                .where('E', shell)
                .where('W', wall)
                .where('K', floorCenter)
                .where('I', INTERIOR_CENTER)
                .where(' ', INTERIOR);
        var ceiling = StructureShape.sized(size -> StructureShape.start(LEFT, FRONT, DOWN)
                .aisle(layer(size, 'E', 'F', 'C', false)).portAfter(StructurePortKey.OUT).build());
        var ring = StructureShape.sized(size -> StructureShape.start(LEFT, FRONT, DOWN)
                .aisle(layer(size, 'W', ' ', 'I', true))
                .portBefore(StructurePortKey.IN).portAfter(StructurePortKey.OUT).build());
        var floor = StructureShape.sized(size -> StructureShape.start(LEFT, FRONT, DOWN)
                .aisle(layer(size, 'E', 'E', 'K', false)).portBefore(StructurePortKey.IN).build());
        return StructureDefinition.root(ceiling).constraints(symbols)
                .measure(m -> m.param(LEFT_DIST).toward(LEFT).until('E').range(1, MAX_RADIUS).preset(2))
                .measure(m -> m.param(RIGHT_DIST).toward(RIGHT).until('E').range(1, MAX_RADIUS).preset(2))
                .measure(m -> m.param(FRONT_DIST).toward(FRONT).until('E').range(1, MAX_RADIUS).preset(2))
                .measure(m -> m.param(BACK_DIST).toward(BACK).until('E').range(1, MAX_RADIUS).preset(2))
                .require(size -> Math.abs(size.get(LEFT_DIST) - size.get(RIGHT_DIST)) <= 1 &&
                        Math.abs(size.get(FRONT_DIST) - size.get(BACK_DIST)) <= 1)
                .centered(WIDTH, LEFT_DIST, RIGHT_DIST, 1, 3, 63)
                .centered(DEPTH, FRONT_DIST, BACK_DIST, 1, 3, 63)
                .atPort(StructurePortKey.OUT, StructureSlot.chain(ring, StructurePortKey.IN, StructurePortKey.OUT, StructurePortKey.IN)
                        .count(RINGS, 2, 62).backtrack().atPort(StructurePortKey.OUT, StructureSlot.one(floor, StructurePortKey.IN)))
                .build();
    }

    private static String[] layer(StructureSize size, char edge, char inner, char center, boolean corners) {
        int width = size.get(LEFT_DIST) + size.get(RIGHT_DIST) + 1;
        int depth = size.get(FRONT_DIST) + size.get(BACK_DIST) + 1;
        int centerColumn = size.get(RIGHT_DIST);
        int centerRow = size.get(BACK_DIST);
        String[] rows = new String[depth];
        for (int z = 0; z < depth; z++) {
            StringBuilder row = new StringBuilder(width);
            for (int x = 0; x < width; x++) {
                boolean sideX = x == 0 || x == width - 1;
                boolean sideZ = z == 0 || z == depth - 1;
                if (corners && sideX && sideZ) row.append('E');
                else if (sideX || sideZ) row.append(edge);
                else if (x == centerColumn && z == centerRow) row.append(center);
                else row.append(inner);
            }
            rows[z] = row.toString();
        }
        return rows;
    }

    private static boolean isShell(MultiblockState state) {
        return isShell(state.getBlockState(), state.getTileEntity());
    }

    private static boolean isShell(BlockState blockState, BlockEntity blockEntity) {
        if (blockState.is(GTBlocks.PLASTCRETE.get()) || blockState.is(GTBlocks.CLEANROOM_GLASS.get()) ||
                blockState.is(ADDITIONAL_BLOCKS)) return true;
        for (var entry : BlockMap.GLASSMAP.int2ObjectEntrySet()) {
            if (entry.getIntKey() >= GTValues.EV && entry.getValue().get() instanceof Block block &&
                    blockState.is(block)) return true;
        }
        if (!(blockEntity instanceof MetaMachineBlockEntity holder)) return false;
        var machine = holder.getMetaMachine();
        if (machine instanceof HullMachine || machine instanceof DiodePartMachine) return true;
        for (PartAbility ability : ALLOWED_PARTS) {
            if (ability.isApplicable(blockState.getBlock())) return true;
        }
        return false;
    }

    private static boolean isDoor(BlockState state) {
        return state.is(CustomTags.CLEANROOM_DOORS);
    }

    private static boolean validateShell(MultiblockState state) {
        BlockPos controller = state.controllerPos;
        int minX = edge(state, controller, -1, 0);
        int maxX = edge(state, controller, 1, 0);
        int minZ = edge(state, controller, 0, -1);
        int maxZ = edge(state, controller, 0, 1);
        int floorY = state.getPos().getY();
        int casings = 0;
        int others = 0;
        boolean openDoor = false;
        for (int y = floorY; y <= controller.getY(); y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    boolean boundary = x == minX || x == maxX || z == minZ || z == maxZ;
                    if (y != floorY && !boundary) continue;
                    BlockState block = state.blockStateAt(new BlockPos(x, y, z));
                    if (block.is(GTBlocks.PLASTCRETE.get())) casings++;
                    else others++;
                    if (isDoor(block) && block.hasProperty(DoorBlock.OPEN) && block.hasProperty(DoorBlock.FACING)) {
                        Direction.Axis normal = x == minX || x == maxX ? Direction.Axis.X : Direction.Axis.Z;
                        boolean closedFacing = block.getValue(DoorBlock.FACING).getAxis() == normal;
                        if (block.getValue(DoorBlock.OPEN) == closedFacing) openDoor = true;
                    }
                }
            }
        }
        int maximumReplacement = GTOOCCommonConfig.matrixCleanroomReplacementPercentage();
        if (casings < 20 || others * 100 / (casings + others) > maximumReplacement) {
            state.setIssue(StructureIssue.condition(Component.translatable("gtooc.matrix_cleanroom.shell_error", maximumReplacement)));
            return false;
        }
        state.getMatchContext().set(OPEN_DOOR, openDoor);
        return true;
    }

    private static boolean isFloorInterior(MultiblockState state, int minX, int maxX, int minZ, int maxZ, int y) {
        for (int x = minX + 1; x < maxX; x++) {
            for (int z = minZ + 1; z < maxZ; z++) {
                BlockPos pos = new BlockPos(x, y, z);
                BlockState block = state.blockStateAt(pos);
                if (!isShell(block, block.hasBlockEntity() ? LoadedChunks.blockEntity(state.world, pos) : null)) return false;
            }
        }
        return true;
    }

    static Collection<ICleanroomReceiver> receivers(MatrixCleanroomMachine machine) {
        var state = machine.getMultiblockState();
        BlockPos controller = state.controllerPos;
        int minX = edge(state, controller, -1, 0);
        int maxX = edge(state, controller, 1, 0);
        int minZ = edge(state, controller, 0, -1);
        int maxZ = edge(state, controller, 0, 1);
        int rings = machine.getAssembly().get(RINGS);
        Collection<ICleanroomReceiver> result = new ReferenceOpenHashSet<>();
        for (int y = controller.getY() - 1; y >= controller.getY() - rings; y--) {
            for (int x = minX + 1; x < maxX; x++) {
                for (int z = minZ + 1; z < maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!state.blockStateAt(pos).hasBlockEntity()) continue;
                    BlockEntity blockEntity = LoadedChunks.blockEntity(state.world, pos);
                    if (blockEntity instanceof ICleanroomReceiver receiver) result.add(receiver);
                    if (blockEntity instanceof MetaMachineBlockEntity holder &&
                            holder.getMetaMachine() instanceof ICleanroomReceiver receiver) result.add(receiver);
                }
            }
        }
        return result;
    }

    private static int edge(MultiblockState state, BlockPos origin, int dx, int dz) {
        for (int distance = 1; distance <= MAX_RADIUS; distance++) {
            BlockPos pos = origin.offset(dx * distance, 0, dz * distance);
            if (!isFilter(state.blockStateAt(pos))) {
                return dx == 0 ? pos.getZ() : pos.getX();
            }
        }
        return dx == 0 ? origin.getZ() + dz * MAX_RADIUS : origin.getX() + dx * MAX_RADIUS;
    }

    private static boolean isFilter(BlockState state) {
        for (var supplier : GTCEuAPI.CLEANROOM_FILTERS.values()) {
            if (state.is(supplier.get())) return true;
        }
        return false;
    }
}
