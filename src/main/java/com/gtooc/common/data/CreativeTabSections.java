package com.gtooc.common.data;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class CreativeTabSections {
    private static final Map<ResourceLocation, List<Section>> SECTIONS = new ConcurrentHashMap<>();

    private CreativeTabSections() {}

    public static List<ItemStack> collectItems(Consumer<CreativeModeTab.Output> collector) {
        List<ItemStack> items = new ArrayList<>();
        collector.accept(new CreativeModeTab.Output() {
            @Override
            public void accept(ItemStack stack) {
                add(stack);
            }

            @Override
            public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
                add(stack);
            }

            @Override
            public void accept(ItemLike item) {
                add(new ItemStack(item));
            }

            @Override
            public void accept(ItemLike item, CreativeModeTab.TabVisibility visibility) {
                add(new ItemStack(item));
            }

            @Override
            public void acceptAll(Collection<ItemStack> stacks) {
                stacks.forEach(this::add);
            }

            @Override
            public void acceptAll(Collection<ItemStack> stacks, CreativeModeTab.TabVisibility visibility) {
                stacks.forEach(this::add);
            }

            private void add(ItemStack stack) {
                if (!stack.isEmpty()) {
                    items.add(stack.copy());
                }
            }
        });
        return List.copyOf(items);
    }

    public static void registerAndAdd(
            ResourceLocation tabId,
            CreativeModeTab.Output output,
            List<Section> sections) {
        List<Section> nonEmptySections = sections.stream()
                .filter(section -> !section.items().isEmpty())
                .map(section -> new Section(section.title(), section.items()))
                .toList();
        SECTIONS.put(tabId, nonEmptySections);
        for (Section section : nonEmptySections) {
            section.items().forEach(stack -> output.accept(stack.copy()));
        }
    }

    public static List<Section> get(ResourceLocation tabId) {
        return SECTIONS.getOrDefault(tabId, List.of());
    }

    public record Section(Component title, List<ItemStack> items) {
        public Section {
            items = List.copyOf(items);
        }
    }
}
