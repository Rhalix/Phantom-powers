package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.SkimmerEntity;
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
 * Ecto-Skimmer (an original design): a white armoured hover-shuttle with a framed bubble canopy over a real
 * cockpit (seat, armrests, control sticks, glowing consoles), banded twin engine pods with fan intakes and cooling
 * fins, landing struts, side door, vents and piping, twin canted tail fins, three rear thruster bells, a spinning
 * sensor dish, a chin-mounted twin beam cannon and bolt-on upgrade hardware.
 */
public class SkimmerModel extends HierarchicalModel<SkimmerEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("ecto_skimmer"), "main");
	private final ModelPart root, canopy, dish, cannon, podL, podR, upCannons, upBoosters, upShield, upScanner, upPhase;

	public SkimmerModel(ModelPart root) {
		super(RenderType::entityTranslucent);
		this.root = root;
		ModelPart hull = root.getChild("hull");
		canopy = hull.getChild("canopy");
		dish = hull.getChild("mast").getChild("dish");
		cannon = hull.getChild("cannon");
		podL = hull.getChild("pod_l");
		podR = hull.getChild("pod_r");
		upCannons = hull.getChild("up_cannons");
		upBoosters = hull.getChild("up_boosters");
		upShield = hull.getChild("up_shield");
		upScanner = hull.getChild("up_scanner");
		upPhase = hull.getChild("up_phase");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_hull = r.addOrReplaceChild("hull", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-12f, -14f, -20f, 24f, 10f, 46f)
				.texOffs(0, 185).addBox(-8f, -4f, -14f, 16f, 1f, 34f)
				.texOffs(58, 266).addBox(-10f, -13f, -28f, 20f, 8f, 8f)
				.texOffs(48, 312).addBox(-7f, -12f, -33f, 14f, 6f, 5f)
				.texOffs(96, 352).addBox(-4f, -11f, -35f, 8f, 4f, 2f)
				.texOffs(184, 359).addBox(-1.5f, -10f, -35.6f, 3f, 2f, 1f)
				.texOffs(140, 359).addBox(-5f, -10f, -28.6f, 10f, 3f, 1f)
				.texOffs(192, 359).addBox(-9.5f, -12f, -28.6f, 3f, 2f, 1f)
				.texOffs(200, 359).addBox(6.5f, -12f, -28.6f, 3f, 2f, 1f)
				.texOffs(100, 324).addBox(-10f, -6f, -27f, 4f, 2f, 7f)
				.texOffs(122, 324).addBox(6f, -6f, -27f, 4f, 2f, 7f)
				.texOffs(0, 220).addBox(-12f, -20f, -20f, 3f, 6f, 20f)
				.texOffs(46, 220).addBox(9f, -20f, -20f, 3f, 6f, 20f)
				.texOffs(4, 343).addBox(-9f, -22f, -22f, 18f, 4f, 4f)
				.texOffs(0, 147).addBox(-12f, -26f, 0f, 24f, 12f, 26f)
				.texOffs(152, 220).addBox(-6f, -28f, 4f, 12f, 2f, 20f)
				.texOffs(144, 324).addBox(-5f, -30f, 16f, 1f, 2f, 7f)
				.texOffs(160, 324).addBox(-3f, -30f, 16f, 1f, 2f, 7f)
				.texOffs(176, 324).addBox(2f, -30f, 16f, 1f, 2f, 7f)
				.texOffs(192, 324).addBox(4f, -30f, 16f, 1f, 2f, 7f)
				.texOffs(208, 324).addBox(-11f, -26.75f, 2f, 6f, 1f, 8f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(0, 334).addBox(5f, -26.75f, 2f, 6f, 1f, 8f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(0, 246).addBox(-10f, -24f, 26f, 20f, 16f, 4f)
				.texOffs(28, 334).addBox(-8.5f, -21.5f, 30f, 7f, 7f, 2f)
				.texOffs(46, 334).addBox(1.5f, -21.5f, 30f, 7f, 7f, 2f)
				.texOffs(236, 352).addBox(-7f, -20f, 31.5f, 4f, 4f, 1f)
				.texOffs(246, 352).addBox(3f, -20f, 31.5f, 4f, 4f, 1f)
				.texOffs(116, 352).addBox(-3f, -13f, 30f, 6f, 4f, 2f)
				.texOffs(208, 359).addBox(-2f, -12f, 31.5f, 4f, 2f, 1f)
				.texOffs(140, 0).addBox(-12.5f, -14.75f, -20f, 2f, 2f, 46f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(0, 56).addBox(10.5f, -14.75f, -20f, 2f, 2f, 46f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(0, 104).addBox(-12.5f, -5f, -18f, 1f, 1f, 42f)
				.texOffs(86, 104).addBox(11.5f, -5f, -18f, 1f, 1f, 42f)
				.texOffs(174, 266).addBox(-13f, -12f, -16f, 1f, 5f, 10f)
				.texOffs(196, 266).addBox(12f, -12f, -16f, 1f, 5f, 10f)
				.texOffs(126, 343).addBox(-12.6f, -12f, 12f, 1f, 6f, 1f)
				.texOffs(130, 343).addBox(-12.6f, -12f, 14f, 1f, 6f, 1f)
				.texOffs(134, 343).addBox(-12.6f, -12f, 16f, 1f, 6f, 1f)
				.texOffs(138, 343).addBox(11.6f, -12f, 12f, 1f, 6f, 1f)
				.texOffs(142, 343).addBox(11.6f, -12f, 14f, 1f, 6f, 1f)
				.texOffs(146, 343).addBox(11.6f, -12f, 16f, 1f, 6f, 1f)
				.texOffs(100, 185).addBox(-13f, -7f, -4f, 1f, 1f, 28f)
				.texOffs(158, 185).addBox(12f, -7f, -4f, 1f, 1f, 28f)
				.texOffs(96, 56).addBox(-12.5f, -9f, -20f, 25f, 1f, 46f)
				.texOffs(56, 246).addBox(-12.5f, -24f, 8f, 1f, 6f, 12f)
				.texOffs(82, 246).addBox(11.5f, -24f, 8f, 1f, 6f, 12f)
				.texOffs(0, 359).addBox(-12f, -30f, 22f, 1f, 4f, 1f)
				.texOffs(4, 359).addBox(-12.5f, -33f, 21.5f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
		PartDefinition p_pads = p_hull.addOrReplaceChild("pads", CubeListBuilder.create()
				.texOffs(198, 312).addBox(-12f, -4f, -17f, 6f, 4f, 6f)
				.texOffs(222, 312).addBox(6f, -4f, -17f, 6f, 4f, 6f)
				.texOffs(0, 324).addBox(-12f, -4f, 15f, 6f, 4f, 6f)
				.texOffs(24, 324).addBox(6f, -4f, 15f, 6f, 4f, 6f)
				.texOffs(132, 352).addBox(-14f, -6f, -15.5f, 2f, 3f, 3f)
				.texOffs(142, 352).addBox(12f, -6f, -15.5f, 2f, 3f, 3f)
				.texOffs(152, 352).addBox(-14f, -6f, 16.5f, 2f, 3f, 3f)
				.texOffs(162, 352).addBox(12f, -6f, 16.5f, 2f, 3f, 3f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_seat = p_hull.addOrReplaceChild("seat", CubeListBuilder.create()
				.texOffs(48, 343).addBox(-5f, -15f, -7f, 10f, 1f, 7f)
				.texOffs(212, 298).addBox(-5f, -25f, -1f, 10f, 10f, 2f)
				.texOffs(172, 352).addBox(-3f, -29f, -1f, 6f, 4f, 2f)
				.texOffs(64, 334).addBox(-7f, -17f, -6f, 2f, 3f, 6f)
				.texOffs(80, 334).addBox(5f, -17f, -6f, 2f, 3f, 6f)
				.texOffs(12, 359).addBox(-4f, -18f, -13f, 1f, 4f, 1f)
				.texOffs(16, 359).addBox(3f, -18f, -13f, 1f, 4f, 1f)
				.texOffs(218, 359).addBox(-4.5f, -19f, -13.5f, 2f, 1f, 2f)
				.texOffs(226, 359).addBox(2.5f, -19f, -13.5f, 2f, 1f, 2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_canopy = p_hull.addOrReplaceChild("canopy", CubeListBuilder.create()
				.texOffs(0, 283).addBox(-9f, 0f, -14f, 18f, 1f, 14f)
				.texOffs(92, 220).addBox(-9.5f, 0f, -14f, 1f, 12f, 14f)
				.texOffs(122, 220).addBox(8.5f, 0f, -14f, 1f, 12f, 14f)
				.texOffs(60, 298).addBox(-9.5f, 5f, -20f, 1f, 7f, 6f)
				.texOffs(74, 298).addBox(8.5f, 5f, -20f, 1f, 7f, 6f)
				.texOffs(150, 343).addBox(-9f, 0f, -1f, 18f, 6f, 1f)
				.texOffs(64, 283).addBox(-1f, -0.5f, -14f, 2f, 1f, 14f)
				.texOffs(96, 283).addBox(-10.25f, -0.5f, -14f, 2f, 1f, 14f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(128, 283).addBox(8.25f, -0.5f, -14f, 2f, 1f, 14f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(88, 298).addBox(-10.25f, 0f, -1f, 2f, 12f, 1f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(94, 298).addBox(8.25f, 0f, -1f, 2f, 12f, 1f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(100, 298).addBox(-10.25f, 0f, -8f, 2f, 12f, 1f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(106, 298).addBox(8.25f, 0f, -8f, 2f, 12f, 1f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(20, 359).addBox(-4f, -1f, -6f, 8f, 1f, 4f)
				.texOffs(234, 359).addBox(-1f, -1.5f, -5f, 2f, 1f, 2f),
				PartPose.offsetAndRotation(0f, -32f, 0f, 0f, 0f, 0f));
		PartDefinition p_windshield = p_canopy.addOrReplaceChild("windshield", CubeListBuilder.create()
				.texOffs(160, 283).addBox(-9f, 0f, -13f, 18f, 1f, 13f)
				.texOffs(222, 283).addBox(-1f, -0.5f, -13f, 2f, 1f, 13f)
				.texOffs(0, 298).addBox(-10.25f, -0.5f, -13f, 2f, 1f, 13f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(30, 298).addBox(8.25f, -0.5f, -13f, 2f, 1f, 13f, new CubeDeformation(-0.25f, 0f, 0f)),
				PartPose.offsetAndRotation(0f, 0f, -14f, 0.9f, 0f, 0f));
		PartDefinition p_pod_l = p_hull.addOrReplaceChild("pod_l", CubeListBuilder.create()
				.texOffs(100, 147).addBox(-4f, -4f, -14f, 8f, 8f, 28f)
				.texOffs(48, 324).addBox(-4.5f, -4.5f, -15f, 9f, 9f, 1f)
				.texOffs(86, 312).addBox(-4.5f, -4.5f, -9f, 9f, 9f, 2f)
				.texOffs(108, 312).addBox(-4.5f, -4.5f, 8f, 9f, 9f, 2f)
				.texOffs(96, 334).addBox(-3.5f, -3.5f, 14f, 7f, 7f, 2f)
				.texOffs(188, 352).addBox(-2.5f, -2.5f, 15.5f, 5f, 5f, 1f)
				.texOffs(112, 298).addBox(-0.5f, -7f, 2f, 1f, 3f, 10f)
				.texOffs(134, 298).addBox(-0.5f, 4f, 2f, 1f, 3f, 10f)
				.texOffs(0, 266).addBox(-2f, -5f, -10f, 4f, 1f, 16f)
				.texOffs(162, 359).addBox(-5f, -1f, -12f, 1f, 2f, 2f),
				PartPose.offsetAndRotation(-17f, -14f, 4f, 0f, 0f, 0f));
		PartDefinition p_pod_r = p_hull.addOrReplaceChild("pod_r", CubeListBuilder.create()
				.texOffs(100, 147).addBox(-4f, -4f, -14f, 8f, 8f, 28f)
				.texOffs(48, 324).addBox(-4.5f, -4.5f, -15f, 9f, 9f, 1f)
				.texOffs(86, 312).addBox(-4.5f, -4.5f, -9f, 9f, 9f, 2f)
				.texOffs(108, 312).addBox(-4.5f, -4.5f, 8f, 9f, 9f, 2f)
				.texOffs(96, 334).addBox(-3.5f, -3.5f, 14f, 7f, 7f, 2f)
				.texOffs(188, 352).addBox(-2.5f, -2.5f, 15.5f, 5f, 5f, 1f)
				.texOffs(112, 298).addBox(-0.5f, -7f, 2f, 1f, 3f, 10f)
				.texOffs(134, 298).addBox(-0.5f, 4f, 2f, 1f, 3f, 10f)
				.texOffs(0, 266).addBox(-2f, -5f, -10f, 4f, 1f, 16f)
				.texOffs(162, 359).addBox(4f, -1f, -12f, 1f, 2f, 2f),
				PartPose.offsetAndRotation(17f, -14f, 4f, 0f, 0f, 0f));
		PartDefinition p_pylons = p_hull.addOrReplaceChild("pylons", CubeListBuilder.create()
				.texOffs(108, 246).addBox(-13f, -16f, -4f, 1f, 4f, 14f)
				.texOffs(138, 246).addBox(12f, -16f, -4f, 1f, 4f, 14f)
				.texOffs(188, 343).addBox(-13f, -12f, 0f, 1f, 1f, 6f)
				.texOffs(202, 343).addBox(12f, -12f, 0f, 1f, 1f, 6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_tail_l = p_hull.addOrReplaceChild("tail_l", CubeListBuilder.create()
				.texOffs(40, 266).addBox(-0.5f, -9f, -5f, 1f, 9f, 8f)
				.texOffs(216, 343).addBox(-1f, -10f, -5f, 2f, 1f, 6f),
				PartPose.offsetAndRotation(-7f, -26f, 22f, -0.45f, 0f, -0.38f));
		PartDefinition p_tail_r = p_hull.addOrReplaceChild("tail_r", CubeListBuilder.create()
				.texOffs(40, 266).addBox(-0.5f, -9f, -5f, 1f, 9f, 8f)
				.texOffs(216, 343).addBox(-1f, -10f, -5f, 2f, 1f, 6f),
				PartPose.offsetAndRotation(7f, -26f, 22f, -0.45f, 0f, 0.38f));
		PartDefinition p_fins = p_hull.addOrReplaceChild("fins", CubeListBuilder.create()
				.texOffs(114, 334).addBox(-18f, -1f, -4f, 6f, 1f, 8f)
				.texOffs(142, 334).addBox(12f, -1f, -4f, 6f, 1f, 8f)
				.texOffs(82, 343).addBox(-18.5f, -1.5f, -3f, 1f, 2f, 6f)
				.texOffs(96, 343).addBox(17.5f, -1.5f, -3f, 1f, 2f, 6f),
				PartPose.offsetAndRotation(0f, -22f, 24f, 0f, 0f, 0f));
		PartDefinition p_hood = p_hull.addOrReplaceChild("hood", CubeListBuilder.create()
				.texOffs(156, 298).addBox(-8f, -1f, 0f, 16f, 1f, 12f)
				.texOffs(130, 312).addBox(-1f, -1.5f, 1f, 2f, 1f, 10f)
				.texOffs(44, 359).addBox(-6f, -1.6f, 6f, 3f, 1f, 4f)
				.texOffs(58, 359).addBox(3f, -1.6f, 6f, 3f, 1f, 4f),
				PartPose.offsetAndRotation(0f, -13f, -33f, 0.43f, 0f, 0f));
		PartDefinition p_rear_deck = p_hull.addOrReplaceChild("rear_deck", CubeListBuilder.create()
				.texOffs(0, 352).addBox(-11f, 0f, -1f, 22f, 1f, 6f),
				PartPose.offsetAndRotation(0f, -26f, 26f, -0.5f, 0f, 0f));
		PartDefinition p_mast = p_hull.addOrReplaceChild("mast", CubeListBuilder.create()
				.texOffs(56, 352).addBox(-1f, -5f, -1f, 2f, 5f, 2f),
				PartPose.offsetAndRotation(0f, -28f, 10f, 0f, 0f, 0f));
		PartDefinition p_dish = p_mast.addOrReplaceChild("dish", CubeListBuilder.create()
				.texOffs(170, 334).addBox(-4f, -1f, -4f, 8f, 1f, 8f)
				.texOffs(168, 359).addBox(-1f, -3f, -1f, 2f, 2f, 2f)
				.texOffs(242, 359).addBox(-0.5f, -5f, -0.5f, 1f, 2f, 1f),
				PartPose.offsetAndRotation(0f, -5f, 0f, 0f, 0f, 0f));
		PartDefinition p_cannon = p_hull.addOrReplaceChild("cannon", CubeListBuilder.create()
				.texOffs(202, 334).addBox(-3f, 0f, -3f, 6f, 3f, 6f)
				.texOffs(0, 312).addBox(-2.5f, 1f, -12f, 2f, 2f, 10f)
				.texOffs(24, 312).addBox(0.5f, 1f, -12f, 2f, 2f, 10f)
				.texOffs(72, 359).addBox(-3f, 0.5f, -8f, 6f, 3f, 2f),
				PartPose.offsetAndRotation(0f, -4f, -26f, 0f, 0f, 0f));
		PartDefinition p_up_cannons = p_hull.addOrReplaceChild("up_cannons", CubeListBuilder.create()
				.texOffs(114, 266).addBox(-24f, -17f, -12f, 3f, 4f, 12f)
				.texOffs(154, 312).addBox(-23.5f, -16f, -21f, 2f, 2f, 9f)
				.texOffs(88, 359).addBox(-24f, -16.5f, -14f, 3f, 3f, 2f)
				.texOffs(144, 266).addBox(21f, -17f, -12f, 3f, 4f, 12f)
				.texOffs(176, 312).addBox(21.5f, -16f, -21f, 2f, 2f, 9f)
				.texOffs(98, 359).addBox(21f, -16.5f, -14f, 3f, 3f, 2f)
				.texOffs(200, 352).addBox(-22f, -16f, -6f, 1f, 2f, 4f)
				.texOffs(210, 352).addBox(21f, -16f, -6f, 1f, 2f, 4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_up_boosters = p_hull.addOrReplaceChild("up_boosters", CubeListBuilder.create()
				.texOffs(168, 246).addBox(-19.5f, -23f, 6f, 5f, 4f, 14f)
				.texOffs(108, 359).addBox(-19f, -22.5f, 20f, 4f, 3f, 2f)
				.texOffs(246, 359).addBox(-18.5f, -22f, 21.5f, 3f, 2f, 1f)
				.texOffs(64, 352).addBox(-20f, -23.5f, 9f, 6f, 5f, 2f)
				.texOffs(206, 246).addBox(14.5f, -23f, 6f, 5f, 4f, 14f)
				.texOffs(120, 359).addBox(15f, -22.5f, 20f, 4f, 3f, 2f)
				.texOffs(0, 364).addBox(15.5f, -22f, 21.5f, 3f, 2f, 1f)
				.texOffs(80, 352).addBox(14f, -23.5f, 9f, 6f, 5f, 2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_up_shield = p_hull.addOrReplaceChild("up_shield", CubeListBuilder.create()
				.texOffs(68, 324).addBox(-4f, -30f, 16f, 8f, 2f, 8f)
				.texOffs(226, 334).addBox(-3f, -33f, 17f, 6f, 3f, 6f)
				.texOffs(220, 352).addBox(-2f, -35f, 18f, 4f, 2f, 4f)
				.texOffs(176, 359).addBox(-1f, -36.75f, 19f, 2f, 2f, 2f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_up_scanner = p_hull.addOrReplaceChild("up_scanner", CubeListBuilder.create()
				.texOffs(250, 334).addBox(-11f, -34f, 20f, 1f, 8f, 1f)
				.texOffs(0, 343).addBox(10f, -34f, 20f, 1f, 8f, 1f)
				.texOffs(8, 364).addBox(-11.5f, -35f, 19.5f, 2f, 1f, 2f)
				.texOffs(16, 364).addBox(9.5f, -35f, 19.5f, 2f, 1f, 2f)
				.texOffs(132, 359).addBox(-7f, -17f, -27f, 1f, 4f, 1f)
				.texOffs(136, 359).addBox(6f, -17f, -27f, 1f, 4f, 1f)
				.texOffs(24, 364).addBox(-7.5f, -18f, -27.5f, 2f, 1f, 2f)
				.texOffs(32, 364).addBox(5.5f, -18f, -27.5f, 2f, 1f, 2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_up_phase = p_hull.addOrReplaceChild("up_phase", CubeListBuilder.create()
				.texOffs(40, 364).addBox(-9.5f, -22.5f, 32.5f, 9f, 1f, 1f)
				.texOffs(60, 364).addBox(-9.5f, -14.5f, 32.5f, 9f, 1f, 1f)
				.texOffs(110, 343).addBox(-9.5f, -21.5f, 32.5f, 1f, 7f, 1f)
				.texOffs(114, 343).addBox(-1.5f, -21.5f, 32.5f, 1f, 7f, 1f)
				.texOffs(80, 364).addBox(0.5f, -22.5f, 32.5f, 9f, 1f, 1f)
				.texOffs(100, 364).addBox(0.5f, -14.5f, 32.5f, 9f, 1f, 1f)
				.texOffs(118, 343).addBox(0.5f, -21.5f, 32.5f, 1f, 7f, 1f)
				.texOffs(122, 343).addBox(8.5f, -21.5f, 32.5f, 1f, 7f, 1f)
				.texOffs(48, 246).addBox(-12f, -25f, 27f, 1f, 18f, 1f)
				.texOffs(52, 246).addBox(11f, -25f, 27f, 1f, 18f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 512);
	}

	/** One rounded engine pod: octagonal body, fan intake, trim bands, nozzle, dorsal fin and nav lights. */
	private static CubeListBuilder pod() {
		return CubeListBuilder.create()
				.texOffs(284, 56).addBox(-4f, -3f, -14f, 8f, 6f, 28f)
				.texOffs(216, 56).addBox(-3f, -4f, -14f, 6f, 8f, 28f)
				.texOffs(220, 163).addBox(-4.5f, -3.5f, -15f, 9f, 7f, 1f)
				.texOffs(196, 152).addBox(-3.5f, -4.5f, -15f, 7f, 9f, 1f)
				.texOffs(410, 152).addBox(-4.5f, -3.5f, -6.4f, 9f, 7f, 2f, new CubeDeformation(-0.2f, -0.2f, -0.4f))
				.texOffs(18, 152).addBox(-3.5f, -4.5f, -6.4f, 7f, 9f, 2f, new CubeDeformation(-0.2f, -0.2f, -0.4f))
				.texOffs(432, 152).addBox(-4.5f, -3.5f, 5.6f, 9f, 7f, 2f, new CubeDeformation(-0.2f, -0.2f, -0.4f))
				.texOffs(36, 152).addBox(-3.5f, -4.5f, 5.6f, 7f, 9f, 2f, new CubeDeformation(-0.2f, -0.2f, -0.4f))
				.texOffs(454, 152).addBox(-3.5f, -3.5f, 13.75f, 7f, 7f, 2f, new CubeDeformation(0f, 0f, -0.25f))
				.texOffs(240, 163).addBox(-3f, -3f, 15.25f, 6f, 6f, 2f, new CubeDeformation(0f, 0f, -0.25f))
				.texOffs(248, 137).addBox(-0.5f, -7f, 3f, 1f, 3f, 10f)
				.texOffs(320, 171).addBox(-4.8f, -1f, -13f, 1f, 2f, 2f, new CubeDeformation(-0.2f, 0f, 0f))
				.texOffs(326, 171).addBox(3.8f, -1f, -13f, 1f, 2f, 2f, new CubeDeformation(-0.2f, 0f, 0f));
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(SkimmerEntity e, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
	}

	/** Pose the moving parts for this frame. */
	public void pose(SkimmerEntity e, float partial, float pilotPitch) {
		canopy.xRot = -1.05f * e.canopyOpen(partial);
		dish.yRot = e.dishSpin(partial);
		float power = e.enginePower(partial);
		float thrust = e.thrust(partial);
		// pods tilt nose-up while hovering, level out as you pick up speed
		float tilt = -0.32f * power * (1f - Mth.clamp(thrust, 0f, 1f)) + 0.08f * (1f - power);
		podL.xRot = tilt;
		podR.xRot = tilt;
		cannon.xRot = Mth.clamp(-pilotPitch, -0.6f, 0.4f) * power;
		upCannons.visible = e.has(SkimmerEntity.UP_CANNONS);
		upBoosters.visible = e.has(SkimmerEntity.UP_THRUSTERS);
		upShield.visible = e.has(SkimmerEntity.UP_SHIELD);
		upScanner.visible = e.has(SkimmerEntity.UP_SCANNER);
		upPhase.visible = e.has(SkimmerEntity.UP_PHASE);
	}
}
