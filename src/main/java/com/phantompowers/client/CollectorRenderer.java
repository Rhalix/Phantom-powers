package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.CollectorEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** The Collector, and his Upgraded look (armour, shoulder launcher, glowing tablet) in stage two. */
public class CollectorRenderer extends MobRenderer<CollectorEntity, CollectorModel> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/collector.png");
	private static final ResourceLocation UPGRADED = PhantomMod.id("textures/entity/collector_upgraded.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/collector_glow.png");
	private static final ResourceLocation UPGRADED_GLOW = PhantomMod.id("textures/entity/collector_upgraded_glow.png");

	private final CollectorModel armored, green;

	public CollectorRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new CollectorModel(ctx.bakeLayer(CollectorModel.LAYER)), 0.6f);
		this.armored = this.model;
		this.green = new CollectorModel(CollectorGreenModelData.getTexturedModelData().bakeRoot());
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, CollectorEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(e.upgraded() ? UPGRADED_GLOW : GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public void render(CollectorEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		this.model = SluckerModels.model(e, armored, green);
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(CollectorEntity e) {
		return SluckerModels.texture(e, TEXTURE, UPGRADED);
	}

	@Override
	protected void scale(CollectorEntity e, PoseStack matrices, float amount) {
		float s = e.upgraded() ? 1.15f : 1.05f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(CollectorEntity e, BlockPos pos) {
		return 15;
	}
}
