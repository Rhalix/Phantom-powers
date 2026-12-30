package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.GhostYetiEntity;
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

/**
 * Shared model for the two-legged Ghost Zone creatures (Ghoul, Specter Knight, Lost Soul, Ghost Yeti):
 * a walking stride, swinging arms, head tracking, an attack swipe, and little per-creature touches
 * (the ghoul's hunch and twitching claws, the knight's sword and cape, the yeti's lumbering gait and sitting pose).
 */
public class WalkerModel<T extends AbstractGhostEntity> extends HierarchicalModel<T> {
	public enum Kind { GHOUL, KNIGHT, SOUL, YETI }

	public static final ModelLayerLocation GHOUL = new ModelLayerLocation(PhantomMod.id("ghoul"), "main");
	public static final ModelLayerLocation KNIGHT = new ModelLayerLocation(PhantomMod.id("specter_knight"), "main");
	public static final ModelLayerLocation SOUL = new ModelLayerLocation(PhantomMod.id("lost_soul"), "main");
	public static final ModelLayerLocation YETI = new ModelLayerLocation(PhantomMod.id("ghost_yeti"), "main");

	private final Kind kind;
	private final ModelPart root, body, head, rightArm, leftArm, rightLeg, leftLeg;
	private final ModelPart extra1, extra2;
	private final float bodyPitch, legY, armY;

	public WalkerModel(ModelPart root, Kind kind, boolean translucent) {
		super(translucent ? RenderType::entityTranslucent : RenderType::entityCutoutNoCull);
		this.kind = kind;
		this.root = root;
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.extra1 = kind == Kind.GHOUL ? body.getChild("cloak") : kind == Kind.KNIGHT ? body.getChild("cape") : kind == Kind.SOUL ? leftArm.getChild("lantern") : null;
		this.extra2 = kind == Kind.KNIGHT ? rightArm.getChild("sword") : null;
		this.bodyPitch = body.xRot;
		this.legY = rightLeg.y;
		this.armY = rightArm.y;
	}

