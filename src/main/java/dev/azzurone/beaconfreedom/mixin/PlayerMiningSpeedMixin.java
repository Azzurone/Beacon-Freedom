package dev.azzurone.beaconfreedom.mixin;

import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class PlayerMiningSpeedMixin {
    /**
     * Replace the airborne divisor only while the player is inside an active
     * beacon's effect volume.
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
     * In 26.3, Player#getDestroySpeed reads the submerged multiplier through
     * AttributeInstance#getValue(), not Player#getAttributeValue(). Redirect
     * that exact read and substitute 1.0 only underwater inside beacon range.
     */
    @Redirect(
        method = "getDestroySpeed",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;getValue()D"
        )
    )
    private double beacon_freedom$removeSubmergedPenalty(AttributeInstance attributeInstance) {
        Player player = (Player) (Object) this;
        if (player.isEyeInFluid(FluidTags.WATER)
            && BeaconRangeChecker.isInsideActiveBeaconRange(player)) {
            return 1.0D;
        }
        return attributeInstance.getValue();
    }
}
