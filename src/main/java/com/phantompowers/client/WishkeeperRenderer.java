package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.WishkeeperEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class WishkeeperRenderer extends MobRenderer<WishkeeperEntity, WishkeeperModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/wishkeeper.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/wishkeeper_glow.png");
	private static final ResourceLocation STORM = PhantomMod.id("textures/entity/wishkeeper_storm.png");
	private static final ResourceLocation STORM_GLOW = PhantomMod.id("textures/entity/wishkeeper_storm_glow.png");

	public WishkeeperRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new WishkeeperModel(ctx.bakeLayer(WishkeeperModel.LAYER)), 0.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, WishkeeperEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(e.isStorm() ? STORM_GLOW : GLOW)),
						0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(WishkeeperEntity e) {
		return e.isStorm() ? STORM : TEXTURE;
	}

	@Override
	protected void scale(WishkeeperEntity e, PoseStack matrices, float amount) {
		float s = e.isStorm() ? 1.55f : 1.45f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(WishkeeperEntity e, BlockPos pos) {
		return 15;
	}
}
