package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import com.murllo.beacon.BeaconRegionData;
import com.murllo.beacon.BeaconRegionData.ActiveBeaconEntry;
import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Map;
import java.util.WeakHashMap;

@Mixin(value = BeaconRangeChecker.class, remap = false)
public abstract class BeaconRangeCheckerServerMixin {
    private static final int CACHE_TICKS = 5;
    private static final Map<Player, CacheEntry> CACHE = new WeakHashMap<>();

    @Inject(method = "isInsideActiveBeaconRange", at = @At("RETURN"), cancellable = true, remap = false)
    private static void beaconFreedomMurllosCompat$checkServerBeacons(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !(player.level() instanceof ServerLevel serverLevel)) return;
        int tick = player.tickCount;
        CacheEntry cached = CACHE.get(player);
        if (cached != null && tick >= cached.tick() && tick - cached.tick() < CACHE_TICKS) {
            if (cached.inside()) cir.setReturnValue(true);
            return;
        }
        boolean inside = false;
        Map<BlockPos, ActiveBeaconEntry> entries =
                ((BeaconRegionDataAccessor) (Object) BeaconRegionData.get(serverLevel))
                        .beaconFreedomMurllosCompat$getEntries();
        BlockPos playerPos = player.blockPosition();
        for (ActiveBeaconEntry entry : entries.values()) {
            if (entry.paused() || entry.radius() <= 0) continue;
            if (beaconFreedomMurllosCompat$withinRange(player, playerPos, entry.pos(), entry.radius())) {
                inside = true;
                break;
            }
        }
        CACHE.put(player, new CacheEntry(tick, inside));
        if (inside) cir.setReturnValue(true);
    }

    static boolean beaconFreedomMurllosCompat$withinRange(Player player, BlockPos playerPos, BlockPos beaconPos, int radius) {
        if (player.getY() < beaconPos.getY()) return false;
        long dx = (long) playerPos.getX() - beaconPos.getX();
        long dz = (long) playerPos.getZ() - beaconPos.getZ();
        long r = radius;
        return dx * dx + dz * dz <= r * r;
    }

    private record CacheEntry(int tick, boolean inside) {}
}
