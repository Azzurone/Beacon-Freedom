package dev.azzurone.beaconfreedom;

import dev.azzurone.beaconfreedom.mixin.BeaconBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

import java.util.Map;
import java.util.WeakHashMap;

public final class BeaconRangeChecker {
    private static final int CACHE_TICKS = 5;
    private static final Map<Player, CacheEntry> CACHE = new WeakHashMap<>();

    private BeaconRangeChecker() {}

    public static boolean isInsideActiveBeaconRange(Player player) {
        int tick = player.tickCount;
        CacheEntry cached = CACHE.get(player);
        if (cached != null && tick - cached.tick < CACHE_TICKS) return cached.inside;

        boolean inside = scanLoadedBeacons(player);
        CACHE.put(player, new CacheEntry(tick, inside));
        return inside;
    }

    private static boolean scanLoadedBeacons(Player player) {
        Level level = player.level();
        BlockPos playerPos = player.blockPosition();

        int minChunkX = (playerPos.getX() - 50) >> 4;
        int maxChunkX = (playerPos.getX() + 50) >> 4;
        int minChunkZ = (playerPos.getZ() - 50) >> 4;
        int maxChunkZ = (playerPos.getZ() + 50) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);

                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity beacon)) continue;

                    int levels = ((BeaconBlockEntityAccessor) beacon).beacon_freedom$getLevels();
                    if (levels <= 0) continue;

                    BlockPos beaconPos = beacon.getBlockPos();
                    int radius = 10 + levels * 10;
                    int dx = Math.abs(playerPos.getX() - beaconPos.getX());
                    int dz = Math.abs(playerPos.getZ() - beaconPos.getZ());
                    if (dx <= radius && dz <= radius && player.getY() >= beaconPos.getY()) return true;
                }
            }
        }
        return false;
    }

    private record CacheEntry(int tick, boolean inside) {}
}
