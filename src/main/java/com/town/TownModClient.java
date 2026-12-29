package com.town;

import com.town.client.screen.PhoneScreen;
import com.town.client.screen.SleepScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BedBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

public class TownModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Телефон в руке -> открыть экран телефона
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (world.isClient() && stack.isOf(TownMod.PHONE)) {
                MinecraftClient.getInstance().setScreen(new PhoneScreen());
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });

        // Кровать -> выбор времени сна, ПК (крафт-стол) -> экран телефона/ПК
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            var block = world.getBlockState(hit.getBlockPos()).getBlock();

            if (block instanceof BedBlock) {
                MinecraftClient.getInstance().setScreen(new SleepScreen());
                return ActionResult.SUCCESS;
            }
            if (block instanceof CraftingTableBlock) {
                MinecraftClient.getInstance().setScreen(new PhoneScreen());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}