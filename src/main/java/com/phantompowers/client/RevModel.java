package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RevEntity;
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

/** Rev on his black sport bike: spinning wheels, engine rumble, tucked riding pose, leaning into a ram. */
@SuppressWarnings("unused")
public class RevModel extends HierarchicalModel<RevEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("rev"), "main");
	private final ModelPart root;
	private final ModelPart bike, frontWheel, rearWheel, body, head, rightArm, leftArm, rightLeg, leftLeg;

	public RevModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.bike = root.getChild("bike");
		this.frontWheel = bike.getChild("front_wheel");
		this.rearWheel = bike.getChild("rear_wheel");
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_bike = r.addOrReplaceChild("bike", CubeListBuilder.create()
				.texOffs(143, 21).addBox(-3.5f, 6f, -4f, 7f, 4.5f, 10f)
				.texOffs(180, 21).addBox(-3.4f, 6.1f, 5.2f, 6.8f, 1.6f, 9f)
				.texOffs(215, 21).addBox(-3.2f, 10.5f, -1f, 6.4f, 5.5f, 9f)
				.texOffs(249, 21).addBox(-3.7f, 12f, -7f, 1f, 1f, 20f)
				.texOffs(294, 21).addBox(2.7f, 12f, -7f, 1f, 1f, 20f)
				.texOffs(339, 21).addBox(-3.5f, 11.5f, 0.3f, 7f, 0.4f, 6.7f)
				.texOffs(370, 21).addBox(-3.5f, 13f, 0.3f, 7f, 0.4f, 6.7f)
				.texOffs(401, 21).addBox(-3.5f, 14.5f, 0.3f, 7f, 0.4f, 6.7f)
				.texOffs(432, 21).addBox(-3.75f, 7f, -2f, 0.4f, 3.5f, 5f)
				.texOffs(446, 21).addBox(3.35f, 7f, -2f, 0.4f, 3.5f, 5f)
				.texOffs(460, 21).addBox(-2.6f, 5.4f, -13.3f, 2.3f, 2.6f, 2f)
				.texOffs(472, 21).addBox(-2.4f, 5.6f, -13.55f, 1.9f, 2.2f, 0.4f)
				.texOffs(480, 21).addBox(1f, 5.4f, -13.3f, 2.3f, 2.6f, 2f)
				.texOffs(492, 21).addBox(1.2f, 5.6f, -13.55f, 1.9f, 2.2f, 0.4f)
				.texOffs(2, 45).addBox(-4.5f, 14.3f, 3f, 1.5f, 1.5f, 14f)
				.texOffs(36, 45).addBox(-4.3f, 14.5f, 16.9f, 1.1f, 1.1f, 0.3f)
				.texOffs(42, 45).addBox(-4.5f, 16.4f, 3f, 1.5f, 1.5f, 14f)
				.texOffs(76, 45).addBox(-4.3f, 16.6f, 16.9f, 1.1f, 1.1f, 0.3f)
				.texOffs(82, 45).addBox(3f, 14.3f, 3f, 1.5f, 1.5f, 14f)
				.texOffs(116, 45).addBox(3.2f, 14.5f, 16.9f, 1.1f, 1.1f, 0.3f)
				.texOffs(122, 45).addBox(3f, 16.4f, 3f, 1.5f, 1.5f, 14f)
				.texOffs(156, 45).addBox(3.2f, 16.6f, 16.9f, 1.1f, 1.1f, 0.3f)
				.texOffs(162, 45).addBox(-2f, 10f, 15f, 4f, 3f, 7f)
				.texOffs(187, 45).addBox(-1.5f, 9f, 21f, 3f, 2f, 6f)
				.texOffs(208, 45).addBox(-2.5f, 10f, 26f, 3f, 2f, 5f)
				.texOffs(227, 45).addBox(-1f, 9f, 30f, 2f, 1.3f, 5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_windscreen = p_bike.addOrReplaceChild("windscreen", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 8f, -12f, -0.75f, 0f, 0f));
		PartDefinition p_tail = p_bike.addOrReplaceChild("tail", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 7.5f, 10f, -0.25f, 0f, 0f));
		PartDefinition p_muffler = p_bike.addOrReplaceChild("muffler", CubeListBuilder.create(),
				PartPose.offsetAndRotation(2.5f, 14f, 4f, -0.25f, 0f, 0f));
		PartDefinition p_fork = p_bike.addOrReplaceChild("fork", CubeListBuilder.create()
				.texOffs(244, 45).addBox(-2.8f, -1f, -1f, 1.1f, 12f, 1.1f)
				.texOffs(252, 45).addBox(1.7f, -1f, -1f, 1.1f, 12f, 1.1f),
				PartPose.offsetAndRotation(0f, 7f, -11f, -0.38f, 0f, 0f));
		PartDefinition p_handlebars = p_bike.addOrReplaceChild("handlebars", CubeListBuilder.create()
				.texOffs(260, 45).addBox(-0.5f, -2f, -0.5f, 1f, 3f, 1f)
				.texOffs(267, 45).addBox(-6f, -3f, -0.6f, 12f, 1f, 1.2f)
				.texOffs(297, 45).addBox(-6f, -3f, -0.8f, 2f, 1.4f, 1.6f)
				.texOffs(308, 45).addBox(4f, -3f, -0.8f, 2f, 1.4f, 1.6f),
				PartPose.offsetAndRotation(0f, 8f, -10f, 0f, 0f, 0f));
		PartDefinition p_front_wheel = p_bike.addOrReplaceChild("front_wheel", CubeListBuilder.create()
				.texOffs(319, 45).addBox(-2f, -1.5f, -1.5f, 4f, 3f, 3f)
				.texOffs(336, 45).addBox(-0.6f, -2.5f, -2.5f, 1f, 5f, 5f),
				PartPose.offsetAndRotation(0f, 18f, -16.5f, 0f, 0f, 0f));
		PartDefinition p_front_wheel_t0 = p_front_wheel.addOrReplaceChild("front_wheel_t0", CubeListBuilder.create()
				.texOffs(351, 45).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(368, 45).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_front_wheel_t1 = p_front_wheel.addOrReplaceChild("front_wheel_t1", CubeListBuilder.create()
				.texOffs(381, 45).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(398, 45).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.45f, 0f, 0f));
		PartDefinition p_front_wheel_t2 = p_front_wheel.addOrReplaceChild("front_wheel_t2", CubeListBuilder.create()
				.texOffs(411, 45).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(428, 45).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.9f, 0f, 0f));
		PartDefinition p_front_wheel_t3 = p_front_wheel.addOrReplaceChild("front_wheel_t3", CubeListBuilder.create()
				.texOffs(441, 45).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(458, 45).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 1.35f, 0f, 0f));
		PartDefinition p_front_wheel_t4 = p_front_wheel.addOrReplaceChild("front_wheel_t4", CubeListBuilder.create()
				.texOffs(471, 45).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(488, 45).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 1.8f, 0f, 0f));
		PartDefinition p_front_wheel_t5 = p_front_wheel.addOrReplaceChild("front_wheel_t5", CubeListBuilder.create()
				.texOffs(2, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(19, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 2.24f, 0f, 0f));
		PartDefinition p_front_wheel_t6 = p_front_wheel.addOrReplaceChild("front_wheel_t6", CubeListBuilder.create()
				.texOffs(32, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(49, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 2.69f, 0f, 0f));
		PartDefinition p_front_wheel_t7 = p_front_wheel.addOrReplaceChild("front_wheel_t7", CubeListBuilder.create()
				.texOffs(62, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(79, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 3.14f, 0f, 0f));
		PartDefinition p_front_wheel_t8 = p_front_wheel.addOrReplaceChild("front_wheel_t8", CubeListBuilder.create()
				.texOffs(92, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(109, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 3.59f, 0f, 0f));
		PartDefinition p_front_wheel_t9 = p_front_wheel.addOrReplaceChild("front_wheel_t9", CubeListBuilder.create()
				.texOffs(122, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(139, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 4.04f, 0f, 0f));
		PartDefinition p_front_wheel_t10 = p_front_wheel.addOrReplaceChild("front_wheel_t10", CubeListBuilder.create()
				.texOffs(152, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(169, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 4.49f, 0f, 0f));
		PartDefinition p_front_wheel_t11 = p_front_wheel.addOrReplaceChild("front_wheel_t11", CubeListBuilder.create()
				.texOffs(182, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(199, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 4.94f, 0f, 0f));
		PartDefinition p_front_wheel_t12 = p_front_wheel.addOrReplaceChild("front_wheel_t12", CubeListBuilder.create()
				.texOffs(212, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(229, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 5.39f, 0f, 0f));
		PartDefinition p_front_wheel_t13 = p_front_wheel.addOrReplaceChild("front_wheel_t13", CubeListBuilder.create()
				.texOffs(242, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(259, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 5.83f, 0f, 0f));
		PartDefinition p_front_wheel_s0 = p_front_wheel.addOrReplaceChild("front_wheel_s0", CubeListBuilder.create()
				.texOffs(272, 64).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_front_wheel_s1 = p_front_wheel.addOrReplaceChild("front_wheel_s1", CubeListBuilder.create()
				.texOffs(279, 64).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.79f, 0f, 0f));
		PartDefinition p_front_wheel_s2 = p_front_wheel.addOrReplaceChild("front_wheel_s2", CubeListBuilder.create()
				.texOffs(286, 64).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 1.57f, 0f, 0f));
		PartDefinition p_front_wheel_s3 = p_front_wheel.addOrReplaceChild("front_wheel_s3", CubeListBuilder.create()
				.texOffs(293, 64).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 2.36f, 0f, 0f));
		PartDefinition p_rear_wheel = p_bike.addOrReplaceChild("rear_wheel", CubeListBuilder.create()
				.texOffs(300, 64).addBox(-2f, -1.5f, -1.5f, 4f, 3f, 3f)
				.texOffs(317, 64).addBox(-0.6f, -2.5f, -2.5f, 1f, 5f, 5f),
				PartPose.offsetAndRotation(0f, 18f, 13f, 0f, 0f, 0f));
		PartDefinition p_rear_wheel_t0 = p_rear_wheel.addOrReplaceChild("rear_wheel_t0", CubeListBuilder.create()
				.texOffs(332, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(349, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_rear_wheel_t1 = p_rear_wheel.addOrReplaceChild("rear_wheel_t1", CubeListBuilder.create()
				.texOffs(362, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(379, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.45f, 0f, 0f));
		PartDefinition p_rear_wheel_t2 = p_rear_wheel.addOrReplaceChild("rear_wheel_t2", CubeListBuilder.create()
				.texOffs(392, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(409, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.9f, 0f, 0f));
		PartDefinition p_rear_wheel_t3 = p_rear_wheel.addOrReplaceChild("rear_wheel_t3", CubeListBuilder.create()
				.texOffs(422, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(439, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 1.35f, 0f, 0f));
		PartDefinition p_rear_wheel_t4 = p_rear_wheel.addOrReplaceChild("rear_wheel_t4", CubeListBuilder.create()
				.texOffs(452, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(469, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 1.8f, 0f, 0f));
		PartDefinition p_rear_wheel_t5 = p_rear_wheel.addOrReplaceChild("rear_wheel_t5", CubeListBuilder.create()
				.texOffs(482, 64).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(499, 64).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 2.24f, 0f, 0f));
		PartDefinition p_rear_wheel_t6 = p_rear_wheel.addOrReplaceChild("rear_wheel_t6", CubeListBuilder.create()
				.texOffs(2, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(19, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 2.69f, 0f, 0f));
		PartDefinition p_rear_wheel_t7 = p_rear_wheel.addOrReplaceChild("rear_wheel_t7", CubeListBuilder.create()
				.texOffs(32, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(49, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 3.14f, 0f, 0f));
		PartDefinition p_rear_wheel_t8 = p_rear_wheel.addOrReplaceChild("rear_wheel_t8", CubeListBuilder.create()
				.texOffs(62, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(79, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 3.59f, 0f, 0f));
		PartDefinition p_rear_wheel_t9 = p_rear_wheel.addOrReplaceChild("rear_wheel_t9", CubeListBuilder.create()
				.texOffs(92, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(109, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 4.04f, 0f, 0f));
		PartDefinition p_rear_wheel_t10 = p_rear_wheel.addOrReplaceChild("rear_wheel_t10", CubeListBuilder.create()
				.texOffs(122, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(139, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 4.49f, 0f, 0f));
		PartDefinition p_rear_wheel_t11 = p_rear_wheel.addOrReplaceChild("rear_wheel_t11", CubeListBuilder.create()
				.texOffs(152, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(169, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 4.94f, 0f, 0f));
		PartDefinition p_rear_wheel_t12 = p_rear_wheel.addOrReplaceChild("rear_wheel_t12", CubeListBuilder.create()
				.texOffs(182, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(199, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 5.39f, 0f, 0f));
		PartDefinition p_rear_wheel_t13 = p_rear_wheel.addOrReplaceChild("rear_wheel_t13", CubeListBuilder.create()
				.texOffs(212, 77).addBox(-2f, -6f, -1.5f, 4f, 2f, 3f)
				.texOffs(229, 77).addBox(-1f, -4.4f, -1.2f, 2f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 5.83f, 0f, 0f));
		PartDefinition p_rear_wheel_s0 = p_rear_wheel.addOrReplaceChild("rear_wheel_s0", CubeListBuilder.create()
				.texOffs(242, 77).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_rear_wheel_s1 = p_rear_wheel.addOrReplaceChild("rear_wheel_s1", CubeListBuilder.create()
				.texOffs(249, 77).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.79f, 0f, 0f));
		PartDefinition p_rear_wheel_s2 = p_rear_wheel.addOrReplaceChild("rear_wheel_s2", CubeListBuilder.create()
				.texOffs(256, 77).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 1.57f, 0f, 0f));
		PartDefinition p_rear_wheel_s3 = p_rear_wheel.addOrReplaceChild("rear_wheel_s3", CubeListBuilder.create()
				.texOffs(263, 77).addBox(-0.35f, -4.5f, -0.35f, 1f, 9f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 2.36f, 0f, 0f));
		PartDefinition p_ffender0 = p_bike.addOrReplaceChild("ffender0", CubeListBuilder.create()
				.texOffs(270, 77).addBox(-2f, -7.5f, -1.6f, 4f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 18f, -16.5f, -0.7f, 0f, 0f));
		PartDefinition p_ffender1 = p_bike.addOrReplaceChild("ffender1", CubeListBuilder.create()
				.texOffs(287, 77).addBox(-2f, -7.5f, -1.6f, 4f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 18f, -16.5f, -0.3f, 0f, 0f));
		PartDefinition p_ffender2 = p_bike.addOrReplaceChild("ffender2", CubeListBuilder.create()
				.texOffs(304, 77).addBox(-2f, -7.5f, -1.6f, 4f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 18f, -16.5f, 0.1f, 0f, 0f));
		PartDefinition p_ffender3 = p_bike.addOrReplaceChild("ffender3", CubeListBuilder.create()
				.texOffs(321, 77).addBox(-2f, -7.5f, -1.6f, 4f, 1f, 3f),
				PartPose.offsetAndRotation(0f, 18f, -16.5f, 0.5f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-3.9f, -12.5f, -2f, 7.8f, 8f, 4f)
				.texOffs(29, 2).addBox(-4.2f, -12.7f, -2.6f, 2.3f, 9.4f, 5.1f)
				.texOffs(47, 2).addBox(-4.2f, -3.5f, -2.5f, 2.3f, 5.5f, 5f)
				.texOffs(65, 2).addBox(1.9f, -12.7f, -2.6f, 2.3f, 9.4f, 5.1f)
				.texOffs(83, 2).addBox(1.9f, -3.5f, -2.5f, 2.3f, 5.5f, 5f)
				.texOffs(101, 2).addBox(-4f, -12.3f, 1.7f, 8f, 10f, 0.9f)
				.texOffs(122, 2).addBox(-4.1f, -4.5f, -2.45f, 8.2f, 1.2f, 4.9f)
				.texOffs(152, 2).addBox(-1f, -4.6f, -2.75f, 2f, 1.5f, 0.5f),
				PartPose.offsetAndRotation(0f, 9f, 3.5f, 0.75f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(160, 2).addBox(-4f, -8f, -3.7f, 8f, 8f, 7.4f),
				PartPose.offsetAndRotation(0f, -12.5f, 0f, -0.85f, 0f, 0f));
		PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create()
				.texOffs(194, 2).addBox(-4.25f, -9f, -4f, 8.5f, 2f, 8f)
				.texOffs(230, 2).addBox(-4.25f, -7f, 2.5f, 8.5f, 8.2f, 1.5f)
				.texOffs(253, 2).addBox(-4.3f, -7f, -2.6f, 1.2f, 7.4f, 6f)
				.texOffs(271, 2).addBox(3.1f, -7f, -2.6f, 1.2f, 7.4f, 6f)
				.texOffs(289, 2).addBox(-3.4f, -7.7f, -4.15f, 1.6f, 2.3f, 0.7f)
				.texOffs(297, 2).addBox(-1.7f, -7.7f, -4.15f, 1.6f, 1.3f, 0.7f)
				.texOffs(305, 2).addBox(0.2f, -7.7f, -4.15f, 1.6f, 2f, 0.7f)
				.texOffs(313, 2).addBox(2f, -7.7f, -4.15f, 1.6f, 1.3f, 0.7f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(321, 2).addBox(-2f, -1f, -2f, 3f, 6.2f, 4f)
				.texOffs(338, 2).addBox(-1.95f, 5f, -1.9f, 2.9f, 3.2f, 3.8f)
				.texOffs(355, 2).addBox(-1.8f, 8.1f, -1.6f, 2.6f, 1.4f, 3.2f)
				.texOffs(370, 2).addBox(-1.95f, 9.3f, -1.8f, 2.9f, 2.5f, 3.6f)
				.texOffs(386, 2).addBox(-1.8f, 11.6f, -1.6f, 2.6f, 0.7f, 3.2f)
				.texOffs(401, 2).addBox(-0.95f, 10f, -1.94f, 0.7f, 0.7f, 0.25f),
				PartPose.offsetAndRotation(-5f, 1.2f, -3.6f, -0.75f, 0.15f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(479, 2).addBox(-1f, -1f, -2f, 3f, 6.2f, 4f)
				.texOffs(2, 21).addBox(-0.95f, 5f, -1.9f, 2.9f, 3.2f, 3.8f)
				.texOffs(19, 21).addBox(-0.8f, 8.1f, -1.6f, 2.6f, 1.4f, 3.2f)
				.texOffs(34, 21).addBox(-0.95f, 9.3f, -1.8f, 2.9f, 2.5f, 3.6f)
				.texOffs(50, 21).addBox(-0.8f, 11.6f, -1.6f, 2.6f, 0.7f, 3.2f)
				.texOffs(65, 21).addBox(0.05f, 10f, -1.94f, 0.7f, 0.7f, 0.25f),
				PartPose.offsetAndRotation(5f, 1.2f, -3.6f, -0.75f, -0.15f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(406, 2).addBox(-1.8f, 0f, -1.9f, 3.6f, 5.5f, 3.8f),
				PartPose.offsetAndRotation(-2.4f, 9f, 4f, -1f, 0.25f, 0f));
		PartDefinition p_right_shin = p_right_leg.addOrReplaceChild("right_shin", CubeListBuilder.create()
				.texOffs(424, 2).addBox(-1.7f, 0f, -1.9f, 3.4f, 5.8f, 3.8f)
				.texOffs(442, 2).addBox(-1.9f, 4.5f, -2.7f, 3.8f, 1.6f, 4.9f)
				.texOffs(463, 2).addBox(-0.9f, 1f, -2.02f, 1.8f, 0.7f, 0.22f)
				.texOffs(471, 2).addBox(-0.9f, 3.4f, -2.02f, 1.8f, 0.7f, 0.22f),
				PartPose.offsetAndRotation(0f, 5.5f, 0f, 1.9f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(70, 21).addBox(-1.8f, 0f, -1.9f, 3.6f, 5.5f, 3.8f),
				PartPose.offsetAndRotation(2.4f, 9f, 4f, -1f, -0.25f, 0f));
		PartDefinition p_left_shin = p_left_leg.addOrReplaceChild("left_shin", CubeListBuilder.create()
				.texOffs(88, 21).addBox(-1.7f, 0f, -1.9f, 3.4f, 5.8f, 3.8f)
				.texOffs(106, 21).addBox(-1.9f, 4.5f, -2.7f, 3.8f, 1.6f, 4.9f)
				.texOffs(127, 21).addBox(-0.9f, 1f, -2.02f, 1.8f, 0.7f, 0.22f)
				.texOffs(135, 21).addBox(-0.9f, 3.4f, -2.02f, 1.8f, 0.7f, 0.22f),
				PartPose.offsetAndRotation(0f, 5.5f, 0f, 1.9f, 0f, 0f));
		return LayerDefinition.create(data, 512, 512);
	}

	/** Draw just the bike (for the rideable ghost bike): hide Rev, roll the wheels, rumble the engine. */
	public void poseBikeOnly(float wheelRoll, float age, boolean moving) {
		body.visible = false;
		rightArm.visible = false;
		leftArm.visible = false;
		rightLeg.visible = false;
		leftLeg.visible = false;
		frontWheel.xRot = -wheelRoll;
		rearWheel.xRot = -wheelRoll;
		bike.y = Mth.sin(age * 2.3f) * (moving ? 0.1f : 0.05f);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(RevEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		body.visible = rightArm.visible = leftArm.visible = rightLeg.visible = leftLeg.visible = true;
		float charge = e.charge();
		// wheels roll with movement; when revving the back wheel spins in place
		float roll = limbAngle * 1.6f + (charge > 0 ? age * 1.4f : 0);
		frontWheel.xRot = -roll;
		rearWheel.xRot = -roll - charge * age * 0.6f;
		// engine rumble
		float rumble = Mth.sin(age * 2.3f) * (0.12f + charge * 0.15f);
		bike.y = rumble;
		// tucked low over the bars, ducking lower for a ram
		body.xRot = 0.75f + charge * 0.2f;
		body.y = 9 + rumble;
		head.xRot = -0.85f - charge * 0.2f + headPitch * Mth.DEG_TO_RAD * 0.4f;
		head.yRot = headYaw * Mth.DEG_TO_RAD * 0.6f;
		float swing = Mth.sin(e.attackAnim * Mth.PI);
		rightArm.xRot = -0.75f - swing * 1.2f;
		rightArm.yRot = 0.15f - swing * 0.4f;
		rightArm.y = 1.2f + rumble;
		leftArm.xRot = -0.75f;
		leftArm.yRot = -0.15f;
		leftArm.y = 1.2f + rumble;
		rightLeg.y = 9 + rumble;
		leftLeg.y = 9 + rumble;
	}
}
