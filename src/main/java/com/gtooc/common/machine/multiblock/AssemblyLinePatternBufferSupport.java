package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/**
 * 判断装配线控制器是否安装了 ME 样板总成，并为有序输入判定提供统一入口。
 *
 * <p>原生装配线在 orderedAssemblyLineItems 或 orderedAssemblyLineFluids 启用时要求物品和流体
 * 按仓位顺序匹配。安装 ME 样板总成后，输入由总成的配方处理路径提供，不再受该顺序约束；
 * 未安装时继续使用 GTCEu 的原始配置。</p>
 */
public final class AssemblyLinePatternBufferSupport {
    private static final Set<ResourceLocation> PATTERN_BUFFER_IDS = Set.of(
            ResourceLocation.tryParse("gtceu:me_pattern_buffer"),
            ResourceLocation.tryParse("gtceu:me_pattern_buffer_proxy"),
            ResourceLocation.tryParse("gtocore:me_extend_pattern_buffer"),
            ResourceLocation.tryParse("gtocore:me_extend_pattern_buffer_ultra"),
            ResourceLocation.tryParse("gtocore:me_wildcard_pattern_buffer"),
            ResourceLocation.tryParse("gtocore:me_catalyst_pattern_buffer"),
            ResourceLocation.tryParse("gtocore:me_super_pattern_buffer"),
            ResourceLocation.tryParse("gtocore:me_super_pattern_buffer_proxy"),
            ResourceLocation.tryParse("gtocore:me_super_wildcard_pattern_buffer")
    );

    private AssemblyLinePatternBufferSupport() {}

    public static boolean hasPatternBuffer(IMultiPart[] parts) {
        if (parts == null) {
            return false;
        }
        for (IMultiPart part : parts) {
            if (part != null && PATTERN_BUFFER_IDS.contains(part.self().getDefinition().getId())) {
                return true;
            }
        }
        return false;
    }

    public static boolean orderedFor(boolean configured, MultiblockControllerMachine controller) {
        return configured && (controller == null || !hasPatternBuffer(controller.getParts()));
    }
}
