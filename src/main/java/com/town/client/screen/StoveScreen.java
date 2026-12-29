package com.town.client.screen;

import com.town.net.PhonePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class StoveScreen extends Screen {
    public StoveScreen() { super(Text.literal("Плита")); }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        addBtn("Дошик (5 мин)", cx - 110, cy - 50, "cook:Дошик:5");
        addBtn("Яичница (10 мин)", cx + 10, cy - 50, "cook:Яичница:10");
        addBtn("Макароны (15 мин)", cx - 110, cy - 20, "cook:Макароны:15");
        addBtn("Пельмени (20 мин)", cx + 10, cy - 20, "cook:Пельмени:20");
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(cx - 50, cy + 20, 100, 20).build());
    }

    private void addBtn(String label, int x, int y, String action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            ClientPlayNetworking.send(new PhonePayload(action));
            close();
        }).dimensions(x, y, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§eПлита — готовка"), width / 2, height / 2 - 90, 0xFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}