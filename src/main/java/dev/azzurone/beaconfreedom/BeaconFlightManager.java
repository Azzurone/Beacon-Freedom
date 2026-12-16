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
        FlightState state = new FlightState(abilities.mayfly, abilities.flying);
        abilities.mayfly = true;
        abilities.flying = false;
        player.onUpdateAbilities();

        ACTIVE_FLIGHTS.put(id, state);
        player.displayClientMessage(Component.literal("Beacon Flight enabled."), true);
    }

    public static void tick(ServerPlayer player) {
        FlightState state = ACTIVE_FLIGHTS.get(player.getUUID());
        if (state == null) return;

        if (!player.isAlive()) {
            ACTIVE_FLIGHTS.remove(player.getUUID());
            return;
        }

        GameType gameType = player.gameMode.getGameModeForPlayer();
        if (gameType != GameType.SURVIVAL) {
            ACTIVE_FLIGHTS.remove(player.getUUID());
            // Do not interfere with vanilla flight when the player changes to Creative/Spectator.
            if (gameType != GameType.CREATIVE && gameType != GameType.SPECTATOR) {
                restoreAbilities(player, state);
            }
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
        FlightState state = ACTIVE_FLIGHTS.remove(player.getUUID());
        if (state != null && player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) {
            restoreAbilities(player, state);
        }
    }

    private static void revoke(ServerPlayer player, String message) {
        FlightState state = ACTIVE_FLIGHTS.remove(player.getUUID());
        if (state != null) {
            restoreAbilities(player, state);
        }

        if (message != null) {
            player.displayClientMessage(Component.literal(message), true);
        }
        // No fall-distance reset or damage immunity: vanilla fall physics apply.
    }

    private static void restoreAbilities(ServerPlayer player, FlightState state) {
        var abilities = player.getAbilities();
        abilities.flying = state.originalFlying;
        abilities.mayfly = state.originalMayfly;
        player.onUpdateAbilities();
    }

    private static final class FlightState {
        private final boolean originalMayfly;
        private final boolean originalFlying;
        private int outsideTicks;

        private FlightState(boolean originalMayfly, boolean originalFlying) {
            this.originalMayfly = originalMayfly;
            this.originalFlying = originalFlying;
        }
    }
}
