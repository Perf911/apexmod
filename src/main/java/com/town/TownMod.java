package com.town;

import com.town.block.PassatBlock;
import com.town.block.TownBlock;
import com.town.building.TownBuilder;
import com.town.command.TownCommand;
import com.town.item.PhoneItem;
import com.town.net.PhonePayload;
import com.town.net.TimeSyncPayload;
import com.town.time.TownTimeState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.BlockItem;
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
import java.util.Random;
import java.util.UUID;

public class TownMod implements ModInitializer {
    public static final String ID = "town";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    public static final Item PHONE = Registry.register(
            Registries.ITEM, Identifier.of(ID, "phone"),
            new PhoneItem(new Item.Settings().maxCount(1)));

    public static final Block PC_BLOCK = Registry.register(
            Registries.BLOCK, Identifier.of(ID, "pc"),
            new TownBlock(Blocks.IRON_BLOCK.getSettings().nonOpaque()));
    public static final Item PC_ITEM = Registry.register(
            Registries.ITEM, Identifier.of(ID, "pc"),
            new BlockItem(PC_BLOCK, new Item.Settings()));

    public static final Block STOVE_BLOCK = Registry.register(
            Registries.BLOCK, Identifier.of(ID, "stove"),
            new TownBlock(Blocks.IRON_BLOCK.getSettings().nonOpaque()));
    public static final Item STOVE_ITEM = Registry.register(
            Registries.ITEM, Identifier.of(ID, "stove"),
            new BlockItem(STOVE_BLOCK, new Item.Settings()));

    public static final Block FRIDGE_BLOCK = Registry.register(
            Registries.BLOCK, Identifier.of(ID, "fridge"),
            new TownBlock(Blocks.IRON_BLOCK.getSettings().nonOpaque()));
    public static final Item FRIDGE_ITEM = Registry.register(
            Registries.ITEM, Identifier.of(ID, "fridge"),
            new BlockItem(FRIDGE_BLOCK, new Item.Settings()));

    public static final Block PASSAT_BLOCK = Registry.register(
            Registries.BLOCK, Identifier.of(ID, "passat"),
            new PassatBlock(Blocks.IRON_BLOCK.getSettings().nonOpaque()));
    public static final Item PASSAT_ITEM = Registry.register(
            Registries.ITEM, Identifier.of(ID, "passat"),
            new BlockItem(PASSAT_BLOCK, new Item.Settings()));

    private static final Map<UUID, Long> LAST_ATE = new HashMap<>();
    private static final Map<UUID, Integer> LAST_FOOD = new HashMap<>();
    private static final Map<UUID, Long> LAST_HUNGER_WARN = new HashMap<>();
    private static final Random RNG = new Random();

    @Override
    public void onInitialize() {
        LOG.info("Town mod init");

        PayloadTypeRegistry.playC2S().register(PhonePayload.ID, PhonePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TimeSyncPayload.ID, TimeSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PhonePayload.ID, (payload, ctx) -> {
            ctx.server().execute(() -> handlePhone(ctx.server(), ctx.player(), payload.action()));
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            ServerWorld w = server.getWorld(TownTimeState.TOWN_DIM);
            if (w != null) TownBuilder.ensureBuilt(w);
        });

        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            ServerWorld w = server.getWorld(TownTimeState.TOWN_DIM);
            if (w == null) {
                p.sendMessage(Text.literal("§cИзмерение town:town не загрузилось. Создайте НОВЫЙ мир!"), false);
                return;
            }
            TownBuilder.ensureBuilt(w);

            if (!p.getCommandTags().contains("town_init")) {
                TownBuilder.teleportToApartment(p, w);
                p.giveItemStack(new ItemStack(PHONE));
                p.addCommandTag("town_init");
                TownTimeState st = TownTimeState.get(server);
                long nowMin = st.getDay() * 1440L + st.getMinuteOfDay();
                LAST_ATE.put(p.getUuid(), nowMin);
                LAST_FOOD.put(p.getUuid(), p.getHungerManager().getFoodLevel());
                p.sendMessage(Text.literal("§eПроснулся в 03:00. Телефон в кармане."), false);
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient()) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);

            if (state.getBlock() instanceof BedBlock) {
                return ActionResult.SUCCESS;
            }

