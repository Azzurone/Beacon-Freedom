package dev.azzurone.beaconfreedom;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Finds a working vanilla beacon without loading additional chunks.
 */
public final class BeaconRangeChecker {
    private static final int CACHE_TICKS = 5;
    private static final int MAX_BEACON_RADIUS = 50;
    private static final Map<Player, CacheEntry> CACHE = new WeakHashMap<>();

    private BeaconRangeChecker() {}

    public static boolean isInsideActiveBeaconRange(Player player) {
        int tick = player.tickCount;

        synchronized (CACHE) {
            CacheEntry cached = CACHE.get(player);
            if (cached != null && tick - cached.tick < CACHE_TICKS) {
                return cached.inside;
            }
        }

        boolean inside = scanLoadedBeacons(player);

        synchronized (CACHE) {
            CACHE.put(player, new CacheEntry(tick, inside));
        }
        return inside;
    }

    private static boolean scanLoadedBeacons(Player player) {
        Level level = player.level();
        AABB playerBounds = player.getBoundingBox();

        // Include the player's full width when selecting candidate chunks.
        int minChunkX = ((int) Math.floor(playerBounds.minX - MAX_BEACON_RADIUS - 1)) >> 4;
        int maxChunkX = ((int) Math.floor(playerBounds.maxX + MAX_BEACON_RADIUS + 1)) >> 4;
        int minChunkZ = ((int) Math.floor(playerBounds.minZ - MAX_BEACON_RADIUS - 1)) >> 4;
        int maxChunkZ = ((int) Math.floor(playerBounds.maxZ + MAX_BEACON_RADIUS + 1)) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                // Do not force-load chunks just to perform this check.
                if (!level.hasChunk(cx, cz)) continue;

                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity beacon)) continue;

                    // The beam list is maintained by vanilla's beacon logic.
                    // An empty list means the beam is currently obstructed/not active.
                    if (beacon.getBeamSections().isEmpty()) continue;

                    BlockPos beaconPos = beacon.getBlockPos();
                    int levels = getPyramidLevels(level, beaconPos);
                    if (levels == 0) continue;

                    int radius = 10 + levels * 10;
                    // Match the vanilla beacon effect volume: expanded sideways and
                    // downward by its radius, then extended upward through the dimension.
                    AABB effectArea = new AABB(beaconPos)
                        .inflate(radius)
                        .expandTowards(0.0, level.getHeight(), 0.0);

                    if (effectArea.intersects(playerBounds)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static int getPyramidLevels(Level level, BlockPos beaconPos) {
        int completeLevels = 0;

        for (int layer = 1; layer <= 4; layer++) {
            int y = beaconPos.getY() - layer;
            boolean complete = true;

            for (int dx = -layer; dx <= layer && complete; dx++) {
                for (int dz = -layer; dz <= layer; dz++) {
                    BlockPos basePos = new BlockPos(
                        beaconPos.getX() + dx,
                        y,
                        beaconPos.getZ() + dz
                    );

                    if (!level.getBlockState(basePos).is(BlockTags.BEACON_BASE_BLOCKS)) {
                        complete = false;
                        break;
                    }
                }
            }

            if (!complete) break;
            completeLevels = layer;
        }

        return completeLevels;
    }

    private record CacheEntry(int tick, boolean inside) {}
}
