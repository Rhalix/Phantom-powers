package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.VoltageEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class VoltageRenderer extends MobRenderer<VoltageEntity, VoltageModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/voltage.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/voltage_glow.png");
	private static final ResourceLocation ENCORE_GLOW = PhantomMod.id("textures/entity/voltage_encore_glow.png");

	public VoltageRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new VoltageModel(ctx.bakeLayer(VoltageModel.LAYER)), 0.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, VoltageEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				// Her hair crackles: flicker the glow
				boolean flash = e.isEncore() ? ((int) age % 3 != 0) : ((int) (age / 2) % 7 != 0);
				if (!flash) return;
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(e.isEncore() ? ENCORE_GLOW : GLOW)),
						0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(VoltageEntity e) {
		return TEXTURE;
	}

	@Override
	protected void scale(VoltageEntity e, PoseStack matrices, float amount) {
		float s = e.isEncore() ? 1.5f : 1.42f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(VoltageEntity e, BlockPos pos) {
		return 15;
	}
}
