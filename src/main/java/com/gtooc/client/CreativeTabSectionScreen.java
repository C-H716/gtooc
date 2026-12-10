package com.gtooc.client;

import com.gtooc.common.data.CreativeTabSections;
import com.gtooc.client.mixin.AbstractContainerScreenAccessor;
import com.gtooc.client.mixin.CreativeModeInventoryScreenAccessor;
import com.gtooc.client.mixin.CreativeModeInventoryScreenItemPickerMenuAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class CreativeTabSectionScreen {
    private static final int GRID_COLUMNS = 9;
    private static final int HEADER_COLUMNS = 3;
    private static final int VISIBLE_ROWS = 5;
    private static final int SLOT_SIZE = 18;
    private static final int GRID_X_OFFSET = 9;
    private static final int GRID_Y_OFFSET = 18;
    private static final int HEADER_BACKGROUND = 0xFF686868;
    private static final int HEADER_TEXT = 0xFFFFFFFF;
    private static final Map<CreativeModeInventoryScreen, List<Header>> HEADERS = new WeakHashMap<>();

    private CreativeTabSectionScreen() {}

    public static Collection<ItemStack> insertRows(
            CreativeModeInventoryScreen screen,
            Collection<ItemStack> displayedItems) {
        CreativeModeTab selectedTab = CreativeModeInventoryScreenAccessor.gtooc$getSelectedTab();
        ResourceLocation tabId = selectedTab == null ? null : BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        List<CreativeTabSections.Section> sections = tabId == null
                ? List.of()
                : CreativeTabSections.get(tabId);
        if (sections.isEmpty()) {
            HEADERS.remove(screen);
            return displayedItems;
        }

        List<ItemStack> source = new ArrayList<>(displayedItems);
        List<ItemStack> arranged = new ArrayList<>(source.size() + sections.size() * HEADER_COLUMNS);
        List<Header> headers = new ArrayList<>(sections.size());
        for (CreativeTabSections.Section section : sections) {
            List<ItemStack> sectionItems = new ArrayList<>();
            for (ItemStack expected : section.items()) {
                for (int index = 0; index < source.size(); index++) {
                    if (ItemStack.isSameItemSameTags(expected, source.get(index))) {
                        sectionItems.add(source.remove(index));
                        break;
                    }
                }
            }
            if (sectionItems.isEmpty()) {
                continue;
            }
            while (!arranged.isEmpty() && arranged.size() % GRID_COLUMNS != 0) {
                arranged.add(ItemStack.EMPTY);
            }
            headers.add(new Header(arranged.size() / GRID_COLUMNS, section.title(), sectionItems.get(0)));
            for (int column = 0; column < HEADER_COLUMNS; column++) {
                arranged.add(ItemStack.EMPTY);
            }
            arranged.addAll(sectionItems);
        }
        arranged.addAll(source);

        if (headers.isEmpty()) {
            HEADERS.remove(screen);
            return displayedItems;
        }
        HEADERS.put(screen, List.copyOf(headers));
        return arranged;
    }

    public static void selectTab(CreativeModeInventoryScreen screen) {
        AbstractContainerMenu menu = ((AbstractContainerScreenAccessor) screen).gtooc$getMenu();
        CreativeModeInventoryScreen.ItemPickerMenu picker = (CreativeModeInventoryScreen.ItemPickerMenu) menu;
        Collection<ItemStack> items = insertRows(screen, picker.items);
        if (items != picker.items) {
            picker.items.clear();
            picker.items.addAll(items);
            picker.scrollTo(0.0F);
        }
    }

    public static void render(CreativeModeInventoryScreen screen, GuiGraphics graphics) {
        List<Header> headers = HEADERS.get(screen);
        if (headers == null || headers.isEmpty()) {
            return;
        }

        CreativeModeInventoryScreenAccessor screenAccessor = (CreativeModeInventoryScreenAccessor) screen;
        AbstractContainerScreenAccessor containerAccessor = (AbstractContainerScreenAccessor) screen;
        AbstractContainerMenu menu = containerAccessor.gtooc$getMenu();
        int firstVisibleRow = ((CreativeModeInventoryScreenItemPickerMenuAccessor) menu)
                .gtooc$getRowIndexForScroll(screenAccessor.gtooc$getScrollOffs());
        int left = containerAccessor.gtooc$getLeftPos() + GRID_X_OFFSET - 1;
        int top = containerAccessor.gtooc$getTopPos() + GRID_Y_OFFSET - 1;
        int width = HEADER_COLUMNS * SLOT_SIZE;
        Font font = Minecraft.getInstance().font;

        for (Header header : headers) {
            int row = header.row() - firstVisibleRow;
            if (row < 0 || row >= VISIBLE_ROWS) {
                continue;
            }
            int y = top + row * SLOT_SIZE;
            graphics.fill(left, y, left + width, y + SLOT_SIZE, HEADER_BACKGROUND);
            graphics.fill(left, y, left + width, y + 1, 0xFFBDBDBD);
            graphics.fill(left, y, left + 1, y + SLOT_SIZE, 0xFFBDBDBD);
            graphics.fill(left, y + SLOT_SIZE - 1, left + width, y + SLOT_SIZE, 0xFF3C3C3C);
            graphics.fill(left + width - 1, y, left + width, y + SLOT_SIZE, 0xFF3C3C3C);
            graphics.renderItem(header.icon(), left + 1, y + 1);
            String title = header.title().getString();
            int textWidth = font.width(title);
            float scale = Math.min(1.0F, 32.0F / Math.max(1, textWidth));
            float x = left + 19 + (32 - textWidth * scale) / 2.0F;
            float textY = y + (SLOT_SIZE - font.lineHeight * scale) / 2.0F;
            graphics.pose().pushPose();
            graphics.pose().translate(x, textY, 0);
            graphics.pose().scale(scale, scale, 1);
            graphics.drawString(font, title, 0, 0, HEADER_TEXT, true);
            graphics.pose().popPose();
        }
    }

    private record Header(int row, Component title, ItemStack icon) {}
}
