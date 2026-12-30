package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.WishkeeperEntity;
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

/** The Wishkeeper: a genie ghost with flowing black hair swept over one eye, a jeweled headband, a sky-blue top, lilac choker and belt, blue bangles and a long curling sky-blue smoke tail. */
public class WishkeeperModel extends HierarchicalModel<WishkeeperEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("wishkeeper"), "main");
	private final ModelPart root;
	private final ModelPart head, longHair, hairTip, rightLock, leftLock, body, tail1, tail2, tail3, tail4, tail5, tail6, rightArm, leftArm;

	public WishkeeperModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.head = root.getChild("head");
		ModelPart hair = head.getChild("hair");
		this.longHair = hair.getChild("long_hair");
		this.hairTip = longHair.getChild("hair_tip");
		this.rightLock = hair.getChild("right_lock");
		this.leftLock = hair.getChild("left_lock");
		this.body = root.getChild("body");
		this.tail1 = body.getChild("tail1");
		this.tail2 = tail1.getChild("tail2");
		this.tail3 = tail2.getChild("tail3");
		this.tail4 = tail3.getChild("tail4");
		this.tail5 = tail4.getChild("tail5");
		this.tail6 = tail5.getChild("tail6");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-3.5f, -8f, -3f, 7f, 8f, 6f)
				.texOffs(31, 2).addBox(0.1f, -5.8f, -3.08f, 2.65f, 2.25f, 0.16f)
				.texOffs(40, 2).addBox(0.7f, -5.5f, -3.19f, 1.15f, 1.5f, 0.15f)
				.texOffs(46, 2).addBox(0.85f, -5.45f, -3.29f, 0.35f, 0.45f, 0.12f)
				.texOffs(50, 2).addBox(-0.05f, -6.1f, -3.2f, 3f, 0.45f, 0.2f)
				.texOffs(60, 2).addBox(0.1f, -6.9f, -3.18f, 2.6f, 0.5f, 0.18f)
				.texOffs(69, 2).addBox(0.2f, -3.7f, -3.3f, 0.7f, 0.75f, 0.5f)
				.texOffs(75, 2).addBox(-1.8f, -2.8f, -3.13f, 3.8f, 1.4f, 0.2f)
				.texOffs(86, 2).addBox(-1.55f, -2.75f, -3.27f, 3.25f, 0.65f, 0.16f)
				.texOffs(96, 2).addBox(-0.8f, -1.55f, -3.25f, 2.4f, 0.35f, 0.2f),
				PartPose.offsetAndRotation(0f, -2f, 0f, 0f, 0f, 0f));
		PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create()
				.texOffs(105, 2).addBox(-4.5f, -9f, -4f, 9f, 3f, 8f)
				.texOffs(142, 2).addBox(-3.5f, -10f, -3f, 7f, 1f, 6f)
				.texOffs(171, 2).addBox(-4.5f, -7f, -4.2f, 4f, 4f, 1.4f)
				.texOffs(185, 2).addBox(-4.5f, -3f, -4.1f, 2.5f, 4f, 1.3f)
				.texOffs(196, 2).addBox(-4.7f, -7f, -3f, 1.5f, 8f, 7f)
				.texOffs(216, 2).addBox(3.2f, -7f, -2f, 1.5f, 8f, 6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_long_hair = p_hair.addOrReplaceChild("long_hair", CubeListBuilder.create()
				.texOffs(234, 2).addBox(-5.8f, 0f, 0f, 2f, 21f, 2.7f)
				.texOffs(2, 28).addBox(-3.9f, 0f, 0.3f, 2f, 23f, 2.7f)
				.texOffs(15, 28).addBox(-2f, 0f, 0.1f, 2f, 22f, 2.7f)
				.texOffs(28, 28).addBox(0f, 0f, 0.4f, 2f, 24f, 2.7f)
				.texOffs(41, 28).addBox(2f, 0f, 0.1f, 2f, 22f, 2.7f)
				.texOffs(54, 28).addBox(4f, 0f, 0f, 2f, 20f, 2.7f),
				PartPose.offsetAndRotation(0f, -7f, 2.4f, 0.05f, 0f, 0f));
		PartDefinition p_hair_tip = p_long_hair.addOrReplaceChild("hair_tip", CubeListBuilder.create()
				.texOffs(67, 28).addBox(-6f, 0f, 0f, 2f, 8f, 2.5f)
				.texOffs(79, 28).addBox(-4f, 2f, 0.4f, 2f, 9f, 2.5f)
				.texOffs(91, 28).addBox(-2f, 1f, 0.1f, 2f, 10f, 2.5f)
				.texOffs(103, 28).addBox(0f, 3f, 0.4f, 2f, 9f, 2.5f)
				.texOffs(115, 28).addBox(2f, 1f, 0.2f, 2f, 9f, 2.5f)
				.texOffs(127, 28).addBox(4f, 0f, 0f, 2f, 7f, 2.5f),
				PartPose.offsetAndRotation(0f, 20f, 0.3f, 0.08f, 0f, 0f));
		PartDefinition p_right_lock = p_hair.addOrReplaceChild("right_lock", CubeListBuilder.create()
				.texOffs(139, 28).addBox(-1.4f, 0f, -0.5f, 3f, 12f, 2f)
				.texOffs(152, 28).addBox(-2.2f, 11f, -0.5f, 3f, 7f, 2f)
				.texOffs(165, 28).addBox(-3f, 17f, -0.5f, 2f, 6f, 2f)
				.texOffs(176, 28).addBox(-3.6f, 22f, -0.5f, 1.4f, 4f, 2f),
				PartPose.offsetAndRotation(-4.6f, -1.5f, -2.4f, -0.06f, 0f, 0.1f));
		PartDefinition p_left_lock = p_hair.addOrReplaceChild("left_lock", CubeListBuilder.create()
				.texOffs(186, 28).addBox(-1.4f, 0f, -0.5f, 3f, 12f, 2f)
				.texOffs(199, 28).addBox(-0.6f, 11f, -0.5f, 3f, 7f, 2f)
				.texOffs(212, 28).addBox(0.2f, 17f, -0.5f, 2f, 6f, 2f)
				.texOffs(223, 28).addBox(0.8f, 22f, -0.5f, 1.4f, 4f, 2f),
				PartPose.offsetAndRotation(4.6f, -1.5f, -2.4f, -0.06f, 0f, -0.1f));
		PartDefinition p_headband = p_head.addOrReplaceChild("headband", CubeListBuilder.create()
				.texOffs(2, 57).addBox(-4.65f, -8.2f, -4.18f, 9.3f, 1f, 8.4f)
				.texOffs(41, 57).addBox(-3.3f, -8f, -4.5f, 1.3f, 1.6f, 0.5f)
				.texOffs(48, 57).addBox(-3.05f, -7.8f, -4.62f, 0.8f, 1f, 0.2f)
				.texOffs(53, 57).addBox(-0.65f, -8f, -4.5f, 1.3f, 1.6f, 0.5f)
				.texOffs(60, 57).addBox(-0.4f, -7.8f, -4.62f, 0.8f, 1f, 0.2f)
				.texOffs(65, 57).addBox(2f, -8f, -4.5f, 1.3f, 1.6f, 0.5f)
				.texOffs(72, 57).addBox(2.25f, -7.8f, -4.62f, 0.8f, 1f, 0.2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(77, 57).addBox(-1.4f, -0.7f, -1.4f, 2.8f, 2f, 2.8f)
				.texOffs(92, 57).addBox(-4f, 1f, -2f, 8f, 3f, 4f)
				.texOffs(119, 57).addBox(-3.5f, 4f, -1.8f, 7f, 3f, 3.6f)
				.texOffs(144, 57).addBox(-2.2f, 7f, -1.4f, 4.4f, 3f, 2.8f)
				.texOffs(162, 57).addBox(-2.8f, 10f, -1.7f, 5.6f, 2f, 3.4f)
				.texOffs(183, 57).addBox(-3.6f, 11.8f, -2.2f, 7.2f, 1.2f, 4.4f)
				.texOffs(210, 57).addBox(-4f, 13f, -2.5f, 8f, 1.2f, 5f)
				.texOffs(239, 57).addBox(-1.4f, 12.5f, -2.9f, 2.8f, 2.8f, 0.65f)
				.texOffs(249, 57).addBox(-0.95f, 12.95f, -3.05f, 1.9f, 1.9f, 0.25f)
				.texOffs(2, 69).addBox(-0.6f, 13.15f, -3.21f, 1.2f, 1.25f, 0.18f),
				PartPose.offsetAndRotation(0f, -2f, 0f, 0f, 0f, 0f));
		PartDefinition p_choker = p_body.addOrReplaceChild("choker", CubeListBuilder.create()
				.texOffs(8, 69).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 1f, 3.4f)
				.texOffs(25, 69).addBox(-1.6f, 0.6f, -2f, 1f, 1.2f, 0.5f)
				.texOffs(31, 69).addBox(-0.5f, 0.9f, -2f, 1f, 1.2f, 0.5f)
				.texOffs(37, 69).addBox(0.6f, 0.6f, -2f, 1f, 1.2f, 0.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_tube_top = p_body.addOrReplaceChild("tube_top", CubeListBuilder.create()
				.texOffs(43, 69).addBox(-4f, 3f, -2.15f, 8f, 1.3f, 4.3f)
				.texOffs(71, 69).addBox(-3.75f, 4.1f, -2.5f, 7.5f, 1.3f, 5f)
				.texOffs(99, 69).addBox(-3.35f, 5.3f, -2.4f, 6.7f, 1.3f, 4.8f)
				.texOffs(125, 69).addBox(-2.9f, 6.4f, -1.8f, 5.8f, 1.3f, 3.6f)
				.texOffs(147, 69).addBox(-4.1f, 2.6f, -2.3f, 8.2f, 0.7f, 4.6f)
				.texOffs(176, 69).addBox(-3.8f, 3.3f, -2.51f, 7.6f, 0.55f, 0.25f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_tabs = p_body.addOrReplaceChild("tabs", CubeListBuilder.create()
				.texOffs(195, 69).addBox(-3.5f, 14.1f, -2.9f, 1.2f, 1.6f, 0.5f)
				.texOffs(202, 69).addBox(-3.25f, 14.35f, -3.05f, 0.7f, 0.85f, 0.2f)
				.texOffs(207, 69).addBox(-0.6f, 15f, -2.9f, 1.2f, 1.6f, 0.5f)
				.texOffs(214, 69).addBox(-0.35f, 15.25f, -3.05f, 0.7f, 0.85f, 0.2f)
				.texOffs(219, 69).addBox(2.3f, 14.1f, -2.9f, 1.2f, 1.6f, 0.5f)
				.texOffs(226, 69).addBox(2.55f, 14.35f, -3.05f, 0.7f, 0.85f, 0.2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail1 = p_body.addOrReplaceChild("tail1", CubeListBuilder.create()
				.texOffs(2, 78).addBox(-4f, 0f, -2.5f, 8f, 7f, 5f),
				PartPose.offsetAndRotation(0f, 13f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(31, 78).addBox(-3.3f, 0f, -2.2f, 6.6f, 6f, 4.4f),
				PartPose.offsetAndRotation(0f, 6.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(56, 78).addBox(-2.4f, 0f, -1.8f, 5.2f, 5f, 3.6f),
				PartPose.offsetAndRotation(0f, 5.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail4 = p_tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
				.texOffs(77, 78).addBox(-1.3f, 0f, -1.4f, 3.8f, 4.5f, 2.8f),
				PartPose.offsetAndRotation(0f, 4.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail5 = p_tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
				.texOffs(94, 78).addBox(-0.2f, 0f, -1f, 2.6f, 4f, 2f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail6 = p_tail5.addOrReplaceChild("tail6", CubeListBuilder.create()
				.texOffs(107, 78).addBox(0.6f, 0f, -0.7f, 1.6f, 3.5f, 1.4f)
				.texOffs(116, 78).addBox(0.6f, 3f, -1.6f, 1.4f, 1.5f, 2.5f)
				.texOffs(127, 78).addBox(0.9f, 4f, -2.6f, 1f, 1.8f, 1.4f),
				PartPose.offsetAndRotation(0f, 3.6f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(135, 78).addBox(-2f, -1f, -1.5f, 3f, 6f, 3f)
				.texOffs(150, 78).addBox(-1.85f, 5f, -1.35f, 2.7f, 5f, 2.7f)
				.texOffs(164, 78).addBox(-2f, 10f, -1.45f, 3f, 2.5f, 2.9f)
				.texOffs(179, 78).addBox(-2f, 12f, -1.45f, 0.85f, 1f, 2f)
				.texOffs(188, 78).addBox(-1f, 12f, -1.45f, 0.85f, 1.4f, 2f)
				.texOffs(197, 78).addBox(0f, 12f, -1.45f, 0.85f, 1f, 2f)
				.texOffs(206, 78).addBox(-2.65f, 10f, -1f, 1f, 1.7f, 1.8f),
				PartPose.offsetAndRotation(-5f, -0.5f, 0f, 0f, 0f, 0.2f));
		PartDefinition p_right_bands = p_right_arm.addOrReplaceChild("right_bands", CubeListBuilder.create()
				.texOffs(215, 78).addBox(-2.1f, 2.1f, -1.6f, 3.2f, 1.3f, 3.2f)
				.texOffs(231, 78).addBox(-2.3f, 8f, -1.8f, 3.6f, 0.75f, 3.6f)
				.texOffs(2, 92).addBox(-2.3f, 9.5f, -1.8f, 3.6f, 0.75f, 3.6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(20, 92).addBox(-1f, -1f, -1.5f, 3f, 6f, 3f)
				.texOffs(35, 92).addBox(-0.85f, 5f, -1.35f, 2.7f, 5f, 2.7f)
				.texOffs(49, 92).addBox(-1f, 10f, -1.45f, 3f, 2.5f, 2.9f)
				.texOffs(64, 92).addBox(-1f, 12f, -1.45f, 0.85f, 1f, 2f)
				.texOffs(73, 92).addBox(0f, 12f, -1.45f, 0.85f, 1.4f, 2f)
				.texOffs(82, 92).addBox(1f, 12f, -1.45f, 0.85f, 1f, 2f)
				.texOffs(91, 92).addBox(1.7f, 10f, -1f, 1f, 1.7f, 1.8f),
				PartPose.offsetAndRotation(5f, -0.5f, 0f, 0f, 0f, -0.2f));
		PartDefinition p_left_bands = p_left_arm.addOrReplaceChild("left_bands", CubeListBuilder.create()
				.texOffs(100, 92).addBox(-1.1f, 2.1f, -1.6f, 3.2f, 1.3f, 3.2f)
				.texOffs(116, 92).addBox(-1.3f, 8f, -1.8f, 3.6f, 0.75f, 3.6f)
				.texOffs(134, 92).addBox(-1.3f, 9.5f, -1.8f, 3.6f, 0.75f, 3.6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(WishkeeperEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float bob = Mth.sin(age * 0.07f) * 1.2f;
		head.y = -2f + bob;
		body.y = -2f + bob;
		rightArm.y = -0.5f + bob;
		leftArm.y = -0.5f + bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;
		// Long hair flows behind her and sways
		longHair.xRot = 0.06f + Math.max(0f, -head.xRot) + limbDistance * 0.45f + Mth.sin(age * 0.09f) * 0.05f;
		hairTip.xRot = 0.08f + Mth.sin(age * 0.09f - 0.8f) * 0.1f;
		longHair.zRot = Mth.sin(age * 0.06f) * 0.04f;
		rightLock.xRot = -head.xRot * 0.5f + Mth.sin(age * 0.08f) * 0.04f;
		leftLock.xRot = -head.xRot * 0.5f + Mth.sin(age * 0.08f + 1f) * 0.04f;
		// The tail curls and swirls like smoke
		float speed = e.isStorm() ? 0.22f : 0.12f;
		tail1.xRot = 0.05f + Mth.sin(age * speed) * 0.06f + limbDistance * 0.3f;
		tail2.xRot = 0.12f + Mth.sin(age * speed - 0.7f) * 0.1f;
		tail3.xRot = 0.22f + Mth.sin(age * speed - 1.4f) * 0.15f;
		tail4.xRot = 0.35f + Mth.sin(age * speed - 2.1f) * 0.2f;
		tail5.xRot = 0.5f + Mth.sin(age * speed - 2.8f) * 0.25f;
		tail6.xRot = 0.8f + Mth.sin(age * speed - 3.5f) * 0.3f;
		tail3.zRot = Mth.sin(age * speed * 0.7f) * 0.1f;
		tail4.zRot = 0.1f + Mth.sin(age * speed * 0.7f - 0.7f) * 0.15f;
		tail5.zRot = 0.2f + Mth.sin(age * speed * 0.7f - 1.4f) * 0.2f;
		tail6.zRot = 0.3f + Mth.sin(age * speed * 0.7f - 2.1f) * 0.25f;
		// Arms hang loose at her sides; she raises them to cast a wish
		float cast = e.casting();
		rightArm.xRot = -cast * 1.9f + Mth.sin(age * 0.07f) * 0.04f;
		rightArm.yRot = cast * -0.3f;
		rightArm.zRot = 0.12f + cast * 0.3f + Mth.sin(age * 0.6f) * 0.08f * cast;
		leftArm.xRot = -cast * 1.9f + Mth.sin(age * 0.07f + 1f) * 0.04f;
		leftArm.yRot = cast * 0.3f;
		leftArm.zRot = -0.12f - cast * 0.3f - Mth.sin(age * 0.6f) * 0.08f * cast;
	}
}
