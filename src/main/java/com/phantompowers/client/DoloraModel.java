package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.DoloraEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** Dolora's three looks: the prim counselor, the masked shadow wraith, and the crowned Queen of Sorrow. */
public class DoloraModel extends EntityModel<DoloraEntity> {
	public static final ModelLayerLocation COUNSELOR = new ModelLayerLocation(PhantomMod.id("dolora"), "counselor");
	public static final ModelLayerLocation MISERY = new ModelLayerLocation(PhantomMod.id("dolora"), "misery");
	public static final ModelLayerLocation QUEEN = new ModelLayerLocation(PhantomMod.id("dolora"), "queen");

	private final ModelPart counselor, misery, queen;
	private int phase;

	public DoloraModel(ModelPart counselor, ModelPart misery, ModelPart queen) {
		super(RenderType::entityTranslucent);
		this.counselor = counselor;
		this.misery = misery;
		this.queen = queen;
	}

	public static LayerDefinition counselorModel() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, 0f, -2.15f, 8f, 7.5f, 4.3f)
				.texOffs(30, 2).addBox(-3.1f, 7.4f, -1.9f, 6.2f, 3.7f, 3.8f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(53, 2).addBox(-4f, -8f, -3.5f, 8f, 8f, 7f)
				.texOffs(86, 2).addBox(-3.45f, -5.35f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(96, 2).addBox(-3.45f, -4.15f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(106, 2).addBox(-3.45f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(111, 2).addBox(-0.6f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(116, 2).addBox(0.4f, -5.35f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(126, 2).addBox(0.4f, -4.15f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(136, 2).addBox(0.4f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(141, 2).addBox(3.25f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(146, 2).addBox(-0.4f, -4.85f, -3.8f, 0.8f, 0.25f, 0.35f)
				.texOffs(152, 2).addBox(-4.15f, -2.7f, -3.8f, 0.45f, 0.55f, 0.6f)
				.texOffs(158, 2).addBox(-4.3f, -1.9f, -3.75f, 0.75f, 1.8f, 0.5f)
				.texOffs(164, 2).addBox(-4.5f, -0.4f, -3.75f, 1.15f, 0.5f, 0.5f)
				.texOffs(171, 2).addBox(3.9f, -2.7f, -3.8f, 0.45f, 0.55f, 0.6f)
				.texOffs(177, 2).addBox(3.75f, -1.9f, -3.75f, 0.75f, 1.8f, 0.5f)
				.texOffs(183, 2).addBox(3.55f, -0.4f, -3.75f, 1.15f, 0.5f, 0.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_red_hair = p_head.addOrReplaceChild("red_hair", CubeListBuilder.create()
				.texOffs(190, 2).addBox(-4.3f, -9f, -3.8f, 8.6f, 2f, 7.6f)
				.texOffs(226, 2).addBox(-4.25f, -7f, 2.4f, 8.5f, 7f, 1.4f)
				.texOffs(2, 20).addBox(-4.2f, -7.8f, -3.95f, 8.4f, 1.5f, 0.7f)
				.texOffs(24, 20).addBox(-4.5f, -7f, -2.6f, 1f, 4.5f, 5.5f)
				.texOffs(40, 20).addBox(3.5f, -7f, -2.6f, 1f, 4.5f, 5.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_swept_spike_0 = p_red_hair.addOrReplaceChild("swept_spike_0", CubeListBuilder.create()
				.texOffs(56, 20).addBox(-1.5f, -4f, -3.4f, 3f, 4f, 6.8f),
				PartPose.offsetAndRotation(-3f, -8.8f, 0f, 0f, 0f, 0.35f));
		PartDefinition p_swept_spike_1 = p_red_hair.addOrReplaceChild("swept_spike_1", CubeListBuilder.create()
				.texOffs(79, 20).addBox(-1.5f, -3.8f, -3.4f, 3f, 3.8f, 6.8f),
				PartPose.offsetAndRotation(0f, -9f, 0f, 0f, 0f, 0.25f));
		PartDefinition p_swept_spike_2 = p_red_hair.addOrReplaceChild("swept_spike_2", CubeListBuilder.create()
				.texOffs(102, 20).addBox(-1f, -3f, -3.4f, 2f, 3f, 6.8f),
				PartPose.offsetAndRotation(2.2f, -8.4f, 0f, 0f, 0f, 0.3f));
		PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create()
				.texOffs(123, 20).addBox(-4f, 0f, -2.1f, 8f, 3.8f, 4.2f),
				PartPose.offsetAndRotation(0f, 11f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(151, 20).addBox(-2f, -1f, -1.7f, 3f, 8.6f, 3.4f)
				.texOffs(167, 20).addBox(-2f, 7.5f, -1.75f, 3f, 0.8f, 3.5f)
				.texOffs(183, 20).addBox(-1.9f, 8.3f, -1.6f, 2.8f, 2.6f, 3.2f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(198, 20).addBox(-1f, -1f, -1.7f, 3f, 8.6f, 3.4f)
				.texOffs(214, 20).addBox(-1f, 7.5f, -1.75f, 3f, 0.8f, 3.5f)
				.texOffs(230, 20).addBox(-0.9f, 8.3f, -1.6f, 2.8f, 2.6f, 3.2f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_clipboard = p_left_arm.addOrReplaceChild("clipboard", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.2f, 9f, -1f, -0.9f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(2, 35).addBox(-1.65f, 0f, -1.5f, 3.3f, 9f, 3f)
				.texOffs(18, 35).addBox(-1.75f, 8.8f, -1.7f, 3.5f, 1.8f, 3.4f)
				.texOffs(35, 35).addBox(-1.75f, 9.7f, -2.7f, 3.5f, 1f, 4.4f)
				.texOffs(54, 35).addBox(-1.4f, 10.4f, 0.6f, 2.8f, 1.5f, 1f),
				PartPose.offsetAndRotation(-2f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(65, 35).addBox(-1.65f, 0f, -1.5f, 3.3f, 9f, 3f)
				.texOffs(81, 35).addBox(-1.75f, 8.8f, -1.7f, 3.5f, 1.8f, 3.4f)
				.texOffs(98, 35).addBox(-1.75f, 9.7f, -2.7f, 3.5f, 1f, 4.4f)
				.texOffs(117, 35).addBox(-1.4f, 10.4f, 0.6f, 2.8f, 1.5f, 1f),
				PartPose.offsetAndRotation(2f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	public static LayerDefinition miseryModel() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4.8f, 0f, -2.5f, 9.6f, 3.3f, 5f)
				.texOffs(35, 2).addBox(-3.8f, 3.3f, -2f, 7.6f, 5.7f, 4f)
				.texOffs(62, 2).addBox(-2.5f, 9f, -1.5f, 5f, 4.1f, 3f),
				PartPose.offsetAndRotation(0f, -2f, 0f, 0.08f, 0f, 0f));
		PartDefinition p_hood = p_body.addOrReplaceChild("hood", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(81, 2).addBox(-4.5f, -8f, -3.5f, 9f, 8f, 7f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_ghost_hair_spike_0 = p_head.addOrReplaceChild("ghost_hair_spike_0", CubeListBuilder.create()
				.texOffs(116, 2).addBox(-1f, -5f, 0f, 2f, 5f, 3f),
				PartPose.offsetAndRotation(-4f, -8f, -1.4f, 0f, 0f, -0.45f));
		PartDefinition p_ghost_hair_spike_1 = p_head.addOrReplaceChild("ghost_hair_spike_1", CubeListBuilder.create()
				.texOffs(129, 2).addBox(-1f, -3f, 0f, 2f, 3f, 3f),
				PartPose.offsetAndRotation(-1.8f, -8f, -1.5f, 0f, 0f, -0.35f));
		PartDefinition p_ghost_hair_spike_2 = p_head.addOrReplaceChild("ghost_hair_spike_2", CubeListBuilder.create()
				.texOffs(142, 2).addBox(-0.75f, -4f, 0f, 1.5f, 4f, 3f),
				PartPose.offsetAndRotation(3f, -8f, -1.5f, 0f, 0f, 0.3f));
		PartDefinition p_tail1 = p_body.addOrReplaceChild("tail1", CubeListBuilder.create()
				.texOffs(154, 2).addBox(-2.35f, 0f, -1.3f, 4.7f, 6.3f, 2.6f),
				PartPose.offsetAndRotation(0f, 13f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(172, 2).addBox(-3f, 0f, -1.3f, 3.2f, 6.3f, 2.6f),
				PartPose.offsetAndRotation(0f, 6f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(187, 2).addBox(-0.85f, 0f, -1.3f, 1.7f, 6.3f, 2.6f)
				.texOffs(199, 2).addBox(-0.5f, 5.3f, -1.3f, 4f, 1.5f, 2.6f)
				.texOffs(216, 2).addBox(2.2f, 3f, -1.3f, 1.4f, 3.5f, 2.6f),
				PartPose.offsetAndRotation(0f, 6f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(227, 2).addBox(-2.5f, -1.1f, -2.3f, 4f, 2.5f, 4.6f)
				.texOffs(2, 20).addBox(-2f, 1f, -1.9f, 3f, 8f, 3.8f)
				.texOffs(19, 20).addBox(-2.5f, 8.5f, -2.1f, 4f, 2.5f, 4.2f)
				.texOffs(39, 20).addBox(-2.5f, 10.8f, -2.2f, 1f, 2.1f, 1.4f)
				.texOffs(47, 20).addBox(-1.15f, 10.8f, -2.2f, 1f, 2.1f, 1.4f)
				.texOffs(55, 20).addBox(0.2f, 10.8f, -2.2f, 1f, 2.1f, 1.4f),
				PartPose.offsetAndRotation(-6f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(63, 20).addBox(-1.5f, -1.1f, -2.3f, 4f, 2.5f, 4.6f)
				.texOffs(84, 20).addBox(-1f, 1f, -1.9f, 3f, 8f, 3.8f)
				.texOffs(101, 20).addBox(-1.5f, 8.5f, -2.1f, 4f, 2.5f, 4.2f)
				.texOffs(121, 20).addBox(-1.5f, 10.8f, -2.2f, 1f, 2.1f, 1.4f)
				.texOffs(129, 20).addBox(-0.15f, 10.8f, -2.2f, 1f, 2.1f, 1.4f)
				.texOffs(137, 20).addBox(1.2f, 10.8f, -2.2f, 1f, 2.1f, 1.4f),
				PartPose.offsetAndRotation(6f, 0f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	public static LayerDefinition queenModel() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, 0f, -2.1f, 8f, 5.7f, 4.2f)
				.texOffs(30, 2).addBox(-2.7f, 5.6f, -1.5f, 5.4f, 3f, 3f)
				.texOffs(50, 2).addBox(-3.6f, 8.5f, -1.9f, 7.2f, 1.3f, 3.8f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(75, 2).addBox(-4f, -8f, -3.5f, 8f, 8f, 7f)
				.texOffs(108, 2).addBox(-3.45f, -5.35f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(118, 2).addBox(-3.45f, -4.15f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(128, 2).addBox(-3.45f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(133, 2).addBox(-0.6f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(138, 2).addBox(0.4f, -5.35f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(148, 2).addBox(0.4f, -4.15f, -3.75f, 3.1f, 0.25f, 0.3f)
				.texOffs(158, 2).addBox(0.4f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(163, 2).addBox(3.25f, -5.35f, -3.75f, 0.25f, 1.45f, 0.3f)
				.texOffs(168, 2).addBox(-0.4f, -4.85f, -3.8f, 0.8f, 0.25f, 0.35f)
				.texOffs(174, 2).addBox(-4.15f, -2.7f, -3.8f, 0.45f, 0.55f, 0.6f)
				.texOffs(180, 2).addBox(-4.3f, -1.9f, -3.75f, 0.75f, 1.8f, 0.5f)
				.texOffs(186, 2).addBox(-4.5f, -0.4f, -3.75f, 1.15f, 0.5f, 0.5f)
				.texOffs(193, 2).addBox(3.9f, -2.7f, -3.8f, 0.45f, 0.55f, 0.6f)
				.texOffs(199, 2).addBox(3.75f, -1.9f, -3.75f, 0.75f, 1.8f, 0.5f)
				.texOffs(205, 2).addBox(3.55f, -0.4f, -3.75f, 1.15f, 0.5f, 0.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_hair_back = p_head.addOrReplaceChild("hair_back", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, -6f, 4f, 0.12f, 0f, 0f));
		PartDefinition p_hair_tail = p_hair_back.addOrReplaceChild("hair_tail", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 10f, 0.5f, 0.15f, 0f, 0f));
		PartDefinition p_red_hair = p_head.addOrReplaceChild("red_hair", CubeListBuilder.create()
				.texOffs(212, 2).addBox(-4.3f, -9f, -3.8f, 8.6f, 2f, 7.6f)
				.texOffs(2, 20).addBox(-4.25f, -7f, 2.4f, 8.5f, 7f, 1.4f)
				.texOffs(25, 20).addBox(-4.2f, -7.8f, -3.95f, 8.4f, 1.5f, 0.7f)
				.texOffs(47, 20).addBox(-4.5f, -7f, -2.6f, 1f, 4.5f, 5.5f)
				.texOffs(63, 20).addBox(3.5f, -7f, -2.6f, 1f, 4.5f, 5.5f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_swept_spike_0 = p_red_hair.addOrReplaceChild("swept_spike_0", CubeListBuilder.create()
				.texOffs(79, 20).addBox(-1.5f, -4f, -3.4f, 3f, 4f, 6.8f),
				PartPose.offsetAndRotation(-3f, -8.8f, 0f, 0f, 0f, 0.35f));
		PartDefinition p_swept_spike_1 = p_red_hair.addOrReplaceChild("swept_spike_1", CubeListBuilder.create()
				.texOffs(102, 20).addBox(-1.5f, -3.8f, -3.4f, 3f, 3.8f, 6.8f),
				PartPose.offsetAndRotation(0f, -9f, 0f, 0f, 0f, 0.25f));
		PartDefinition p_swept_spike_2 = p_red_hair.addOrReplaceChild("swept_spike_2", CubeListBuilder.create()
				.texOffs(125, 20).addBox(-1f, -3f, -3.4f, 2f, 3f, 6.8f),
				PartPose.offsetAndRotation(2.2f, -8.4f, 0f, 0f, 0f, 0.3f));
		PartDefinition p_skirt1 = p_body.addOrReplaceChild("skirt1", CubeListBuilder.create()
				.texOffs(146, 20).addBox(-3.8f, -1.7f, -2f, 7.6f, 3.2f, 4f),
				PartPose.offsetAndRotation(0f, 11f, 0f, 0.05f, 0f, 0f));
		PartDefinition p_skirt2 = p_skirt1.addOrReplaceChild("skirt2", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 7f, 0f, 0.1f, 0f, 0f));
		PartDefinition p_skirt3 = p_skirt2.addOrReplaceChild("skirt3", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 6f, 0f, 0.15f, 0f, 0f));
		PartDefinition p_orbs = p_body.addOrReplaceChild("orbs", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_evil_leg = p_body.addOrReplaceChild("right_evil_leg", CubeListBuilder.create()
				.texOffs(173, 20).addBox(-1.6f, 0f, -1.5f, 3.2f, 3.2f, 3f)
				.texOffs(189, 20).addBox(-1.7f, 2.7f, -1.7f, 3.4f, 8.7f, 3.4f)
				.texOffs(206, 20).addBox(-1.8f, 10f, -2.7f, 3.6f, 1.6f, 4.5f)
				.texOffs(226, 20).addBox(-1.6f, 10.8f, 0.7f, 3.2f, 1.5f, 1f),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_evil_leg = p_body.addOrReplaceChild("left_evil_leg", CubeListBuilder.create()
				.texOffs(238, 20).addBox(-1.6f, 0f, -1.5f, 3.2f, 3.2f, 3f)
				.texOffs(2, 36).addBox(-1.7f, 2.7f, -1.7f, 3.4f, 8.7f, 3.4f)
				.texOffs(19, 36).addBox(-1.8f, 10f, -2.7f, 3.6f, 1.6f, 4.5f)
				.texOffs(39, 36).addBox(-1.6f, 10.8f, 0.7f, 3.2f, 1.5f, 1f),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(51, 36).addBox(-2f, -1f, -1.7f, 3f, 4.5f, 3.4f)
				.texOffs(67, 36).addBox(-2f, 3.4f, -1.65f, 3f, 7.4f, 3.3f)
				.texOffs(83, 36).addBox(-2.05f, 10.6f, -1.75f, 3.1f, 1.7f, 3.5f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(100, 36).addBox(-1f, -1f, -1.7f, 3f, 4.5f, 3.4f)
				.texOffs(116, 36).addBox(-1f, 3.4f, -1.65f, 3f, 7.4f, 3.3f)
				.texOffs(132, 36).addBox(-1.05f, 10.6f, -1.75f, 3.1f, 1.7f, 3.5f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}

	@Override
	public void setupAnim(DoloraEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
		phase = e.phase();
		float yaw = headYaw * Mth.DEG_TO_RAD, pitch = headPitch * Mth.DEG_TO_RAD;
		float swing = Mth.cos(limbAngle * 0.6662f) * Math.min(1f, limbDistance);
		float attack = Mth.sin(attackTime * Mth.PI);
		boolean draining = e.drainId() >= 0;
		if (phase == DoloraEntity.HUMAN) {
			ModelPart body = counselor.getChild("body"), head = body.getChild("head");
			head.yRot = yaw;
			head.xRot = pitch;
			head.zRot = Mth.sin(age * 0.05f) * 0.06f;       // a patronising little head tilt
			counselor.getChild("right_leg").xRot = swing * 1.1f;
			counselor.getChild("left_leg").xRot = -swing * 1.1f;
			ModelPart ra = counselor.getChild("right_arm"), la = counselor.getChild("left_arm");
			ra.xRot = -swing * 0.7f - attack * 1.6f;
			ra.zRot = 0.05f;
			la.xRot = -0.55f + Mth.sin(age * 0.06f) * 0.04f;  // clipboard held up to read from
			la.yRot = 0.3f;
			body.getChild("skirt").xRot = Math.abs(swing) * 0.08f;
		} else if (phase == DoloraEntity.WRAITH) {
			ModelPart body = misery.getChild("body");
			ModelPart head = body.getChild("head");
			head.yRot = yaw * 0.7f;
			head.xRot = pitch * 0.7f;
			body.getChild("hood").yRot = head.yRot;
			body.getChild("hood").xRot = head.xRot;
			body.y = -2f + Mth.sin(age * 0.08f) * 1.2f;
			ModelPart t1 = body.getChild("tail1"), t2 = t1.getChild("tail2"), t3 = t2.getChild("tail3");
			t1.xRot = 0.15f + Mth.sin(age * 0.12f) * 0.1f;
			t2.xRot = 0.15f + Mth.sin(age * 0.12f - 0.8f) * 0.14f;
			t3.xRot = 0.2f + Mth.sin(age * 0.12f - 1.6f) * 0.2f;
			t1.zRot = Mth.sin(age * 0.09f) * 0.08f;
			t2.zRot = Mth.sin(age * 0.09f - 0.8f) * 0.12f;
			ModelPart ra = misery.getChild("right_arm"), la = misery.getChild("left_arm");
			float reach = draining ? 1f : attack;
			ra.y = la.y = body.y + 2f;
			ra.xRot = -0.3f + Mth.sin(age * 0.1f) * 0.15f - reach * 1.2f;
			la.xRot = -0.3f + Mth.cos(age * 0.11f) * 0.15f - reach * 1.2f;
			ra.zRot = 0.25f + (draining ? Mth.sin(age * 0.6f) * 0.08f : 0f);
			la.zRot = -0.25f - (draining ? Mth.sin(age * 0.6f) * 0.08f : 0f);
		} else {
			ModelPart body = queen.getChild("body"), head = body.getChild("head");
			head.yRot = yaw;
			head.xRot = pitch;
			body.y = Mth.sin(age * 0.07f) * 1.0f;
			ModelPart hb = head.getChild("hair_back");
			hb.xRot = 0.15f + Mth.sin(age * 0.09f) * 0.06f - pitch * 0.5f;
			hb.getChild("hair_tail").xRot = 0.2f + Mth.sin(age * 0.09f - 1f) * 0.1f;
			ModelPart s1 = body.getChild("skirt1"), s2 = s1.getChild("skirt2"), s3 = s2.getChild("skirt3");
			s1.xRot = 0.05f + Mth.sin(age * 0.1f) * 0.05f;
			s2.xRot = 0.1f + Mth.sin(age * 0.1f - 0.8f) * 0.1f;
			s3.xRot = 0.15f + Mth.sin(age * 0.1f - 1.6f) * 0.15f;
			body.getChild("orbs").yRot = age * 0.09f;
			body.getChild("orbs").y = 4f + Mth.sin(age * 0.15f) * 0.8f;
			ModelPart ra = queen.getChild("right_arm"), la = queen.getChild("left_arm");
			float cast = draining ? 1f : attack;
			ra.y = la.y = 2f + body.y;
			ra.xRot = -0.2f - cast * 1.4f + Mth.sin(age * 0.07f) * 0.08f;
			la.xRot = -0.2f - cast * 1.4f + Mth.cos(age * 0.07f) * 0.08f;
			ra.zRot = 0.35f + cast * 0.3f;
			la.zRot = -0.35f - cast * 0.3f;
		}
	}

	@Override
	public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
		int color = com.phantompowers.compat.Col.argb(red, green, blue, alpha);
		(phase == DoloraEntity.HUMAN ? counselor : phase == DoloraEntity.WRAITH ? misery : queen).render(matrices, vertices, light, overlay, com.phantompowers.compat.Col.r(color), com.phantompowers.compat.Col.g(color), com.phantompowers.compat.Col.b(color), com.phantompowers.compat.Col.a(color));
	}
}
