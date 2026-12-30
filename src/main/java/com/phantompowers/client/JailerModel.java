package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.GhostJailerEntity;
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

/** The Ghost Jailer: a towering prison warden in a greatcoat and peaked cap: black three-piece suit with a vest, white tie, pocket square, cufflinks and polished shoes, plus a glowing baton. */
public class JailerModel extends HierarchicalModel<GhostJailerEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("ghost_jailer"), "main");
	private final ModelPart root;
	private final ModelPart head, body, coatTail, rightArm, leftArm, rightLeg, leftLeg, baton, armChain;

	public JailerModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.coatTail = body.getChild("coat_tail");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.baton = rightArm.getChild("baton");
		this.armChain = leftArm.getChild("arm_chain");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -3.8f, 8f, 8f, 7.6f)
				.texOffs(37, 2).addBox(-3.65f, -1f, -3.9f, 7.3f, 1.25f, 7.4f)
				.texOffs(70, 2).addBox(-0.65f, -4.4f, -4.15f, 1.3f, 1f, 0.6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_hat = p_head.addOrReplaceChild("hat", CubeListBuilder.create()
				.texOffs(77, 2).addBox(-7f, -9f, -5.5f, 14f, 1f, 11f)
				.texOffs(130, 2).addBox(-4.3f, -13.2f, -3.8f, 8.6f, 4.2f, 7.6f)
				.texOffs(166, 2).addBox(-3.8f, -13.6f, -3.3f, 7.6f, 0.5f, 6.6f)
				.texOffs(198, 2).addBox(-4.36f, -10f, -3.86f, 8.72f, 1f, 7.72f)
				.texOffs(2, 21).addBox(-7f, -9.05f, -5.55f, 14f, 0.18f, 0.18f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(34, 21).addBox(-5f, 0f, -2.6f, 10f, 11f, 5.2f)
				.texOffs(68, 21).addBox(-2.4f, -0.3f, -2.15f, 4.8f, 1.3f, 4.3f)
				.texOffs(90, 21).addBox(-5.05f, 10f, -2.65f, 10.1f, 1.2f, 5.3f)
				.texOffs(124, 21).addBox(-1.4f, 9.9f, -2.95f, 2.8f, 1.6f, 0.5f)
				.texOffs(134, 21).addBox(-0.85f, 10.22f, -3.11f, 1.7f, 0.95f, 0.2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_coat_tail = p_body.addOrReplaceChild("coat_tail", CubeListBuilder.create()
				.texOffs(141, 21).addBox(-5f, 0f, -2.6f, 4.85f, 3f, 5.2f)
				.texOffs(165, 21).addBox(0.15f, 0f, -2.6f, 4.85f, 3f, 5.2f),
				PartPose.offsetAndRotation(0f, 11f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(189, 21).addBox(-2.65f, -1.3f, -2.2f, 4.3f, 2.3f, 4.4f)
				.texOffs(210, 21).addBox(-2.5f, -0.7f, -2f, 4f, 7.7f, 4f)
				.texOffs(229, 21).addBox(-2.65f, 6.5f, -2.15f, 4.3f, 1.6f, 4.3f)
				.texOffs(2, 41).addBox(-2.75f, 7.8f, -2.25f, 4.5f, 0.65f, 4.5f)
				.texOffs(23, 41).addBox(-2.65f, 8.45f, -2.1f, 4.3f, 2.7f, 4.2f)
				.texOffs(43, 41).addBox(-2.5f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(51, 41).addBox(-2.5f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(60, 41).addBox(-2.42f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(65, 41).addBox(-1.47f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(73, 41).addBox(-1.47f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(82, 41).addBox(-1.39f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(87, 41).addBox(-0.44f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(95, 41).addBox(-0.44f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(104, 41).addBox(-0.36f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(109, 41).addBox(0.59f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(117, 41).addBox(0.59f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(126, 41).addBox(0.67f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(131, 41).addBox(-3.3f, 9f, -1.6f, 1.2f, 2f, 2.7f)
				.texOffs(142, 41).addBox(-3.3f, 9f, -1.7f, 1.2f, 0.3f, 0.2f),
				PartPose.offsetAndRotation(-6f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_baton = p_right_arm.addOrReplaceChild("baton", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(2, 57).addBox(-1.65f, -1.3f, -2.2f, 4.3f, 2.3f, 4.4f)
				.texOffs(23, 57).addBox(-1.5f, -0.7f, -2f, 4f, 7.7f, 4f)
				.texOffs(42, 57).addBox(-1.65f, 6.5f, -2.15f, 4.3f, 1.6f, 4.3f)
				.texOffs(63, 57).addBox(-1.75f, 7.8f, -2.25f, 4.5f, 0.65f, 4.5f)
				.texOffs(84, 57).addBox(-1.65f, 8.45f, -2.1f, 4.3f, 2.7f, 4.2f)
				.texOffs(104, 57).addBox(-1.5f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(112, 57).addBox(-1.5f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(121, 57).addBox(-1.42f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(126, 57).addBox(-0.47f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(134, 57).addBox(-0.47f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(143, 57).addBox(-0.39f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(148, 57).addBox(0.56f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(156, 57).addBox(0.56f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(165, 57).addBox(0.64f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(170, 57).addBox(1.59f, 10.7f, -2.35f, 0.9f, 1.3f, 1.6f)
				.texOffs(178, 57).addBox(1.59f, 11.5f, -2.05f, 0.9f, 0.8f, 1.8f)
				.texOffs(187, 57).addBox(1.67f, 10.85f, -2.45f, 0.7f, 0.25f, 0.14f)
				.texOffs(192, 57).addBox(2.4f, 9f, -1.6f, 1.2f, 2f, 2.7f)
				.texOffs(203, 57).addBox(2.4f, 9f, -1.7f, 1.2f, 0.3f, 0.2f),
				PartPose.offsetAndRotation(6f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_arm_chain = p_left_arm.addOrReplaceChild("arm_chain", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(148, 41).addBox(-2.35f, 0f, -2.15f, 4.7f, 8f, 4.3f)
				.texOffs(169, 41).addBox(-2f, 7.5f, -1.9f, 4f, 3.5f, 3.8f)
				.texOffs(188, 41).addBox(-2.3f, 10f, -3f, 4.6f, 2f, 5.3f)
				.texOffs(211, 41).addBox(-2.4f, 11.6f, -3.1f, 4.8f, 0.5f, 5.5f)
				.texOffs(235, 41).addBox(0.8f, 10.1f, -3.13f, 0.6f, 1.4f, 0.2f),
				PartPose.offsetAndRotation(-2.5f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(209, 57).addBox(-2.35f, 0f, -2.15f, 4.7f, 8f, 4.3f)
				.texOffs(230, 57).addBox(-2f, 7.5f, -1.9f, 4f, 3.5f, 3.8f)
				.texOffs(2, 73).addBox(-2.3f, 10f, -3f, 4.6f, 2f, 5.3f)
				.texOffs(25, 73).addBox(-2.4f, 11.6f, -3.1f, 4.8f, 0.5f, 5.5f)
				.texOffs(49, 73).addBox(0.8f, 10.1f, -3.13f, 0.6f, 1.4f, 0.2f),
				PartPose.offsetAndRotation(2.5f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(GhostJailerEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float bob = Mth.sin(age * 0.07f) * 0.6f;
		head.y = bob;
		body.y = bob;
		rightArm.y = 2f + bob;
		leftArm.y = 2f + bob;
		rightLeg.y = 12f + bob;
		leftLeg.y = 12f + bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;
		// Heavy marching stride
		float walk = Mth.cos(limbAngle * 0.6662f) * 0.8f * limbDistance;
		rightLeg.xRot = walk;
		leftLeg.xRot = -walk;
		coatTail.xRot = 0.06f + Math.abs(walk) * 0.35f;
		// Baton raised, ready to strike; swings hard when attacking
		float swing = Mth.sin(e.attackAnim * Mth.PI);
		float cast = e.casting();
		float point = e.pointing();
		rightArm.xRot = -0.55f - walk * 0.3f - swing * 1.6f - cast * 1.4f;
		rightArm.yRot = 0.1f;
		rightArm.zRot = 0.08f + cast * 0.25f;
		baton.xRot = 0.6f + swing * 0.6f;
		// Left fist: thrust out to point an accusing finger at you, or raised crackling with ecto energy
		float shake = Mth.sin(age * 2.2f) * 0.05f * cast;
		leftArm.xRot = Mth.lerp(Math.max(point, cast), walk * 0.5f + Mth.sin(age * 0.05f) * 0.05f, -1.5f + shake);
		leftArm.yRot = point * 0.15f * (1 - cast);
		leftArm.zRot = -0.12f - cast * 0.25f;
		head.xRot += cast * -0.2f;
		armChain.zRot = Mth.sin(age * 0.1f) * 0.05f;
	}
}
