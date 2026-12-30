package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.VoltageEntity;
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
 * Voltage: a punk-rock ghost girl. Spiky side-swept pink hair, studded leather jacket, plaid skirt,
 * torn fishnets and chunky boots, with her electric guitar slung across her.
 * In her Encore her hair blazes up into a tall electric-pink flame.
 */
public class VoltageModel extends HierarchicalModel<VoltageEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("voltage"), "main");
	private static final int FLAMES = 7;

	private final ModelPart root, head, hair, spikes, sideLock, backHair, flames, body, rightArm, leftArm, rightLeg, leftLeg, guitar, skirt;
	private final ModelPart[] flame = new ModelPart[FLAMES];

	public VoltageModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		this.head = root.getChild("head");
		this.hair = head.getChild("hair");
		this.spikes = hair.getChild("spikes");
		this.sideLock = hair.getChild("side_lock");
		this.backHair = hair.getChild("back_hair");
		this.flames = head.getChild("flames");
		for (int i = 0; i < FLAMES; i++) flame[i] = flames.getChild("flame" + i);
		this.body = root.getChild("body");
		this.skirt = body.getChild("skirt");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.guitar = body.getChild("guitar");
	}

	/** Flame tongue: [x, y, z, pitch, roll, size] */
	private static final float[][] FLAME_SPOTS = {
			{0f, -11f, 0.5f, -0.25f, 0f, 1.5f},
			{-2f, -11f, -1f, -0.15f, 0.25f, 1.15f},
			{2f, -11f, -1f, -0.15f, -0.25f, 1.15f},
			{-2f, -11f, 2f, -0.45f, 0.2f, 1.25f},
			{2f, -11f, 2f, -0.45f, -0.2f, 1.25f},
			{0f, -11f, 3f, -0.6f, 0f, 1.3f},
			{0f, -11f, -2.5f, -0.1f, 0f, 0.9f},
	};

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();

		PartDefinition head = r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, -8f, -4f, 8, 8, 8),
				PartPose.offset(0f, 0f, 0f));

		// --- Stage one hair: side-swept punk spikes
		PartDefinition hair = head.addOrReplaceChild("hair", CubeListBuilder.create()
						.texOffs(32, 0).addBox(-4.5f, -8.6f, -4.5f, 9, 3, 9)        // cap
						.texOffs(68, 0).addBox(-4.6f, -6.0f, -4.8f, 6, 2, 1),       // swept bangs
				PartPose.ZERO);
		hair.addOrReplaceChild("side_lock", CubeListBuilder.create().texOffs(108, 24).addBox(-5.1f, -7f, -4f, 1, 9, 5), PartPose.ZERO);
		hair.addOrReplaceChild("back_hair", CubeListBuilder.create().texOffs(90, 0).addBox(-4f, -7.6f, 4.1f, 8, 10, 1), PartPose.ZERO);
		PartDefinition spikes = hair.addOrReplaceChild("spikes", CubeListBuilder.create(), PartPose.ZERO);
		float[][] spikeSpots = {{-2.5f, -8.3f, -2f, -0.25f, 0.55f}, {0f, -8.4f, -1.3f, -0.4f, 0.1f}, {2.5f, -8.3f, -0.8f, -0.35f, -0.45f},
				{-1.5f, -8.2f, 2f, 0.55f, 0.3f}, {1.5f, -8.2f, 2f, 0.55f, -0.3f}, {0f, -8.3f, 1f, 0.2f, 0f}};
		for (int i = 0; i < spikeSpots.length; i++) {
			float[] s = spikeSpots[i];
			spikes.addOrReplaceChild("spike" + i, CubeListBuilder.create()
							.texOffs(82, 0).addBox(-1f, -3f, -1f, 2, 3, 2)
							.texOffs(82, 6).addBox(-0.5f, -5.5f, -0.5f, 1, 3, 1),
					PartPose.offsetAndRotation(s[0], s[1], s[2], s[3], 0f, s[4]));
		}

		// --- Encore: a tall blazing flame of hair
		PartDefinition flames = head.addOrReplaceChild("flames", CubeListBuilder.create().texOffs(0, 88).addBox(-4.5f, -12f, -4.5f, 9, 4, 9), PartPose.ZERO);
		for (int i = 0; i < FLAME_SPOTS.length; i++) {
			float[] f = FLAME_SPOTS[i];
			flames.addOrReplaceChild("flame" + i, CubeListBuilder.create()
							.texOffs(108, 0).addBox(-2f, -4f, -2f, 4, 4, 4)
							.texOffs(108, 8).addBox(-1.5f, -8f, -1.5f, 3, 4, 3)
							.texOffs(120, 8).addBox(-1f, -11f, -1f, 2, 3, 2)
							.texOffs(108, 16).addBox(-0.5f, -13.5f, -0.5f, 1, 3, 1),
					PartPose.offsetAndRotation(f[0], f[1], f[2], f[3], 0f, f[4]));
		}

		// --- Body: crop tee, leather jacket, studded belt, plaid skirt
		PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(0, 16).addBox(-4f, 0f, -2f, 8, 12, 4)
						.texOffs(24, 16).addBox(-4f, 0f, -2f, 8, 8, 4, new CubeDeformation(0.35f)),
				PartPose.offset(0f, 0f, 0f));
		body.addOrReplaceChild("skirt", CubeListBuilder.create()
						.texOffs(48, 16).addBox(-4.5f, 9.5f, -2.5f, 9, 3, 5)
						.texOffs(76, 16).addBox(-5f, 12f, -3f, 10, 2, 6),
				PartPose.ZERO);
		// Shoulder studs on the jacket
		body.addOrReplaceChild("studs", CubeListBuilder.create()
						.texOffs(96, 32).addBox(-4.4f, -0.9f, -1.5f, 1, 1, 1)
						.texOffs(96, 32).addBox(-4.4f, -0.9f, 0.5f, 1, 1, 1)
						.texOffs(96, 32).addBox(3.4f, -0.9f, -1.5f, 1, 1, 1)
						.texOffs(96, 32).addBox(3.4f, -0.9f, 0.5f, 1, 1, 1),
				PartPose.ZERO);

		// --- Arms (slim) with leather sleeves and spiked wristbands
		PartDefinition rightArm = r.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 32).addBox(-2f, -2f, -1.5f, 3, 12, 3),
				PartPose.offset(-5f, 2f, 0f));
		rightArm.addOrReplaceChild("right_band", CubeListBuilder.create().texOffs(96, 36).addBox(-2f, 7f, -1.5f, 3, 2, 3, new CubeDeformation(0.3f)), PartPose.ZERO);
		PartDefinition leftArm = r.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(12, 32).addBox(-1f, -2f, -1.5f, 3, 12, 3),
				PartPose.offset(5f, 2f, 0f));
		leftArm.addOrReplaceChild("left_band", CubeListBuilder.create().texOffs(96, 36).addBox(-1f, 7f, -1.5f, 3, 2, 3, new CubeDeformation(0.3f)), PartPose.ZERO);

		// --- Two legs: torn fishnets and chunky platform boots
		PartDefinition rightLeg = r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(24, 32).addBox(-2f, 0f, -2f, 4, 12, 4, new CubeDeformation(-0.25f)),
				PartPose.offset(-1.9f, 12f, 0f));
		rightLeg.addOrReplaceChild("right_boot", CubeListBuilder.create().texOffs(56, 32).addBox(-2.5f, 6.5f, -2.8f, 5, 5, 5)
				.texOffs(56, 42).addBox(-2.6f, 11.2f, -3f, 5.2f, 1, 5.6f), PartPose.ZERO);
		PartDefinition leftLeg = r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 32).addBox(-2f, 0f, -2f, 4, 12, 4, new CubeDeformation(-0.25f)),
				PartPose.offset(1.9f, 12f, 0f));
		leftLeg.addOrReplaceChild("left_boot", CubeListBuilder.create().texOffs(76, 32).addBox(-2.5f, 6.5f, -2.8f, 5, 5, 5)
				.texOffs(56, 42).addBox(-2.6f, 11.2f, -3f, 5.2f, 1, 5.6f), PartPose.ZERO);

		// --- Her electric guitar, slung across her front
		PartDefinition guitar = body.addOrReplaceChild("guitar", CubeListBuilder.create()
						.texOffs(0, 64).addBox(-4f, -3.5f, -1f, 8, 7, 2)
						.texOffs(20, 64).addBox(-3f, 3.5f, -1f, 6, 2, 2)
						.texOffs(0, 74).addBox(-4.5f, -6f, -1f, 3, 3, 2)          // left horn
						.texOffs(10, 74).addBox(1.5f, -5f, -1f, 2.5f, 2, 2)        // right horn
						.texOffs(36, 64).addBox(-0.75f, -15f, -0.75f, 1.5f, 11.5f, 1.5f)
						.texOffs(44, 64).addBox(-1.5f, -18.5f, -1f, 3, 3.5f, 1.5f)
						.texOffs(54, 64).addBox(-2f, -1.5f, -1.4f, 4, 1, 0.5f)
						.texOffs(54, 64).addBox(-2f, 1f, -1.4f, 4, 1, 0.5f),
				PartPose.offsetAndRotation(0.5f, 7f, -3.6f, 0f, 0f, 0.95f));
		guitar.addOrReplaceChild("strings", CubeListBuilder.create().texOffs(64, 64).addBox(-0.5f, -15f, -1.2f, 1, 18, 0.1f),
				PartPose.ZERO);
		return LayerDefinition.create(data, 128, 128);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(VoltageEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		boolean encore = e.isEncore();
		float bob = Mth.sin(age * 0.09f) * 0.8f;
		head.y = bob;
		body.y = bob;
		rightArm.y = 2f + bob;
		leftArm.y = 2f + bob;
		rightLeg.y = 12f + bob;
		leftLeg.y = 12f + bob;

		head.yRot = headYaw * Mth.DEG_TO_RAD;
		head.xRot = headPitch * Mth.DEG_TO_RAD;
		// Headbanging while she shreds
		float strum = e.strum();
		head.xRot += strum * Mth.sin(age * 1.2f) * 0.35f;

		// Hair: spiky in stage one, a blazing flame in her Encore
		spikes.visible = !encore;
		sideLock.visible = !encore;
		backHair.visible = !encore;
		flames.visible = encore;
		hair.zRot = encore ? 0f : Mth.sin(age * 0.25f) * 0.04f;
		if (encore) {
			for (int i = 0; i < FLAMES; i++) {
				float[] f = FLAME_SPOTS[i];
				float flick = Mth.sin(age * 0.55f + i * 1.7f);
				flame[i].zRot = f[4] + Mth.sin(age * 0.3f + i) * 0.12f;
				flame[i].xRot = f[3] + Mth.cos(age * 0.27f + i * 0.6f) * 0.1f;
				flame[i].xScale = f[5] * (1f - flick * 0.06f);
				flame[i].zScale = f[5] * (1f - flick * 0.06f);
				flame[i].yScale = f[5] * (1f + flick * 0.16f + strum * 0.15f);
			}
		}

		// Skirt sways
		skirt.xRot = Mth.sin(age * 0.11f) * 0.04f + limbDistance * 0.1f;

		// Legs: stage stance, swinging as she moves, a little kick to the beat
		float walk = Mth.cos(limbAngle * 0.6662f) * 0.9f * limbDistance;
		float dangle = Mth.sin(age * 0.09f) * 0.06f;
		rightLeg.xRot = walk + dangle;
		leftLeg.xRot = -walk - dangle;
		rightLeg.zRot = 0.09f;
		leftLeg.zRot = -0.09f;
		rightLeg.yRot = 0.1f;
		leftLeg.yRot = -0.1f;
		if (strum > 0.3f) leftLeg.xRot -= strum * 0.25f * Math.max(0f, Mth.sin(age * 0.6f));

		// Fretting hand on the neck, strumming hand on the strings
		leftArm.xRot = -1.25f;
		leftArm.yRot = -0.35f;
		leftArm.zRot = -0.55f;
		rightArm.xRot = -0.55f + Mth.sin(age * (0.8f + strum)) * (0.12f + strum * 0.35f);
		rightArm.yRot = 0.45f;
		rightArm.zRot = 0.2f;
		guitar.zRot = 0.95f + strum * 0.08f * Mth.sin(age * 1.2f);
	}
}
