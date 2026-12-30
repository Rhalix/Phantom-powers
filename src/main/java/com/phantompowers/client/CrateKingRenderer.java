package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.CrateKingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class CrateKingRenderer extends MobRenderer<CrateKingEntity, CrateKingModel> {
	private static final ResourceLocation NORMAL = PhantomMod.id("textures/entity/crate_king.png");
	private static final ResourceLocation EVIL = PhantomMod.id("textures/entity/crate_king_evil.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/crate_king_glow.png");
	private static final ResourceLocation EVIL_GLOW = PhantomMod.id("textures/entity/crate_king_evil_glow.png");

	public CrateKingRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new CrateKingModel(ctx.bakeLayer(CrateKingModel.LAYER)), 0.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, CrateKingEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(e.isEvil() ? EVIL_GLOW : GLOW)),
						0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(CrateKingEntity e) {
		return e.isEvil() ? EVIL : NORMAL;
	}

	@Override
	protected void scale(CrateKingEntity e, PoseStack matrices, float amount) {
		float s = e.isEvil() ? 1.85f : 1.7f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(CrateKingEntity e, BlockPos pos) {
		return 15;
	}
}
