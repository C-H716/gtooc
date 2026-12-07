package com.gtooc;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(GtoocMod.MOD_ID)
public final class GtoocMod {
    public static final String MOD_ID = "gtooc";
    public static final Logger LOGGER = LogUtils.getLogger();
    private final IEventBus modEventBus;

    public GtoocMod() {
        modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public IEventBus getModEventBus() {
        return modEventBus;
    }
}