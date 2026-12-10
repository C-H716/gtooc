package com.gtooc.common.data;

import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.client.renderer.cover.SimpleCoverRenderer;
import com.gregtechceu.gtceu.common.item.CoverPlaceBehavior;
import com.gregtechceu.gtceu.common.item.TooltipBehavior;
import com.gtooc.GtoocMod;
import com.gtooc.common.cover.VacuumCover;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Objects;

public final class GTOOCCovers {
    public static final ResourceLocation VACUUM_COVER_ID = GtoocMod.id("vacuum_cover");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GtoocMod.MOD_ID);
    public static final RegistryObject<ComponentItem> VACUUM_COVER =
            ITEMS.register(VACUUM_COVER_ID.getPath(), GTOOCCovers::createVacuumCoverItem);

    private GTOOCCovers() {}

    public static void registerItems(IEventBus bus) {
        ITEMS.register(bus);
    }

    public static void registerDefinitions() {
        var definition = new CoverDefinition(VACUUM_COVER_ID, VacuumCover::new,
                new SimpleCoverRenderer(GtoocMod.id("block/cover/vacuum_cover")));
        GTRegistries.COVERS.register(VACUUM_COVER_ID, definition);
    }

    private static ComponentItem createVacuumCoverItem() {
        var definition = Objects.requireNonNull(GTRegistries.COVERS.get(VACUUM_COVER_ID),
                "GTOOC vacuum cover definition was not registered");
        var item = ComponentItem.create(new Item.Properties());
        item.attachComponents(new CoverPlaceBehavior(definition), new TooltipBehavior(lines -> {
            lines.add(Tips.summary(Component.translatable("tooltip.gtooc.vacuum_cover.summary", VacuumCover.TIER)));
            lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.vacuum_cover.attach")));
        }));
        return item;
    }
}
