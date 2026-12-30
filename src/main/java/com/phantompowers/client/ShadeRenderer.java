package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.ShadeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class ShadeRenderer extends MobRenderer<ShadeEntity, ShadeModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/shade.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/shade_glow.png");

	public ShadeRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new ShadeModel(ctx.bakeLayer(ShadeModel.LAYER)), 0.0f);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, ShadeEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(ShadeEntity e) {
		return TEXTURE;
	}

	@Override
	protected void scale(ShadeEntity e, PoseStack matrices, float amount) {
		float s = e.isClone() ? 1.05f : e.isBoss() ? 1.5f : 1.3f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(ShadeEntity e, BlockPos pos) {
		return super.getBlockLightLevel(e, pos);
	}
}
