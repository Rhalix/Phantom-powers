package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.GhostBikeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Rev's black sport bike, now yours to ride (uses the bike half of Rev's model). */
public class GhostBikeRenderer extends EntityRenderer<GhostBikeEntity> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/rev.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/rev_glow.png");
	private final RevModel model;

	public GhostBikeRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.model = new RevModel(ctx.bakeLayer(RevModel.LAYER));
		this.shadowRadius = 0.7f;
	}

	@Override
	public void render(GhostBikeEntity e, float yaw, float tickDelta, PoseStack ms, MultiBufferSource consumers, int light) {
		ms.pushPose();
		float y = Mth.rotLerp(tickDelta, e.yRotO, e.getYRot());
		ms.mulPose(Axis.YP.rotationDegrees(180f - y));
		ms.scale(-1f, -1f, 1f);
		ms.scale(1.15f, 1.15f, 1.15f);
		ms.translate(0.0, -1.501, 0.0);
		boolean moving = e.getDeltaMovement().horizontalDistanceSqr() > 0.001;
		model.poseBikeOnly(e.wheelRoll(tickDelta), e.tickCount + tickDelta, moving);
		model.renderToBuffer(ms, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		model.renderToBuffer(ms, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		ms.popPose();
		super.render(e, yaw, tickDelta, ms, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(GhostBikeEntity entity) {
		return TEXTURE;
	}
}
