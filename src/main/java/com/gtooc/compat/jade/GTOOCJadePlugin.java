package com.gtooc.compat.jade;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gtooc.GtoocMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.impl.WailaClientRegistration;
import snownee.jade.impl.WailaCommonRegistration;

@WailaPlugin(GtoocMod.MOD_ID)
public final class GTOOCJadePlugin implements IWailaPlugin {
    private static final AdaptiveHatchJadeProvider ADAPTIVE_HATCH = new AdaptiveHatchJadeProvider();
    private static boolean commonRegistered;
    private static boolean clientRegistered;

    @Override
    public void register(IWailaCommonRegistration registration) {
        if (commonRegistered) return;
        commonRegistered = true;
        registration.registerBlockDataProvider(ADAPTIVE_HATCH, MetaMachineBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        if (clientRegistered) return;
        clientRegistered = true;
        registration.registerBlockComponent(ADAPTIVE_HATCH, MetaMachineBlock.class);
    }

    public static void registerBeforeSort() {
        GTOOCJadePlugin plugin = new GTOOCJadePlugin();
        plugin.register(WailaCommonRegistration.INSTANCE);
        if (FMLEnvironment.dist.isClient()) {
            plugin.registerClient(WailaClientRegistration.INSTANCE);
        }
    }
}
