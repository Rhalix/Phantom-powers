package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.SkimmerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class SkimmerRenderer extends EntityRenderer<SkimmerEntity> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/ecto_skimmer.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/ecto_skimmer_glow.png");
	private final SkimmerModel model;

	public SkimmerRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.model = new SkimmerModel(ctx.bakeLayer(SkimmerModel.LAYER));
		this.shadowRadius = 1.4f;
	}

	@Override
	public void render(SkimmerEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		matrices.pushPose();
		float power = e.enginePower(tickDelta);
		float bob = Mth.sin((e.tickCount + tickDelta) * 0.12f) * 0.05f * power;
		matrices.translate(0.0, bob + 0.12 * power, 0.0);
		float y = Mth.rotLerp(tickDelta, e.yRotO, e.getYRot());
		float p = Mth.lerp(tickDelta, e.xRotO, e.getXRot());
		matrices.mulPose(Axis.YP.rotationDegrees(180f - y));
		matrices.mulPose(Axis.XP.rotationDegrees(-p));
		matrices.mulPose(Axis.ZP.rotationDegrees(e.roll(tickDelta)));
		matrices.scale(-1f, -1f, 1f);
		matrices.translate(0.0, -1.501, 0.0);
		Entity pilot = e.getFirstPassenger();
		model.pose(e, tickDelta, pilot != null ? pilot.getViewXRot(tickDelta) * Mth.DEG_TO_RAD : 0f);
		int color = e.phasing() ? 0x80FFFFFF : 0xFFFFFFFF;
		model.renderToBuffer(matrices, consumers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(color), com.phantompowers.compat.Col.g(color), com.phantompowers.compat.Col.b(color), com.phantompowers.compat.Col.a(color));
		int glow = (int) (0x60 + 0x9F * Math.max(0.25f, power));
		int glowColor = (glow << 24) | (glow << 16) | (glow << 8) | glow;
		model.renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), light, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(glowColor), com.phantompowers.compat.Col.g(glowColor), com.phantompowers.compat.Col.b(glowColor), com.phantompowers.compat.Col.a(glowColor));
		matrices.popPose();
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(SkimmerEntity entity) {
		return TEXTURE;
	}
}
