package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.CollectorEntity;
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

/** The Collector: a lanky ghost explorer, net raised, lantern swinging, coat tails trailing off into mist. */
@SuppressWarnings("unused")
public class CollectorModel extends HierarchicalModel<CollectorEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("collector"), "main");
	private final ModelPart root, body, head, coat, tail, rightArm, leftArm, staff, lantern;

	public CollectorModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.coat = body.getChild("coat");
		this.tail = coat.getChild("tail");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.staff = rightArm.getChild("staff");
		this.lantern = leftArm.getChild("lantern");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4.3f, 0f, -2.7f, 8.6f, 10.3f, 5.4f)
				.texOffs(33, 2).addBox(-4.5f, 9f, -2.9f, 9f, 1.3f, 5.8f)
				.texOffs(66, 2).addBox(-1.1f, 8.9f, -3.2f, 2.2f, 1.5f, 0.4f)
				.texOffs(75, 2).addBox(-4f, 6.3f, -4.45f, 2f, 1.4f, 0.7f)
				.texOffs(84, 2).addBox(-2.55f, 5f, -4.45f, 2f, 1.4f, 0.7f)
				.texOffs(93, 2).addBox(-1.1f, 3.7f, -4.45f, 2f, 1.4f, 0.7f)
				.texOffs(102, 2).addBox(0.35f, 2.4f, -4.45f, 2f, 1.4f, 0.7f)
				.texOffs(111, 2).addBox(1.8f, 1.1f, -4.45f, 2f, 1.4f, 0.7f)
				.texOffs(120, 2).addBox(1.8f, 1.2f, -4.8f, 0.45f, 0.5f, 0.35f)
				.texOffs(125, 2).addBox(-3.9f, 0.4f, -3.05f, 7.8f, 4.7f, 0.8f)
				.texOffs(146, 2).addBox(-3.5f, 0.6f, -3.65f, 7f, 0.65f, 0.7f)
				.texOffs(165, 2).addBox(-1.1f, 1.6f, -3.95f, 2.2f, 1.8f, 0.4f)
				.texOffs(174, 2).addBox(-3.7f, 1.5f, -3.8f, 3.4f, 2.9f, 0.55f)
				.texOffs(185, 2).addBox(-2.9f, 2.2f, -4.1f, 0.8f, 0.35f, 0.3f)
				.texOffs(191, 2).addBox(-4.35f, 3.5f, -2.1f, 0.7f, 4f, 4.4f)
				.texOffs(205, 2).addBox(-0.3f, 1.5f, -3.8f, 3.4f, 2.9f, 0.55f)
				.texOffs(216, 2).addBox(2.1f, 2.2f, -4.1f, 0.8f, 0.35f, 0.3f)
				.texOffs(222, 2).addBox(3.65f, 3.5f, -2.1f, 0.7f, 4f, 4.4f)
				.texOffs(236, 2).addBox(-3.1f, 5f, -3.2f, 6.2f, 0.9f, 0.65f)
				.texOffs(2, 21).addBox(-2.8f, 5f, -3.65f, 5.6f, 0.2f, 0.25f)
				.texOffs(17, 21).addBox(-3.1f, 6.15f, -3.2f, 6.2f, 0.9f, 0.65f)
				.texOffs(34, 21).addBox(-2.8f, 6.15f, -3.65f, 5.6f, 0.2f, 0.25f)
				.texOffs(49, 21).addBox(-3.1f, 7.3f, -3.2f, 6.2f, 0.9f, 0.65f)
				.texOffs(66, 21).addBox(-2.8f, 7.3f, -3.65f, 5.6f, 0.2f, 0.25f)
				.texOffs(81, 21).addBox(-3.9f, 0.5f, 2.5f, 7.8f, 7.8f, 0.9f)
				.texOffs(102, 21).addBox(-0.55f, 1.2f, 3.25f, 1.1f, 6.3f, 0.45f)
				.texOffs(109, 21).addBox(-0.35f, 1.7f, 3.65f, 0.7f, 0.35f, 0.2f)
				.texOffs(114, 21).addBox(-0.35f, 2.9f, 3.65f, 0.7f, 0.35f, 0.2f)
				.texOffs(119, 21).addBox(-0.35f, 4.1f, 3.65f, 0.7f, 0.35f, 0.2f)
				.texOffs(124, 21).addBox(-0.35f, 5.3f, 3.65f, 0.7f, 0.35f, 0.2f),
				PartPose.offsetAndRotation(0f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_coat = p_body.addOrReplaceChild("coat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 11f, 0f, 0.08f, 0f, 0f));
		PartDefinition p_tail = p_coat.addOrReplaceChild("tail", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 6f, 0f, 0.15f, 0f, 0f));
		PartDefinition p_pack = p_body.addOrReplaceChild("pack", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_cannon = p_body.addOrReplaceChild("cannon", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(129, 21).addBox(-4f, -8f, -3.5f, 8f, 8f, 7f)
				.texOffs(162, 21).addBox(-4.2f, -9.5f, -3.7f, 8.4f, 2f, 7.4f)
				.texOffs(197, 21).addBox(-4f, -8.7f, 2.5f, 8f, 7.7f, 1.4f)
				.texOffs(219, 21).addBox(-0.85f, -0.2f, -3.85f, 1.7f, 1.7f, 0.7f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_flame0 = p_head.addOrReplaceChild("flame0", CubeListBuilder.create()
				.texOffs(199, 52).addBox(-0.65f, -1.7f, -2f, 1.3f, 2.7f, 4f),
				PartPose.offsetAndRotation(-3.5f, -9.4f, 0f, 0f, 0f, -0.24f));
		PartDefinition p_flame1 = p_head.addOrReplaceChild("flame1", CubeListBuilder.create()
				.texOffs(213, 52).addBox(-0.65f, -2.5f, -2f, 1.3f, 3.5f, 4f),
				PartPose.offsetAndRotation(-1.9f, -9.4f, 0f, 0.05f, 0f, -0.12f));
		PartDefinition p_flame2 = p_head.addOrReplaceChild("flame2", CubeListBuilder.create()
				.texOffs(227, 52).addBox(-0.65f, -1.7f, -2f, 1.3f, 2.7f, 4f),
				PartPose.offsetAndRotation(-0.3f, -9.4f, 0f, 0.1f, 0f, 0f));
		PartDefinition p_flame3 = p_head.addOrReplaceChild("flame3", CubeListBuilder.create()
				.texOffs(241, 52).addBox(-0.65f, -2.5f, -2f, 1.3f, 3.5f, 4f),
				PartPose.offsetAndRotation(1.3f, -9.4f, 0f, 0.15f, 0f, 0.12f));
		PartDefinition p_flame4 = p_head.addOrReplaceChild("flame4", CubeListBuilder.create()
				.texOffs(2, 63).addBox(-0.65f, -1.7f, -2f, 1.3f, 2.7f, 4f),
				PartPose.offsetAndRotation(2.9f, -9.4f, 0f, 0.2f, 0f, 0.24f));
		PartDefinition p_right_boot = p_body.addOrReplaceChild("right_boot", CubeListBuilder.create()
				.texOffs(16, 63).addBox(-1.6f, 0f, -1.7f, 3.2f, 7.2f, 3.4f)
				.texOffs(33, 63).addBox(-1.8f, 6.5f, -1.9f, 3.6f, 0.8f, 3.8f)
				.texOffs(51, 63).addBox(-1.8f, 7.2f, -2f, 3.6f, 3.9f, 4f)
				.texOffs(70, 63).addBox(-2f, 10f, -3.2f, 4f, 1.4f, 5.2f)
				.texOffs(92, 63).addBox(-0.6f, 8f, -2.2f, 1.2f, 2.6f, 0.3f)
				.texOffs(98, 63).addBox(-1.5f, 4.9f, -2.2f, 3f, 1.8f, 0.8f)
				.texOffs(109, 63).addBox(-1.15f, 5.05f, -2.85f, 2.3f, 1.3f, 0.4f)
				.texOffs(118, 63).addBox(-1.55f, 7.6f, -2.45f, 3.1f, 2.9f, 0.8f)
				.texOffs(129, 63).addBox(-0.55f, 7.9f, -3.05f, 1.1f, 2f, 0.3f)
				.texOffs(135, 63).addBox(-2.15f, 11f, -3.35f, 4.3f, 0.6f, 5.5f)
				.texOffs(158, 63).addBox(-1.7f, 10f, -3.65f, 3.4f, 0.65f, 0.6f),
				PartPose.offsetAndRotation(-2.2f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_boot = p_body.addOrReplaceChild("left_boot", CubeListBuilder.create()
				.texOffs(169, 63).addBox(-1.6f, 0f, -1.7f, 3.2f, 7.2f, 3.4f)
				.texOffs(186, 63).addBox(-1.8f, 6.5f, -1.9f, 3.6f, 0.8f, 3.8f)
				.texOffs(204, 63).addBox(-1.8f, 7.2f, -2f, 3.6f, 3.9f, 4f)
				.texOffs(223, 63).addBox(-2f, 10f, -3.2f, 4f, 1.4f, 5.2f)
				.texOffs(245, 63).addBox(-0.6f, 8f, -2.2f, 1.2f, 2.6f, 0.3f)
				.texOffs(2, 77).addBox(-1.5f, 4.9f, -2.2f, 3f, 1.8f, 0.8f)
				.texOffs(13, 77).addBox(-1.15f, 5.05f, -2.85f, 2.3f, 1.3f, 0.4f)
				.texOffs(22, 77).addBox(-1.55f, 7.6f, -2.45f, 3.1f, 2.9f, 0.8f)
				.texOffs(33, 77).addBox(-0.55f, 7.9f, -3.05f, 1.1f, 2f, 0.3f)
				.texOffs(39, 77).addBox(-2.15f, 11f, -3.35f, 4.3f, 0.6f, 5.5f)
				.texOffs(62, 77).addBox(-1.7f, 10f, -3.65f, 3.4f, 0.65f, 0.6f),
				PartPose.offsetAndRotation(2.2f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(227, 21).addBox(-3.1f, -1.5f, -2f, 3.8f, 5.6f, 4f)
				.texOffs(2, 39).addBox(-3f, 3.7f, -1.9f, 3.6f, 3.2f, 3.8f)
				.texOffs(20, 39).addBox(-3.3f, 6.3f, -2.2f, 4.2f, 3.3f, 4.4f)
				.texOffs(41, 39).addBox(-2.7f, 6.8f, -2.45f, 1.3f, 1.4f, 0.35f)
				.texOffs(48, 39).addBox(-3f, 9f, -2.4f, 1f, 1.3f, 1.6f)
				.texOffs(57, 39).addBox(-1.8f, 9f, -2.4f, 1f, 1.3f, 1.6f)
				.texOffs(66, 39).addBox(-0.6f, 9f, -2.4f, 1f, 1.3f, 1.6f)
				.texOffs(75, 39).addBox(-3.65f, -2.8f, -2.55f, 4.9f, 2.3f, 5.1f)
				.texOffs(98, 39).addBox(-3.25f, -3.35f, -2.2f, 4.1f, 0.8f, 4.4f)
				.texOffs(118, 39).addBox(-3.7f, -1.9f, -2.95f, 5f, 0.7f, 0.65f)
				.texOffs(133, 39).addBox(-3.9f, -1.5f, -1.8f, 0.75f, 2.1f, 3.6f)
				.texOffs(145, 39).addBox(-2.5f, 3.8f, -2.3f, 2.5f, 1.1f, 0.6f)
				.texOffs(155, 39).addBox(-3.05f, 6.6f, -2.75f, 3.7f, 2.2f, 0.75f)
				.texOffs(167, 39).addBox(-3.2f, 6.35f, -2.85f, 4f, 0.4f, 0.55f)
				.texOffs(180, 39).addBox(-2.55f, 6.9f, -3.2f, 0.35f, 1.2f, 0.2f)
				.texOffs(185, 39).addBox(-1.85f, 6.9f, -3.2f, 0.35f, 1.2f, 0.2f)
				.texOffs(190, 39).addBox(-1.15f, 6.9f, -3.2f, 0.35f, 1.2f, 0.2f),
				PartPose.offsetAndRotation(-5f, 3f, 0f, 0f, 0f, 0f));
		PartDefinition p_staff = p_right_arm.addOrReplaceChild("staff", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1f, 10f, -0.5f, -0.25f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(195, 39).addBox(-0.1f, -1.5f, -2f, 3.8f, 5.6f, 4f)
				.texOffs(214, 39).addBox(0f, 3.7f, -1.9f, 3.6f, 3.2f, 3.8f)
				.texOffs(232, 39).addBox(-0.3f, 6.3f, -2.2f, 4.2f, 3.3f, 4.4f)
				.texOffs(2, 52).addBox(0.3f, 6.8f, -2.45f, 1.3f, 1.4f, 0.35f)
				.texOffs(9, 52).addBox(0f, 9f, -2.4f, 1f, 1.3f, 1.6f)
				.texOffs(18, 52).addBox(1.2f, 9f, -2.4f, 1f, 1.3f, 1.6f)
				.texOffs(27, 52).addBox(2.4f, 9f, -2.4f, 1f, 1.3f, 1.6f)
				.texOffs(36, 52).addBox(-0.5f, -2.6f, -2.5f, 4.6f, 2f, 5f)
				.texOffs(59, 52).addBox(-0.25f, -3f, -2.2f, 4.1f, 0.5f, 4.4f)
				.texOffs(79, 52).addBox(-0.65f, -2.8f, -2.55f, 4.9f, 2.3f, 5.1f)
				.texOffs(102, 52).addBox(-0.25f, -3.35f, -2.2f, 4.1f, 0.8f, 4.4f)
				.texOffs(122, 52).addBox(-0.7f, -1.9f, -2.95f, 5f, 0.7f, 0.65f)
				.texOffs(137, 52).addBox(3.65f, -1.5f, -1.8f, 0.75f, 2.1f, 3.6f)
				.texOffs(149, 52).addBox(0.5f, 3.8f, -2.3f, 2.5f, 1.1f, 0.6f)
				.texOffs(159, 52).addBox(-0.05f, 6.6f, -2.75f, 3.7f, 2.2f, 0.75f)
				.texOffs(171, 52).addBox(-0.2f, 6.35f, -2.85f, 4f, 0.4f, 0.55f)
				.texOffs(184, 52).addBox(0.45f, 6.9f, -3.2f, 0.35f, 1.2f, 0.2f)
				.texOffs(189, 52).addBox(1.15f, 6.9f, -3.2f, 0.35f, 1.2f, 0.2f)
				.texOffs(194, 52).addBox(1.85f, 6.9f, -3.2f, 0.35f, 1.2f, 0.2f),
				PartPose.offsetAndRotation(5f, 3f, 0f, 0f, 0f, 0f));
		PartDefinition p_lantern = p_left_arm.addOrReplaceChild("lantern", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1f, 11f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(CollectorEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float bob = Mth.sin(age * 0.08f) * 0.7f;
		body.y = 2f + bob;
		rightArm.y = 3f + bob;
		leftArm.y = 3f + bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;
		head.zRot = 0;
		body.xRot = 0.05f + limbDistance * 0.2f;
		coat.xRot = 0.08f + limbDistance * 0.4f + Mth.sin(age * 0.1f) * 0.04f;
		tail.xRot = 0.15f + limbDistance * 0.4f + Mth.sin(age * 0.12f + 1f) * 0.08f;
		tail.zRot = Mth.sin(age * 0.11f) * 0.12f;
		// net held up and ready, lantern swinging
		rightArm.xRot = -0.4f + Mth.sin(age * 0.06f) * 0.06f;
		rightArm.yRot = 0;
		rightArm.zRot = 0.08f;
		staff.xRot = -0.25f;
		leftArm.xRot = -0.2f;
		leftArm.yRot = 0;
		leftArm.zRot = -0.1f;
		lantern.xRot = 0.2f - leftArm.xRot + Mth.sin(age * 0.15f) * 0.15f;
		lantern.zRot = Mth.cos(age * 0.12f) * 0.1f;
		int pose = e.pose();
		if (e.dazed()) {
			head.xRot = 0.4f;
			head.zRot = Mth.sin(age * 0.2f) * 0.3f;
			rightArm.xRot = 0.3f;
			leftArm.xRot = 0.3f;
			staff.xRot = 0.6f;
		} else if (pose > 0 && pose <= 14) {
			// lobs a jar with the lantern hand
			float t = 1f - pose / 14f;
			float wind = Mth.clamp(t / 0.5f, 0f, 1f), fling = Mth.clamp((t - 0.5f) / 0.3f, 0f, 1f);
			leftArm.xRot = Mth.lerp(fling, -2.6f * wind, -1.1f);
			body.xRot += 0.15f * fling;
		} else if (pose > 100) {
			// a big two-handed sweep of the net
			float t = 1f - (pose - 100) / 12f;
			float up = Mth.clamp(t / 0.4f, 0f, 1f), down = Mth.clamp((t - 0.4f) / 0.3f, 0f, 1f);
			rightArm.xRot = Mth.lerp(down, -2.8f * up, -0.6f);
			rightArm.yRot = 0.6f * down;
			staff.xRot = Mth.lerp(down, -0.25f, 0.6f);
			body.xRot += 0.2f * down;
		}
	}
}
