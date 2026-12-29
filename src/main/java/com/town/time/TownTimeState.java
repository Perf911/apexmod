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

public class TownTimeState extends PersistentState {
    public static final RegistryKey<World> TOWN_DIM =
            RegistryKey.of(RegistryKeys.WORLD, Identifier.of("town", "town"));
    public static final long TICKS_PER_MIN = 200L;
    private static final String KEY = "town_time";

    private long totalTicks = 3L * 60L * TICKS_PER_MIN;

    public TownTimeState() {}

    public void tick() {
        totalTicks++;
        markDirty();
    }

    public void advanceMinutes(long mins) {
        totalTicks += mins * TICKS_PER_MIN;
        markDirty();
    }

    public int getMinuteOfDay() {
        return (int) ((totalTicks / TICKS_PER_MIN) % 1440);
    }

    public int getDay() {
        return (int) ((totalTicks / TICKS_PER_MIN) / 1440) + 1;
    }

    public int getDayOfWeek() {
        return (getDay() - 1) % 7;
    }

    public String formatTime() {
        int m = getMinuteOfDay();
        return String.format("%02d:%02d", m / 60, m % 60);
    }

    public static String dayName(int dow) {
        return switch (dow) {
            case 0 -> "Понедельник";
            case 1 -> "Вторник";
            case 2 -> "Среда";
            case 3 -> "Четверг";
            case 4 -> "Пятница";
            case 5 -> "Суббота";
            default -> "Воскресенье";
        };
    }

    public void setMinuteOfDay(int minutes) {
        long days = totalTicks / (TICKS_PER_MIN * 1440L);
        totalTicks = days * TICKS_PER_MIN * 1440L + minutes * TICKS_PER_MIN;
        markDirty();
    }

    public static TownTimeState get(MinecraftServer server) {
        ServerWorld ow = server.getOverworld();
        PersistentState.Type<TownTimeState> type = new PersistentState.Type<>(
                TownTimeState::new,
                TownTimeState::fromNbt,
                DataFixTypes.LEVEL
        );
        return ow.getPersistentStateManager().getOrCreate(type, KEY);
    }

    public static TownTimeState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        TownTimeState s = new TownTimeState();
        s.totalTicks = nbt.getLong("TotalTicks");
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.putLong("TotalTicks", totalTicks);
        return nbt;
    }
}