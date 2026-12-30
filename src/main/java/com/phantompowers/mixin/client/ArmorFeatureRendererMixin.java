package com.phantompowers.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.client.GhostTail;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No floating boots or leggings when a ghost's legs have turned into a tail, and no armor at all on an invisible ghost. */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorFeatureRendererMixin {
	@Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
	private void phantom$tailNoLegArmor(PoseStack matrices, MultiBufferSource consumers, LivingEntity entity, EquipmentSlot slot,
			int light, HumanoidModel<?> model, CallbackInfo ci) {
		if ((slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET) && GhostTail.isTailed(entity)) ci.cancel();
		// Invisible ghosts don't leave their armor floating in the air (not even for themselves)
		if (com.phantompowers.client.SuitVision.isInvisibleGhost(entity)) ci.cancel();
	}
}
