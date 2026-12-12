package com.gtooc.compat.jade;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gtooc.GtoocMod;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(GtoocMod.MOD_ID)
public final class GTOOCJadePlugin implements IWailaPlugin {
    private static final AdaptiveHatchJadeProvider ADAPTIVE_HATCH = new AdaptiveHatchJadeProvider();

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ADAPTIVE_HATCH, MetaMachineBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ADAPTIVE_HATCH, MetaMachineBlock.class);
    }
}
