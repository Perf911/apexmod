package com.town;

import com.town.client.render.KaraRenderer;
import com.town.client.render.RokhlaRenderer;
import com.town.client.screen.FridgeScreen;
import com.town.client.screen.PhoneScreen;
import com.town.client.screen.SleepScreen;
import com.town.client.screen.StoveScreen;
import com.town.net.TimeSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BedBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.VillagerEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

public class TownModClient implements ClientModInitializer {
    public static String hudTime = "03:00";
    public static String hudDayName = "Пн";
    public static int hudBalance = 1000;
    public static boolean vpnOn = false;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(TownMod.NPC_ENTITY,
                ctx -> (EntityRenderer<com.town.entity.TownNpcEntity>) (Object) new VillagerEntityRenderer(ctx));
        EntityRendererRegistry.register(TownMod.KARA_ENTITY, KaraRenderer::new);
        EntityRendererRegistry.register(TownMod.ROKHLA_ENTITY, RokhlaRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(TimeSyncPayload.ID, (payload, ctx) ->
                ctx.client().execute(() -> {
                    hudTime = payload.timeText();
                    hudDayName = payload.dayName();
                    hudBalance = payload.balance();
                }));

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            var mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            ctx.drawTextWithShadow(mc.textRenderer,
                    Text.literal("§e" + hudDayName + " " + hudTime + " §7| §a" + hudBalance + "₽"),
                    8, 8, 0xFFFFFF);
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (world.isClient() && stack.isOf(TownMod.PHONE)) {
                MinecraftClient.getInstance().setScreen(new PhoneScreen("Телефон", false));
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            var block = world.getBlockState(hit.getBlockPos()).getBlock();
            if (block == TownMod.PC_BLOCK) {
                MinecraftClient.getInstance().setScreen(new PhoneScreen("ПК", true));
                return ActionResult.SUCCESS;
            }
            if (block == TownMod.STOVE_BLOCK) {
                MinecraftClient.getInstance().setScreen(new StoveScreen());
                return ActionResult.SUCCESS;
            }
            if (block == TownMod.FRIDGE_BLOCK) {
                MinecraftClient.getInstance().setScreen(new FridgeScreen());
                return ActionResult.SUCCESS;
            }
            if (block instanceof BedBlock) {
                MinecraftClient.getInstance().setScreen(new SleepScreen());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}