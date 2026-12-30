package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.ChefGhoulashEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** Chef Ghoulash: a ghost cook with a tall chef's hat, a long braid and a giant ladle, striding about in a pleated skirt and pink clogs. */
@SuppressWarnings("unused")
public class ChefModel extends HierarchicalModel<ChefGhoulashEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("chef_ghoulash"), "main");
	private final ModelPart root, body, head, braid, skirt, rightArm, leftArm, ladle, rightLeg, leftLeg;

	public ChefModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.braid = head.getChild("braid");
		this.skirt = body.getChild("skirt");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.ladle = rightArm.getChild("ladle");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4.2f, 0f, -2.8f, 8.4f, 7f, 5.6f)
				.texOffs(33, 2).addBox(-4.7f, 6f, -3f, 9.4f, 4.3f, 6f)
				.texOffs(67, 2).addBox(-3.25f, 2f, -3.05f, 6.5f, 4.5f, 0.4f)
				.texOffs(84, 2).addBox(-3.1f, -0.2f, -3.15f, 0.75f, 4.5f, 0.45f)
				.texOffs(90, 2).addBox(-3.1f, -0.15f, 2.8f, 0.75f, 7.7f, 0.4f)
				.texOffs(96, 2).addBox(2.35f, -0.2f, -3.15f, 0.75f, 4.5f, 0.45f)
				.texOffs(102, 2).addBox(2.35f, -0.15f, 2.8f, 0.75f, 7.7f, 0.4f)
				.texOffs(108, 2).addBox(-3.9f, 6f, -3.32f, 7.8f, 4.3f, 0.45f)
				.texOffs(128, 2).addBox(-4.85f, 7f, -3.2f, 9.7f, 0.85f, 6.4f)
				.texOffs(164, 2).addBox(-0.6f, 7.1f, 3.3f, 1.2f, 1.2f, 0.7f)
				.texOffs(171, 2).addBox(-1.6f, 7f, 3.15f, 1.2f, 1.1f, 0.55f)
				.texOffs(178, 2).addBox(-1.2f, 8f, 3.15f, 0.65f, 2f, 0.4f)
				.texOffs(184, 2).addBox(0.5f, 7f, 3.15f, 1.2f, 1.1f, 0.55f)
				.texOffs(191, 2).addBox(0.9f, 8f, 3.15f, 0.65f, 2f, 0.4f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0f, 0f, 0f));
		PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create()
				.texOffs(197, 2).addBox(-5.1f, -0.7f, -3.2f, 10.2f, 5.8f, 6.4f)
				.texOffs(234, 2).addBox(-4f, -0.9f, -3.48f, 8f, 5.2f, 0.45f),
				PartPose.offsetAndRotation(0f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 18).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 18).addBox(-0.65f, -4.4f, -4.45f, 1.3f, 1.25f, 0.65f)
				.texOffs(44, 18).addBox(-4.2f, -7.8f, 1.8f, 8.4f, 6.8f, 2.6f)
				.texOffs(69, 18).addBox(-4.45f, -6f, 0f, 0.9f, 4.8f, 3f)
				.texOffs(80, 18).addBox(-4.4f, -3f, 1.3f, 0.8f, 3f, 2f)
				.texOffs(89, 18).addBox(3.55f, -6f, 0f, 0.9f, 4.8f, 3f)
				.texOffs(100, 18).addBox(3.6f, -3f, 1.3f, 0.8f, 3f, 2f)
				.texOffs(109, 18).addBox(-4.5f, -8.8f, -4.45f, 9f, 1.8f, 8.9f)
				.texOffs(148, 18).addBox(-4.1f, -10.3f, -3.9f, 8.2f, 1.8f, 7.8f)
				.texOffs(183, 18).addBox(-4.4f, -7.1f, 3.05f, 8.8f, 3.2f, 1.4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_braid = p_head.addOrReplaceChild("braid", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, -3f, 4f, 0.25f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(207, 18).addBox(-3.3f, -2.2f, -1.9f, 3.6f, 3.6f, 3.8f)
				.texOffs(225, 18).addBox(-3f, 1f, -1.55f, 3f, 4.7f, 3.1f)
				.texOffs(2, 37).addBox(-3.15f, 5.5f, -1.7f, 3.3f, 3.5f, 3.4f)
				.texOffs(19, 37).addBox(-3f, 8.5f, -1.8f, 0.85f, 0.9f, 1.5f)
				.texOffs(27, 37).addBox(-1.97f, 8.5f, -1.8f, 0.85f, 0.9f, 1.5f)
				.texOffs(35, 37).addBox(-0.94f, 8.5f, -1.8f, 0.85f, 0.9f, 1.5f),
				PartPose.offsetAndRotation(-5f, 6f, 0f, 0f, 0f, 0f));
		PartDefinition p_ladle = p_right_arm.addOrReplaceChild("ladle", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.5f, 8f, -0.5f, 1.2f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(43, 37).addBox(-0.3f, -2.2f, -1.9f, 3.6f, 3.6f, 3.8f)
				.texOffs(61, 37).addBox(0f, 1f, -1.55f, 3f, 4.7f, 3.1f)
				.texOffs(77, 37).addBox(-0.15f, 5.5f, -1.7f, 3.3f, 3.5f, 3.4f)
				.texOffs(94, 37).addBox(0f, 8.5f, -1.8f, 0.85f, 0.9f, 1.5f)
				.texOffs(102, 37).addBox(1.03f, 8.5f, -1.8f, 0.85f, 0.9f, 1.5f)
				.texOffs(110, 37).addBox(2.06f, 8.5f, -1.8f, 0.85f, 0.9f, 1.5f),
				PartPose.offsetAndRotation(5f, 6f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(118, 37).addBox(-1.5f, 1.8f, -1.5f, 3f, 2.7f, 3f)
				.texOffs(133, 37).addBox(-1.55f, 4.4f, -1.55f, 3.1f, 1.6f, 3.1f)
				.texOffs(149, 37).addBox(-1.7f, 6f, -2.25f, 3.4f, 1f, 4.1f)
				.texOffs(167, 37).addBox(-1f, 5.9f, -2.3f, 2f, 0.5f, 0.25f),
				PartPose.offsetAndRotation(-2f, 17f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(175, 37).addBox(-1.5f, 1.8f, -1.5f, 3f, 2.7f, 3f)
				.texOffs(190, 37).addBox(-1.55f, 4.4f, -1.55f, 3.1f, 1.6f, 3.1f)
				.texOffs(206, 37).addBox(-1.7f, 6f, -2.25f, 3.4f, 1f, 4.1f)
				.texOffs(224, 37).addBox(-1f, 5.9f, -2.3f, 2f, 0.5f, 0.25f),
				PartPose.offsetAndRotation(2f, 17f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(ChefGhoulashEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		boolean dazed = e.dazed();
		float stride = Mth.cos(limbAngle * 0.6662f) * 0.9f * limbDistance;
		float bob = Mth.sin(age * 0.08f) * 0.3f + Math.abs(Mth.sin(limbAngle * 0.6662f)) * limbDistance * 0.6f;
		body.y = 4f - bob;
		rightArm.y = 6f - bob;
		leftArm.y = 6f - bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;
		head.zRot = 0;
		body.xRot = 0;
		body.zRot = 0;
		rightLeg.xRot = stride;
		leftLeg.xRot = -stride;
		rightLeg.zRot = 0;
		leftLeg.zRot = 0;
		skirt.xRot = 0;
		skirt.zRot = stride * 0.06f;
		// her braid swings as she moves
		braid.xRot = 0.25f - headPitch * Mth.DEG_TO_RAD * 0.5f + limbDistance * 0.5f + Mth.sin(age * 0.09f) * 0.06f;
		braid.zRot = Mth.sin(age * 0.07f) * 0.12f + stride * 0.1f;
		// idle: ladle raised a little, other hand on his hip
		rightArm.xRot = -0.35f + Mth.sin(age * 0.07f) * 0.08f;
		rightArm.yRot = 0;
		rightArm.zRot = 0.1f;
		leftArm.xRot = 0.1f;
		leftArm.yRot = -0.3f;
		leftArm.zRot = -0.55f;
		ladle.xRot = 1.2f;
		int pose = e.pose();
		if (dazed) {
			// seeing stars: head lolling, arms limp, wobbling
			head.zRot = Mth.sin(age * 0.2f) * 0.3f;
			head.xRot = 0.35f;
			body.zRot = Mth.sin(age * 0.2f) * 0.08f;
			rightArm.xRot = 0.2f;
			rightArm.zRot = 0.35f;
			leftArm.xRot = 0.2f;
			leftArm.yRot = 0;
			leftArm.zRot = -0.35f;
			ladle.xRot = 0.3f;
			rightLeg.zRot = 0.12f;          // wobbly knees
			leftLeg.zRot = -0.12f;
		} else if (pose > 0 && pose <= 14) {
			// overarm throw with the free hand
			float t = 1f - pose / 14f;
			float wind = Mth.clamp(t / 0.5f, 0f, 1f), fling = Mth.clamp((t - 0.5f) / 0.3f, 0f, 1f);
			leftArm.xRot = Mth.lerp(fling, -2.8f * wind, -1.2f);
			leftArm.yRot = 0;
			leftArm.zRot = -0.15f;
			body.xRot = 0.15f * fling;
		} else if (pose > 100) {
			// big ladle swing: up over his head, then down
			float t = 1f - (pose - 100) / 12f;
			float up = Mth.clamp(t / 0.4f, 0f, 1f), down = Mth.clamp((t - 0.4f) / 0.25f, 0f, 1f);
			rightArm.xRot = Mth.lerp(down, -2.9f * up, -0.4f);
			rightArm.yRot = 0.2f * down;
			body.xRot = 0.25f * down;
			ladle.xRot = 1.2f + 0.3f * down;
		}
		if (e.meat()) {
			// the meat monster hunches and heaves
			body.xRot += 0.12f + Mth.sin(age * 0.18f) * 0.04f;
			head.xRot -= 0.1f;
		}
	}
}
