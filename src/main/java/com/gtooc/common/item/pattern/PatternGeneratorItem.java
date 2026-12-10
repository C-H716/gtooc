package com.gtooc.common.item.pattern;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gtooc.GtoocMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PatternGeneratorItem {
    static final Logger LOGGER = LoggerFactory.getLogger(GtoocMod.MOD_ID);
    private static final String ENCODER_TOOLTIP = "tooltip.item.pattern.uuid";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GtoocMod.MOD_ID);
    public static final RegistryObject<Item> ITEM = ITEMS.register("pattern_generator", () -> {
        var item = ComponentItem.create(new Item.Properties().stacksTo(1));
        item.attachComponents(PatternGeneratorBehavior.INSTANCE, (IAddInformation) (stack, level, lines, flags) -> {
            lines.add(Tips.summary(Component.translatable("tooltip.gtooc.pattern_generator.summary")));
            lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.pattern_generator.open")));
            lines.add(Tips.control(Component.translatable("tooltip.gtooc.pattern_generator.choose")));
            lines.add(Tips.control(Component.translatable("tooltip.gtooc.pattern_generator.generate")));
            lines.add(Tips.control(Component.translatable("tooltip.gtooc.pattern_generator.fill")));
            lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.pattern_generator.fill_target")));
            lines.add(Tips.detail(Component.translatable("tooltip.gtooc.pattern_generator.presets")));
        });
        return item;
    });

    private PatternGeneratorItem() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        MinecraftForge.EVENT_BUS.addListener(PatternGeneratorItem::remapLegacyItem);
        MinecraftForge.EVENT_BUS.addListener(PatternGeneratorItem::showEncoderName);
    }

    private static void showEncoderName(ItemTooltipEvent event) {
        var tag = event.getItemStack().getTag();
        if (tag == null) return;
        var name = tag.getString(PatternGeneratorRecipes.ENCODER_NAME_TAG);
        if (name.isBlank()) return;

        var lines = event.getToolTip().listIterator();
        while (lines.hasNext()) {
            var line = lines.next();
            if (line.getContents() instanceof TranslatableContents contents && ENCODER_TOOLTIP.equals(contents.getKey())) {
                lines.set(Component.translatable(ENCODER_TOOLTIP, name).withStyle(line.getStyle()));
                return;
            }
        }
    }

    private static void remapLegacyItem(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(Registries.ITEM, "gtl_enhancedcore")) {
            if (mapping.getKey().getPath().equals("pattern_generator")) mapping.remap(ITEM.get());
        }
        for (var mapping : event.getMappings(Registries.ITEM, "gtlcore")) {
            if (mapping.getKey().getPath().equals("debug_pattern_test")) mapping.remap(ITEM.get());
        }
        for (var mapping : event.getMappings(Registries.ITEM, "gtoxht")) {
            if (mapping.getKey().getPath().equals("pattern_generator")) mapping.remap(ITEM.get());
        }
    }
}
