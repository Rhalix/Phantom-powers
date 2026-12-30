package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * During a transformation the player is drawn with their old skin, then this paints the new skin over just the
 * part the rings have already swept across, so the change follows the rings.
 */
public class TransitionFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public TransitionFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx) {
		super(ctx);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		LookTransition.T t = LookTransition.get(player);
		if (t == null || player.isInvisible()) return;
		double[] band = LookTransition.band(player, t, tickDelta);
		double cy = LookTransition.camY();
		var tex = LookTransition.texture(player, t.after);
		getParentModel().renderToBuffer(matrices,
				new ClipConsumer(consumers.getBuffer(RenderType.entityTranslucent(tex)), band[0] - cy, band[1] - cy),
				light, LivingEntityRenderer.getOverlayCoords(player, 0f), 1f, 1f, 1f, 1f);
	}
}
