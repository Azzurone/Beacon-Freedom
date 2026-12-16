package dev.azzurone.beaconfreedom.network;

import dev.azzurone.beaconfreedom.BeaconFreedom;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ToggleBeaconFlightPayload() implements CustomPacketPayload {
    public static final Type<ToggleBeaconFlightPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(BeaconFreedom.MOD_ID, "toggle_beacon_flight"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleBeaconFlightPayload> CODEC =
        StreamCodec.unit(new ToggleBeaconFlightPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
