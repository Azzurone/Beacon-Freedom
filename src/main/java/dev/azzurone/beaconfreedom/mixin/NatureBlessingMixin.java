package dev.azzurone.beaconfreedom.mixin;

import dev.azzurone.beaconfreedom.BeaconRangeChecker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class NatureBlessingMixin {
    @Unique
    private static final ThreadLocal<Boolean> BEACON_FREEDOM$EXTRA_TICK =
        ThreadLocal.withInitial(() -> false);

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void beacon_freedom$bonusCropTick(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (BEACON_FREEDOM$EXTRA_TICK.get()) return;

        BlockState state = (BlockState) (Object) this;
        if (!state.is(BlockTags.CROPS)) return;

        int bonus = BeaconRangeChecker.getNatureBlessingBonus(level, pos);
        if (bonus <= 0 || random.nextInt(100) >= bonus) return;

        BEACON_FREEDOM$EXTRA_TICK.set(true);
        try {
            state.randomTick(level, pos, random);
        } finally {
            BEACON_FREEDOM$EXTRA_TICK.set(false);
        }
    }
}
