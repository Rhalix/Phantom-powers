package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RageWyvernEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class RageWyvernRenderer extends MobRenderer<RageWyvernEntity, RageWyvernModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/rage_wyvern.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/rage_wyvern_glow.png");

	public RageWyvernRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new RageWyvernModel(ctx.bakeLayer(RageWyvernModel.LAYER)), 2.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, RageWyvernEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				int c = e.berserk() ? 0xFFFF7050 : -1;
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(c), com.phantompowers.compat.Col.g(c), com.phantompowers.compat.Col.b(c), com.phantompowers.compat.Col.a(c));
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(RageWyvernEntity e) {
		return TEXTURE;
	}

	@Override
	protected void scale(RageWyvernEntity e, PoseStack matrices, float amount) {
		float s = 2.35f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(RageWyvernEntity e, BlockPos pos) {
		return 15;
	}
}
