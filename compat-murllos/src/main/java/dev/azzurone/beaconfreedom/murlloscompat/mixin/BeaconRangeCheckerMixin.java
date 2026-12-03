package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import com.murllo.beacon.MurlloBeaconEntityAccess;
import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Adds Murllo beacon coverage to Beacon Freedom without changing either
 * original mod. This mixin can only load when both required mods are present.
 */
@Mixin(value = BeaconRangeChecker.class, remap = false)
public abstract class BeaconRangeCheckerMixin {
    // Murllo's 1.2.7 pyramid scanner supports up to ten layers. Its computed
    // radius is bounded well below this search ceiling.
    private static final int BEACON_FREEDOM_MURRLOS_COMPAT$SEARCH_RADIUS = 128;
    private static final int BEACON_FREEDOM_MURRLOS_COMPAT$CACHE_TICKS = 5;
    private static final Map<Player, CacheEntry> BEACON_FREEDOM_MURRLOS_COMPAT$CACHE =
            new WeakHashMap<>();

    @Inject(
            method = "isInsideActiveBeaconRange",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void beaconFreedomMurllosCompat$includeMurlloBeacons(
            Player player,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValueZ()) return;
        if (beaconFreedomMurllosCompat$insideMurlloBeaconRange(player)) {
            cir.setReturnValue(true);
        }
    }

    private static boolean beaconFreedomMurllosCompat$insideMurlloBeaconRange(Player player) {
        int tick = player.tickCount;
        CacheEntry cached = BEACON_FREEDOM_MURRLOS_COMPAT$CACHE.get(player);
        if (cached != null && tick - cached.tick() < BEACON_FREEDOM_MURRLOS_COMPAT$CACHE_TICKS) {
            return cached.inside();
        }

        boolean inside = beaconFreedomMurllosCompat$scanLoadedBeacons(player);
        BEACON_FREEDOM_MURRLOS_COMPAT$CACHE.put(player, new CacheEntry(tick, inside));
        return inside;
    }

    private static boolean beaconFreedomMurllosCompat$scanLoadedBeacons(Player player) {
        Level level = player.level();
        BlockPos playerPos = player.blockPosition();
        int radius = BEACON_FREEDOM_MURRLOS_COMPAT$SEARCH_RADIUS;

        int minChunkX = (playerPos.getX() - radius) >> 4;
        int maxChunkX = (playerPos.getX() + radius) >> 4;
        int minChunkZ = (playerPos.getZ() - radius) >> 4;
        int maxChunkZ = (playerPos.getZ() + radius) >> 4;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) continue;
                LevelChunk chunk = level.getChunk(chunkX, chunkZ);

                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity beacon)) continue;
                    if (!(beacon instanceof MurlloBeaconEntityAccess murllo)) continue;
                    if (!(beacon instanceof BeaconBlockEntityAccessor accessor)) continue;
                    if (!murllo.murllo$isBeamActive() || accessor.beaconFreedomMurllosCompat$isPaused()) continue;

                    int activeRadius = accessor.beaconFreedomMurllosCompat$getActiveRadius();
                    if (activeRadius <= 0) continue;

                    BlockPos beaconPos = beacon.getBlockPos();
                    int dx = Math.abs(playerPos.getX() - beaconPos.getX());
                    int dz = Math.abs(playerPos.getZ() - beaconPos.getZ());

                    // Match Beacon Freedom's horizontal coverage and height rule,
                    // but use Murllo's own calculated active radius.
                    if (dx <= activeRadius && dz <= activeRadius && player.getY() >= beaconPos.getY()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private record CacheEntry(int tick, boolean inside) {}
}
