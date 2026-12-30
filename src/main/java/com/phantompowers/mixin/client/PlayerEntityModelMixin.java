package com.phantompowers.mixin.client;

import com.phantompowers.client.GhostTail;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flying ghosts swap their legs for a ghost tail. */
@Mixin(PlayerModel.class)
public abstract class PlayerEntityModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void phantom$hideLegs(LivingEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, CallbackInfo ci) {
		if (!GhostTail.isTailed(entity)) return;
		PlayerModel<?> self = (PlayerModel<?>) (Object) this;
		self.rightLeg.visible = false;
		self.leftLeg.visible = false;
		self.rightPants.visible = false;
		self.leftPants.visible = false;
	}
}
