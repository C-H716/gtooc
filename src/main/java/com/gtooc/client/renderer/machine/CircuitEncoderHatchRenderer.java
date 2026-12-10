package com.gtooc.client.renderer.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.client.renderer.machine.OverlayTieredActiveMachineRenderer;
import com.gtooc.GtoocMod;
import com.lowdragmc.lowdraglib.client.renderer.impl.IModelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import java.util.List;

public final class CircuitEncoderHatchRenderer extends OverlayTieredActiveMachineRenderer {
    private static final String FRONT = "block/machine/part/circuit_encoder_hatch";
    private final IModelRenderer plate = new IModelRenderer(GtoocMod.id(FRONT + "_plate"));

    public CircuitEncoderHatchRenderer() {
        super(GTValues.ULV, GtoocMod.id(FRONT), GtoocMod.id(FRONT + "_active"));
    }

    // LDLib 1.0.52.a 仍通过此接口按控制器正面获取面板模型，保留调用以维持方向语义。
    @SuppressWarnings({"deprecation", "removal"})
    @Override
    public void renderMachine(List<BakedQuad> quads, MachineDefinition definition, MetaMachine machine,
                              Direction front, Direction side, RandomSource random, Direction cover,
                              ModelState rotation) {
        super.renderMachine(quads, definition, machine, front, side, random, cover, rotation);
        // 控制器替换仓室外壳时仍需绘制编码仓的面板。
        quads.addAll(plate.getRotatedModel(front).getQuads(definition.defaultBlockState(), side, random));
    }
}
