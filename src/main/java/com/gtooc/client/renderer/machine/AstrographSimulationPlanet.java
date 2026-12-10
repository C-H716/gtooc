package com.gtooc.client.renderer.machine;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** 渲染宇宙模拟配方指定的维度。 */
final class AstrographSimulationPlanet {
    private static final Set<String> VANILLA_PLANETS = Set.of("overworld", "the_end", "the_nether");
    private static final Set<String> AD_ASTRA_PLANETS = Set.of("moon", "mars", "mercury", "venus", "glacio");
    private static final Set<String> GTO_PLANETS = Set.of(
            "barnarda_c", "ceres", "enceladus", "ganymede", "io", "pluto", "solar_surface", "titan");
    private static final ResourceLocation SATURN = ResourceLocation.fromNamespaceAndPath("ad_astra", "block/globe_cube_saturn");

    private AstrographSimulationPlanet() {}

    static void registerModels(Consumer<ResourceLocation> registry) {
        GTO_PLANETS.forEach(planet -> registry.accept(globe(planet)));
        registry.accept(SATURN);
        if (ModList.get().isLoaded("ad_astra")) {
            AD_ASTRA_PLANETS.forEach(planet -> registry.accept(globe(planet)));
        }
    }

    static boolean render(ResourceLocation dimension, float tick, PoseStack pose, MultiBufferSource buffers) {
        Minecraft client = Minecraft.getInstance();
        var modelManager = client.getModelManager();
        ResourceLocation modelId = planetModel(dimension);
        var model = modelId == null ? modelManager.getMissingModel() : modelManager.getModel(modelId);

        pose.pushPose();
        try {
            pose.mulPose(Axis.ZP.rotationDegrees(12.0F));
            pose.mulPose(Axis.YP.rotationDegrees(tick * 0.65F % 360.0F));
            pose.translate(5.5, 0.0, 0.0);
            pose.mulPose(Axis.YP.rotationDegrees(tick % 360.0F));

            if (model != modelManager.getMissingModel() && "gtocore".equals(modelId.getNamespace())) {
                pose.scale(0.018F, 0.018F, 0.018F);
                RenderType layer = RenderType.solid();
                client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(layer), null,
                        model, 1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, layer);
                return true;
            }
            if (SATURN.equals(modelId) && model != modelManager.getMissingModel()) {
                renderSaturnRing(model, pose, buffers);
            }

            pose.scale(1.2F, 1.2F, 1.2F);
            if (model != modelManager.getMissingModel() && AstrographPlanetSurface.render(model, pose.last(), buffers)) {
                return true;
            }
            return renderMarkerSurface(dimension, client, pose.last(), buffers);
        } finally {
            pose.popPose();
        }
    }

    private static boolean renderMarkerSurface(ResourceLocation dimension, Minecraft client,
                                               PoseStack.Pose pose, MultiBufferSource buffers) {
        var marker = GTRegistries.DIMENSION_MARKERS.get(dimension);
        ItemStack icon = marker == null ? ItemStack.EMPTY : marker.getIcon();
        if (icon.isEmpty()) {
            return false;
        }
        BakedModel model = client.getItemRenderer().getModel(icon, client.level, null, 0);
        return AstrographPlanetSurface.render(model, pose, buffers)
                || AstrographPlanetSurface.render(model.getParticleIcon(), pose, buffers);
    }

    private static void renderSaturnRing(BakedModel model, PoseStack pose, MultiBufferSource buffers) {
        List<BakedQuad> quads = model.getQuads(null, null, RandomSource.create(0L), ModelData.EMPTY, null);
        pose.pushPose();
        try {
            pose.scale(3.2F, 3.2F, 3.2F);
            pose.translate(-0.5, -0.75, -0.5);
            var consumer = buffers.getBuffer(RenderType.solid());
            // 模型的首个元素包含本体的六个面，其余面构成独立的星环。
            for (int index = Direction.values().length; index < quads.size(); index++) {
                consumer.putBulkData(pose.last(), quads.get(index), 1.0F, 1.0F, 1.0F,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
        } finally {
            pose.popPose();
        }
    }

    @Nullable
    private static ResourceLocation planetModel(ResourceLocation dimension) {
        String path = dimension.getPath();
        return switch (dimension.getNamespace()) {
            case "minecraft" -> VANILLA_PLANETS.contains(path)
                    ? ResourceLocation.fromNamespaceAndPath("gtocore", "obj/" + path) : null;
            case "ad_astra" -> AD_ASTRA_PLANETS.contains(path) ? globe(path) : null;
            case "gtocore" -> {
                if ("saturn_ring".equals(path)) {
                    yield SATURN;
                }
                yield GTO_PLANETS.contains(path) ? globe(path) : null;
            }
            default -> null;
        };
    }

    private static ResourceLocation globe(String planet) {
        return ResourceLocation.fromNamespaceAndPath("ad_astra", "block/" + planet + "_globe_cube");
    }
}
