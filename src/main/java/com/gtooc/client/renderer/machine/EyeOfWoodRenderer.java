/*
 * 模型与动画参考 Twist Space Technology 的 EyeOfWoodRender，适用 GPL-3.0。
 */
package com.gtooc.client.renderer.machine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.client.renderer.machine.WorkableCasingMachineRenderer;
import com.gtooc.GtoocMod;
import com.gtooc.common.machine.multiblock.EyeOfWoodMachine;
import com.lowdragmc.lowdraglib.utils.TrackedDummyWorld;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

public final class EyeOfWoodRenderer extends WorkableCasingMachineRenderer {
    private static final ResourceLocation MODEL = GtoocMod.id("obj/eye_of_wood");
    private static final int RENDER_DISTANCE = 256;
    private static final double GROWTH_TICKS = 100.0;
    private final Map<BlockEntity, Long> startTicks = new WeakHashMap<>();

    public EyeOfWoodRenderer() {
        super(GTCEu.id("block/casings/solid/machine_casing_bronze_plated_bricks"),
                GTCEu.id("block/multiblock/gcym/large_brewer"));
    }

    @Override
    public void onAdditionalModel(Consumer<ResourceLocation> registry) {
        super.onAdditionalModel(registry);
        registry.accept(MODEL);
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
        if (!(blockEntity instanceof MetaMachineBlockEntity holder)
                || !(holder.getMetaMachine() instanceof EyeOfWoodMachine machine)) return false;
        Vec3 center = center(blockEntity, machine.getFrontFacing());
        return center.distanceToSqr(cameraPos) < (double) RENDER_DISTANCE * RENDER_DISTANCE;
    }

    @Override
    public void render(BlockEntity blockEntity, float partialTicks, PoseStack pose, MultiBufferSource buffers,
                       int combinedLight, int combinedOverlay) {
        if (!(blockEntity instanceof MetaMachineBlockEntity holder)
                || !(holder.getMetaMachine() instanceof EyeOfWoodMachine machine)
                || blockEntity.getLevel() == null || !machine.isFormed() || !machine.isRenderEnabled()
                || !(machine.isActive() || blockEntity.getLevel() instanceof TrackedDummyWorld)) {
            startTicks.remove(blockEntity);
            return;
        }
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        long now = blockEntity.getLevel().getGameTime();
        long start = startTicks.computeIfAbsent(blockEntity, ignored -> now);
        double progress = Math.clamp((now - start + partialTicks) / GROWTH_TICKS, 0.0, 1.0);
        float size = (float) (4.5 * (1.0 - Math.pow(1.0 - progress, 3.0)));
        Vec3 center = center(blockEntity, machine.getFrontFacing());
        double dx = player.getX() - center.x;
        double dy = player.getY() - center.y;
        double dz = player.getZ() - center.z;
        float yaw = (float) (-Math.toDegrees(Math.atan2(dz, dx)) + 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
        var model = Minecraft.getInstance().getModelManager().getModel(MODEL);

        pose.pushPose();
        try {
            Direction front = machine.getFrontFacing();
            pose.translate(0.5 - front.getStepX() * 16.0, 0.5, 0.5 - front.getStepZ() * 16.0);
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.scale(size, size, size);
            for (var quad : model.getQuads(null, null, RandomSource.create(0), ModelData.EMPTY, null)) {
                var consumer = buffers.getBuffer(RenderType.entityTranslucent(quad.getSprite().atlasLocation()));
                consumer.putBulkData(pose.last(), quad, 1.0F, 1.0F, 1.0F,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
        } finally {
            pose.popPose();
        }
    }

    private static Vec3 center(BlockEntity blockEntity, Direction front) {
        return new Vec3(blockEntity.getBlockPos().getX() + 0.5 - front.getStepX() * 16.0,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5 - front.getStepZ() * 16.0);
    }
}
