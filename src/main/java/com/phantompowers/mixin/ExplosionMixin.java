package com.phantompowers.mixin;

import com.phantompowers.world.TownRepair;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
	@Shadow @Final private Level level;

	@Shadow public abstract List<BlockPos> getToBlow();

	/** Amity Park grows back after explosions too. */
	@Inject(method = "finalizeExplosion", at = @At("HEAD"))
	private void phantom$rememberTown(boolean particles, CallbackInfo ci) {
		if (level.isClientSide) return;
		for (BlockPos pos : getToBlow()) TownRepair.record(level, pos);
	}
}
