package com.town.client.screen;

import com.town.net.PhonePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SleepScreen extends Screen {
    private final int[] times = {6 * 60, 8 * 60, 10 * 60, 12 * 60, 14 * 60, 16 * 60, 18 * 60};

    public SleepScreen() {
        super(Text.literal("Сон"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        int x = cx - 210;
        int y = cy - 50;
        int col = 0;

        for (int t : times) {
            final int time = t;
            int h = t / 60;
            int m = t % 60;
            addDrawableChild(ButtonWidget.builder(Text.literal(String.format("%02d:%02d", h, m)), b -> {
                ClientPlayNetworking.send(new PhonePayload("sleep:" + time));
                close();
            }).dimensions(x + col * 110, y, 100, 20).build());
            col++;
            if (col >= 4) {
                col = 0;
                y += 24;
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), b -> close())
                .dimensions(cx - 50, cy + 30, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§eВо сколько проснуться?"), width / 2, height / 2 - 100, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§7Будни: не позже 14:00"), width / 2, height / 2 - 85, 0xAAAAAA);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}