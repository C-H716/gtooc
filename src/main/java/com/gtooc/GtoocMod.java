package com.gtooc;

import com.mojang.logging.LogUtils;
import com.gtooc.client.GTOOCConfigScreen;
import com.gtooc.common.config.GTOOCCommonConfig;
import com.gtooc.common.config.GTOOCConfig;
import com.gtooc.common.data.GTOOCCovers;
import com.gtooc.common.data.GTOOCCreativeModeTabs;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.item.pattern.PatternBufferCutItem;
import com.gtooc.common.item.pattern.PatternGeneratorItem;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;
import com.gtooc.compat.ftbquests.FTBQuestsChapterInstaller;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(GtoocMod.MOD_ID)
public final class GtoocMod {
    public static final String MOD_ID = "gtooc";
    public static final Logger LOGGER = LogUtils.getLogger();
    private final IEventBus modEventBus;

    public GtoocMod(FMLJavaModLoadingContext context) {
        modEventBus = context.getModEventBus();
        context.registerConfig(ModConfig.Type.CLIENT, GTOOCConfig.SPEC);
        context.registerConfig(ModConfig.Type.COMMON, GTOOCCommonConfig.SPEC);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GTOOCConfigScreen.register());
        FTBQuestsChapterInstaller.installBundledChapter();
        GTOOCMachines.registerEventListeners(modEventBus);
        GTOOCCovers.registerItems(modEventBus);
        PatternGeneratorItem.register(modEventBus);
        PatternBufferCutItem.register(modEventBus);
        GTOOCCreativeModeTabs.register(modEventBus);
        modEventBus.addListener(this::onLoadComplete);
        AdaptiveHatchLink.registerInteractions();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        GTOOCMachines.verifyRegistration();
        LOGGER.info("Registered the adaptive hatch terminal, five adaptive hatches, and the circuit encoder hatch");
    }

    public IEventBus getModEventBus() {
        return modEventBus;
    }
}
