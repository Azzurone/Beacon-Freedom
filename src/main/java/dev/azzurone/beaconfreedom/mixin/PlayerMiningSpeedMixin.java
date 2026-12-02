package dev.azzurone.beaconfreedom.mixin;

import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMiningSpeedMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void beacon_freedom$removeMovementMiningPenalties(
        BlockState state,
        CallbackInfoReturnable<Float> cir
    ) {
        Player player = (Player) (Object) this;
        float speed = cir.getReturnValueF();

        if (speed <= 0.0F || !BeaconRangeChecker.isInsideActiveBeaconRange(player)) {
            return;
        }

        // Vanilla applies the airborne penalty as a final division by 5.
        // Reverse only that final penalty; retain the other mining modifiers.
        if (!player.onGround()) {
            speed *= 5.0F;
        }

        // Vanilla's submerged mining-speed attribute is normally 0.2.
        // Aqua Affinity raises it to 1.0, so it needs no correction.
        // Dividing by the current value removes the underwater multiplier
        // while retaining the rest of getDestroySpeed's calculation.
        if (player.isEyeInFluid(FluidTags.WATER)) {
            double submergedMultiplier =
                player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);

            if (submergedMultiplier > 0.0
                && submergedMultiplier < 1.0
                && Double.isFinite(submergedMultiplier)) {
                speed /= (float) submergedMultiplier;
            }
        }

        cir.setReturnValue(speed);
    }
}
