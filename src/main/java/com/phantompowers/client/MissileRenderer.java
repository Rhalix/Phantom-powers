package com.phantompowers.client;

import com.phantompowers.entity.MissileEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.PhantomMod;

/** A little red-and-white homing rocket with fins and a hot exhaust, pointing the way it flies. */
public class MissileRenderer extends EntityRenderer<MissileEntity> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/wrist_missile.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/wrist_missile_glow.png");
	private static ModelPart model, flame;

	public MissileRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		if (model == null) {
			model = model().bakeRoot();
			flame = model.getChild("body").getChild("flame");
		}
	}

	private static LayerDefinition model() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1f, -1f, -3f, 2f, 2f, 6f)
				.texOffs(8, 12).addBox(-1f, -1f, 3f, 2f, 2f, 1f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(0, 16).addBox(-0.5f, -0.5f, 3.88f, 1f, 1f, 1f, new CubeDeformation(0f, 0f, -0.12f))
				.texOffs(4, 16).addBox(-0.5f, -0.5f, 4.5f, 1f, 1f, 1f, new CubeDeformation(-0.25f))
				.texOffs(0, 8).addBox(-1.5f, -1.5f, 0.25f, 3f, 3f, 1f, new CubeDeformation(-0.35f, -0.35f, -0.25f))
				.texOffs(8, 8).addBox(-2.75f, -0.5f, -3.4f, 2f, 1f, 3f, new CubeDeformation(-0.25f, -0.3f, -0.4f))
				.texOffs(18, 8).addBox(0.75f, -0.5f, -3.4f, 2f, 1f, 3f, new CubeDeformation(-0.25f, -0.3f, -0.4f))
				.texOffs(16, 0).addBox(-0.5f, -2.75f, -3.4f, 1f, 2f, 3f, new CubeDeformation(-0.3f, -0.25f, -0.4f))
				.texOffs(24, 0).addBox(-0.5f, 0.75f, -3.4f, 1f, 2f, 3f, new CubeDeformation(-0.3f, -0.25f, -0.4f))
				.texOffs(14, 12).addBox(-1f, -1f, -3.8f, 2f, 2f, 1f, new CubeDeformation(-0.2f, -0.2f, -0.2f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_flame = p_body.addOrReplaceChild("flame", CubeListBuilder.create()
				.texOffs(0, 12).addBox(-1f, -1f, -1.6f, 2f, 2f, 2f, new CubeDeformation(-0.4f))
				.texOffs(20, 12).addBox(-0.5f, -0.5f, -2.8f, 1f, 1f, 2f, new CubeDeformation(-0.05f, -0.05f, -0.4f))
				.texOffs(26, 12).addBox(-0.5f, -0.5f, -4f, 1f, 1f, 2f, new CubeDeformation(-0.2f, -0.2f, -0.4f)),
				PartPose.offsetAndRotation(0f, 0f, -3.6f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 32, 32);
	}

	@Override
	public void render(MissileEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		Vec3 v = e.getDeltaMovement();
		float ry = (float) Math.atan2(v.x, v.z);
		float rp = (float) Math.atan2(v.y, Math.sqrt(v.x * v.x + v.z * v.z));
		matrices.pushPose();
		matrices.translate(0, 0.15, 0);
		matrices.mulPose(Axis.YP.rotation(ry));
		matrices.mulPose(Axis.XP.rotation(-rp));
		matrices.mulPose(Axis.ZP.rotation((e.tickCount + tickDelta) * 0.6f));
		// flickering exhaust plume
		float f = 0.8f + 0.35f * Mth.sin((e.tickCount + tickDelta) * 2.7f);
		flame.xScale = flame.yScale = 0.9f + 0.2f * f;
		flame.zScale = f;
		model.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), 0xF000F0, OverlayTexture.NO_OVERLAY);
		model.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY);
		matrices.popPose();
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(MissileEntity e) {
		return TEXTURE;
	}
}