	public static LayerDefinition ghoul() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 18).addBox(-3.5f, 0f, -2f, 7f, 11f, 4f)
				.texOffs(0, 33).addBox(-4f, 0f, -2.5f, 8f, 7f, 5f, new CubeDeformation(0.1f)),
				PartPose.offsetAndRotation(0f, -1f, 0f, 0.3f, 0f, 0f));
		PartDefinition p_cloak = p_body.addOrReplaceChild("cloak", CubeListBuilder.create()
				.texOffs(26, 33).addBox(-4f, 0f, -3f, 8f, 6f, 6f, new CubeDeformation(0f, 0f, -0.4f)),
				PartPose.offsetAndRotation(0f, 6f, 0f, 0.15f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(22, 18).addBox(-3.5f, -8f, -4f, 7f, 8f, 7f)
				.texOffs(24, 54).addBox(-2.5f, -1f, -4.5f, 5f, 2f, 1f),
				PartPose.offsetAndRotation(0f, 0f, -0.5f, -0.3f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2f, -1f, -1.5f, 3f, 15f, 3f)
				.texOffs(32, 45).addBox(-2.5f, -1.5f, -2f, 4f, 4f, 4f, new CubeDeformation(0.05f)),
				PartPose.offsetAndRotation(-5f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_claws = p_right_arm.addOrReplaceChild("right_claws", CubeListBuilder.create()
				.texOffs(8, 54).addBox(-2.1f, 0f, -1.6f, 1f, 3f, 1f, new CubeDeformation(-0.1f, 0f, -0.1f))
				.texOffs(0, 54).addBox(-0.9f, -0.25f, -1.6f, 1f, 4f, 1f, new CubeDeformation(-0.1f, -0.25f, -0.1f))
				.texOffs(12, 54).addBox(0.3f, 0f, -1.6f, 1f, 3f, 1f, new CubeDeformation(-0.1f, 0f, -0.1f)),
				PartPose.offsetAndRotation(0f, 14f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(12, 0).addBox(-1f, -1f, -1.5f, 3f, 15f, 3f)
				.texOffs(48, 45).addBox(-1.5f, -1.5f, -2f, 4f, 4f, 4f, new CubeDeformation(0.05f)),
				PartPose.offsetAndRotation(5f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_claws = p_left_arm.addOrReplaceChild("left_claws", CubeListBuilder.create()
				.texOffs(16, 54).addBox(-1.3f, 0f, -1.6f, 1f, 3f, 1f, new CubeDeformation(-0.1f, 0f, -0.1f))
				.texOffs(4, 54).addBox(-0.1f, -0.25f, -1.6f, 1f, 4f, 1f, new CubeDeformation(-0.1f, -0.25f, -0.1f))
				.texOffs(20, 54).addBox(1.1f, 0f, -1.6f, 1f, 3f, 1f, new CubeDeformation(-0.1f, 0f, -0.1f)),
				PartPose.offsetAndRotation(0f, 14f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-1.5f, 0f, -1.5f, 3f, 14f, 3f)
				.texOffs(0, 45).addBox(-2f, 0f, -2f, 4f, 5f, 4f, new CubeDeformation(0.05f)),
				PartPose.offsetAndRotation(-2f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-1.5f, 0f, -1.5f, 3f, 14f, 3f)
				.texOffs(16, 45).addBox(-2f, 0f, -2f, 4f, 5f, 4f, new CubeDeformation(0.05f)),
				PartPose.offsetAndRotation(2f, 10f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static LayerDefinition specterKnight() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(26, 0).addBox(-4f, 0f, -2f, 8f, 12f, 4f)
				.texOffs(32, 17).addBox(-4.5f, 0f, -3f, 9f, 8f, 6f, new CubeDeformation(0f, 0f, -0.4f))
				.texOffs(48, 33).addBox(-4.5f, 9f, -3f, 9f, 3f, 6f, new CubeDeformation(0.05f, 0.05f, -0.35f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_cape = p_body.addOrReplaceChild("cape", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.5f, 0f, 0f, 9f, 16f, 1f),
				PartPose.offsetAndRotation(0f, 0.5f, 2.6f, 0.1f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(50, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(102, 17).addBox(-0.5f, -11f, -3f, 1f, 3f, 7f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(82, 0).addBox(-3f, -2f, -2f, 4f, 12f, 4f)
				.texOffs(0, 33).addBox(-4.25f, -3f, -3f, 6f, 4f, 6f, new CubeDeformation(-0.25f, 0f, -0.4f))
				.texOffs(78, 33).addBox(-3.5f, 6f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.1f, 0f, -0.1f)),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_sword = p_right_arm.addOrReplaceChild("sword", CubeListBuilder.create()
				.texOffs(118, 33).addBox(-0.5f, -1f, -0.5f, 1f, 4f, 1f)
				.texOffs(0, 43).addBox(-2.5f, 2.6f, -1f, 5f, 1f, 2f, new CubeDeformation(0f, 0f, -0.25f))
				.texOffs(20, 0).addBox(-1f, 3.6f, -0.5f, 2f, 16f, 1f, new CubeDeformation(0f, 0f, -0.1f)),
				PartPose.offsetAndRotation(-1f, 10f, -1f, 1.57f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(98, 0).addBox(-1f, -2f, -2f, 4f, 12f, 4f)
				.texOffs(24, 33).addBox(-1.75f, -3f, -3f, 6f, 4f, 6f, new CubeDeformation(-0.25f, 0f, -0.4f))
				.texOffs(98, 33).addBox(-1.5f, 6f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.1f, 0f, -0.1f)),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(0, 17).addBox(-2f, 0f, -2f, 4f, 12f, 4f)
				.texOffs(62, 17).addBox(-2.5f, 4f, -2.6f, 5f, 8f, 5f, new CubeDeformation(-0.2f, 0f, -0.1f)),
				PartPose.offsetAndRotation(-2f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(16, 17).addBox(-2f, 0f, -2f, 4f, 12f, 4f)
				.texOffs(82, 17).addBox(-2.5f, 4f, -2.6f, 5f, 8f, 5f, new CubeDeformation(-0.2f, 0f, -0.1f)),
				PartPose.offsetAndRotation(2f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 128, 64);
	}

	public static LayerDefinition lostSoul() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4f, 0f, -2f, 8f, 12f, 4f)
				.texOffs(68, 16).addBox(-4.5f, 8f, -2.5f, 9f, 5f, 5f, new CubeDeformation(-0.3f, 0f, -0.3f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(28, 16).addBox(-5f, -8.5f, -5f, 10f, 1f, 10f)
				.texOffs(0, 16).addBox(-3.5f, -13.25f, -3.5f, 7f, 5f, 7f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(56, 0).addBox(-3f, -2f, -2f, 4f, 12f, 4f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(72, 0).addBox(-1f, -2f, -2f, 4f, 12f, 4f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_lantern = p_left_arm.addOrReplaceChild("lantern", CubeListBuilder.create()
				.texOffs(108, 16).addBox(-0.5f, 0f, -0.5f, 1f, 2f, 1f)
				.texOffs(96, 16).addBox(-1.5f, 2f, -1.5f, 3f, 4f, 3f),
				PartPose.offsetAndRotation(1f, 11f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(88, 0).addBox(-2f, 0f, -2f, 4f, 12f, 4f),
				PartPose.offsetAndRotation(-2f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(104, 0).addBox(-2f, 0f, -2f, 4f, 12f, 4f),
				PartPose.offsetAndRotation(2f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 128, 64);
	}

	public static LayerDefinition ghostYeti() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.5f, 0f, -4f, 13f, 14f, 8f)
				.texOffs(32, 22).addBox(-7f, 10f, -4.5f, 14f, 4f, 9f)
				.texOffs(32, 38).addBox(-5f, 1f, -4.7f, 10f, 8f, 1f, new CubeDeformation(0f, 0f, -0.1f)),
				PartPose.offsetAndRotation(0f, -2f, 0f, 0.12f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 22).addBox(-4f, -8f, -4.5f, 8f, 8f, 8f)
				.texOffs(68, 49).addBox(-3f, -6f, -4.9f, 6f, 6f, 1f)
				.texOffs(0, 38).addBox(-4.5f, -5f, -4f, 9f, 4f, 7f, new CubeDeformation(0.2f)),
				PartPose.offsetAndRotation(0f, 0f, -1f, -0.1f, 0f, 0f));
		PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
				.texOffs(114, 49).addBox(-1f, -3f, -1f, 2f, 3f, 2f)
				.texOffs(8, 58).addBox(-2.2f, -4.5f, -1f, 2f, 2f, 2f, new CubeDeformation(-0.4f, 0f, -0.4f)),
				PartPose.offsetAndRotation(-3.5f, -7f, -1f, 0f, 0f, 0.5f));
		PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
				.texOffs(0, 58).addBox(-1f, -3f, -1f, 2f, 3f, 2f)
				.texOffs(16, 58).addBox(0.2f, -4.5f, -1f, 2f, 2f, 2f, new CubeDeformation(-0.4f, 0f, -0.4f)),
				PartPose.offsetAndRotation(3.5f, -7f, -1f, 0f, 0f, -0.5f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-4f, -2f, -2.5f, 5f, 17f, 5f)
				.texOffs(78, 22).addBox(-4.5f, -2.5f, -3f, 6f, 6f, 6f)
				.texOffs(54, 38).addBox(-4.5f, 11f, -3f, 6f, 3f, 6f, new CubeDeformation(-0.1f, 0f, -0.1f))
				.texOffs(82, 49).addBox(-3.5f, 15f, -2f, 4f, 3f, 4f),
				PartPose.offsetAndRotation(-8.5f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(62, 0).addBox(-1f, -2f, -2.5f, 5f, 17f, 5f)
				.texOffs(102, 22).addBox(-1.5f, -2.5f, -3f, 6f, 6f, 6f)
				.texOffs(78, 38).addBox(-1.5f, 11f, -3f, 6f, 3f, 6f, new CubeDeformation(-0.1f, 0f, -0.1f))
				.texOffs(98, 49).addBox(-0.5f, 15f, -2f, 4f, 3f, 4f),
				PartPose.offsetAndRotation(8.5f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(82, 0).addBox(-2.5f, 0f, -2.5f, 5f, 12f, 5f)
				.texOffs(102, 38).addBox(-3f, 7f, -3f, 6f, 3f, 6f)
				.texOffs(24, 49).addBox(-2.5f, 10.25f, -4f, 5f, 2f, 6f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-3.5f, 12f, 0.5f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(102, 0).addBox(-2.5f, 0f, -2.5f, 5f, 12f, 5f)
				.texOffs(0, 49).addBox(-3f, 7f, -3f, 6f, 3f, 6f)
				.texOffs(46, 49).addBox(-2.5f, 10.25f, -4f, 5f, 2f, 6f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(3.5f, 12f, 0.5f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 128, 128);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(T e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		float stride = kind == Kind.YETI ? 0.5f : 0.6662f;
		float swing = Mth.cos(limbAngle * stride) * (kind == Kind.YETI ? 1.0f : 1.3f) * Math.min(1f, limbDistance);
		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD + (kind == Kind.GHOUL ? -0.3f : kind == Kind.YETI ? -0.1f : 0f);
		body.xRot = bodyPitch;
		body.zRot = 0;
		rightLeg.y = leftLeg.y = legY;
		rightArm.y = leftArm.y = armY;
		rightLeg.xRot = swing;
		leftLeg.xRot = -swing;
		rightLeg.yRot = leftLeg.yRot = 0;
		float idle = Mth.sin(age * 0.07f) * 0.05f;
		rightArm.xRot = -swing * 0.8f + idle;
		leftArm.xRot = swing * 0.8f - idle;
		rightArm.zRot = 0.05f + idle;
		leftArm.zRot = -0.05f - idle;
		rightArm.yRot = leftArm.yRot = 0;
		float attack = Mth.sin(attackTime * Mth.PI);
		switch (kind) {
			case GHOUL -> {
				// arms dangle forward, claws twitch, lunging swipe
				rightArm.xRot = -0.45f - swing * 0.4f + Mth.sin(age * 0.3f) * 0.04f - attack * 1.4f;
				leftArm.xRot = -0.45f + swing * 0.4f + Mth.cos(age * 0.33f) * 0.04f - attack * 0.6f;
				body.xRot = bodyPitch + attack * 0.3f;
				extra1.xRot = 0.15f + Math.abs(swing) * 0.25f + Mth.sin(age * 0.12f) * 0.05f;
			}
			case KNIGHT -> {
				// sword raised at the ready, a heavy overhead chop when attacking
				rightArm.xRot = -0.5f - swing * 0.3f - attack * 1.9f;
				rightArm.yRot = -0.1f;
				leftArm.xRot = swing * 0.6f;
				extra2.xRot = 1.57f + attack * 0.5f;
				extra1.xRot = 0.1f + Math.abs(swing) * 0.35f + Mth.sin(age * 0.1f) * 0.06f;
			}
			case SOUL -> {
				// a gentle drifting walk, lantern held out and swaying
				leftArm.xRot = -0.55f + Mth.sin(age * 0.08f) * 0.06f;
				extra1.xRot = 0.55f - Mth.sin(age * 0.08f) * 0.06f + Mth.sin(age * 0.1f) * 0.1f;
				float bob = Mth.sin(age * 0.09f) * 0.6f;
				body.y = bob;
				rightArm.y = armY + bob;
				leftArm.y = armY + bob;
			}
			case YETI -> {
				// lumbering side-to-side gait; huge two-armed smash when attacking
				body.zRot = Mth.sin(limbAngle * stride) * 0.08f * Math.min(1f, limbDistance);
				rightArm.xRot = -swing * 0.6f + idle - attack * 2.2f;
				leftArm.xRot = swing * 0.6f - idle - attack * 2.2f;
				rightArm.zRot = 0.15f + idle;
				leftArm.zRot = -0.15f - idle;
				if (e instanceof GhostYetiEntity y && y.isSitting()) {
					// plopped down on its bottom, legs out front, arms resting on its knees
					rightLeg.xRot = leftLeg.xRot = -1.45f;
					rightLeg.yRot = 0.25f;
					leftLeg.yRot = -0.25f;
					rightLeg.y = leftLeg.y = legY + 9f;
					body.y = 9f;
					rightArm.y = leftArm.y = armY + 9f;
					rightArm.xRot = leftArm.xRot = -0.7f;
				} else body.y = -2f;
			}
		}
	}
}
