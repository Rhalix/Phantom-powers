package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RevEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class RevRenderer extends MobRenderer<RevEntity, RevModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/rev.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/rev_glow.png");

	public RevRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new RevModel(ctx.bakeLayer(RevModel.LAYER)), 1.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, RevEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(RevEntity e) {
		return TEXTURE;
	}

	@Override
	protected void scale(RevEntity e, PoseStack matrices, float amount) {
		float s = 1.15f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(RevEntity e, BlockPos pos) {
		return Math.max(8, super.getBlockLightLevel(e, pos));
	}
}