            if (state.isOf(Blocks.LODESTONE) && player instanceof ServerPlayerEntity sp) {
                ServerWorld town = sp.getServer().getWorld(TownTimeState.TOWN_DIM);
                if (town == null || town != world) return ActionResult.PASS;

                if (pos.equals(TownBuilder.ELEV_DOWN)) {
                    sp.teleport(town, TownBuilder.ELEV_UP.getX() + 0.5,
                            TownBuilder.ELEV_UP.getY() + 1, TownBuilder.ELEV_UP.getZ() + 0.5, 180f, 0f);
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

        if (server.getTicks() % 20 == 0) {
            String timeText = st.formatTime();
            String dayName = TownTimeState.dayName(st.getDayOfWeek());
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                ServerPlayNetworking.send(p, new TimeSyncPayload(
                        timeText, st.getDay(), dayName, st.getBalance(p.getUuid())));
            }
        }

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            UUID id = p.getUuid();
            int food = p.getHungerManager().getFoodLevel();
            if (food < 6) {
                p.getHungerManager().setFoodLevel(6);
                food = 6;
            }
            Integer prevFood = LAST_FOOD.put(id, food);
            if (prevFood != null && food > prevFood) {
                LAST_ATE.put(id, nowMin);
                p.sendMessage(Text.literal("§aВы поели."), true);
            }
            Long lastAte = LAST_ATE.computeIfAbsent(id, k -> nowMin);
            if (nowMin - lastAte > 5 * 60) {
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
        UUID id = p.getUuid();

        if (action.startsWith("sleep:")) {
            int minutes = Integer.parseInt(action.substring(6));
            if (st.getDayOfWeek() < 5 && minutes > 14 * 60) {
                minutes = 14 * 60;
                p.sendMessage(Text.literal("§cВ будний день нельзя спать позже 14:00!"), true);
            }
            st.setMinuteOfDay(minutes);
            p.sendMessage(Text.literal("§aПроснулся в " + st.formatTime() + " (" + TownTimeState.dayName(st.getDayOfWeek()) + ")"), false);
        } else if (action.equals("advance30")) {
            st.advanceMinutes(30);
            p.sendMessage(Text.literal("§7Прошло 30 минут. Сейчас " + st.formatTime()), true);
        } else if (action.equals("advance60")) {
            st.advanceMinutes(60);
            p.sendMessage(Text.literal("§7Прошёл час. Сейчас " + st.formatTime()), true);
        } else if (action.equals("gta6")) {
            st.advanceMinutes(180);
            p.sendMessage(Text.literal("§dGTA 6: прошло 3 часа. Сейчас " + st.formatTime()), true);
        } else if (action.startsWith("tg:")) {
            String msg = action.substring(3);
            for (ServerPlayerEntity o : server.getPlayerManager().getPlayerList()) {
                o.sendMessage(Text.literal("§b[Telegram] " + p.getName().getString() + ": §f" + msg), false);
            }
        } else if (action.startsWith("ozon:")) {
            String[] parts = action.split(":");
            String item = parts[1];
            int price = Integer.parseInt(parts[2]);
            if (st.spend(id, price)) {
                p.sendMessage(Text.literal("§aOzon: заказан «" + item + "» за " + price + "₽."), false);
            } else {
                p.sendMessage(Text.literal("§cOzon: не хватает денег (нужно " + price + "₽)."), true);
            }
        } else if (action.startsWith("delivery:")) {
            String[] parts = action.split(":");
            String item = parts[1];
            int price = Integer.parseInt(parts[2]);
            if (st.spend(id, price)) {
                p.getHungerManager().setFoodLevel(20);
                LAST_ATE.put(id, st.getDay() * 1440L + st.getMinuteOfDay());
                p.sendMessage(Text.literal("§aДоставка: " + item + " за " + price + "₽. Вы поели!"), true);
            } else {
                p.sendMessage(Text.literal("§cДоставка: не хватает денег."), true);
            }
        } else if (action.startsWith("casino:")) {
            int bet = Integer.parseInt(action.substring(7));
            if (!st.spend(id, bet)) {
                p.sendMessage(Text.literal("§cКазино: не хватает денег."), true);
                return;
            }
            if (RNG.nextBoolean()) {
                st.addBalance(id, bet * 2);
                p.sendMessage(Text.literal("§aКазино: ВЫИГРЫШ! +" + bet + "₽"), false);
            } else {
                p.sendMessage(Text.literal("§cКазино: проигрыш -" + bet + "₽"), false);
            }
        } else if (action.equals("transfer:100")) {
            if (st.spend(id, 100)) {
                p.sendMessage(Text.literal("§eБанк: переведено семье 100₽."), true);
            } else {
                p.sendMessage(Text.literal("§cБанк: недостаточно средств."), true);
            }
        } else if (action.startsWith("cook:")) {
            String[] parts = action.split(":");
            String dish = parts[1];
            int mins = Integer.parseInt(parts[2]);
            st.advanceMinutes(mins);
            LAST_ATE.put(id, st.getDay() * 1440L + st.getMinuteOfDay());
            p.getHungerManager().setFoodLevel(20);
            p.sendMessage(Text.literal("§aПриготовлено: " + dish + " (+" + mins + " мин). Вы поели."), true);
        } else if (action.equals("fridge:eat")) {
            LAST_ATE.put(id, st.getDay() * 1440L + st.getMinuteOfDay());
            p.getHungerManager().setFoodLevel(20);
            p.sendMessage(Text.literal("§aВы перекусили из холодильника."), true);
        } else if (action.equals("fridge:energy")) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 1));
            st.advanceMinutes(5);
            p.sendMessage(Text.literal("§bЭнергетик: +скорость. Прошло 5 минут."), true);
        } else if (action.equals("eat")) {
            LAST_ATE.put(id, st.getDay() * 1440L + st.getMinuteOfDay());
            p.sendMessage(Text.literal("§aВы поели."), true);
        }
    }
}