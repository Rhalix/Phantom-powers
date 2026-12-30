package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.GliderEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GliderRenderer extends EntityRenderer<GliderEntity> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/hover_glider.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/hover_glider_glow.png");
	private final GliderModel model;

	public GliderRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.model = new GliderModel(ctx.bakeLayer(GliderModel.LAYER));
		this.shadowRadius = 0.6f;
	}

	@Override
	public void render(GliderEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		matrices.pushPose();
		matrices.translate(0.0, 0.18 + entity.bob(tickDelta), 0.0);
		float y = Mth.rotLerp(tickDelta, entity.yRotO, entity.getYRot());
		float p = Mth.lerp(tickDelta, entity.xRotO, entity.getXRot());
		matrices.mulPose(Axis.YP.rotationDegrees(180f - y));
		matrices.mulPose(Axis.XP.rotationDegrees(-p));
		matrices.scale(-1f, -1f, 1f);
		matrices.translate(0.0, -1.5, 0.0);
		ResourceLocation tex = entity.paint() >= 0 ? PaintTextures.painted(TEXTURE, entity.paint()) : TEXTURE;
		model.renderToBuffer(matrices, consumers.getBuffer(model.renderType(tex)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		model.renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		matrices.popPose();
		super.render(entity, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(GliderEntity entity) {
		return TEXTURE;
	}
}
