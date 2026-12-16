package dev.azzurone.beaconfreedom.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.azzurone.beaconfreedom.network.ToggleBeaconFlightPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class BeaconFreedomClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath("beacon_freedom", "controls")
    );

    private static final KeyMapping TOGGLE_BEACON_FLIGHT = KeyMappingHelper.registerKeyMapping(
        new KeyMapping(
            "key.beacon_freedom.toggle_beacon_flight",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_G,
            CATEGORY
        )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_BEACON_FLIGHT.consumeClick()) {
                if (client.player != null && client.getConnection() != null) {
                    ClientPlayNetworking.send(new ToggleBeaconFlightPayload());
                }
            }
        });
    }
}
