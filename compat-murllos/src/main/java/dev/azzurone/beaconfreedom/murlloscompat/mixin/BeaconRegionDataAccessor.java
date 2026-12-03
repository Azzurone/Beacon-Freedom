package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import com.murllo.beacon.BeaconRegionData;
import com.murllo.beacon.BeaconRegionData.ActiveBeaconEntry;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;

@Mixin(value = BeaconRegionData.class, remap = false)
public interface BeaconRegionDataAccessor {
    @Accessor(value = "entries", remap = false)
    Map<BlockPos, ActiveBeaconEntry> beaconFreedomMurllosCompat$getEntries();
}
