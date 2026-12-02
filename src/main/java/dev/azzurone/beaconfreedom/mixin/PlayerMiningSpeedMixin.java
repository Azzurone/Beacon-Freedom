package dev.azzurone.beaconfreedom.mixin;

import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMiningSpeedMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void beacon_freedom$removeMovementMiningPenalty(
            BlockState state, CallbackInfoReturnable<Float> cir) {

        Player player = (Player) (Object) this;
        if (cir.getReturnValueF() <= 0.0F) return;
        if (!BeaconRangeChecker.isInsideActiveBeaconRange(player)) return;

        float multiplier = 1.0F;
        if (!player.onGround()) multiplier *= 5.0F;

        // Aqua Affinity in 26.3 contributes to submerged_mining_speed.
        boolean hasAquaAffinity = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED) > 0.2;
        if (player.isEyeInFluid(FluidTags.WATER) && !hasAquaAffinity) multiplier *= 5.0F;

        if (multiplier > 1.0F) cir.setReturnValue(cir.getReturnValueF() * multiplier);
    }
}
