package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.PhantomMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Ecto acne: real little 3D zits (glowing green, with pale tips) bulging out of your face, throbbing gently. */
public class AcneFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("ecto_acne"), "main");
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/ecto_acne_3d.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/ecto_acne_3d_glow.png");
	private static final int COUNT = 20;
	private final ModelPart root;
	private final ModelPart[] zits = new ModelPart[COUNT];

	public AcneFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx, ModelPart root) {
		super(ctx);
		this.root = root;
		for (int i = 0; i < COUNT; i++) zits[i] = root.getChild("zit" + i);
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		r.addOrReplaceChild("zit0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(-3.00f, -6.50f, -4.15f));
		r.addOrReplaceChild("zit1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.55f, -0.55f, -0.55f, 1.10f, 1.10f, 1.10f).texOffs(8, 0).addBox(-0.25f, -0.25f, -0.50f, 0.50f, 0.50f, 0.50f), PartPose.offset(2.50f, -7.00f, -4.15f));
		r.addOrReplaceChild("zit2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(0.50f, -6.00f, -4.15f));
		r.addOrReplaceChild("zit3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.65f, -0.65f, -0.65f, 1.30f, 1.30f, 1.30f).texOffs(8, 0).addBox(-0.29f, -0.29f, -0.54f, 0.59f, 0.59f, 0.59f), PartPose.offset(-1.50f, -7.20f, -4.15f));
		r.addOrReplaceChild("zit4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.55f, -0.55f, -0.55f, 1.10f, 1.10f, 1.10f).texOffs(8, 0).addBox(-0.25f, -0.25f, -0.50f, 0.50f, 0.50f, 0.50f), PartPose.offset(3.00f, -2.50f, -4.15f));
		r.addOrReplaceChild("zit5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.55f, -0.55f, -0.55f, 1.10f, 1.10f, 1.10f).texOffs(8, 0).addBox(-0.25f, -0.25f, -0.50f, 0.50f, 0.50f, 0.50f), PartPose.offset(-3.20f, -2.00f, -4.15f));
		r.addOrReplaceChild("zit6", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(-2.20f, -1.20f, -4.15f));
		r.addOrReplaceChild("zit7", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(1.80f, -1.50f, -4.15f));
		r.addOrReplaceChild("zit8", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(0.00f, -3.00f, -4.15f));
		r.addOrReplaceChild("zit9", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(3.30f, -4.60f, -4.15f));
		r.addOrReplaceChild("zit10", CubeListBuilder.create().texOffs(0, 0).addBox(-0.55f, -0.55f, -0.55f, 1.10f, 1.10f, 1.10f).texOffs(8, 0).addBox(-0.25f, -0.25f, -0.50f, 0.50f, 0.50f, 0.50f), PartPose.offset(-3.40f, -4.80f, -4.15f));
		r.addOrReplaceChild("zit11", CubeListBuilder.create().texOffs(0, 0).addBox(-0.65f, -0.65f, -0.65f, 1.30f, 1.30f, 1.30f).texOffs(8, 0).addBox(-0.29f, -0.29f, -0.54f, 0.59f, 0.59f, 0.59f), PartPose.offset(1.00f, -0.60f, -4.15f));
		r.addOrReplaceChild("zit12", CubeListBuilder.create().texOffs(0, 0).addBox(-0.55f, -0.55f, -0.55f, 1.10f, 1.10f, 1.10f).texOffs(8, 0).addBox(-0.25f, -0.25f, -0.50f, 0.50f, 0.50f, 0.50f), PartPose.offset(-0.80f, -0.40f, -4.15f));
		r.addOrReplaceChild("zit13", CubeListBuilder.create().texOffs(0, 0).addBox(-0.45f, -0.45f, -0.45f, 0.90f, 0.90f, 0.90f).texOffs(8, 0).addBox(-0.20f, -0.20f, -0.45f, 0.41f, 0.41f, 0.41f), PartPose.offset(2.60f, -5.60f, -4.15f));
		r.addOrReplaceChild("zit14", CubeListBuilder.create().texOffs(0, 0).addBox(-0.50f, -0.50f, -0.50f, 1.00f, 1.00f, 1.00f).texOffs(8, 0).addBox(-0.23f, -0.23f, -0.23f, 0.45f, 0.45f, 0.45f), PartPose.offset(-4.15f, -3.00f, -2.00f));
		r.addOrReplaceChild("zit15", CubeListBuilder.create().texOffs(0, 0).addBox(-0.50f, -0.50f, -0.50f, 1.00f, 1.00f, 1.00f).texOffs(8, 0).addBox(-0.23f, -0.23f, -0.23f, 0.45f, 0.45f, 0.45f), PartPose.offset(-4.15f, -5.00f, 1.00f));
		r.addOrReplaceChild("zit16", CubeListBuilder.create().texOffs(0, 0).addBox(-0.50f, -0.50f, -0.50f, 1.00f, 1.00f, 1.00f).texOffs(8, 0).addBox(-0.23f, -0.23f, -0.23f, 0.45f, 0.45f, 0.45f), PartPose.offset(-4.15f, -2.00f, 2.50f));
		r.addOrReplaceChild("zit17", CubeListBuilder.create().texOffs(0, 0).addBox(-0.50f, -0.50f, -0.50f, 1.00f, 1.00f, 1.00f).texOffs(8, 0).addBox(-0.23f, -0.23f, -0.23f, 0.45f, 0.45f, 0.45f), PartPose.offset(4.15f, -2.50f, -1.50f));
		r.addOrReplaceChild("zit18", CubeListBuilder.create().texOffs(0, 0).addBox(-0.50f, -0.50f, -0.50f, 1.00f, 1.00f, 1.00f).texOffs(8, 0).addBox(-0.23f, -0.23f, -0.23f, 0.45f, 0.45f, 0.45f), PartPose.offset(4.15f, -6.00f, 0.50f));
		r.addOrReplaceChild("zit19", CubeListBuilder.create().texOffs(0, 0).addBox(-0.50f, -0.50f, -0.50f, 1.00f, 1.00f, 1.00f).texOffs(8, 0).addBox(-0.23f, -0.23f, -0.23f, 0.45f, 0.45f, 0.45f), PartPose.offset(4.15f, -3.50f, 2.00f));
		return LayerDefinition.create(data, 16, 16);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer p,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (GhostFlags.CLIENT_ACNE.isEmpty() || !GhostFlags.CLIENT_ACNE.contains(p.getUUID()) || p.isInvisible()) return;
		for (int i = 0; i < COUNT; i++) {
			float s = 1f + 0.18f * Mth.sin(age * 0.15f + i * 1.7f);
			zits[i].xScale = zits[i].yScale = zits[i].zScale = s;
		}
		matrices.pushPose();
		getParentModel().head.translateAndRotate(matrices);
		root.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
		root.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(((int) (160 + 90 * Mth.sin(age * 0.2f))) << 24 | 0xFFFFFF), com.phantompowers.compat.Col.g(((int) (160 + 90 * Mth.sin(age * 0.2f))) << 24 | 0xFFFFFF), com.phantompowers.compat.Col.b(((int) (160 + 90 * Mth.sin(age * 0.2f))) << 24 | 0xFFFFFF), com.phantompowers.compat.Col.a(((int) (160 + 90 * Mth.sin(age * 0.2f))) << 24 | 0xFFFFFF));
		matrices.popPose();
	}
}
