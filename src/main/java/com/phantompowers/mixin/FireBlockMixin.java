package com.phantompowers.mixin;

import com.phantompowers.world.TownRepair;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
	/** Burnt-down bits of Amity Park grow back. */
	@Inject(method = "tryCatchFire", at = @At("HEAD"), remap = false)
	private void phantom$rememberTown(Level world, BlockPos pos, int spreadFactor, RandomSource random, int currentAge, net.minecraft.core.Direction face, CallbackInfo ci) {
		if (!world.isClientSide && !world.getBlockState(pos).isAir()) TownRepair.record(world, pos);
	}
}
