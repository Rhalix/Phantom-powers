package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RageWyvernEntity;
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

/** The Rage Wyvern: beating wings, a snaking neck and tail, jaws open to breathe fire, the amulet glowing on its chest. */
@SuppressWarnings("unused")
public class RageWyvernModel extends HierarchicalModel<RageWyvernEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("rage_wyvern"), "main");
	private final ModelPart root, body, neck, head, jaw, leftWing, leftTip, rightWing, rightTip, tail, tail2, tail3, rightLeg, leftLeg, rightFoot, leftFoot;

	public RageWyvernModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.body = root.getChild("body");
		this.neck = body.getChild("neck");
		this.head = neck.getChild("head");
		this.jaw = head.getChild("jaw");
		this.leftWing = body.getChild("left_wing");
		this.leftTip = leftWing.getChild("left_wing_tip");
		this.rightWing = body.getChild("right_wing");
		this.rightTip = rightWing.getChild("right_wing_tip");
		this.tail = body.getChild("tail");
		this.tail2 = tail.getChild("tail2");
		this.tail3 = tail2.getChild("tail3");
		this.rightLeg = body.getChild("right_leg");
		this.leftLeg = body.getChild("left_leg");
		this.rightFoot = rightLeg.getChild("right_foot");
		this.leftFoot = leftLeg.getChild("left_foot");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-5f, -5f, -9f, 10f, 10f, 18f)
				.texOffs(61, 2).addBox(-4f, 2.7f, -8f, 8f, 2.8f, 15f),
				PartPose.offsetAndRotation(0f, 8f, 0f, 0f, 0f, 0f));
		PartDefinition p_spines = p_body.addOrReplaceChild("spines", CubeListBuilder.create()
				.texOffs(110, 2).addBox(-0.6f, -2.4f, -7f, 1.2f, 2.8f, 2.3f)
				.texOffs(120, 2).addBox(-0.6f, -2.4f, -3.9f, 1.2f, 2.8f, 2.3f)
				.texOffs(130, 2).addBox(-0.6f, -2.4f, -0.8f, 1.2f, 2.8f, 2.3f)
				.texOffs(140, 2).addBox(-0.6f, -2.4f, 2.3f, 1.2f, 2.8f, 2.3f)
				.texOffs(150, 2).addBox(-0.6f, -2.4f, 5.4f, 1.2f, 2.8f, 2.3f),
				PartPose.offsetAndRotation(0f, -5f, 0f, 0f, 0f, 0f));
		PartDefinition p_amulet = p_body.addOrReplaceChild("amulet", CubeListBuilder.create()
				.texOffs(160, 2).addBox(-1.6f, 0f, -1.2f, 3.2f, 3.2f, 0.8f)
				.texOffs(171, 2).addBox(-0.85f, 0.7f, -1.5f, 1.7f, 1.7f, 0.5f),
				PartPose.offsetAndRotation(0f, -1f, -9f, 0f, 0f, 0f));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(179, 2).addBox(-3f, -16f, -7f, 6f, 18f, 6f)
				.texOffs(206, 2).addBox(-2.3f, -15f, -7.35f, 4.6f, 17f, 0.5f)
				.texOffs(220, 2).addBox(-0.7f, -16f, -0.3f, 1.4f, 2.3f, 2.3f)
				.texOffs(231, 2).addBox(-0.7f, -13.5f, -0.3f, 1.4f, 2.3f, 2.3f)
				.texOffs(242, 2).addBox(-0.7f, -11f, -0.3f, 1.4f, 2.3f, 2.3f)
				.texOffs(253, 2).addBox(-0.7f, -8.5f, -0.3f, 1.4f, 2.3f, 2.3f)
				.texOffs(264, 2).addBox(-0.7f, -6f, -0.3f, 1.4f, 2.3f, 2.3f)
				.texOffs(275, 2).addBox(-0.7f, -3.5f, -0.3f, 1.4f, 2.3f, 2.3f)
				.texOffs(286, 2).addBox(-0.7f, -1f, -0.3f, 1.4f, 2.3f, 2.3f),
				PartPose.offsetAndRotation(0f, -2f, -8f, -0.6f, 0f, 0f));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(297, 2).addBox(-4f, -5f, -7f, 8f, 8f, 7f)
				.texOffs(330, 2).addBox(-3.5f, -1.5f, -13f, 7f, 3.7f, 6.5f)
				.texOffs(360, 2).addBox(-3.6f, 1.4f, -12f, 0.5f, 1f, 0.5f)
				.texOffs(365, 2).addBox(-3.6f, 1.4f, -11.1f, 0.5f, 1f, 0.5f)
				.texOffs(370, 2).addBox(-3.6f, 1.4f, -10.2f, 0.5f, 1f, 0.5f)
				.texOffs(375, 2).addBox(-3.6f, 1.4f, -9.3f, 0.5f, 1f, 0.5f)
				.texOffs(380, 2).addBox(-3.6f, 1.4f, -8.4f, 0.5f, 1f, 0.5f)
				.texOffs(385, 2).addBox(-3.6f, 1.4f, -7.5f, 0.5f, 1f, 0.5f)
				.texOffs(390, 2).addBox(-4.35f, -2f, -1.4f, 0.7f, 2f, 1f)
				.texOffs(397, 2).addBox(-4.4f, -1.5f, -1.5f, 0.8f, 0.8f, 1.2f)
				.texOffs(404, 2).addBox(3.2f, 1.4f, -12f, 0.5f, 1f, 0.5f)
				.texOffs(409, 2).addBox(3.2f, 1.4f, -11.1f, 0.5f, 1f, 0.5f)
				.texOffs(414, 2).addBox(3.2f, 1.4f, -10.2f, 0.5f, 1f, 0.5f)
				.texOffs(419, 2).addBox(3.2f, 1.4f, -9.3f, 0.5f, 1f, 0.5f)
				.texOffs(424, 2).addBox(3.2f, 1.4f, -8.4f, 0.5f, 1f, 0.5f)
				.texOffs(429, 2).addBox(3.2f, 1.4f, -7.5f, 0.5f, 1f, 0.5f)
				.texOffs(434, 2).addBox(3.65f, -2f, -1.4f, 0.7f, 2f, 1f)
				.texOffs(441, 2).addBox(3.6f, -1.5f, -1.5f, 0.8f, 0.8f, 1.2f),
				PartPose.offsetAndRotation(0f, -14f, -6f, 0.55f, 0f, 0f));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(448, 2).addBox(-3f, -0.1f, -6f, 6f, 1.8f, 6.4f)
				.texOffs(476, 2).addBox(-2.9f, -0.7f, -5.5f, 0.5f, 0.8f, 0.5f)
				.texOffs(481, 2).addBox(-2.9f, -0.7f, -4.6f, 0.5f, 0.8f, 0.5f)
				.texOffs(486, 2).addBox(-2.9f, -0.7f, -3.7f, 0.5f, 0.8f, 0.5f)
				.texOffs(491, 2).addBox(-2.9f, -0.7f, -2.8f, 0.5f, 0.8f, 0.5f)
				.texOffs(496, 2).addBox(-2.9f, -0.7f, -1.9f, 0.5f, 0.8f, 0.5f)
				.texOffs(501, 2).addBox(-2.9f, -0.7f, -1f, 0.5f, 0.8f, 0.5f)
				.texOffs(506, 2).addBox(2.5f, -0.7f, -5.5f, 0.5f, 0.8f, 0.5f)
				.texOffs(2, 33).addBox(2.5f, -0.7f, -4.6f, 0.5f, 0.8f, 0.5f)
				.texOffs(7, 33).addBox(2.5f, -0.7f, -3.7f, 0.5f, 0.8f, 0.5f)
				.texOffs(12, 33).addBox(2.5f, -0.7f, -2.8f, 0.5f, 0.8f, 0.5f)
				.texOffs(17, 33).addBox(2.5f, -0.7f, -1.9f, 0.5f, 0.8f, 0.5f)
				.texOffs(22, 33).addBox(2.5f, -0.7f, -1f, 0.5f, 0.8f, 0.5f),
				PartPose.offsetAndRotation(0f, 2f, -7f, 0.15f, 0f, 0f));
		PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
				.texOffs(27, 33).addBox(-0.9f, -4f, -0.9f, 1.8f, 4f, 1.8f)
				.texOffs(38, 33).addBox(-0.7f, -6.3f, -0.4f, 1.4f, 2.6f, 1.4f)
				.texOffs(47, 33).addBox(-0.4f, -7.7f, 0.1f, 0.8f, 1.6f, 0.8f),
				PartPose.offsetAndRotation(2.5f, -3.5f, -2f, 0.7f, 0.25f, 0f));
		PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
				.texOffs(54, 33).addBox(-0.9f, -4f, -0.9f, 1.8f, 4f, 1.8f)
				.texOffs(65, 33).addBox(-0.7f, -6.3f, -0.4f, 1.4f, 2.6f, 1.4f)
				.texOffs(74, 33).addBox(-0.4f, -7.7f, 0.1f, 0.8f, 1.6f, 0.8f),
				PartPose.offsetAndRotation(-2.5f, -3.5f, -2f, 0.7f, -0.25f, 0f));
		PartDefinition p_left_wing = p_body.addOrReplaceChild("left_wing", CubeListBuilder.create()
				.texOffs(81, 33).addBox(0f, 0f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(91, 33).addBox(0f, 0f, 0.5f, 2.275f, 10f, 0.55f)
				.texOffs(100, 33).addBox(2.275f, -1.3f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(110, 33).addBox(2.275f, -1.3f, 0.5f, 2.275f, 8.2f, 0.55f)
				.texOffs(119, 33).addBox(4.55f, -2.6f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(129, 33).addBox(4.55f, -2.6f, 0.5f, 2.275f, 6.4f, 0.55f)
				.texOffs(138, 33).addBox(6.825f, -3.9f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(148, 33).addBox(6.825f, -3.9f, 0.5f, 2.275f, 4.6f, 0.55f),
				PartPose.offsetAndRotation(5f, -4f, -4f, 0f, 0f, 0f));
		PartDefinition p_left_wing_tip = p_left_wing.addOrReplaceChild("left_wing_tip", CubeListBuilder.create()
				.texOffs(157, 33).addBox(0f, 0f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(166, 33).addBox(0f, 0f, 0.5f, 1.95f, 10f, 0.55f)
				.texOffs(174, 33).addBox(1.95f, -1.3f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(183, 33).addBox(1.95f, -1.3f, 0.5f, 1.95f, 8.2f, 0.55f)
				.texOffs(191, 33).addBox(3.9f, -2.6f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(200, 33).addBox(3.9f, -2.6f, 0.5f, 1.95f, 6.4f, 0.55f)
				.texOffs(208, 33).addBox(5.85f, -3.9f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(217, 33).addBox(5.85f, -3.9f, 0.5f, 1.95f, 4.6f, 0.55f),
				PartPose.offsetAndRotation(9.1f, -4.7f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_wing = p_body.addOrReplaceChild("right_wing", CubeListBuilder.create()
				.texOffs(225, 33).addBox(-9.1f, 0f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(235, 33).addBox(-9.1f, 0f, 0.5f, 2.275f, 10f, 0.55f)
				.texOffs(244, 33).addBox(-6.825f, -1.3f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(254, 33).addBox(-6.825f, -1.3f, 0.5f, 2.275f, 8.2f, 0.55f)
				.texOffs(263, 33).addBox(-4.55f, -2.6f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(273, 33).addBox(-4.55f, -2.6f, 0.5f, 2.275f, 6.4f, 0.55f)
				.texOffs(282, 33).addBox(-2.275f, -3.9f, -0.1f, 2.275f, 0.65f, 1f)
				.texOffs(292, 33).addBox(-2.275f, -3.9f, 0.5f, 2.275f, 4.6f, 0.55f),
				PartPose.offsetAndRotation(-5f, -4f, -4f, 0f, 0f, 0f));
		PartDefinition p_right_wing_tip = p_right_wing.addOrReplaceChild("right_wing_tip", CubeListBuilder.create()
				.texOffs(301, 33).addBox(-7.8f, 0f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(310, 33).addBox(-7.8f, 0f, 0.5f, 1.95f, 10f, 0.55f)
				.texOffs(318, 33).addBox(-5.85f, -1.3f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(327, 33).addBox(-5.85f, -1.3f, 0.5f, 1.95f, 8.2f, 0.55f)
				.texOffs(335, 33).addBox(-3.9f, -2.6f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(344, 33).addBox(-3.9f, -2.6f, 0.5f, 1.95f, 6.4f, 0.55f)
				.texOffs(352, 33).addBox(-1.95f, -3.9f, -0.1f, 1.95f, 0.65f, 1f)
				.texOffs(361, 33).addBox(-1.95f, -3.9f, 0.5f, 1.95f, 4.6f, 0.55f),
				PartPose.offsetAndRotation(-9.1f, -4.7f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(369, 33).addBox(-3f, -2.5f, 0f, 6f, 5f, 10f)
				.texOffs(404, 33).addBox(-0.55f, -4.3f, 3f, 1.1f, 2f, 2f),
				PartPose.offsetAndRotation(0f, -2f, 9f, -0.1f, 0f, 0f));
		PartDefinition p_tail2 = p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(414, 33).addBox(-2f, -2f, 0f, 4f, 4f, 10f)
				.texOffs(445, 33).addBox(-0.55f, -3.8f, 3f, 1.1f, 2f, 2f),
				PartPose.offsetAndRotation(0f, 0.5f, 10f, 0.1f, 0f, 0f));
		PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(455, 33).addBox(-1f, -1.5f, 0f, 2f, 3f, 10f)
				.texOffs(482, 33).addBox(-0.55f, -3.3f, 3f, 1.1f, 2f, 2f)
				.texOffs(2, 51).addBox(-3f, 0f, 7f, 6f, 0.7f, 5f),
				PartPose.offsetAndRotation(0f, 0.5f, 10f, 0.1f, 0f, 0f));
		PartDefinition p_right_leg = p_body.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(27, 51).addBox(-2f, 0f, -2.5f, 4f, 7f, 5f),
				PartPose.offsetAndRotation(-4f, 3f, 4f, 0f, 0f, 0f));
		PartDefinition p_right_foot = p_right_leg.addOrReplaceChild("right_foot", CubeListBuilder.create()
				.texOffs(48, 51).addBox(-2.5f, 0f, -4.5f, 5f, 3f, 6f)
				.texOffs(73, 51).addBox(-2.2f, 1f, -5f, 1.2f, 2f, 1.5f)
				.texOffs(82, 51).addBox(-0.7f, 1f, -5f, 1.2f, 2f, 1.5f)
				.texOffs(91, 51).addBox(0.8f, 1f, -5f, 1.2f, 2f, 1.5f),
				PartPose.offsetAndRotation(0f, 7f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = p_body.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(100, 51).addBox(-2f, 0f, -2.5f, 4f, 7f, 5f),
				PartPose.offsetAndRotation(4f, 3f, 4f, 0f, 0f, 0f));
		PartDefinition p_left_foot = p_left_leg.addOrReplaceChild("left_foot", CubeListBuilder.create()
				.texOffs(121, 51).addBox(-2.5f, 0f, -4.5f, 5f, 3f, 6f)
				.texOffs(146, 51).addBox(-2.2f, 1f, -5f, 1.2f, 2f, 1.5f)
				.texOffs(155, 51).addBox(-0.7f, 1f, -5f, 1.2f, 2f, 1.5f)
				.texOffs(164, 51).addBox(0.8f, 1f, -5f, 1.2f, 2f, 1.5f),
				PartPose.offsetAndRotation(0f, 7f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_front_leg = p_body.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
				.texOffs(173, 51).addBox(-1.6f, 0f, -1.6f, 3.2f, 8f, 3.2f)
				.texOffs(189, 51).addBox(-2f, 7f, -3f, 4f, 2f, 5f),
				PartPose.offsetAndRotation(-4f, 3f, -6f, 0f, 0f, 0f));
		PartDefinition p_left_front_leg = p_body.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
				.texOffs(210, 51).addBox(-1.6f, 0f, -1.6f, 3.2f, 8f, 3.2f)
				.texOffs(226, 51).addBox(-2f, 7f, -3f, 4f, 2f, 5f),
				PartPose.offsetAndRotation(4f, 3f, -6f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 512, 512);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(RageWyvernEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		int pose = e.pose();
		boolean dazed = e.dazed();
		boolean diving = pose > 300;
		float rate = e.berserk() ? 0.42f : 0.3f;
		float flap = Mth.sin(age * rate);
		float bob = -flap * 1.2f;
		body.y = 8f + bob;
		body.xRot = diving ? 0.45f : -0.05f + limbDistance * 0.15f;
		body.zRot = 0;
		body.yRot = 0;
		// wings: big beats, the tips lagging behind; swept back in a dive, drooping when dazed
		float beat = diving ? -0.25f : dazed ? 0.55f + Mth.sin(age * 0.1f) * 0.05f : flap * 0.75f;
		leftWing.zRot = beat;
		rightWing.zRot = -beat;
		float tipLag = diving ? 0.1f : dazed ? 0.4f : Mth.sin(age * rate - 0.9f) * 0.55f;
		leftTip.zRot = tipLag;
		rightTip.zRot = -tipLag;
		leftWing.yRot = diving ? -0.7f : 0f;
		rightWing.yRot = diving ? 0.7f : 0f;
		// neck and head follow where it looks
		float hy = headYaw * Mth.DEG_TO_RAD, hp = headPitch * Mth.DEG_TO_RAD;
		neck.yRot = hy * 0.5f;
		neck.xRot = -0.6f + hp * 0.3f + Mth.sin(age * 0.08f) * 0.05f;
		head.yRot = hy * 0.5f;
		head.xRot = 0.55f + hp * 0.5f;
		head.zRot = 0;
		jaw.xRot = 0.15f + Mth.sin(age * 0.07f) * 0.05f;
		// tail snakes
		tail.yRot = Mth.sin(age * 0.12f) * 0.2f;
		tail2.yRot = Mth.sin(age * 0.12f - 0.8f) * 0.25f;
		tail3.yRot = Mth.sin(age * 0.12f - 1.6f) * 0.3f;
		tail.xRot = -0.1f + (diving ? -0.3f : 0f);
		tail2.xRot = 0.1f;
		tail3.xRot = 0.1f;
		// legs tucked up while flying
		rightLeg.xRot = 0.9f;
		leftLeg.xRot = 0.9f;
		rightFoot.xRot = 0.6f;
		leftFoot.xRot = 0.6f;
		if (dazed) {
			neck.xRot = 0.2f;
			head.xRot = 0.5f;
			head.zRot = Mth.sin(age * 0.2f) * 0.3f;
			jaw.xRot = 0.5f;
			rightLeg.xRot = 0.2f;
			leftLeg.xRot = 0.2f;
			tail.xRot = 0.25f;
		} else if (pose > 0 && pose <= 40) {
			// breathing fire: neck thrust forward, jaws wide
			neck.xRot = -0.25f + hp * 0.4f;
			head.xRot = 0.2f + hp * 0.4f;
			jaw.xRot = 0.9f;
		} else if (pose > 100 && pose <= 112) {
			// tail swipe: the whole body twists
			float t = 1f - (pose - 100) / 12f;
			float s = Mth.sin(t * Mth.PI);
			body.yRot = s * 0.9f;
			tail.yRot = -s * 0.7f;
			tail2.yRot = -s * 0.7f;
			tail3.yRot = -s * 0.6f;
		} else if (pose > 200 && pose <= 230) {
			// roar: head thrown back, jaws open, wings spread wide
			neck.xRot = -1.1f;
			head.xRot = 0.1f;
			jaw.xRot = 1.0f;
			head.zRot = Mth.sin(age * 2f) * 0.05f;
			leftWing.zRot = -0.2f;
			rightWing.zRot = 0.2f;
			leftTip.zRot = 0.1f;
			rightTip.zRot = -0.1f;
		}
	}
}
