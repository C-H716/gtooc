package com.gtooc.client.renderer.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.client.renderer.machine.OverlayTieredMachineRenderer;
import com.gtooc.GtoocMod;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class WirelessEnergyTerminalRenderer extends OverlayTieredMachineRenderer {
    private static final ResourceLocation CASING = GtoocMod.id("block/casings/wireless_terminate_casing");

    public WirelessEnergyTerminalRenderer() {
        super(GTValues.MAX, GtoocMod.id("block/machine/part/wireless_energy_network_terminal"));
        setTextureOverride(Map.of("side", CASING, "top", CASING, "bottom", CASING));
    }
}
