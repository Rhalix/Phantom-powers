package com.phantompowers.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.ThunderGuitarItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Players wear the Thunder Guitar across their body (GuitarFeature), so don't also draw it stuck in their hand. */
@Mixin(ItemInHandLayer.class)
public abstract class HeldItemFeatureRendererMixin {
	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void phantom$skipGuitar(LivingEntity entity, ItemStack stack, ItemDisplayContext mode, HumanoidArm arm,
			PoseStack matrices, MultiBufferSource consumers, int light, CallbackInfo ci) {
		if (entity instanceof Player && stack.getItem() instanceof ThunderGuitarItem) ci.cancel();
		if (com.phantompowers.client.SuitVision.isInvisibleGhost(entity)) ci.cancel();
	}
}
