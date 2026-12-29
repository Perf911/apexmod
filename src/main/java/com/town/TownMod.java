package com.town;

import com.town.building.TownBuilder;
import com.town.command.TownCommand;
import com.town.item.PhoneItem;
import com.town.net.PhonePayload;
import com.town.time.TownTimeState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.LodestoneBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TownMod implements ModInitializer {
    public static final String ID = "town";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    public static final Item PHONE = Registry.register(
            Registries.ITEM, Identifier.of(ID, "phone"),
            new PhoneItem(new Item.Settings().maxCount(1)));

    private static final Map<UUID, Long> LAST_ATE = new HashMap<>();
    private static final Map<UUID, Integer> LAST_FOOD = new HashMap<>();
    private static final Map<UUID, Boolean> INIT = new HashMap<>();
    private static final Map<UUID, Long> LAST_HUNGER_WARN = new HashMap<>();

    @Override
    public void onInitialize() {
        LOG.info("Town mod init");

        PayloadTypeRegistry.playC2S().register(PhonePayload.ID, PhonePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PhonePayload.ID, (payload, ctx) -> {
            ctx.server().execute(() -> handlePhone(ctx.server(), ctx.player(), payload.action()));
        });

        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            ServerWorld w = server.getWorld(TownTimeState.TOWN_DIM);
            if (w == null) return;
            TownBuilder.ensureBuilt(w);
            if (!INIT.getOrDefault(p.getUuid(), false)) {
                TownBuilder.teleportToApartment(p, w);
                p.getInventory().insertStack(new ItemStack(PHONE));
                TownTimeState st = TownTimeState.get(server);
                long nowMin = st.getDay() * 1440L + st.getMinuteOfDay();
                LAST_ATE.put(p.getUuid(), nowMin);
                LAST_FOOD.put(p.getUuid(), p.getHungerManager().getFoodLevel());
                p.sendMessage(Text.literal("§eПроснулся в 03:00. Телефон в кармане."), false);
                INIT.put(p.getUuid(), true);
            }
        });

        // Серверная обработка лифта (лодстоуна)
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient()) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            var block = world.getBlockState(pos).getBlock();

            if (block instanceof LodestoneBlock && player instanceof ServerPlayerEntity sp) {
                ServerWorld town = sp.getServer().getWorld(TownTimeState.TOWN_DIM);
                if (town == null || town != world) return ActionResult.PASS;

                if (pos.equals(TownBuilder.ELEV_DOWN)) {
                    sp.teleport(town, TownBuilder.ELEV_UP.getX() + 0.5,
                            TownBuilder.ELEV_UP.getY(), TownBuilder.ELEV_UP.getZ() + 0.5, 180f, 0f);
                    sp.sendMessage(Text.literal("§7Лифт: поднимаюсь..."), true);
                    return ActionResult.SUCCESS;
                }
                if (pos.equals(TownBuilder.ELEV_UP)) {
                    sp.teleport(town, TownBuilder.ELEV_DOWN.getX() + 0.5,
                            TownBuilder.ELEV_DOWN.getY() + 1, TownBuilder.ELEV_DOWN.getZ() + 0.5, 180f, 0f);
                    sp.sendMessage(Text.literal("§7Лифт: спускаюсь..."), true);
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, r, e) -> TownCommand.register(d));
    }

    private void onServerTick(MinecraftServer server) {
        TownTimeState st = TownTimeState.get(server);
        st.tick();
        long nowMin = st.getDay() * 1440L + st.getMinuteOfDay();

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            UUID id = p.getUuid();

            // Безопасный режим: не даём умереть с голоду
            int food = p.getHungerManager().getFoodLevel();
            if (food < 6) {
                p.getHungerManager().setFoodLevel(6);
                food = 6;
            }

            Integer prevFood = LAST_FOOD.put(id, food);
            if (prevFood != null && food > prevFood) {
                // Игрок что-то съел (foodLevel вырос) — фиксируем приём пищи
                LAST_ATE.put(id, nowMin);
                p.sendMessage(Text.literal("§aВы поели."), true);
            }

            Long lastAte = LAST_ATE.computeIfAbsent(id, k -> nowMin);
            if (nowMin - lastAte > 5 * 60) { // 5 игровых часов
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0, false, false, true));
                long lastWarn = LAST_HUNGER_WARN.getOrDefault(id, -999L);
                if (nowMin - lastWarn >= 2) {
                    p.sendMessage(Text.literal("§cВы голодны."), true);
                    LAST_HUNGER_WARN.put(id, nowMin);
                }
            }
        }
    }

    private static void handlePhone(MinecraftServer server, ServerPlayerEntity p, String action) {
        TownTimeState st = TownTimeState.get(server);
        if (action.startsWith("sleep:")) {
            int minutes = Integer.parseInt(action.substring(6));
            st.setMinuteOfDay(minutes);
            p.sendMessage(Text.literal("§aПроснулся в " + st.formatTime() + " (" + TownTimeState.dayName(st.getDayOfWeek()) + ")"), false);
        } else if (action.equals("advance30")) {
            st.advanceMinutes(30);
            p.sendMessage(Text.literal("§7Прошло 30 минут. Сейчас " + st.formatTime()), true);
        } else if (action.equals("advance60")) {
            st.advanceMinutes(60);
            p.sendMessage(Text.literal("§7Прошёл час. Сейчас " + st.formatTime()), true);
        } else if (action.equals("eat")) {
            LAST_ATE.put(p.getUuid(), st.getDay() * 1440L + st.getMinuteOfDay());
            p.sendMessage(Text.literal("§aВы поели."), true);
        }
    }
}