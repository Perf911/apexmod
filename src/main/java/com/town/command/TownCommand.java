package com.town.command;

import com.mojang.brigadier.CommandDispatcher;
import com.town.TownMod;
import com.town.building.TownBuilder;
import com.town.time.TownTimeState;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public class TownCommand {
    public static void register(CommandDispatcher<ServerCommandSource> d) {
        d.register(CommandManager.literal("town")
                .then(CommandManager.literal("rebuild").executes(ctx -> {
                    ServerWorld w = ctx.getSource().getServer().getWorld(TownTimeState.TOWN_DIM);
                    if (w == null) return 0;
                    TownBuilder.build(w);
                    ctx.getSource().sendFeedback(() -> Text.literal("§aМир перестроен (склад, НПС, кары)."), false);
                    return 1;
                }))
                .then(CommandManager.literal("kit").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    TownMod.giveKit(p);
                    ctx.getSource().sendFeedback(() -> Text.literal("§aВыданы телефон, ключи, пропуск, паллеты."), false);
                    return 1;
                }))
                .then(CommandManager.literal("tp").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    ServerWorld w = ctx.getSource().getServer().getWorld(TownTimeState.TOWN_DIM);
                    if (w == null) return 0;
                    TownBuilder.ensureBuilt(w);
                    TownBuilder.teleportToApartment(p, w);
                    return 1;
                }))
                .then(CommandManager.literal("time")
                        .then(CommandManager.argument("hhmm", com.mojang.brigadier.arguments.StringArgumentType.string())
                                .executes(ctx -> {
                                    String s = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "hhmm");
                                    String[] parts = s.split(":");
                                    int h = Integer.parseInt(parts[0]);
                                    int m = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
                                    TownTimeState st = TownTimeState.get(ctx.getSource().getServer());
                                    st.setMinuteOfDay(h * 60 + m);
                                    ctx.getSource().sendFeedback(() -> Text.literal("§aВремя: " + st.formatTime()), false);
                                    return 1;
                                })))
                .then(CommandManager.literal("day")
                        .then(CommandManager.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int n = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "n");
                                    TownTimeState st = TownTimeState.get(ctx.getSource().getServer());
                                    st.setMinuteOfDay((n - 1) * 1440 + st.getMinuteOfDay());
                                    return 1;
                                })))
        );
    }
}