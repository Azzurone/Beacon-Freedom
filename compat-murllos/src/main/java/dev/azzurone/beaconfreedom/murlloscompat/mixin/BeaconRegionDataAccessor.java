package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;

@Mixin(targets = "com.murllo.beacon.BeaconRegionData", remap = false)
public interface BeaconRegionDataAccessor {
    @Accessor(value = "entries", remap = false)
    Map<BlockPos, ?> beaconFreedomMurllosCompat$getEntries();
}
