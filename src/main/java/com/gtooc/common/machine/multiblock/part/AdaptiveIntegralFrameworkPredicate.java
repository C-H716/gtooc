package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.machine.multiblockpro.assembly.StructureIssue;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureCellPredicate;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;
import com.gto.datasynclib.datastream.DataComponentKey;
import com.gtocore.common.data.GTORecipeDataKeys;
import com.gtooc.common.data.GTOOCMachines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class AdaptiveIntegralFrameworkPredicate {
    private static final DataComponentKey<Integer> TIER_KEY = resolveTierKey();

    private AdaptiveIntegralFrameworkPredicate() {}

    public static StructureCellPredicate extend(StructureCellPredicate original) {
        if (original.common.size() != 1 || !original.limited.isEmpty()) {
            throw new IllegalStateException("Unexpected GTOCore integral framework predicate");
        }
        // 结构组合会复制基础谓词，等级匹配与候选方块须随同保留。
        SimplePredicate cell = original.common.getFirst();
        Predicate<MultiblockState> nativeTest = cell.predicate;
        cell.predicate = state -> {
            Block block = GTOOCMachines.adaptiveIntegralFrameworkBlock();
            return block != null && state.getBlockState().is(block) ? matchAdaptive(state) : nativeTest.test(state);
        };
        Supplier<Block[]> nativeCandidates = cell.candidates;
        cell.candidates = () -> {
            Block[] candidates = nativeCandidates.get();
            Block block = GTOOCMachines.adaptiveIntegralFrameworkBlock();
            if (block == null) return candidates;
            Block[] result = Arrays.copyOf(candidates, candidates.length + 1);
            result[candidates.length] = block;
            return result;
        };
        return original;
    }

    private static boolean matchAdaptive(MultiblockState state) {
        int tier = AdaptiveIntegralFrameworkMachine.tier(state.getTileEntity());
        if (tier < 0) return false;
        int current = state.getMatchContext().getOrPut(TIER_KEY, tier);
        if (current != tier) {
            state.setIssue(StructureIssue.mixed(
                    Component.translatable("gtocore.structure.issue.subject.tier_blocks")));
            return false;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private static DataComponentKey<Integer> resolveTierKey() {
        try {
            Field field = GTORecipeDataKeys.class.getField("INTEGRAL_FRAMEWORK_TIER");
            return (DataComponentKey<Integer>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing GTOCore integral framework tier key", e);
        }
    }
}
