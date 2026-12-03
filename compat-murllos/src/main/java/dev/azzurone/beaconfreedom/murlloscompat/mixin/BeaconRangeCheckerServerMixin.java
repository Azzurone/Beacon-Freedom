package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import dev.azzurone.beaconfreedom.murlloscompat.BeaconRangeMath;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

@Mixin(targets = "dev.azzurone.beaconfreedom.BeaconRangeChecker", remap = false)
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
        try {
            Class<?> dataClass = Class.forName("com.murllo.beacon.BeaconRegionData");
            Method get = dataClass.getMethod("get", ServerLevel.class);
            Object data = get.invoke(null, serverLevel);
            Map<BlockPos, ?> entries = ((BeaconRegionDataAccessor) data).beaconFreedomMurllosCompat$getEntries();
            BlockPos playerPos = player.blockPosition();
            for (Object entry : entries.values()) {
                Class<?> type = entry.getClass();
                boolean paused = (boolean) type.getMethod("paused").invoke(entry);
                int radius = (int) type.getMethod("radius").invoke(entry);
                BlockPos pos = (BlockPos) type.getMethod("pos").invoke(entry);
                if (!paused && radius > 0 && BeaconRangeMath.isWithinRange(player, playerPos, pos, radius)) {
                    inside = true;
                    break;
                }
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // Murllo's Beacons is optional; a missing or changed API must not break the base mod.
        }
        CACHE.put(player, new CacheEntry(tick, inside));
        if (inside) cir.setReturnValue(true);
    }

    private record CacheEntry(int tick, boolean inside) {}
}
