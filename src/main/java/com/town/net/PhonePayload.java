package com.town.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PhonePayload(String action) implements CustomPayload {
    public static final Id<PhonePayload> ID = new Id<>(Identifier.of("town", "phone_action"));
    public static final PacketCodec<RegistryByteBuf, PhonePayload> CODEC = PacketCodec.tuple(
        PacketCodecs.STRING, PhonePayload::action, PhonePayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}