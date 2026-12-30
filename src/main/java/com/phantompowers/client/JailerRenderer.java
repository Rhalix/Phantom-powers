package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.GhostJailerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class JailerRenderer extends MobRenderer<GhostJailerEntity, JailerModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/ghost_jailer.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/ghost_jailer_glow.png");

	public JailerRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new JailerModel(ctx.bakeLayer(JailerModel.LAYER)), 0.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, GhostJailerEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)),
						0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(GhostJailerEntity e) {
		return TEXTURE;
	}

	@Override
	protected void scale(GhostJailerEntity e, PoseStack matrices, float amount) {
		float s = 1.95f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(GhostJailerEntity e, BlockPos pos) {
		return 15;
	}
}
