package com.gtooc.common.machine.multiblockpro;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageService;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import com.gregtechceu.gtceu.api.item.LampBlockItem;
import com.gregtechceu.gtceu.api.machine.multiblockpro.PlayerSupply;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;

public final class LampSupplySupport {
    private static final int LAMP_VARIANTS = 8;
    private static final Field NETWORK = playerSupplyField("network");
    private static final Field SOURCE = playerSupplyField("source");

    private LampSupplySupport() {}

    public static void countConfiguredLamps(PlayerSupply supply,
                                            Reference2LongOpenHashMap<Item> counts,
                                            Iterable<Item> items) {
        IStorageService network = readField(NETWORK, supply, IStorageService.class);
        if (network == null) {
            return;
        }
        KeyCounter networkCounts = network.getCachedInventory();
        for (Item item : items) {
            if (!(item instanceof LampBlockItem lamp)) {
                continue;
            }
            long available = 0L;
            for (int variant = 0; variant < LAMP_VARIANTS; variant++) {
                available += networkCounts.get(AEItemKey.of(lamp.getBlock().getStackFromIndex(variant)));
            }
            if (available > 0L) {
                counts.addTo(item, available);
            }
        }
    }

    public static ItemStack completeTake(ItemStack current, PlayerSupply supply, Item item) {
        if (!current.isEmpty() || !(item instanceof LampBlockItem lamp)) {
            return current;
        }
        IStorageService network = readField(NETWORK, supply, IStorageService.class);
        IActionSource source = readField(SOURCE, supply, IActionSource.class);
        if (network == null || source == null) {
            return current;
        }
        MEStorage storage = network.getInventory();
        for (int variant = 0; variant < LAMP_VARIANTS; variant++) {
            ItemStack stack = lamp.getBlock().getStackFromIndex(variant);
            if (storage.extract(AEItemKey.of(stack), 1L, Actionable.MODULATE, source) > 0L) {
                return stack;
            }
        }
        return current;
    }

    private static Field playerSupplyField(String name) {
        try {
            Field field = PlayerSupply.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException error) {
            throw new ExceptionInInitializerError(error);
        }
    }

    private static <T> T readField(Field field, PlayerSupply supply, Class<T> type) {
        try {
            return type.cast(field.get(supply));
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot access PlayerSupply." + field.getName(), error);
        }
    }
}
