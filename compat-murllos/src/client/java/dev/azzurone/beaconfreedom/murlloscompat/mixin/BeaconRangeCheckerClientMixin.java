package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import com.murllo.beacon.client.ClientBeaconBeams;
import com.murllo.beacon.network.SyncBeaconBeamsPayload.BeamEntry;
import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import dev.azzurone.beaconfreedom.murlloscompat.BeaconRangeMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@Mixin(value = BeaconRangeChecker.class, remap = false)
public abstract class BeaconRangeCheckerClientMixin {
    private static final int CACHE_TICKS = 5;
    private static final Map<Player, CacheEntry> CACHE = new WeakHashMap<>();

    @Inject(method = "isInsideActiveBeaconRange", at = @At("RETURN"), cancellable = true, remap = false)
    private static void beaconFreedomMurllosCompat$checkClientBeams(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !(player.level() instanceof ClientLevel clientLevel)) return;
        int tick = player.tickCount;
        CacheEntry cached = CACHE.get(player);
        if (cached != null && tick >= cached.tick() && tick - cached.tick() < CACHE_TICKS) {
            if (cached.inside()) cir.setReturnValue(true);
            return;
        }
        boolean inside = false;
        List<BeamEntry> beams = ClientBeaconBeams.getBeamsFor(clientLevel);
        BlockPos playerPos = player.blockPosition();
        for (BeamEntry beam : beams) {
            if (beam.paused() || beam.radius() <= 0) continue;
            if (BeaconRangeMath.isWithinRange(
                    player, playerPos, beam.pos(), beam.radius())) {
                inside = true;
                break;
            }
        }
        CACHE.put(player, new CacheEntry(tick, inside));
        if (inside) cir.setReturnValue(true);
    }

    private record CacheEntry(int tick, boolean inside) {}
}
