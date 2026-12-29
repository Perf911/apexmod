package com.town.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TimeSyncPayload(String timeText, int day, String dayName, int balance) implements CustomPayload {
    public static final Id<TimeSyncPayload> ID = new Id<>(Identifier.of("town", "time_sync"));
    public static final PacketCodec<RegistryByteBuf, TimeSyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, TimeSyncPayload::timeText,
            PacketCodecs.VAR_INT, TimeSyncPayload::day,
            PacketCodecs.STRING, TimeSyncPayload::dayName,
            PacketCodecs.VAR_INT, TimeSyncPayload::balance,
            TimeSyncPayload::new
    );
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}