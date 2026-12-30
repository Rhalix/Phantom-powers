package com.phantompowers.mixin;

import com.phantompowers.world.TownRepair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class WorldMixin {
	/** Anything that smashes a block (the Ghostly Wail, ghosts, mobs...) in Amity Park: it grows back. */
	@Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"))
	private void phantom$rememberTown(BlockPos pos, boolean drop, Entity breaker, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
		Level self = (Level) (Object) this;
		if (!self.isClientSide) TownRepair.record(self, pos);
	}

	/** ...and town blocks that grow back don't drop anything (no farming the town). */
	@ModifyVariable(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private boolean phantom$noTownDrops(boolean drop, BlockPos pos) {
		Level self = (Level) (Object) this;
		return drop && (self.isClientSide || !TownRepair.isTownBlock(self, pos));
	}
}
