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

/**
 * Chef Ghoulash's second stage, the Meat Monster: a hulking mound of roast meat dripping with gravy, with sausage-link
 * arms, ham-hock legs, bones poking out, her ghostly face snarling out of the top and her chef's hat still on.
 */
@SuppressWarnings("unused")
public class ChefMeatModel extends HierarchicalModel<ChefGhoulashEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("meat_monster"), "main");
	private final ModelPart root, body, head, rightArm, rightFore, leftArm, leftFore, ladle, rightLeg, leftLeg;

	public ChefMeatModel(ModelPart root) {
		super(RenderType::entityCutoutNoCull);
		this.root = root;
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.rightFore = rightArm.getChild("right_fore");
		this.ladle = rightFore.getChild("ladle");
		this.leftArm = root.getChild("left_arm");
		this.leftFore = leftArm.getChild("left_fore");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-10f, -1f, -6.7f, 20f, 16f, 13.4f)
				.texOffs(72, 2).addBox(-8.5f, -6f, -5.7f, 17f, 6f, 11.4f)
				.texOffs(132, 2).addBox(-10.5f, 1f, -7f, 21f, 2.3f, 14f)
				.texOffs(2, 35).addBox(-11.5f, 5.2f, -7.5f, 23f, 2.3f, 15f)
				.texOffs(81, 35).addBox(-11f, 10f, -7.25f, 22f, 2.3f, 14.5f)
				.texOffs(157, 35).addBox(-9.5f, 14f, -6.5f, 19f, 2.3f, 13f)
				.texOffs(224, 35).addBox(-0.42896107f, 6.004447f, -7.7f, 3.1561825f, 1.3679277f, 1.3693249f)
				.texOffs(237, 35).addBox(3.3538332f, 9.148616f, -7.7f, 2.3204591f, 1.7768701f, 1.029441f)
				.texOffs(2, 56).addBox(-5.25005f, 13.339437f, -7.7f, 3.993114f, 1.1579233f, 1.4021127f)
				.texOffs(16, 56).addBox(0.047859166f, 5.342484f, -7.7f, 2.5672364f, 1.9774543f, 1.1197819f)
				.texOffs(27, 56).addBox(1.2879223f, 9.265848f, -7.7f, 2.2659564f, 2.098189f, 1.4876893f)
				.texOffs(38, 56).addBox(5.5408225f, 8.5865755f, -7.7f, 2.0885212f, 1.1052717f, 0.89378077f)
				.texOffs(47, 56).addBox(5.115034f, 4.240048f, -7.7f, 2.7322912f, 2.2676551f, 1.0200547f)
				.texOffs(58, 56).addBox(-0.76526725f, 6.1044335f, -7.7f, 2.1299884f, 1.8599101f, 1.3908476f)
				.texOffs(69, 56).addBox(-6.653716f, 3.1401856f, -7.7f, 2.8257403f, 1.1480024f, 1.1476225f)
				.texOffs(80, 56).addBox(3.269743f, 9.210473f, -7.7f, 3.0669675f, 2.2116635f, 0.9047817f)
				.texOffs(91, 56).addBox(-0.49146783f, 5.2384477f, -7.7f, 3.202609f, 1.2467904f, 1.3428589f)
				.texOffs(104, 56).addBox(-7.5509124f, 2.3290925f, -7.7f, 3.6148994f, 2.3320022f, 1.1032621f)
				.texOffs(117, 56).addBox(-2.7887876f, 3.4367464f, -7.7f, 2.5494068f, 1.9024286f, 0.9249223f),
				PartPose.offsetAndRotation(0f, -2f, 0f, 0f, 0f, 0f));
		PartDefinition p_bones = p_body.addOrReplaceChild("bones", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(127, 56).addBox(-6f, -8f, -5f, 12f, 11f, 9f)
				.texOffs(172, 56).addBox(-5f, -10f, -4f, 10f, 2.5f, 8f),
				PartPose.offsetAndRotation(0f, -7f, -1f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(211, 56).addBox(-5f, -3f, -3f, 6f, 4.5f, 6f)
				.texOffs(2, 79).addBox(-4.7f, 1f, -2.8f, 5.4f, 5.5f, 5.6f)
				.texOffs(27, 79).addBox(-5.3f, -2f, -3.4f, 6.6f, 1.3f, 6.8f)
				.texOffs(57, 79).addBox(-5.3f, 0f, -3.4f, 6.6f, 1.3f, 6.8f)
				.texOffs(87, 79).addBox(-5.3f, 2f, -3.4f, 6.6f, 1.3f, 6.8f),
				PartPose.offsetAndRotation(-11f, -5f, 0f, 0f, 0f, 0.1f));
		PartDefinition p_right_fore = p_right_arm.addOrReplaceChild("right_fore", CubeListBuilder.create()
				.texOffs(117, 79).addBox(-3.5f, 0f, -3.5f, 7f, 7f, 7f)
				.texOffs(148, 79).addBox(-4f, 6f, -4f, 8f, 5f, 8f)
				.texOffs(183, 79).addBox(-3.5f, 7f, -4.5f, 2f, 3f, 1f)
				.texOffs(192, 79).addBox(-1.2f, 7f, -4.5f, 2f, 3f, 1f)
				.texOffs(201, 79).addBox(1.1f, 7f, -4.5f, 2f, 3f, 1f),
				PartPose.offsetAndRotation(-2f, 6f, 0f, 0f, 0f, 0f));
		PartDefinition p_ladle = p_right_fore.addOrReplaceChild("ladle", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-0.5f, 11f, -4f, 1.3f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(210, 79).addBox(-1f, -3f, -3f, 6f, 4.5f, 6f)
				.texOffs(2, 96).addBox(-0.7f, 1f, -2.8f, 5.4f, 5.5f, 5.6f)
				.texOffs(27, 96).addBox(-1.3f, -2f, -3.4f, 6.6f, 1.3f, 6.8f)
				.texOffs(57, 96).addBox(-1.3f, 0f, -3.4f, 6.6f, 1.3f, 6.8f)
				.texOffs(87, 96).addBox(-1.3f, 2f, -3.4f, 6.6f, 1.3f, 6.8f),
				PartPose.offsetAndRotation(11f, -5f, 0f, 0f, 0f, -0.1f));
		PartDefinition p_left_fore = p_left_arm.addOrReplaceChild("left_fore", CubeListBuilder.create()
				.texOffs(117, 96).addBox(-3.5f, 0f, -3.5f, 7f, 7f, 7f)
				.texOffs(148, 96).addBox(-4f, 6f, -4f, 8f, 5f, 8f)
				.texOffs(183, 96).addBox(-3.5f, 7f, -4.5f, 2f, 3f, 1f)
				.texOffs(192, 96).addBox(-1.2f, 7f, -4.5f, 2f, 3f, 1f)
				.texOffs(201, 96).addBox(1.1f, 7f, -4.5f, 2f, 3f, 1f),
				PartPose.offsetAndRotation(2f, 6f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(210, 96).addBox(-3.5f, 0f, -3.2f, 7f, 7f, 6.4f)
				.texOffs(2, 113).addBox(-4f, 7f, -5f, 8f, 3f, 9f)
				.texOffs(39, 113).addBox(-4.3f, 7.8f, -5.3f, 8.6f, 1.5f, 9.6f),
				PartPose.offsetAndRotation(-5f, 14f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(79, 113).addBox(-3.5f, 0f, -3.2f, 7f, 7f, 6.4f)
				.texOffs(109, 113).addBox(-4f, 7f, -5f, 8f, 3f, 9f)
				.texOffs(146, 113).addBox(-4.3f, 7.8f, -5.3f, 8.6f, 1.5f, 9.6f),
				PartPose.offsetAndRotation(5f, 14f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(ChefGhoulashEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		// a heavy, lumbering stomp; the whole mound heaves as it breathes
		float stride = Mth.cos(limbAngle * 0.45f) * 0.7f * limbDistance;
		float heave = Mth.sin(age * 0.12f);
		body.y = -2f + heave * 0.4f + Math.abs(Mth.sin(limbAngle * 0.45f)) * limbDistance * 1.2f;
		body.xRot = 0.08f + heave * 0.02f;
		body.zRot = stride * 0.08f;
		body.yRot = 0;
		head.yRot = headYaw * Mth.DEG_TO_RAD * 0.6f;
		head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5f - 0.05f;
		head.zRot = 0;
		rightLeg.xRot = stride;
		leftLeg.xRot = -stride;
		rightArm.y = -5f + heave * 0.4f;
		leftArm.y = -5f + heave * 0.4f;
		rightArm.xRot = -stride * 0.6f - 0.15f;
		leftArm.xRot = stride * 0.6f - 0.15f;
		rightArm.yRot = 0;
		leftArm.yRot = 0;
		rightArm.zRot = 0.18f + heave * 0.03f;
		leftArm.zRot = -0.18f - heave * 0.03f;
		rightFore.xRot = -0.35f;
		leftFore.xRot = -0.35f;
		ladle.xRot = 1.3f;
		int pose = e.pose();
		if (e.dazed()) {
			// slumped over, arms dragging, swaying
			body.xRot = 0.35f;
			head.xRot = 0.4f;
			head.zRot = Mth.sin(age * 0.2f) * 0.3f;
			body.zRot = Mth.sin(age * 0.2f) * 0.06f;
			rightArm.xRot = 0.3f;
			leftArm.xRot = 0.3f;
			rightFore.xRot = 0;
			leftFore.xRot = 0;
		} else if (pose > 0 && pose <= 14) {
			// scoops up food and hurls it with the left fist
			float t = 1f - pose / 14f;
			float wind = Mth.clamp(t / 0.5f, 0f, 1f), fling = Mth.clamp((t - 0.5f) / 0.3f, 0f, 1f);
			leftArm.xRot = Mth.lerp(fling, -2.6f * wind, -1.0f);
			leftFore.xRot = Mth.lerp(fling, -0.8f * wind, 0f);
			body.yRot = Mth.lerp(fling, 0.25f * wind, -0.2f);
		} else if (pose > 100) {
			// both fists up over its head, then SLAM down
			float t = 1f - (pose - 100) / 12f;
			float up = Mth.clamp(t / 0.45f, 0f, 1f), down = Mth.clamp((t - 0.45f) / 0.2f, 0f, 1f);
			float a = Mth.lerp(down, -2.9f * up, -0.9f);
			rightArm.xRot = a;
			leftArm.xRot = a;
			rightArm.zRot = 0.05f;
			leftArm.zRot = -0.05f;
			rightFore.xRot = -0.3f * up * (1 - down);
			leftFore.xRot = -0.3f * up * (1 - down);
			body.xRot = 0.08f - 0.15f * up * (1 - down) + 0.3f * down;
		}
	}
}
