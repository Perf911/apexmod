package com.town.client.screen;

import com.town.net.PhonePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class FridgeScreen extends Screen {
    public FridgeScreen() { super(Text.literal("Холодильник")); }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Перекусить"), b -> {
            ClientPlayNetworking.send(new PhonePayload("fridge:eat"));
            close();
        }).dimensions(cx - 110, cy - 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Энергетик"), b -> {
            ClientPlayNetworking.send(new PhonePayload("fridge:energy"));
            close();
        }).dimensions(cx + 10, cy - 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(cx - 50, cy + 20, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§eХолодильник"), width / 2, height / 2 - 70, 0xFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}