package com.phantompowers.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ghost form (white suit, white hair, red eyes) and the Ghost Hunter Suit replace your skin while active. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerEntityRendererMixin {
	@Unique
	private static AbstractClientPlayer phantom$armPlayer;

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;",
			at = @At("HEAD"), cancellable = true)
	private void phantom$skin(AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation> cir) {
		// Mid-transformation: the base body keeps the old look (the new one is painted on as the rings pass)
		com.phantompowers.client.LookTransition.T t = com.phantompowers.client.LookTransition.get(player);
		if (t != null) {
			cir.setReturnValue(com.phantompowers.client.LookTransition.texture(player, t.before));
			return;
		}
		ResourceLocation skin = GhostFlags.clientSkinOverride(player);
		if (skin != null) {
			cir.setReturnValue(skin);
			return;
		}
		// Ghost form: same skin, but white hair and red eyes
		if (!GhostFlags.CLIENT_GHOSTS.isEmpty() && GhostFlags.CLIENT_GHOSTS.contains(player.getUUID())) {
			ResourceLocation ghost = com.phantompowers.client.GhostSkins.skin(player.getSkinTextureLocation());
			if (ghost != null) cir.setReturnValue(ghost);
		}
	}

	@Inject(method = "renderHand", at = @At("HEAD"))
	private void phantom$captureArm(PoseStack matrices, MultiBufferSource consumers, int light,
			AbstractClientPlayer player, ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
		phantom$armPlayer = player;
	}

	@ModifyArg(method = "renderHand", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/RenderType;entitySolid(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
	private ResourceLocation phantom$armSkin(ResourceLocation original) {
		ResourceLocation skin = phantom$armPlayer == null ? null : GhostFlags.clientSkinOverride(phantom$armPlayer);
		return skin != null ? skin : original;
	}

	@ModifyArg(method = "renderHand", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/RenderType;entityTranslucent(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
	private ResourceLocation phantom$sleeveSkin(ResourceLocation original) {
		ResourceLocation skin = phantom$armPlayer == null ? null : GhostFlags.clientSkinOverride(phantom$armPlayer);
		return skin != null ? skin : original;
	}

	/** Ecto Fists glow on your own first-person arm too. */
	@Inject(method = "renderHand", at = @At("TAIL"))
	private void phantom$fistGlow(PoseStack matrices, MultiBufferSource consumers, int light,
			AbstractClientPlayer player, ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
		if (!com.phantompowers.client.FistGlowFeature.active(player)) return;
		arm.render(matrices, consumers.getBuffer(net.minecraft.client.renderer.RenderType.eyes(com.phantompowers.client.FistGlowFeature.TEXTURE)),
				0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(com.phantompowers.client.FistGlowFeature.pulse(0f)), com.phantompowers.compat.Col.g(com.phantompowers.client.FistGlowFeature.pulse(0f)), com.phantompowers.compat.Col.b(com.phantompowers.client.FistGlowFeature.pulse(0f)), com.phantompowers.compat.Col.a(com.phantompowers.client.FistGlowFeature.pulse(0f)));
	}
}
