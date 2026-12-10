package com.gtooc.client.renderer.machine;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** 将立方体贴图的六个表面投影至单位球面。 */
final class AstrographPlanetSurface {
    private static final int SUBDIVISIONS = 12;
    private static final int BAKED_VERTEX_SIZE = DefaultVertexFormat.BLOCK.getIntegerSize();
    // 方块顶点中，三个位置分量与颜色之后是两个纹理坐标。
    private static final int BAKED_UV_OFFSET = 4;
    private static final Map<Direction, SphereVertex[]> SPHERE_FACES = createSphereFaces();

    private AstrographPlanetSurface() {}

    static boolean render(BakedModel model, PoseStack.Pose pose, MultiBufferSource buffers) {
        RandomSource random = RandomSource.create(0L);
        var faces = new EnumMap<Direction, BakedQuad>(Direction.class);
        for (BakedQuad quad : model.getQuads(null, null, random, ModelData.EMPTY, null)) {
            faces.putIfAbsent(quad.getDirection(), quad);
        }
        for (Direction direction : SPHERE_FACES.keySet()) {
            random.setSeed(0L);
            List<BakedQuad> quads = model.getQuads(null, direction, random, ModelData.EMPTY, null);
            if (!quads.isEmpty()) {
                faces.putIfAbsent(direction, quads.get(0));
            }
        }
        if (faces.size() != SPHERE_FACES.size()
                || faces.values().stream().anyMatch(quad -> !hasTexture(quad.getSprite()))) {
            return false;
        }
        for (var entry : faces.entrySet()) {
            BakedQuad quad = entry.getValue();
            int[] vertices = quad.getVertices();
            int uv = BAKED_UV_OFFSET;
            drawFace(SPHERE_FACES.get(entry.getKey()), pose, consumer(buffers, quad.getSprite()),
                    readUv(vertices, 0, uv), readUv(vertices, 1, uv),
                    readUv(vertices, 2, uv), readUv(vertices, 3, uv),
                    readUv(vertices, 0, uv + 1), readUv(vertices, 1, uv + 1),
                    readUv(vertices, 2, uv + 1), readUv(vertices, 3, uv + 1));
        }
        return true;
    }

    static boolean render(TextureAtlasSprite sprite, PoseStack.Pose pose, MultiBufferSource buffers) {
        if (!hasTexture(sprite)) {
            return false;
        }
        VertexConsumer consumer = consumer(buffers, sprite);
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        for (SphereVertex[] face : SPHERE_FACES.values()) {
            drawFace(face, pose, consumer, u0, u0, u1, u1, v0, v1, v1, v0);
        }
        return true;
    }

    private static boolean hasTexture(TextureAtlasSprite sprite) {
        return !sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    private static VertexConsumer consumer(MultiBufferSource buffers, TextureAtlasSprite sprite) {
        return buffers.getBuffer(RenderType.entitySolid(sprite.atlasLocation()));
    }

    private static float readUv(int[] vertices, int index, int offset) {
        return Float.intBitsToFloat(vertices[index * BAKED_VERTEX_SIZE + offset]);
    }

    private static void drawFace(SphereVertex[] face, PoseStack.Pose pose, VertexConsumer consumer,
                                 float u0, float u1, float u2, float u3, float v0, float v1, float v2, float v3) {
        for (SphereVertex vertex : face) {
            float u = interpolate(vertex.s, vertex.t, u0, u1, u2, u3);
            float v = interpolate(vertex.s, vertex.t, v0, v1, v2, v3);
            consumer.vertex(pose.pose(), vertex.x, vertex.y, vertex.z)
                    .color(255, 255, 255, 255).uv(u, v)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                    .normal(pose.normal(), vertex.x, vertex.y, vertex.z).endVertex();
        }
    }

    private static Map<Direction, SphereVertex[]> createSphereFaces() {
        var faces = new EnumMap<Direction, SphereVertex[]>(Direction.class);
        for (Direction direction : Direction.values()) {
            FaceInfo info = FaceInfo.fromFacing(direction);
            Vector3f[] corners = new Vector3f[4];
            for (int index = 0; index < corners.length; index++) {
                FaceInfo.VertexInfo corner = info.getVertexInfo(index);
                corners[index] = new Vector3f(corner.xFace == Direction.WEST.get3DDataValue() ? -1.0F : 1.0F,
                        corner.yFace == Direction.DOWN.get3DDataValue() ? -1.0F : 1.0F,
                        corner.zFace == Direction.NORTH.get3DDataValue() ? -1.0F : 1.0F);
            }
            SphereVertex[] vertices = new SphereVertex[SUBDIVISIONS * SUBDIVISIONS * 4];
            int index = 0;
            for (int row = 0; row < SUBDIVISIONS; row++) {
                for (int column = 0; column < SUBDIVISIONS; column++) {
                    vertices[index++] = sphereVertex(corners, column, row);
                    vertices[index++] = sphereVertex(corners, column, row + 1);
                    vertices[index++] = sphereVertex(corners, column + 1, row + 1);
                    vertices[index++] = sphereVertex(corners, column + 1, row);
                }
            }
            faces.put(direction, vertices);
        }
        return faces;
    }

    private static SphereVertex sphereVertex(Vector3f[] corners, int column, int row) {
        float s = (float) column / SUBDIVISIONS;
        float t = (float) row / SUBDIVISIONS;
        Vector3f point = new Vector3f(
                interpolate(s, t, corners[0].x, corners[1].x, corners[2].x, corners[3].x),
                interpolate(s, t, corners[0].y, corners[1].y, corners[2].y, corners[3].y),
                interpolate(s, t, corners[0].z, corners[1].z, corners[2].z, corners[3].z)).normalize();
        return new SphereVertex(point.x, point.y, point.z, s, t);
    }

    private static float interpolate(float s, float t, float topLeft, float bottomLeft,
                                     float bottomRight, float topRight) {
        return Mth.lerp(t, Mth.lerp(s, topLeft, topRight), Mth.lerp(s, bottomLeft, bottomRight));
    }

    private record SphereVertex(float x, float y, float z, float s, float t) {}
}
