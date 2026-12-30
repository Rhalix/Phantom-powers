package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.ThunderGuitarItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The Thunder Guitar, held across the body like a real guitar (neck to the left, body at the right hip). */
public class GuitarFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public GuitarFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx) {
		super(ctx);
	}

	/** The guitar this entity is holding (either hand), or null. */
	public static ItemStack guitarOf(LivingEntity e) {
		ItemStack main = e.getMainHandItem();
		if (main.getItem() instanceof ThunderGuitarItem) return main;
		ItemStack off = e.getOffhandItem();
		if (off.getItem() instanceof ThunderGuitarItem) return off;
		return null;
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		ItemStack stack = guitarOf(player);
		if (stack == null || player.isInvisible()) return;
		matrices.pushPose();
		getParentModel().body.translateAndRotate(matrices);
		// In front of the belly, a little to the right; the neck angles up to the left hand
		matrices.translate(-2.5f / 16f, 9f / 16f, -3.6f / 16f);
		float jiggle = player.swinging ? (float) Math.sin(age * 1.8f) * 2.5f : 0f;
		matrices.mulPose(Axis.ZP.rotationDegrees(250f + jiggle));
		matrices.mulPose(Axis.YP.rotationDegrees(180f));
		matrices.scale(1.15f, 1.15f, 1.15f);
		// Center the guitar's body (not the whole item) on that spot
		matrices.translate(1f / 16f, 4.5f / 16f, 0f);
		Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.NONE, false,
				matrices, consumers, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId());
		matrices.popPose();
	}
}
