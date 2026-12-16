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
 * Shared beacon-range detection for Beacon Freedom features.
 * The existing mining feature uses any active pyramid level; Beacon Flight
 * deliberately requires all four complete layers.
 */
public final class BeaconRangeChecker {
    private static final int CACHE_TICKS = 2;
    private static final int MAX_BEACON_RADIUS = 50;
    private static final Map<Player, CacheEntry> MINING_CACHE = new WeakHashMap<>();
    private static final Map<Player, CacheEntry> FLIGHT_CACHE = new WeakHashMap<>();

    private BeaconRangeChecker() {}

    public static boolean isInsideActiveBeaconRange(Player player) {
        return cachedScan(player, MINING_CACHE, false);
    }

    public static boolean isInsideMaxedActiveBeaconRange(Player player) {
        return cachedScan(player, FLIGHT_CACHE, true);
    }

    private static boolean cachedScan(Player player, Map<Player, CacheEntry> cache, boolean maxedOnly) {
        int tick = player.tickCount;

        synchronized (cache) {
            CacheEntry cached = cache.get(player);
            if (cached != null && tick - cached.tick < CACHE_TICKS) {
                return cached.inside;
            }
        }

        boolean inside = scanLoadedBeacons(player, maxedOnly);

        synchronized (cache) {
            cache.put(player, new CacheEntry(tick, inside));
        }
        return inside;
    }

    private static boolean scanLoadedBeacons(Player player, boolean maxedOnly) {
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
                    if (!(blockEntity instanceof BeaconBlockEntity)) continue;

                    BlockPos beaconPos = blockEntity.getBlockPos();
                    int levels = getPyramidLevels(level, beaconPos);
                    if (levels == 0 || (maxedOnly && levels != 4) || !hasClearBeam(level, beaconPos)) {
                        continue;
                    }

                    int radius = 10 + levels * 10;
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


    /**
     * Returns the strongest Nature's Blessing bonus covering a crop position.
     * The crop area, not the player, must be inside the beacon's range.
     */
    public static int getNatureBlessingBonus(Level level, BlockPos cropPos) {
        if (!NatureBlessingConfig.enabled) return 0;
        int bestBonus = 0;
        int minChunkX = (cropPos.getX() - MAX_BEACON_RADIUS - 1) >> 4;
        int maxChunkX = (cropPos.getX() + MAX_BEACON_RADIUS + 1) >> 4;
        int minChunkZ = (cropPos.getZ() - MAX_BEACON_RADIUS - 1) >> 4;
        int maxChunkZ = (cropPos.getZ() + MAX_BEACON_RADIUS + 1) >> 4;
        AABB cropBounds = new AABB(cropPos);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity)) continue;
                    BlockPos beaconPos = blockEntity.getBlockPos();
                    int stage = getPyramidLevels(level, beaconPos);
                    if (stage == 0 || !hasClearBeam(level, beaconPos)) continue;

                    int radius = 10 + stage * 10;
                    AABB range = new AABB(beaconPos).inflate(radius)
                        .expandTowards(0.0, level.getHeight(), 0.0);
                    if (range.intersects(cropBounds)) {
                        bestBonus = Math.max(bestBonus, NatureBlessingConfig.bonusForStage(stage));
                    }
                }
            }
        }
        return bestBonus;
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
