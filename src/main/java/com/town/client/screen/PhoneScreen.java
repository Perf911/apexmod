package com.town.client.screen;

import com.town.TownModClient;
import com.town.net.PhonePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PhoneScreen extends Screen {
    private enum Page { MAIN, FORGE, YOUTUBE, TELEGRAM, BANK, OZON, DELIVERY, CASINO }
    private Page page = Page.MAIN;
    private String msg = "";
    private final String title;
    private final boolean isPc;

    public PhoneScreen(String title, boolean isPc) {
        super(Text.literal(title));
        this.title = title;
        this.isPc = isPc;
    }

    @Override
    protected void init() {
        clearChildren();
        int cx = width / 2;
        int cy = height / 2;

        if (page == Page.MAIN) {
            addBtn("Forge Master", cx - 110, cy - 60, () -> { page = Page.FORGE; init(); });
            addBtn("YouTube", cx + 10, cy - 60, () -> { page = Page.YOUTUBE; init(); });
            addBtn("Telegram", cx - 110, cy - 30, () -> { page = Page.TELEGRAM; init(); });
            addBtn("Банк", cx + 10, cy - 30, () -> { page = Page.BANK; init(); });
            addBtn("VPN: " + (TownModClient.vpnOn ? "ВКЛ" : "ВЫКЛ"), cx - 110, cy, () -> {
                TownModClient.vpnOn = !TownModClient.vpnOn;
                init();
            });
            addBtn("Ozon", cx + 10, cy, () -> { page = Page.OZON; init(); });
            addBtn("Доставка", cx - 110, cy + 30, () -> { page = Page.DELIVERY; init(); });
            addBtn("Казино", cx + 10, cy + 30, () -> { page = Page.CASINO; init(); });

            if (isPc) {
                addBtn("GTA 6 (3ч)", cx - 110, cy + 60, () -> {
                    ClientPlayNetworking.send(new PhonePayload("gta6"));
                    close();
                });
                addBtn("Закрыть", cx + 10, cy + 60, this::close);
            } else {
                addBtn("Закрыть", cx - 50, cy + 60, this::close);
            }
        } else if (page == Page.FORGE || page == Page.YOUTUBE) {
            boolean forge = page == Page.FORGE;
            if (!TownModClient.vpnOn) msg = "Нужно включить VPN в главном меню!";
            addBtn(forge ? "+30 минут" : "+60 минут", cx - 60, cy - 10, () -> {
                if (!TownModClient.vpnOn) { msg = "Включите VPN!"; init(); return; }
                ClientPlayNetworking.send(new PhonePayload(forge ? "advance30" : "advance60"));
                close();
            });
            addBtn("Назад", cx - 60, cy + 30, () -> { msg = ""; page = Page.MAIN; init(); });
        } else if (page == Page.TELEGRAM) {
            addBtn("Привет", cx - 110, cy - 40, () -> { ClientPlayNetworking.send(new PhonePayload("tg:Привет")); close(); });
            addBtn("Где ты?", cx + 10, cy - 40, () -> { ClientPlayNetworking.send(new PhonePayload("tg:Где ты?")); close(); });
            addBtn("Я на складе", cx - 110, cy - 10, () -> { ClientPlayNetworking.send(new PhonePayload("tg:Я на складе")); close(); });
            addBtn("Назад", cx + 10, cy - 10, () -> { page = Page.MAIN; init(); });
        } else if (page == Page.BANK) {
            addBtn("Перевести семье 100₽", cx - 110, cy - 10, () -> {
                ClientPlayNetworking.send(new PhonePayload("transfer:100"));
                close();
            });
            addBtn("Назад", cx + 10, cy - 10, () -> { page = Page.MAIN; init(); });
        } else if (page == Page.OZON) {
            addBtn("Комод 5000₽", cx - 110, cy - 50, () -> { ClientPlayNetworking.send(new PhonePayload("ozon:Комод:5000")); close(); });
            addBtn("Лампа 800₽", cx + 10, cy - 50, () -> { ClientPlayNetworking.send(new PhonePayload("ozon:Лампа:800")); close(); });
            addBtn("Спиннер 300₽", cx - 110, cy - 20, () -> { ClientPlayNetworking.send(new PhonePayload("ozon:Спиннер:300")); close(); });
            addBtn("Ёршик 150₽", cx + 10, cy - 20, () -> { ClientPlayNetworking.send(new PhonePayload("ozon:Ершик:150")); close(); });
            addBtn("Назад", cx - 50, cy + 20, () -> { page = Page.MAIN; init(); });
        } else if (page == Page.DELIVERY) {
            addBtn("Дошик 70₽", cx - 110, cy - 40, () -> { ClientPlayNetworking.send(new PhonePayload("delivery:Дошик:70")); close(); });
            addBtn("Энергетик 110₽", cx + 10, cy - 40, () -> { ClientPlayNetworking.send(new PhonePayload("delivery:Энергетик:110")); close(); });
            addBtn("Пицца 400₽", cx - 110, cy - 10, () -> { ClientPlayNetworking.send(new PhonePayload("delivery:Пицца:400")); close(); });
            addBtn("Назад", cx + 10, cy - 10, () -> { page = Page.MAIN; init(); });
        } else if (page == Page.CASINO) {
            addBtn("Ставка 100₽", cx - 60, cy - 20, () -> {
                ClientPlayNetworking.send(new PhonePayload("casino:100"));
                close();
            });
            addBtn("Назад", cx - 60, cy + 20, () -> { page = Page.MAIN; init(); });
        }
    }

    private void addBtn(String label, int x, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        int cx = width / 2;
        int cy = height / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§e" + title + " — " + page.name()), cx, cy - 110, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("§7" + TownModClient.hudDayName + " " + TownModClient.hudTime + " | Баланс: " + TownModClient.hudBalance + "₽"),
                cx, cy - 95, 0xAAAAAA);
        if (!msg.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§c" + msg), cx, cy + 90, 0xFF5555);
        }
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}