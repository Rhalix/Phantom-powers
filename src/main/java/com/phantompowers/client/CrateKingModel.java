package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.CrateKingEntity;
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
 * The Crate King: a hunched, shouting ghost who wears a shipping crate as armor and an open crate as a crown
 * (its flaps sticking up like crown points). Packing tape wraps his forearms, a shipping-label sash crosses his chest,
 * and he stomps around in taped work trousers and boots made from crates. Unboxed, he holds Pandora's Box.
 */
public class CrateKingModel extends HierarchicalModel<CrateKingEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("crate_king"), "main");
	private final ModelPart root;
	private final ModelPart head, body, box, lid, rightArm, leftArm, rightLeg, leftLeg;
	private final ModelPart[] flaps = new ModelPart[4];

	public CrateKingModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.box = body.getChild("box");
		this.lid = box.getChild("lid");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		ModelPart crown = head.getChild("crown");
		this.flaps[0] = crown.getChild("flap_front");
		this.flaps[1] = crown.getChild("flap_back");
		this.flaps[2] = crown.getChild("flap_right");
		this.flaps[3] = crown.getChild("flap_left");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4.5f, -8f, -4f, 9f, 8f, 8f)
				.texOffs(39, 2).addBox(-0.7f, -4.3f, -4.5f, 1.4f, 1.1f, 0.8f)
				.texOffs(47, 2).addBox(-4.65f, -5.6f, -0.6f, 0.5f, 2f, 1.6f)
				.texOffs(55, 2).addBox(4.15f, -5.6f, -0.6f, 0.5f, 2f, 1.6f),
				PartPose.offsetAndRotation(0f, 0.5f, -1.5f, 0f, 0f, 0f));
		PartDefinition p_cap = p_head.addOrReplaceChild("cap", CubeListBuilder.create()
				.texOffs(63, 2).addBox(-4.7f, -10f, -4.2f, 9.4f, 2.1f, 8.4f)
				.texOffs(102, 2).addBox(-4.2f, -10.35f, -3.8f, 8.4f, 0.4f, 7.6f)
				.texOffs(137, 2).addBox(-4.78f, -8.65f, -4.28f, 9.56f, 0.7f, 8.56f)
				.texOffs(177, 2).addBox(-4.85f, -8.6f, -4.85f, 9.7f, 0.45f, 1.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_crown = p_head.addOrReplaceChild("crown", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, -7.6f, 0f, 0f, 0f, 0f));
		PartDefinition p_flap_front = p_crown.addOrReplaceChild("flap_front", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_flap_back = p_crown.addOrReplaceChild("flap_back", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_flap_right = p_crown.addOrReplaceChild("flap_right", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_flap_left = p_crown.addOrReplaceChild("flap_left", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(203, 2).addBox(-5.5f, 0f, -3.5f, 11f, 11.5f, 7f)
				.texOffs(2, 24).addBox(-5.6f, 6f, -3.6f, 11.2f, 6.2f, 7.2f)
				.texOffs(42, 24).addBox(-4.2f, 2.9f, -3.68f, 8.4f, 5.2f, 0.28f)
				.texOffs(63, 24).addBox(-4.7f, -0.05f, -3.65f, 1.15f, 4.6f, 0.25f)
				.texOffs(69, 24).addBox(-4.6f, 3.2f, -3.98f, 0.95f, 1f, 0.35f)
				.texOffs(75, 24).addBox(-4.7f, -0.05f, 3.45f, 1.15f, 5.9f, 0.3f)
				.texOffs(81, 24).addBox(3.55f, -0.05f, -3.65f, 1.15f, 4.6f, 0.25f)
				.texOffs(87, 24).addBox(3.65f, 3.2f, -3.98f, 0.95f, 1f, 0.35f)
				.texOffs(93, 24).addBox(3.55f, -0.05f, 3.45f, 1.15f, 5.9f, 0.3f)
				.texOffs(99, 24).addBox(-2.65f, 4.7f, -4.02f, 5.3f, 3.2f, 0.35f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0.2f, 0f, 0f));
		PartDefinition p_box = p_body.addOrReplaceChild("box", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 7f, -9f, 0f, 0f, 0f));
		PartDefinition p_lid = p_box.addOrReplaceChild("lid", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, -3f, 3f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(114, 24).addBox(-2.55f, -1.1f, -2.6f, 4.6f, 6.2f, 5.2f)
				.texOffs(137, 24).addBox(-2.5f, 5f, -2.5f, 4.5f, 6.4f, 5f)
				.texOffs(159, 24).addBox(-2.45f, 10.3f, -2.55f, 4.4f, 1.5f, 5.05f),
				PartPose.offsetAndRotation(-7f, 1.5f, -1f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(84, 41).addBox(-2.05f, -1.1f, -2.6f, 4.6f, 6.2f, 5.2f)
				.texOffs(107, 41).addBox(-2f, 5f, -2.5f, 4.5f, 6.4f, 5f)
				.texOffs(129, 41).addBox(-1.95f, 10.3f, -2.55f, 4.4f, 1.5f, 5.05f),
				PartPose.offsetAndRotation(7f, 1.5f, -1f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(181, 24).addBox(-2.6f, 0f, -3.1f, 5.2f, 7.6f, 6.2f)
				.texOffs(207, 24).addBox(-2.64f, 7.25f, -3.14f, 5.28f, 0.75f, 6.28f)
				.texOffs(2, 41).addBox(-2.5f, 8f, -3.05f, 5f, 2.1f, 6.1f)
				.texOffs(28, 41).addBox(-2.65f, 9f, -4f, 5.3f, 1.3f, 7f)
				.texOffs(56, 41).addBox(-2.7f, 10f, -4.05f, 5.4f, 0.4f, 7.1f),
				PartPose.offsetAndRotation(-2.8f, 12f, 2f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(151, 41).addBox(-2.6f, 0f, -3.1f, 5.2f, 7.6f, 6.2f)
				.texOffs(177, 41).addBox(-2.64f, 7.25f, -3.14f, 5.28f, 0.75f, 6.28f)
				.texOffs(204, 41).addBox(-2.5f, 8f, -3.05f, 5f, 2.1f, 6.1f)
				.texOffs(2, 58).addBox(-2.65f, 9f, -4f, 5.3f, 1.3f, 7f)
				.texOffs(30, 58).addBox(-2.7f, 10f, -4.05f, 5.4f, 0.4f, 7.1f),
				PartPose.offsetAndRotation(2.8f, 12f, 2f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(CrateKingEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		boolean evil = e.isEvil();
		float bob = Mth.sin(age * 0.08f) * 0.8f;
		float hurt = e.hurtTime > 0 ? Mth.sin((e.hurtTime - (age - (int) age)) / 10f * Mth.PI) : 0f;
		float swing = Mth.sin(e.attackAnim * Mth.PI);
		float swingUp = Mth.sin(Mth.sqrt(e.attackAnim) * Mth.PI);

		// Hunched body; rears back when hurt, lunges forward when swinging
		body.y = bob;
		body.xRot = 0.2f + swing * 0.25f - hurt * 0.4f + limbDistance * 0.15f;
		head.y = 0.5f + bob + swing * 0.8f;
		head.z = -1.5f - swing * 1.5f + hurt * 1.2f;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD - hurt * 0.5f;
		head.zRot = hurt * 0.25f + Mth.sin(age * 0.6f) * 0.03f * (evil ? 1f : 0.3f);
		rightArm.y = 1.5f + bob;
		leftArm.y = 1.5f + bob;

		// The crate-crown flaps flutter
		for (int i = 0; i < 4; i++) {
			float flutter = Mth.sin(age * 0.15f + i * 1.7f) * 0.06f + hurt * 0.25f;
			if (i < 2) flaps[i].xRot = (i == 0 ? 0.25f + flutter : -0.25f - flutter);
			else flaps[i].zRot = (i == 2 ? -0.25f - flutter : 0.25f + flutter);
		}

		// Stomping legs in crate boots; knees buckle when hurt
		float stride = Mth.cos(limbAngle * 0.6662f) * 1.0f * limbDistance;
		rightLeg.y = 12f + bob;
		leftLeg.y = 12f + bob;
		rightLeg.xRot = stride - swing * 0.35f - hurt * 0.3f;
		leftLeg.xRot = -stride + swing * 0.5f + hurt * 0.2f;
		rightLeg.zRot = 0.04f + hurt * 0.12f;
		leftLeg.zRot = -0.04f - hurt * 0.12f;

		box.visible = evil;
		if (evil) {
			// Both fists clamp Pandora's Box out in front; the lid creaks open
			rightArm.xRot = -1.15f + Mth.sin(age * 0.2f) * 0.05f - hurt * 0.3f;
			rightArm.yRot = -0.35f;
			rightArm.zRot = 0f;
			leftArm.xRot = -1.15f + Mth.sin(age * 0.2f) * 0.05f - hurt * 0.3f;
			leftArm.yRot = 0.35f;
			leftArm.zRot = 0f;
			lid.xRot = -e.lidOpen() * 1.3f;
			box.yRot = Mth.sin(age * 0.05f) * 0.1f;
		} else {
			// Heavy fists swing as he drifts; wind-up overhead and slam when attacking; flung wide when hurt
			float walk = Mth.cos(limbAngle * 0.6662f) * 0.7f * limbDistance;
			float idle = Mth.sin(age * 0.07f) * 0.06f;
			rightArm.xRot = -0.2f - walk - swingUp * 2.6f + swing * 0.9f + idle;
			rightArm.yRot = swing * 0.3f;
			rightArm.zRot = 0.15f + hurt * 0.9f;
			leftArm.xRot = -0.2f + walk + swing * 0.6f - idle;
			leftArm.yRot = -swing * 0.2f;
			leftArm.zRot = -0.15f - hurt * 0.9f;
		}

	}
}
