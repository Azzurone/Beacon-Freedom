package dev.azzurone.beaconfreedom;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative Survival flight unlocked by a complete four-layer beacon.
 */
public final class BeaconFlightManager {
    private static final int GRACE_TICKS = 60;
    private static final Map<UUID, FlightState> ACTIVE_FLIGHTS = new ConcurrentHashMap<>();

    private BeaconFlightManager() {}

    public static void toggle(ServerPlayer player) {
        UUID id = player.getUUID();
        FlightState existing = ACTIVE_FLIGHTS.get(id);

        if (existing != null) {
            revoke(player, "Beacon Flight disabled.");
            return;
        }

        if (!player.isAlive() || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) {
            player.displayClientMessage(Component.literal("Beacon Flight is available only in Survival mode."), true);
            return;
        }

        if (!BeaconRangeChecker.isInsideMaxedActiveBeaconRange(player)) {
            player.displayClientMessage(Component.literal("You need to be within range of an active, fully maxed beacon."), true);
            return;
        }

        var abilities = player.getAbilities();
        abilities.mayfly = true;
        abilities.flying = false;
        player.onUpdateAbilities();

        ACTIVE_FLIGHTS.put(id, new FlightState());
        player.displayClientMessage(Component.literal("Beacon Flight enabled."), true);
    }

    public static void tick(ServerPlayer player) {
        FlightState state = ACTIVE_FLIGHTS.get(player.getUUID());
        if (state == null) return;

        if (!player.isAlive() || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) {
            revoke(player, null);
            return;
        }

        if (BeaconRangeChecker.isInsideMaxedActiveBeaconRange(player)) {
            if (state.outsideTicks > 0) {
                state.outsideTicks = 0;
                player.displayClientMessage(Component.literal("Beacon range restored. Flight continues."), true);
            }
            return;
        }

        if (state.outsideTicks == 0) {
            player.displayClientMessage(
                Component.literal("Warning: return to a maxed beacon's range within 3 seconds!"),
                true
            );
        }

        state.outsideTicks++;
        if (state.outsideTicks >= GRACE_TICKS) {
            revoke(player, "Beacon Flight ended: beacon range exceeded.");
            return;
        }

        if (state.outsideTicks % 20 == 0) {
            int secondsLeft = (GRACE_TICKS - state.outsideTicks) / 20;
            player.displayClientMessage(
                Component.literal("Beacon Flight range warning: " + secondsLeft + "s remaining."),
                true
            );
        }
    }

    public static void onDisconnect(ServerPlayer player) {
        if (ACTIVE_FLIGHTS.remove(player.getUUID()) != null) {
            var abilities = player.getAbilities();
            abilities.flying = false;
            abilities.mayfly = false;
            player.onUpdateAbilities();
        }
    }

    private static void revoke(ServerPlayer player, String message) {
        ACTIVE_FLIGHTS.remove(player.getUUID());

        var abilities = player.getAbilities();
        abilities.flying = false;
        abilities.mayfly = false;
        player.onUpdateAbilities();

        if (message != null) {
            player.displayClientMessage(Component.literal(message), true);
        }
        // No fall-distance reset or damage immunity: vanilla fall physics apply.
    }

    private static final class FlightState {
        private int outsideTicks;
    }
}
