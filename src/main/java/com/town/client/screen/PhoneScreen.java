package com.town.client.screen;

import com.town.net.PhonePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PhoneScreen extends Screen {
    public PhoneScreen() {
        super(Text.literal("Телефон"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("Forge Master (+30м)"), b -> {
            ClientPlayNetworking.send(new PhonePayload("advance30"));
            close();
        }).dimensions(cx - 110, cy - 60, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("YouTube (+60м)"), b -> {
            ClientPlayNetworking.send(new PhonePayload("advance60"));
            close();
        }).dimensions(cx + 10, cy - 60, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Telegram"), b -> close())
                .dimensions(cx - 110, cy - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Банк"), b -> close())
                .dimensions(cx + 10, cy - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("VPN: выкл"), b -> close())
                .dimensions(cx - 110, cy, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Казино"), b -> close())
                .dimensions(cx + 10, cy, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Ozon"), b -> close())
                .dimensions(cx - 110, cy + 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Доставка"), b -> close())
                .dimensions(cx + 10, cy + 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(cx - 50, cy + 60, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§eТелефон"), width / 2, height / 2 - 110, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§7Время смотри в /town time"), width / 2, height / 2 - 95, 0xAAAAAA);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}