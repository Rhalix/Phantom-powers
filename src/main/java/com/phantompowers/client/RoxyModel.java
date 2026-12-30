package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RoxyEntity;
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

/** Roxy: hovering with her legs swaying, blowing kisses, throwing her head back to shriek, or sitting on the back of the bike. */
@SuppressWarnings("unused")
public class RoxyModel extends HierarchicalModel<RoxyEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("roxy"), "main");
	private final ModelPart root;
	private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg;

	public RoxyModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-2.7f, 5f, -1.5f, 5.4f, 3f, 3f)
				.texOffs(22, 2).addBox(-3.9f, 0f, -2f, 7.8f, 5.2f, 4f)
				.texOffs(49, 2).addBox(-4f, 8f, -2.2f, 8f, 4.2f, 4.4f)
				.texOffs(77, 2).addBox(-3.4f, 7.5f, -1.9f, 6.8f, 0.65f, 3.8f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_scarf = p_body.addOrReplaceChild("scarf", CubeListBuilder.create()
				.texOffs(102, 2).addBox(-2.2f, 0f, -2.2f, 4.4f, 1.1f, 4.4f)
				.texOffs(123, 2).addBox(-3.9f, 1f, -2.25f, 7.8f, 1.4f, 0.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_scarf_tail = p_scarf.addOrReplaceChild("scarf_tail", CubeListBuilder.create()
				.texOffs(143, 2).addBox(-4f, 0f, -0.2f, 4f, 1.6f, 0.5f),
				PartPose.offsetAndRotation(-3.4f, 1f, -1.8f, 0f, 0.3f, -0.18f));
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(155, 2).addBox(-3.5f, -8f, -3f, 7f, 8f, 6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create()
				.texOffs(184, 2).addBox(-4f, -9f, -3.6f, 8f, 2f, 7.2f)
				.texOffs(218, 2).addBox(-4f, -7f, 2.2f, 8f, 9f, 1.5f)
				.texOffs(240, 2).addBox(-4.3f, -7f, -2.6f, 1.6f, 6.5f, 2.3f)
				.texOffs(2, 19).addBox(-4.3f, -7f, -0.5f, 1.6f, 8f, 2.3f)
				.texOffs(13, 19).addBox(-4.3f, -7f, 1.7f, 1.6f, 9f, 2.3f)
				.texOffs(24, 19).addBox(2.8f, -7f, -2.6f, 1.6f, 6.5f, 2.3f)
				.texOffs(35, 19).addBox(2.8f, -7f, -0.5f, 1.6f, 8f, 2.3f)
				.texOffs(46, 19).addBox(2.8f, -7f, 1.7f, 1.6f, 9f, 2.3f)
				.texOffs(57, 19).addBox(-3.8f, -8f, -3.8f, 1.9f, 3f, 1.1f)
				.texOffs(66, 19).addBox(-2f, -8f, -3.8f, 1.9f, 2f, 1.1f)
				.texOffs(75, 19).addBox(-0.2f, -8f, -3.8f, 1.9f, 2.5f, 1.1f)
				.texOffs(84, 19).addBox(1.6f, -8f, -3.8f, 1.9f, 1.8f, 1.1f)
				.texOffs(93, 19).addBox(-4.7f, -7.8f, -1f, 1.4f, 2f, 3f)
				.texOffs(105, 19).addBox(3.3f, -7.8f, -1f, 1.4f, 2f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(117, 19).addBox(-1.7f, -1f, -1.7f, 3f, 5.5f, 3.4f)
				.texOffs(133, 19).addBox(-1.5f, 4.5f, -1.4f, 2.6f, 4.5f, 2.8f)
				.texOffs(147, 19).addBox(-1.6f, 5f, -1.5f, 2.8f, 0.7f, 3f)
				.texOffs(162, 19).addBox(-1.6f, 7.8f, -1.5f, 2.8f, 0.7f, 3f)
				.texOffs(177, 19).addBox(-1.6f, 9f, -1.5f, 2.8f, 2.3f, 3f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(192, 19).addBox(-1.3f, -1f, -1.7f, 3f, 5.5f, 3.4f)
				.texOffs(208, 19).addBox(-1.1f, 4.5f, -1.4f, 2.6f, 4.5f, 2.8f)
				.texOffs(222, 19).addBox(-1.2f, 5f, -1.5f, 2.8f, 0.7f, 3f)
				.texOffs(237, 19).addBox(-1.2f, 7.8f, -1.5f, 2.8f, 0.7f, 3f)
				.texOffs(2, 34).addBox(-1.2f, 9f, -1.5f, 2.8f, 2.3f, 3f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(17, 34).addBox(-1.6f, 0f, -1.5f, 3.2f, 4.9f, 3f)
				.texOffs(33, 34).addBox(-1.7f, 4.7f, -1.7f, 3.4f, 6.6f, 3.4f)
				.texOffs(50, 34).addBox(-1.7f, 10.6f, 0.7f, 3.4f, 1.4f, 1.2f)
				.texOffs(63, 34).addBox(-1.8f, 10.2f, -2.7f, 3.6f, 1.5f, 4.5f),
				PartPose.offsetAndRotation(-1.8f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(83, 34).addBox(-1.6f, 0f, -1.5f, 3.2f, 4.9f, 3f)
				.texOffs(99, 34).addBox(-1.7f, 4.7f, -1.7f, 3.4f, 6.6f, 3.4f)
				.texOffs(116, 34).addBox(-1.7f, 10.6f, 0.7f, 3.4f, 1.4f, 1.2f)
				.texOffs(129, 34).addBox(-1.8f, 10.2f, -2.7f, 3.6f, 1.5f, 4.5f),
				PartPose.offsetAndRotation(1.8f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(RoxyEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float bob = e.isPassenger() ? 0 : Mth.sin(age * 0.09f) * 0.7f;
		for (ModelPart p : new ModelPart[]{body, head, rightArm, leftArm}) p.y = (p == rightArm || p == leftArm ? 2f : 0f) + bob;
		rightLeg.y = 12f + bob;
		leftLeg.y = 12f + bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;
		head.zRot = 0;
		body.xRot = 0;
		int pose = e.pose();
		if (e.standingOnBike()) {
			// Ride or Die: standing up on the back seat, one fist pumping in the air
			float pump = Mth.sin(age * 0.3f);
			rightLeg.xRot = 0.1f;
			leftLeg.xRot = -0.1f;
			rightLeg.yRot = 0.2f;
			leftLeg.yRot = -0.2f;
			rightArm.xRot = -2.7f + pump * 0.25f;
			rightArm.yRot = 0;
			rightArm.zRot = 0.2f;
			leftArm.xRot = -0.4f;
			leftArm.yRot = 0;
			leftArm.zRot = -0.5f;
			head.xRot -= 0.15f;
		} else if (e.isPassenger()) {
			// riding pillion: knees up, hands on Rev's waist
			rightLeg.xRot = -1.4f;
			leftLeg.xRot = -1.4f;
			rightLeg.yRot = 0.25f;
			leftLeg.yRot = -0.25f;
			rightArm.xRot = -0.9f;
			leftArm.xRot = -0.9f;
			rightArm.yRot = -0.2f;
			leftArm.yRot = 0.2f;
			rightArm.zRot = 0;
			leftArm.zRot = 0;
		} else {
			// floating: legs dangle and sway, one knee bent
			float sway = Mth.sin(age * 0.07f) * 0.12f;
			rightLeg.xRot = 0.15f + sway;
			leftLeg.xRot = -0.25f - sway;
			rightLeg.yRot = 0;
			leftLeg.yRot = 0;
			rightArm.xRot = Mth.sin(age * 0.06f) * 0.08f;
			leftArm.xRot = -Mth.sin(age * 0.06f) * 0.08f;
			rightArm.yRot = 0;
			leftArm.yRot = 0;
			rightArm.zRot = 0.12f;
			leftArm.zRot = -0.12f;
			leftArm.xRot -= 0.0f;
		}
		if (pose > 0 && pose <= 16) {
			// blow a kiss: hand to lips, then fling it out
			float t = 1f - pose / 16f;
			float toLips = Mth.clamp(t / 0.45f, 0f, 1f);
			float fling = Mth.clamp((t - 0.45f) / 0.3f, 0f, 1f);
			rightArm.xRot = Mth.lerp(fling, -2.0f * toLips, -1.5f);
			rightArm.yRot = Mth.lerp(fling, 0.55f * toLips, -0.1f);
			rightArm.zRot = 0f;
			head.xRot -= 0.15f * fling;
		} else if (pose > 100) {
			// shriek: head thrown forward, arms flung back
			float t = Math.min(1f, (pose - 100) / 6f);
			head.xRot = -0.1f * t + 0.25f * t;
			body.xRot = -0.1f * t;
			rightArm.xRot = 0.6f * t;
			leftArm.xRot = 0.6f * t;
			rightArm.zRot = 0.9f * t;
			leftArm.zRot = -0.9f * t;
			head.zRot = Mth.sin(age * 2.5f) * 0.05f * t;
		}
	}
}
