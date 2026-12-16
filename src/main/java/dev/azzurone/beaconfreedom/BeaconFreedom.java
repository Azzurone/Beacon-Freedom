package dev.azzurone.beaconfreedom;

import dev.azzurone.beaconfreedom.network.ToggleBeaconFlightPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BeaconFreedom implements ModInitializer {
    public static final String MOD_ID = "beacon_freedom";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        NatureBlessingConfig.load();
        PayloadTypeRegistry.serverboundPlay().register(
            ToggleBeaconFlightPayload.TYPE,
            ToggleBeaconFlightPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
            ToggleBeaconFlightPayload.TYPE,
            (payload, context) -> BeaconFlightManager.toggle(context.player())
        );

        // 26.2+ renamed END_WORLD_TICK to END_LEVEL_TICK.
        // END_SERVER_TICK remains stable and lets us visit every loaded level.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var level : server.getAllLevels()) {
                for (var player : level.players()) {
                    BeaconFlightManager.tick(player);
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register(
            (handler, server) -> BeaconFlightManager.onDisconnect(handler.player)
        );

        LOGGER.info("Beacon Freedom loaded: beacon-assisted mining and Beacon Flight are enabled.");
    }
}
