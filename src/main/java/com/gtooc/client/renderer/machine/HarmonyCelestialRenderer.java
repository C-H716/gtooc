package com.gtooc.client.renderer.machine;

import com.gtocore.common.data.machines.MultiBlockD;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** 调用 GTOCore 的鸿蒙之眼天体绘制方法。 */
final class HarmonyCelestialRenderer {
    // dev33 的鸿蒙之眼入口仅接受其自身控制器，按签名定位内部绘制方法以适配奥术星图。
    private static final Class<?> RENDERER = MultiBlockD.EYE_OF_HARMONY.getRenderer().getClass();
    private static final MethodHandle STAR = bind(MethodType.methodType(void.class,
            float.class, PoseStack.class, MultiBufferSource.class));
    private static final MethodHandle ORBITS = bind(MethodType.methodType(void.class,
            float.class, PoseStack.class, MultiBufferSource.class, double.class, double.class, double.class));
    private static final MethodHandle SPACE = bind(MethodType.methodType(void.class,
            PoseStack.class, MultiBufferSource.class));

    private HarmonyCelestialRenderer() {}

    static void render(float tick, PoseStack pose, MultiBufferSource buffers, double x, double y, double z,
                       @Nullable ResourceLocation dimension) {
        try {
            STAR.invokeExact(tick, pose, buffers);
            if (dimension == null || !AstrographSimulationPlanet.render(dimension, tick, pose, buffers)) {
                ORBITS.invokeExact(tick, pose, buffers, x, y, z);
            }
            SPACE.invokeExact(pose, buffers);
        } catch (RuntimeException | Error error) {
            throw error;
        } catch (Throwable error) {
            throw new IllegalStateException("鸿蒙之眼天体绘制失败", error);
        }
    }

    private static MethodHandle bind(MethodType type) {
        Method target = null;
        for (Method method : RENDERER.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && MethodType.methodType(method.getReturnType(), method.getParameterTypes()).equals(type)) {
                if (target != null) {
                    throw new IllegalStateException("鸿蒙之眼绘制方法的签名不唯一 " + type);
                }
                target = method;
            }
        }
        if (target == null || !target.trySetAccessible()) {
            throw new IllegalStateException("无法访问鸿蒙之眼绘制方法 " + type);
        }
        try {
            return MethodHandles.lookup().unreflect(target);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("无法绑定鸿蒙之眼绘制方法 " + type, error);
        }
    }
}
