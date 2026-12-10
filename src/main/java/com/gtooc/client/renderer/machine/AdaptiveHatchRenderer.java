package com.gtooc.client.renderer.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.client.renderer.machine.WorkableTieredHullMachineRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class AdaptiveHatchRenderer extends WorkableTieredHullMachineRenderer {
    private static final ResourceLocation GRID_HATCH_CASING = ResourceLocation.fromNamespaceAndPath("gtocore", "block/manipulator");

    public AdaptiveHatchRenderer(ResourceLocation front) {
        super(GTValues.MAX, front);
        setTextureOverride(Map.of("side", GRID_HATCH_CASING, "top", GRID_HATCH_CASING,
                "bottom", GRID_HATCH_CASING));
    }
}
