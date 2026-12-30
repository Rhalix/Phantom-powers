package com.phantompowers.mixin;

import com.phantompowers.HunterSuit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The Ghost Hunter Suit soaks up damage (see HunterSuit.reduceDamage). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	/** A raised Ecto Shield stops the hit completely. */
	@org.spongepowered.asm.mixin.injection.Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
	private void phantom$ectoShield(DamageSource source, float amount, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof ServerPlayer p && (com.phantompowers.GhostPowers.shieldBlocks(p, source, amount)
				|| com.phantompowers.DarkPowers.absorbs(p, source, amount))) cir.setReturnValue(false);
	}

	@ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float phantom$suitProtection(float amount, DamageSource source, float originalAmount) {
		if ((Object) this instanceof ServerPlayer p) return HunterSuit.reduceDamage(p, source, amount);
		return amount;
	}
}
