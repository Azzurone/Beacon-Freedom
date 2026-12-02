package dev.azzurone.beaconfreedom;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Checks beacon activation from world blocks rather than BeaconBlockEntity's
 * beamSections/levels fields, which are not reliably populated on the client.
 */
public final class BeaconRangeChecker {
    private static final int CACHE_TICKS = 2;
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

        int minChunkX = ((int) Math.floor(playerBounds.minX - MAX_BEACON_RADIUS - 1)) >> 4;
        int maxChunkX = ((int) Math.floor(playerBounds.maxX + MAX_BEACON_RADIUS + 1)) >> 4;
        int minChunkZ = ((int) Math.floor(playerBounds.minZ - MAX_BEACON_RADIUS - 1)) >> 4;
        int maxChunkZ = ((int) Math.floor(playerBounds.maxZ + MAX_BEACON_RADIUS + 1)) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) continue;

                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity beacon)) continue;

                    BlockPos beaconPos = beacon.getBlockPos();
                    int levels = getPyramidLevels(level, beaconPos);
                    if (levels == 0 || !hasClearBeam(level, beaconPos)) continue;

                    int radius = 10 + levels * 10;

                    // This is the same effect AABB used by vanilla BeaconBlockEntity.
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

    /**
     * Mirrors vanilla's beam obstruction rule. A beam block or a block with
     * light dampening below 15 does not obstruct the beacon; bedrock is exempt.
     * This avoids querying getBeamSections(), which depends on client-side
     * BeaconBlockEntity state that is not synchronized as a reliable range flag.
     */
    private static boolean hasClearBeam(Level level, BlockPos beaconPos) {
        int surfaceY = level.getHeight(
            Heightmap.Types.WORLD_SURFACE,
            beaconPos.getX(),
            beaconPos.getZ()
        );

        for (int y = beaconPos.getY() + 1; y <= surfaceY; y++) {
            BlockPos beamPos = new BlockPos(beaconPos.getX(), y, beaconPos.getZ());
            var state = level.getBlockState(beamPos);

            if (state.getBlock() instanceof BeaconBeamBlock) continue;
            if (state.getLightDampening() >= 15 && !state.is(Blocks.BEDROCK)) {
                return false;
            }
        }

        return true;
    }

    private record CacheEntry(int tick, boolean inside) {}
}
