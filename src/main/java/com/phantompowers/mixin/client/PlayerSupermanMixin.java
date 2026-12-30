package com.phantompowers.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.client.SupermanFlight;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tilt flying ghosts to lie along their flight path, pivoting around the middle of the body. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerSupermanMixin {
	@Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",
			at = @At("TAIL"))
	private void phantom$superman(AbstractClientPlayer player, PoseStack matrices, float animationProgress, float bodyYaw,
			float tickDelta, CallbackInfo ci) {
		float lean = SupermanFlight.lean(player, tickDelta);
		if (lean <= 0f) return;
		float pitch = player.getViewXRot(tickDelta);
		matrices.translate(0f, 0.9f, 0f);
		matrices.mulPose(Axis.XP.rotationDegrees(lean * (-90f - pitch)));
		matrices.translate(0f, -0.9f, 0f);
	}
}
