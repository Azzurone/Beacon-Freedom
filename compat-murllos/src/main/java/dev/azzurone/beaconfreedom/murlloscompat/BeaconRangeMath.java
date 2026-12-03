package dev.azzurone.beaconfreedom.murlloscompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public final class BeaconRangeMath {
    private BeaconRangeMath() {}

    public static boolean isWithinRange(Player player, BlockPos playerPos, BlockPos beaconPos, int radius) {
        if (radius <= 0) return false;

        // Murllo's beacon radius is horizontal. Do not restrict coverage by
        // player height: airborne and underwater players below the beacon
        // should receive the same horizontal-radius coverage.
        long dx = (long) playerPos.getX() - beaconPos.getX();
        long dz = (long) playerPos.getZ() - beaconPos.getZ();
        long r = radius;
        return dx * dx + dz * dz <= r * r;
    }
}
