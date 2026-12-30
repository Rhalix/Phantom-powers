package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RoxyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class RoxyRenderer extends MobRenderer<RoxyEntity, RoxyModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/roxy.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/roxy_glow.png");

	public RoxyRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new RoxyModel(ctx.bakeLayer(RoxyModel.LAYER)), 0.5f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, RoxyEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(RoxyEntity e) {
		return TEXTURE;
	}

	@Override
	protected void scale(RoxyEntity e, PoseStack matrices, float amount) {
		float s = 1.0f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(RoxyEntity e, BlockPos pos) {
		return 15;
	}
}
