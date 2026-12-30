package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.AbstractGhostEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** A floating ghost: big head, reaching arms, and a body that tapers into a wavy tail. */
public class GhostModel<T extends AbstractGhostEntity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("ghost"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart tail1;
	private final ModelPart tail2;
	private final ModelPart tail3;
	private final ModelPart rightArm;
	private final ModelPart leftArm;

	public GhostModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.tail1 = body.getChild("tail1");
		this.tail2 = tail1.getChild("tail2");
		this.tail3 = tail2.getChild("tail3");
		this.rightArm = body.getChild("right_arm");
		this.leftArm = body.getChild("left_arm");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, -8f, -4f, 8, 8, 8, new CubeDeformation(0.2f)),
				PartPose.offset(0f, 2f, 0f));
		PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-4f, 0f, -2.5f, 8, 7, 5),
				PartPose.offset(0f, 2f, 0f));
		PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 30).addBox(-3f, 0f, -2f, 6, 5, 4),
				PartPose.offset(0f, 7f, 0f));
		PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 40).addBox(-2f, 0f, -1.5f, 4, 4, 3),
				PartPose.offset(0f, 5f, 0f));
		t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 48).addBox(-1f, 0f, -1f, 2, 4, 2),
				PartPose.offset(0f, 4f, 0f));
		body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 16).addBox(-1f, 0f, -1f, 2, 8, 2),
				PartPose.offset(-5f, 1f, 0f));
		body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1f, 0f, -1f, 2, 8, 2),
				PartPose.offset(5f, 1f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(T entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float bob = Mth.sin(age * 0.09f) * 1.2f;
		head.y = 2f + bob;
		body.y = 2f + bob;
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;

		// Wavy tail
		tail1.xRot = 0.15f + Mth.sin(age * 0.12f) * 0.12f;
		tail2.xRot = 0.2f + Mth.sin(age * 0.12f - 0.8f) * 0.18f;
		tail3.xRot = 0.25f + Mth.sin(age * 0.12f - 1.6f) * 0.25f;
		tail1.zRot = Mth.sin(age * 0.07f) * 0.08f;
		tail2.zRot = Mth.sin(age * 0.07f - 0.7f) * 0.12f;
		tail3.zRot = Mth.sin(age * 0.07f - 1.4f) * 0.18f;

		// Arms: drifting, or reaching out when attacking
		float sway = Mth.sin(age * 0.067f) * 0.1f;
		float reach = entity.isAggressive() ? -1.45f : -0.35f;
		rightArm.xRot = reach + sway;
		leftArm.xRot = reach - sway;
		rightArm.zRot = 0.12f + Mth.cos(age * 0.09f) * 0.05f;
		leftArm.zRot = -0.12f - Mth.cos(age * 0.09f) * 0.05f;
	}
}
