package com.phantompowers.mixin;

import com.phantompowers.GhostFlags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobEntityMixin {

	/** Hostile mobs can't target a ghost who is hiding inside a possessed body, or the body itself. */
	@Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
	private void phantom$ignorePossessed(LivingEntity target, CallbackInfo ci) {
		if (target == null || !((Object) this instanceof Enemy)) return;
		if (target.level().isClientSide) return;
		if (GhostFlags.POSSESSORS.isEmpty() && GhostFlags.HOSTS.isEmpty()) return;
		if (GhostFlags.POSSESSORS.contains(target.getUUID()) || GhostFlags.HOSTS.contains(target.getUUID())) ci.cancel();
	}
}
