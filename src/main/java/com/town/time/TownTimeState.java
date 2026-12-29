package com.town.time;

import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TownTimeState extends PersistentState {
    public static final RegistryKey<World> TOWN_DIM =
            RegistryKey.of(RegistryKeys.WORLD, Identifier.of("town", "town"));
    public static final long TICKS_PER_MIN = 200L;
    private static final String KEY = "town_time";

    private long totalTicks = 3L * 60L * TICKS_PER_MIN;
    private final Map<UUID, Integer> balances = new HashMap<>();

    public TownTimeState() {}

    public void tick() { totalTicks++; markDirty(); }
    public void advanceMinutes(long mins) { totalTicks += mins * TICKS_PER_MIN; markDirty(); }
    public int getMinuteOfDay() { return (int) ((totalTicks / TICKS_PER_MIN) % 1440); }
    public int getDay() { return (int) ((totalTicks / TICKS_PER_MIN) / 1440) + 1; }
    public int getDayOfWeek() { return (getDay() - 1) % 7; }

    public String formatTime() {
        int m = getMinuteOfDay();
        return String.format("%02d:%02d", m / 60, m % 60);
    }

    public static String dayName(int dow) {
        return switch (dow) {
            case 0 -> "Пн"; case 1 -> "Вт"; case 2 -> "Ср";
            case 3 -> "Чт"; case 4 -> "Пт"; case 5 -> "Сб";
            default -> "Вс";
        };
    }

    public void setMinuteOfDay(int minutes) {
        long days = totalTicks / (TICKS_PER_MIN * 1440L);
        totalTicks = days * TICKS_PER_MIN * 1440L + minutes * TICKS_PER_MIN;
        markDirty();
    }

    public int getBalance(UUID id) { return balances.getOrDefault(id, 1000); }
    public void addBalance(UUID id, int amount) { balances.put(id, getBalance(id) + amount); markDirty(); }
    public boolean spend(UUID id, int amount) {
        if (getBalance(id) < amount) return false;
        balances.put(id, getBalance(id) - amount);
        markDirty();
        return true;
    }

    public static TownTimeState get(MinecraftServer server) {
        ServerWorld ow = server.getOverworld();
        PersistentState.Type<TownTimeState> type = new PersistentState.Type<>(
                TownTimeState::new, TownTimeState::fromNbt, DataFixTypes.LEVEL);
        return ow.getPersistentStateManager().getOrCreate(type, KEY);
    }

    public static TownTimeState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        TownTimeState s = new TownTimeState();
        s.totalTicks = nbt.getLong("TotalTicks");
        NbtCompound bal = nbt.getCompound("balances");
        for (String key : bal.getKeys()) {
            try { s.balances.put(UUID.fromString(key), bal.getInt(key)); } catch (Exception ignored) {}
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.putLong("TotalTicks", totalTicks);
        NbtCompound bal = new NbtCompound();
        balances.forEach((k, v) -> bal.putInt(k.toString(), v));
        nbt.put("balances", bal);
        return nbt;
    }
}