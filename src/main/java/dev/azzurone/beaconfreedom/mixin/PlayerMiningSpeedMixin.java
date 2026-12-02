package dev.azzurone.beaconfreedom.mixin;

import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMiningSpeedMixin {
    /**
     * Follow the working No Air Mining Penalty approach: replace the exact
     * airborne divisor in Player#getDestroySpeed, but only inside beacon range.
     */
    @ModifyConstant(
        method = "getDestroySpeed",
        constant = @Constant(floatValue = 5.0F)
    )
    private float beacon_freedom$removeAirborneDivisor(float originalDivisor) {
        Player player = (Player) (Object) this;
        if (BeaconRangeChecker.isInsideActiveBeaconRange(player)) {
            return 1.0F;
        }
        return originalDivisor;
    }

    /**
     * Underwater penalty is an attribute multiplication, not a constant.
     * Correct the returned speed only while the eye is in water and the player
     * is within a working beacon's effect volume.
     */
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void beacon_freedom$removeSubmergedPenalty(
        BlockState state,
        CallbackInfoReturnable<Float> cir
    ) {
        Player player = (Player) (Object) this;
        if (!player.isEyeInFluid(FluidTags.WATER)
            || !BeaconRangeChecker.isInsideActiveBeaconRange(player)) {
            return;
        }

        float speed = cir.getReturnValueF();
        double submergedMultiplier =
            player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);

        if (speed > 0.0F
            && submergedMultiplier > 0.0
            && submergedMultiplier < 1.0
            && Double.isFinite(submergedMultiplier)) {
            cir.setReturnValue(speed / (float) submergedMultiplier);
        }
    }
}
