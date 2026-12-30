package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.ShadeEntity;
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

/** The Shade: a smoky shadow with long clawed arms and a curling wisp of a tail. */
@SuppressWarnings("unused")
public class ShadeModel extends HierarchicalModel<ShadeEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("shade"), "main");
	private final ModelPart root;
	private final ModelPart body, head, tail, tail2, tail3, tail4, rightArm, rightFore, leftArm, leftFore;

	public ShadeModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.tail = body.getChild("tail");
		this.tail2 = tail.getChild("tail2");
		this.tail3 = tail2.getChild("tail3");
		this.tail4 = tail3.getChild("tail4");
		this.rightArm = root.getChild("right_arm");
		this.rightFore = rightArm.getChild("right_fore");
		this.leftArm = root.getChild("left_arm");
		this.leftFore = leftArm.getChild("left_fore");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-5.8f, 0f, -3f, 11.6f, 4.5f, 6f)
				.texOffs(41, 2).addBox(-4.7f, 4.5f, -2.6f, 9.4f, 3.2f, 5.2f)
				.texOffs(74, 2).addBox(-3.3f, 7.6f, -2f, 6.6f, 3f, 4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.25f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(99, 2).addBox(-4.8f, -8.5f, -4f, 9.6f, 8.5f, 8f)
				.texOffs(138, 2).addBox(-3.5f, -11f, -0.6f, 1.6f, 3f, 2f)
				.texOffs(149, 2).addBox(-3f, -13f, -0.6f, 1.6f, 2.4f, 2f)
				.texOffs(160, 2).addBox(-3.5f, -14.2f, -0.6f, 1.6f, 1.5f, 2f)
				.texOffs(171, 2).addBox(1f, -11f, -0.6f, 1.6f, 3f, 2f)
				.texOffs(182, 2).addBox(1.5f, -13f, -0.6f, 1.6f, 2.4f, 2f)
				.texOffs(193, 2).addBox(1f, -14.2f, -0.6f, 1.6f, 1.5f, 2f),
				PartPose.offsetAndRotation(0f, -1f, -1f, -0.25f, 0f, 0f));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(204, 2).addBox(-2.75f, 0f, -1.5f, 5.5f, 4.8f, 3f)
				.texOffs(224, 2).addBox(-2.75f, 0f, -1.65f, 0.25f, 4.8f, 0.25f)
				.texOffs(228, 2).addBox(2.5f, 0f, -1.65f, 0.25f, 4.8f, 0.25f)
				.texOffs(232, 2).addBox(-2.75f, 4.55f, -1.65f, 5.5f, 0.25f, 0.25f),
				PartPose.offsetAndRotation(0f, 10.5f, 0.5f, 0.05f, 0f, 0f));
		PartDefinition p_tail2 = p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(2, 22).addBox(-0.7f, 0f, -1.5f, 4f, 4.8f, 3f)
				.texOffs(19, 22).addBox(-0.7f, 0f, -1.65f, 0.25f, 4.8f, 0.25f)
				.texOffs(23, 22).addBox(3.05f, 0f, -1.65f, 0.25f, 4.8f, 0.25f)
				.texOffs(27, 22).addBox(-0.7f, 4.55f, -1.65f, 4f, 0.25f, 0.25f),
				PartPose.offsetAndRotation(0f, 4.5f, 0.5f, 0.05f, 0f, 0f));
		PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(39, 22).addBox(-1.55f, 0f, -2f, 2.5f, 4.8f, 2f)
				.texOffs(51, 22).addBox(-1.55f, 0f, -2.15f, 0.25f, 4.8f, 0.25f)
				.texOffs(55, 22).addBox(0.7f, 0f, -2.15f, 0.25f, 4.8f, 0.25f)
				.texOffs(59, 22).addBox(-1.55f, 4.55f, -2.15f, 2.5f, 0.25f, 0.25f),
				PartPose.offsetAndRotation(0f, 4.5f, 0.3f, 0.05f, 0f, 0f));
		PartDefinition p_tail4 = p_tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
				.texOffs(68, 22).addBox(-2f, 0f, -2.5f, 1.4f, 5f, 2f)
				.texOffs(78, 22).addBox(-2f, 0f, -2.65f, 0.25f, 5f, 0.25f)
				.texOffs(82, 22).addBox(-0.85f, 0f, -2.65f, 0.25f, 5f, 0.25f)
				.texOffs(86, 22).addBox(-2f, 4.75f, -2.65f, 1.4f, 0.25f, 0.25f),
				PartPose.offsetAndRotation(0f, 4.5f, 0.2f, 0.05f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(93, 22).addBox(-3.4f, -1f, -3.3f, 5.5f, 3f, 6.6f)
				.texOffs(121, 22).addBox(-3f, 2f, -2.5f, 4.7f, 5f, 5f),
				PartPose.offsetAndRotation(-7f, 1f, -1f, -0.3f, 0f, 0.2f));
		PartDefinition p_right_fore = p_right_arm.addOrReplaceChild("right_fore", CubeListBuilder.create()
				.texOffs(144, 22).addBox(-2.3f, 0f, -2.5f, 4.6f, 8.8f, 5f)
				.texOffs(167, 22).addBox(-2.5f, 8f, -2.6f, 5f, 2.6f, 5.2f),
				PartPose.offsetAndRotation(-1f, 7f, 0f, -0.5f, 0f, 0f));
		PartDefinition p_right_claws = p_right_fore.addOrReplaceChild("right_claws", CubeListBuilder.create()
				.texOffs(191, 22).addBox(-3f, -1.5f, -2.5f, 6f, 3.7f, 5f)
				.texOffs(216, 22).addBox(-3f, 2f, -2.5f, 1.6f, 3.5f, 2f)
				.texOffs(227, 22).addBox(-3f, 4.6f, -3.4f, 1.6f, 1.5f, 2.8f)
				.texOffs(239, 22).addBox(-0.9f, 2f, -2.5f, 1.6f, 3.5f, 2f)
				.texOffs(2, 39).addBox(-0.9f, 4.6f, -3.4f, 1.6f, 1.5f, 2.8f)
				.texOffs(14, 39).addBox(1.2f, 2f, -2.5f, 1.6f, 3.5f, 2f)
				.texOffs(25, 39).addBox(1.2f, 4.6f, -3.4f, 1.6f, 1.5f, 2.8f)
				.texOffs(37, 39).addBox(-4.1f, -0.3f, -1f, 1.7f, 3f, 2f),
				PartPose.offsetAndRotation(-0.5f, 11f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(48, 39).addBox(-1.4f, -1f, -3.3f, 5.5f, 3f, 6.6f)
				.texOffs(76, 39).addBox(-1f, 2f, -2.5f, 4.7f, 5f, 5f),
				PartPose.offsetAndRotation(7f, 1f, -1f, -0.3f, 0f, -0.2f));
		PartDefinition p_left_fore = p_left_arm.addOrReplaceChild("left_fore", CubeListBuilder.create()
				.texOffs(99, 39).addBox(-2.3f, 0f, -2.5f, 4.6f, 8.8f, 5f)
				.texOffs(122, 39).addBox(-2.5f, 8f, -2.6f, 5f, 2.6f, 5.2f),
				PartPose.offsetAndRotation(1f, 7f, 0f, -0.5f, 0f, 0f));
		PartDefinition p_left_claws = p_left_fore.addOrReplaceChild("left_claws", CubeListBuilder.create()
				.texOffs(146, 39).addBox(-3f, -1.5f, -2.5f, 6f, 3.7f, 5f)
				.texOffs(171, 39).addBox(-3f, 2f, -2.5f, 1.6f, 3.5f, 2f)
				.texOffs(182, 39).addBox(-3f, 4.6f, -3.4f, 1.6f, 1.5f, 2.8f)
				.texOffs(194, 39).addBox(-0.9f, 2f, -2.5f, 1.6f, 3.5f, 2f)
				.texOffs(205, 39).addBox(-0.9f, 4.6f, -3.4f, 1.6f, 1.5f, 2.8f)
				.texOffs(217, 39).addBox(1.2f, 2f, -2.5f, 1.6f, 3.5f, 2f)
				.texOffs(228, 39).addBox(1.2f, 4.6f, -3.4f, 1.6f, 1.5f, 2.8f)
				.texOffs(240, 39).addBox(-4.1f, -0.3f, -1f, 1.7f, 3f, 2f),
				PartPose.offsetAndRotation(0.5f, 11f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(ShadeEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float bob = Mth.sin(age * 0.1f) * 0.8f;
		body.y = bob;
		rightArm.y = 1 + bob;
		leftArm.y = 1 + bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = -0.25f + headPitch * Mth.DEG_TO_RAD;
		float wave = Mth.sin(age * 0.12f);
		tail.yRot = wave * 0.15f;
		tail2.zRot = Mth.sin(age * 0.12f - 0.8f) * 0.2f;
		tail3.zRot = Mth.sin(age * 0.12f - 1.6f) * 0.3f;
		tail4.zRot = Mth.sin(age * 0.12f - 2.4f) * 0.4f;
		tail2.xRot = 0.3f + limbDistance * 0.3f;
		tail3.xRot = 0.4f + limbDistance * 0.3f;
		// long arms hang and sway; a big two-handed claw swipe when attacking
		float sw = Math.max(e.swipe(), Mth.sin(e.attackAnim * Mth.PI));
		float hang = Mth.sin(age * 0.08f) * 0.1f;
		rightArm.xRot = -0.3f + hang - sw * 1.8f;
		leftArm.xRot = -0.3f - hang - sw * 1.6f;
		rightArm.yRot = sw * 0.5f;
		leftArm.yRot = -sw * 0.5f;
		rightFore.xRot = -0.5f + sw * 0.4f;
		leftFore.xRot = -0.5f + sw * 0.4f;
	}
}
