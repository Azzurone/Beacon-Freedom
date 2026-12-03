package dev.azzurone.beaconfreedom.murlloscompat.mixin;

import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses the active radius and pause flag added to BeaconBlockEntity
 * by Murllo's Beacons 1.2.7.
 */
@Mixin(value = BeaconBlockEntity.class, priority = 1100)
public interface BeaconBlockEntityAccessor {
    @Accessor(value = "murllo$activeRadius", remap = false)
    int beaconFreedomMurllosCompat$getActiveRadius();

    @Accessor(value = "murllo$paused", remap = false)
    boolean beaconFreedomMurllosCompat$isPaused();
}
