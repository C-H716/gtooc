package com.gtooc.client.renderer.machine;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.client.renderer.machine.WorkableCasingMachineRenderer;
import com.gtooc.common.machine.multiblock.ArcanicAstrographMachine;
import com.lowdragmc.lowdraglib.utils.TrackedDummyWorld;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** 奥术星图的工作外壳与结构中心渲染器。压缩周期的轨道实现改编自 GTLAdditions，归属见 META-INF/NOTICE-GTOOC.txt。 */
public final class ArcanicAstrographRenderer extends WorkableCasingMachineRenderer {
    private static final int RENDER_DISTANCE = 128;
    private static final int BASE_PARALLEL_AMOUNT = 2048;
    private static final int MIN_ORBIT_COUNT = 3;
    private static final int MAX_ORBIT_COUNT = 10;
    private static final int ORBIT_CACHE_CAPACITY = 512;
    private static final int FIRST_PARALLEL_EXPONENT = 3;
    private static final int MAX_PARALLEL_EXPONENT = 24;
    private static final double PARALLEL_AMOUNT_STEP = 128.0;
    private static final double ORBIT_SPEED_SCALE = 0.1;
    private static final double PHASE_STEP_DEGREES = 137.50776405003785;
    private static final List<ResourceLocation> ORBIT_MODELS = List.of(
            "ne", "tf", "eg", "mo", "de", "ma", "ph", "as", "ca", "ce",
            "eu", "ga", "rb", "io", "me", "ve", "en", "mi", "ob", "ti",
            "ra", "pr", "tr", "ha", "kb", "mm", "pl", "bc", "be", "bf",
            "cb", "te", "vb", "an", "ho", "mh", "mb", "np", "se", "dd")
            .stream()
            .map(path -> ResourceLocation.fromNamespaceAndPath("gtooc", "effect/astrograph/planets/" + path))
            .toList();
    private static final Map<Long, List<Orbit>> ORBIT_CACHE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, List<Orbit>> eldest) {
            return size() > ORBIT_CACHE_CAPACITY;
        }
    };

    public ArcanicAstrographRenderer() {
        super(ResourceLocation.fromNamespaceAndPath("gtocore", "block/casings/create_casing"),
                ResourceLocation.fromNamespaceAndPath("gtocore", "block/multiblock/cosmos_simulation"));
    }

    @Override
    public void onAdditionalModel(Consumer<ResourceLocation> registry) {
        super.onAdditionalModel(registry);
        ORBIT_MODELS.forEach(registry);
    }

    @Override
    public boolean hasTESR(BlockEntity blockEntity) {
        return true;
    }

    @Override
    public boolean isGlobalRenderer(BlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return RENDER_DISTANCE;
    }

    @Override
    public boolean shouldRender(BlockEntity blockEntity, Vec3 cameraPos) {
        if (!(blockEntity instanceof MetaMachineBlockEntity machineBlockEntity)
                || !(machineBlockEntity.getMetaMachine() instanceof ArcanicAstrographMachine machine)) {
            return false;
        }
        Vec3 center = center(blockEntity, machine.getFrontFacing());
        double dx = center.x - cameraPos.x;
        double dy = center.y - cameraPos.y;
        double dz = center.z - cameraPos.z;
        return dx * dx + dy * dy + dz * dz < (double) RENDER_DISTANCE * RENDER_DISTANCE;
    }

    @Override
    public void render(BlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
                       int combinedLight, int combinedOverlay) {
        if (!(blockEntity instanceof MetaMachineBlockEntity machineBlockEntity)
                || !(machineBlockEntity.getMetaMachine() instanceof ArcanicAstrographMachine machine)
                || !machine.isFormed()
                || !(machine.isActive() || blockEntity.getLevel() instanceof TrackedDummyWorld)) {
            return;
        }

        int offsetTimer = machine.getOffsetTimer();
        Direction facing = machine.getFrontFacing();
        double x = 0.5 - facing.getStepX() * 16.0;
        double y = 0.5;
        double z = 0.5 - facing.getStepZ() * 16.0;
        poseStack.pushPose();
        try {
            poseStack.translate(x, y, z);
            if (machine.isCompressionCycleActive()) {
                double tick = (double) offsetTimer + partialTicks;
                AstrographCelestialLayers.renderSpace(poseStack, buffer);
                renderOrbitObjects(tick, poseStack, buffer, machine.getOrbitParallelAmount(),
                        blockEntity.getBlockPos().asLong());
                AstrographCelestialLayers.renderStar(poseStack, buffer, tick);
            } else {
                HarmonyCelestialRenderer.render(offsetTimer + partialTicks, poseStack, buffer, x, y, z);
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static Vec3 center(BlockEntity blockEntity, Direction facing) {
        return new Vec3(blockEntity.getBlockPos().getX() + 0.5 - facing.getStepX() * 16.0,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5 - facing.getStepZ() * 16.0);
    }

    private static void renderOrbitObjects(double tick, PoseStack poseStack, MultiBufferSource buffer,
                                           int parallelAmount, long seed) {
        // 以控制器方块坐标作为种子，使轨道构成在区块重载后保持稳定。
        List<Orbit> orbits = orbitsFor(seed);
        int visibleCount = visibleOrbitCount(parallelAmount);
        Quaternionf rotationScratch = new Quaternionf();
        Minecraft minecraft = Minecraft.getInstance();
        RenderType renderType = RenderType.solid();
        VertexConsumer consumer = buffer.getBuffer(renderType);
        for (int index = 0; index < visibleCount; index++) {
            Orbit orbit = orbits.get(index);
            BakedModel model = minecraft.getModelManager().getModel(orbit.model);
            poseStack.pushPose();
            try {
                orbit.applyTransform(poseStack, tick, rotationScratch);
                minecraft.getBlockRenderer().getModelRenderer().renderModel(poseStack.last(), consumer, null,
                        model, 1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY, renderType);
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static int visibleOrbitCount(int parallelAmount) {
        if (parallelAmount <= BASE_PARALLEL_AMOUNT) {
            return MIN_ORBIT_COUNT;
        }
        if (parallelAmount == Integer.MAX_VALUE) {
            return MAX_ORBIT_COUNT;
        }
        int exponent = Math.min(Math.getExponent(
                (parallelAmount - BASE_PARALLEL_AMOUNT) / PARALLEL_AMOUNT_STEP), MAX_PARALLEL_EXPONENT);
        double progress = Math.max(exponent - FIRST_PARALLEL_EXPONENT, 0)
                / (double) (MAX_PARALLEL_EXPONENT - FIRST_PARALLEL_EXPONENT);
        return MIN_ORBIT_COUNT + (int) Math.floor(progress * (MAX_ORBIT_COUNT - MIN_ORBIT_COUNT));
    }

    private static List<Orbit> orbitsFor(long seed) {
        synchronized (ORBIT_CACHE) {
            return ORBIT_CACHE.computeIfAbsent(seed, ArcanicAstrographRenderer::createOrbits);
        }
    }

    private static List<Orbit> createOrbits(long seed) {
        RandomSource random = RandomSource.create(seed);
        List<ResourceLocation> selectedModels = new ArrayList<>(ORBIT_MODELS);
        for (int index = selectedModels.size() - 1; index > 0; index--) {
            Collections.swap(selectedModels, index, random.nextInt(index + 1));
        }
        double phaseOffset = RandomSource.create(seed ^ 0x6A09E667F3BCC909L).nextDouble() * 360.0;
        List<Orbit> orbits = new ArrayList<>(MAX_ORBIT_COUNT);
        for (int index = 0; index < MAX_ORBIT_COUNT; index++) {
            float xAngle = (random.nextFloat() * 2.0F - 1.0F) * 30.0F;
            float zAngle = (random.nextFloat() * 2.0F - 1.0F) * 30.0F;
            double distance = index + 2.0 + (random.nextDouble() * 2.0 - 1.0) * 0.2;
            float scale = 0.2F + random.nextFloat() * (0.9F - 0.2F);
            float rotationSpeed = 0.5F + random.nextFloat();
            float orbitSpeed = 0.5F + random.nextFloat();
            orbits.add(new Orbit(selectedModels.get(index),
                    0.2 + distance + 0.2 * AstrographCelestialLayers.STAR_RADIUS,
                    scale,
                    orbitSpeed,
                    (phaseOffset + index * PHASE_STEP_DEGREES) % 360.0,
                    rotationSpeed,
                    xAngle,
                    zAngle));
        }
        return List.copyOf(orbits);
    }

    private static Quaternionf rotation(float degrees, float x, float y, float z) {
        double halfAngle = Math.toRadians(degrees) * 0.5;
        float sine = (float) Math.sin(halfAngle);
        return new Quaternionf(x * sine, y * sine, z * sine, (float) Math.cos(halfAngle));
    }

    private static Quaternionf yRotation(double degrees, Quaternionf result) {
        double halfAngle = Math.toRadians(degrees) * 0.5;
        return result.set(0.0F, (float) Math.sin(halfAngle), 0.0F, (float) Math.cos(halfAngle));
    }

    private static final class Orbit {
        private final ResourceLocation model;
        private final double radius;
        private final float scale;
        private final float orbitSpeed;
        private final double phaseDegrees;
        private final float rotationSpeed;
        private final Quaternionf tilt;

        private Orbit(ResourceLocation model, double radius, float scale, float orbitSpeed, double phaseDegrees,
                      float rotationSpeed, float xAngle, float zAngle) {
            this.model = model;
            this.radius = radius;
            this.scale = scale;
            this.orbitSpeed = orbitSpeed;
            this.phaseDegrees = phaseDegrees;
            this.rotationSpeed = rotationSpeed;
            this.tilt = rotation(zAngle, 0.0F, 0.0F, 1.0F).mul(rotation(xAngle, 1.0F, 0.0F, 0.0F));
        }

        private void applyTransform(PoseStack poseStack, double tick, Quaternionf rotationScratch) {
            double orbitAngle = (tick * orbitSpeed * ORBIT_SPEED_SCALE + phaseDegrees) % 360.0;
            double spinAngle = tick * rotationSpeed * ORBIT_SPEED_SCALE % 360.0;
            poseStack.mulPose(tilt);
            poseStack.mulPose(yRotation(orbitAngle, rotationScratch));
            poseStack.translate(-radius, 0.0, 0.0);
            poseStack.mulPose(yRotation(spinAngle, rotationScratch));
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5, -0.5, -0.5);
        }
    }
}
