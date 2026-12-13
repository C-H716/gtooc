package com.gtooc.client;

import com.gtooc.common.config.GTOOCCommonConfig;
import com.gtooc.common.config.GTOOCConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;

/**
 * 客户端配置界面。Forge 模组列表仅在模组注册配置界面工厂时启用「配置」按钮。
 */
@OnlyIn(Dist.CLIENT)
public final class GTOOCConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int MIN_FLIGHT_SPEED = 1;
    private static final int MAX_FLIGHT_SPEED = 1000;

    private final Screen parent;
    private EditBox flightSpeedField;
    private boolean requesterTickFix;

    public GTOOCConfigScreen(Screen parent) {
        super(Component.translatable("gtooc.config.title"));
        this.parent = parent;
        this.requesterTickFix = GTOOCCommonConfig.REQUESTER_TICK_FIX.get();
    }

    public static void register() {
        MinecraftForge.registerConfigScreen((minecraft, parent) -> new GTOOCConfigScreen(parent));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - PANEL_WIDTH / 2;
        int top = 44;

        this.flightSpeedField = new EditBox(this.font, left + 12, top + 30, PANEL_WIDTH - 24, 20,
                Component.translatable("gtooc.config.flight_speed"));
        this.flightSpeedField.setMaxLength(4);
        this.flightSpeedField.setFilter(text -> text.isEmpty() || text.matches("[0-9]{0,4}"));
        this.flightSpeedField.setValue(Integer.toString(GTOOCConfig.FLIGHT_SPEED_PERCENT.get()));
        this.addRenderableWidget(this.flightSpeedField);

        Button requesterTickFixButton = Button.builder(requesterTickFixMessage(), button -> {
            this.requesterTickFix = !this.requesterTickFix;
            button.setMessage(requesterTickFixMessage());
        }).bounds(left + 12, top + 82, PANEL_WIDTH - 24, 20).build();
        this.addRenderableWidget(requesterTickFixButton);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(this.width / 2 - 100, top + 128, 200, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int left = this.width / 2 - PANEL_WIDTH / 2;
        int top = 44;
        graphics.fill(left - 4, top - 30, left + PANEL_WIDTH + 4, top + 158, 0xD0101010);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, top - 22, 0xFFFFFF);
        graphics.drawString(this.font, Component.translatable("gtooc.config.flight_speed"),
                left + 12, top + 16, 0xFFFFFF, false);
        graphics.drawString(this.font, Component.translatable("gtooc.config.flight_speed.hint"),
                left + 12, top + 56, 0xAAAAAA, false);
        graphics.drawString(this.font, Component.translatable("gtooc.config.requester_tick_fix.hint"),
                left + 12, top + 108, 0xAAAAAA, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        GTOOCConfig.FLIGHT_SPEED_PERCENT.set(this.parseFlightSpeed());
        GTOOCConfig.SPEC.save();
        GTOOCCommonConfig.REQUESTER_TICK_FIX.set(this.requesterTickFix);
        GTOOCCommonConfig.SPEC.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private Component requesterTickFixMessage() {
        Component state = Component.translatable(this.requesterTickFix ? "gtooc.config.on" : "gtooc.config.off");
        return Component.translatable("gtooc.config.requester_tick_fix", state);
    }

    private int parseFlightSpeed() {
        try {
            int value = Integer.parseInt(this.flightSpeedField.getValue());
            return Math.max(MIN_FLIGHT_SPEED, Math.min(MAX_FLIGHT_SPEED, value));
        } catch (NumberFormatException exception) {
            return GTOOCConfig.FLIGHT_SPEED_PERCENT.get();
        }
    }
}
