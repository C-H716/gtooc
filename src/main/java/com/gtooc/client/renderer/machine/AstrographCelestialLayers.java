package com.gtooc.client.renderer.machine;

import com.gtooc.GtoocMod;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.util.List;

/** 奥术星图压缩周期的内向星空球壳和分层恒星，改编自 GTLAdditions，归属见 META-INF/NOTICE-GTOOC.txt。 */
@Mod.EventBusSubscriber(modid = GtoocMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AstrographCelestialLayers extends RenderStateShard {
    static final float STAR_RADIUS = 1.4F;
    private static final float SPACE_RADIUS = 12.95F;
    private static final int SEGMENTS = 64;
    private static final int VERTEX_STRIDE = 5;
    private static final float[] SPHERE = createSphere();
    private static final Quaternionf STAR_ORIENTATION = new Quaternionf(0.0F, 1.0F, 0.0F, 0.0F);
    private static ShaderInstance surfaceShader;
    private static ShaderInstance glowShader;
    private static final RenderType SPACE = layerType("astrograph_space", "effect/astrograph/space_layer.png", false);
    private static final List<StarLayer> STAR_LAYERS = List.of(
            new StarLayer(layerType("astrograph_star_surface", "effect/star/star_layer_0.png", false),
                    STAR_RADIUS * 0.9025F, 130.0F, 1.5F, new Vector3f(0, 1, 1).normalize(), 255),
            new StarLayer(layerType("astrograph_star_glow_inner", "effect/star/star_layer_1.png", true),
                    STAR_RADIUS * 0.95F, -49.0F, 1.2F, new Vector3f(1, 1, 0).normalize(), 102),
            new StarLayer(layerType("astrograph_star_glow_outer", "effect/star/star_layer_2.png", true),
                    STAR_RADIUS, 67.0F, 1.6F, new Vector3f(1, 0, 1).normalize(), 51));

    private AstrographCelestialLayers() {
        super("gtooc_astrograph_layers", () -> {}, () -> {});
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("astrograph_surface"),
                DefaultVertexFormat.POSITION_COLOR_TEX), shader -> surfaceShader = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("astrograph_glow"),
                DefaultVertexFormat.POSITION_COLOR_TEX) {
            @Override
            public void apply() {
                super.apply();
                // 先沿用原版纹理着色器的混合缓存，再为当前辉光批次设置加法混合。
                // 将加法混合登记到着色器缓存会使原版暗角绘制覆盖其专用混合因子。
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            }
        }, shader -> glowShader = shader);
    }

    static void renderSpace(PoseStack pose, MultiBufferSource buffers) {
        if (surfaceShader == null) {
            return;
        }
        pose.pushPose();
        try {
            // 镜像球壳的顶点绕序，使背面剔除保留朝向结构内部的表面。
            pose.scale(-SPACE_RADIUS, SPACE_RADIUS, SPACE_RADIUS);
            drawSphere(pose.last().pose(), buffers.getBuffer(SPACE), 255, 255, 255, 255);
        } finally {
            pose.popPose();
        }
    }

    static void renderStar(PoseStack pose, MultiBufferSource buffers, double tick) {
        if (surfaceShader == null || glowShader == null) {
            return;
        }
        Quaternionf rotation = new Quaternionf();
        for (StarLayer layer : STAR_LAYERS) {
            pose.pushPose();
            try {
                float radians = (float) Math.toRadians((layer.phase + tick * layer.degreesPerTick) % 360.0);
                pose.mulPose(STAR_ORIENTATION);
                pose.mulPose(rotation.rotationAxis(radians, layer.axis));
                pose.scale(layer.radius, layer.radius, layer.radius);
                drawSphere(pose.last().pose(), buffers.getBuffer(layer.type), 255, 102, 12, layer.alpha);
            } finally {
                pose.popPose();
            }
        }
    }

    private static RenderType layerType(String name, String texture, boolean additive) {
        return RenderType.create("gtooc_" + name, DefaultVertexFormat.POSITION_COLOR_TEX,
                VertexFormat.Mode.QUADS, SEGMENTS * SEGMENTS * 4 * 24, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> additive ? glowShader : surfaceShader))
                        .setTextureState(new TextureStateShard(id("textures/" + texture), false, false))
                        .setTransparencyState(additive ? LIGHTNING_TRANSPARENCY : NO_TRANSPARENCY)
                        .setWriteMaskState(additive ? COLOR_WRITE : COLOR_DEPTH_WRITE)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setCullState(CULL)
                        .createCompositeState(false));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GtoocMod.MOD_ID, path);
    }

    private static void drawSphere(Matrix4f pose, VertexConsumer consumer, int red, int green, int blue, int alpha) {
        for (int index = 0; index < SPHERE.length; index += VERTEX_STRIDE) {
            consumer.vertex(pose, SPHERE[index], SPHERE[index + 1], SPHERE[index + 2])
                    .color(red, green, blue, alpha).uv(SPHERE[index + 3], SPHERE[index + 4]).endVertex();
        }
    }

    private static float[] createSphere() {
        float[] vertices = new float[SEGMENTS * SEGMENTS * 4 * VERTEX_STRIDE];
        int index = 0;
        for (int stack = 0; stack < SEGMENTS; stack++) {
            for (int slice = 0; slice < SEGMENTS; slice++) {
                index = writeVertex(vertices, index, stack, slice);
                index = writeVertex(vertices, index, stack, slice + 1);
                index = writeVertex(vertices, index, stack + 1, slice + 1);
                index = writeVertex(vertices, index, stack + 1, slice);
            }
        }
        return vertices;
    }

    private static int writeVertex(float[] vertices, int index, int stack, int slice) {
        double u = (double) slice / SEGMENTS;
        double v = (double) stack / SEGMENTS;
        double latitude = Math.PI * (0.5 - v);
        double longitude = 2.0 * Math.PI * u;
        double ringRadius = Math.cos(latitude);
        vertices[index++] = (float) (ringRadius * Math.cos(longitude));
        vertices[index++] = (float) Math.sin(latitude);
        vertices[index++] = (float) (ringRadius * Math.sin(longitude));
        vertices[index++] = (float) (1.0 - u);
        vertices[index++] = (float) v;
        return index;
    }

    private record StarLayer(RenderType type, float radius, float phase, float degreesPerTick,
                             Vector3f axis, int alpha) {}
}
