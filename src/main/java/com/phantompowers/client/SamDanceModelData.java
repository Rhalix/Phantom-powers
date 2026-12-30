package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model (from your updated jar). */
@SuppressWarnings("unused")
public final class SamDanceModelData {
	private SamDanceModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 2).addBox(-4.3f, -8.5f, -4.3f, 8.6f, 1.5f, 8.6f)
				.texOffs(75, 2).addBox(-4.25f, -7.5f, 2.6f, 8.5f, 8f, 1.9f)
				.texOffs(99, 2).addBox(-4.6f, -7.5f, -3.8f, 1.2f, 8f, 7f)
				.texOffs(119, 2).addBox(-4.68f, -4.3f, -3.6f, 1.36f, 0.75f, 6.5f)
				.texOffs(138, 2).addBox(-5.15f, -7.7f, -1.7f, 1.8f, 2.5f, 4.4f)
				.texOffs(154, 2).addBox(-5.2f, -5.9f, -1.8f, 1.9f, 0.45f, 4.6f)
				.texOffs(170, 2).addBox(-3.05f, -1.5f, 3.5f, 1.5f, 5.8f, 1.6f)
				.texOffs(180, 2).addBox(3.4f, -7.5f, -3.8f, 1.2f, 8f, 7f)
				.texOffs(200, 2).addBox(3.32f, -4.3f, -3.6f, 1.36f, 0.75f, 6.5f)
				.texOffs(219, 2).addBox(3.35f, -7.7f, -1.7f, 1.8f, 2.5f, 4.4f)
				.texOffs(235, 2).addBox(3.3f, -5.9f, -1.8f, 1.9f, 0.45f, 4.6f)
				.texOffs(2, 21).addBox(1.55f, -1.5f, 3.5f, 1.5f, 5.8f, 1.6f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_fringe = p_head.addOrReplaceChild("right_fringe", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.7f, -7f, -4.35f, 0f, 0f, -0.12f));
		PartDefinition p_left_fringe = p_head.addOrReplaceChild("left_fringe", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.7f, -7f, -4.35f, 0f, 0f, 0.12f));
		PartDefinition p_right_formal_fringe = p_head.addOrReplaceChild("right_formal_fringe", CubeListBuilder.create()
				.texOffs(232, 21).addBox(-2f, -0.5f, -0.2f, 4f, 1.7f, 0.6f),
				PartPose.offsetAndRotation(-1.7f, -7f, -4.35f, 0f, 0f, 0.22f));
		PartDefinition p_right_goth_spike_0 = p_head.addOrReplaceChild("right_goth_spike_0", CubeListBuilder.create()
				.texOffs(245, 21).addBox(-0.65f, -2.9f, -0.8f, 1.3f, 3.5f, 1.6f)
				.texOffs(2, 36).addBox(-0.4f, -2.6f, -0.95f, 0.7f, 0.7f, 0.2f),
				PartPose.offsetAndRotation(-2.2f, -7.7f, 1f, 0f, -0.3f, 0.45f));
		PartDefinition p_right_goth_spike_1 = p_head.addOrReplaceChild("right_goth_spike_1", CubeListBuilder.create()
				.texOffs(7, 36).addBox(-0.65f, -2.9f, -0.8f, 1.3f, 3.5f, 1.6f)
				.texOffs(16, 36).addBox(-0.4f, -2.6f, -0.95f, 0.7f, 0.7f, 0.2f),
				PartPose.offsetAndRotation(-3.1f, -7.45f, 0.2f, 0f, -0.3f, 0.63f));
		PartDefinition p_right_goth_spike_2 = p_head.addOrReplaceChild("right_goth_spike_2", CubeListBuilder.create()
				.texOffs(21, 36).addBox(-0.65f, -2.9f, -0.8f, 1.3f, 3.5f, 1.6f)
				.texOffs(30, 36).addBox(-0.4f, -2.6f, -0.95f, 0.7f, 0.7f, 0.2f),
				PartPose.offsetAndRotation(-4f, -7.2f, -0.6f, 0f, -0.3f, 0.81f));
		PartDefinition p_left_formal_fringe = p_head.addOrReplaceChild("left_formal_fringe", CubeListBuilder.create()
				.texOffs(35, 36).addBox(-2f, -0.5f, -0.2f, 4f, 1.7f, 0.6f),
				PartPose.offsetAndRotation(1.7f, -7f, -4.35f, 0f, 0f, -0.22f));
		PartDefinition p_left_goth_spike_0 = p_head.addOrReplaceChild("left_goth_spike_0", CubeListBuilder.create()
				.texOffs(48, 36).addBox(-0.65f, -2.9f, -0.8f, 1.3f, 3.5f, 1.6f)
				.texOffs(57, 36).addBox(-0.4f, -2.6f, -0.95f, 0.7f, 0.7f, 0.2f),
				PartPose.offsetAndRotation(2.2f, -7.7f, 1f, 0f, 0.3f, -0.45f));
		PartDefinition p_left_goth_spike_1 = p_head.addOrReplaceChild("left_goth_spike_1", CubeListBuilder.create()
				.texOffs(62, 36).addBox(-0.65f, -2.9f, -0.8f, 1.3f, 3.5f, 1.6f)
				.texOffs(71, 36).addBox(-0.4f, -2.6f, -0.95f, 0.7f, 0.7f, 0.2f),
				PartPose.offsetAndRotation(3.1f, -7.45f, 0.2f, 0f, 0.3f, -0.63f));
		PartDefinition p_left_goth_spike_2 = p_head.addOrReplaceChild("left_goth_spike_2", CubeListBuilder.create()
				.texOffs(76, 36).addBox(-0.65f, -2.9f, -0.8f, 1.3f, 3.5f, 1.6f)
				.texOffs(85, 36).addBox(-0.4f, -2.6f, -0.95f, 0.7f, 0.7f, 0.2f),
				PartPose.offsetAndRotation(4f, -7.2f, -0.6f, 0f, 0.3f, -0.81f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(12, 21).addBox(-3.5f, 0.1f, -2f, 7f, 7.6f, 4f)
				.texOffs(37, 21).addBox(-1.1f, 0.5f, -2.25f, 2.2f, 6.8f, 0.35f)
				.texOffs(46, 21).addBox(-3.65f, 7.1f, -2.1f, 7.3f, 0.8f, 4.2f)
				.texOffs(72, 21).addBox(-2f, 12.3f, -3.08f, 0.6f, 0.14f, 0.2f)
				.texOffs(77, 21).addBox(-1.77f, 12.08f, -3.08f, 0.14f, 0.58f, 0.2f)
				.texOffs(81, 21).addBox(1.5f, 15.4f, -3.39f, 0.6f, 0.14f, 0.2f)
				.texOffs(86, 21).addBox(1.73f, 15.18f, -3.39f, 0.14f, 0.58f, 0.2f)
				.texOffs(90, 21).addBox(-1.6f, 19.4f, -3.79f, 0.6f, 0.14f, 0.2f)
				.texOffs(95, 21).addBox(-1.37f, 19.18f, -3.79f, 0.14f, 0.58f, 0.2f)
				.texOffs(99, 21).addBox(1.7f, 21.6f, -4.01f, 0.6f, 0.14f, 0.2f)
				.texOffs(104, 21).addBox(1.93f, 21.38f, -4.01f, 0.14f, 0.58f, 0.2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_purple_gown = p_body.addOrReplaceChild("purple_gown", CubeListBuilder.create()
				.texOffs(90, 36).addBox(-3.9f, 0f, -2.4f, 7.8f, 1.06f, 4.8f)
				.texOffs(119, 36).addBox(-4.025f, 1f, -2.5f, 8.05f, 1.06f, 5f)
				.texOffs(149, 36).addBox(-4.15f, 2f, -2.6f, 8.3f, 1.06f, 5.2f)
				.texOffs(179, 36).addBox(-4.275f, 3f, -2.7f, 8.55f, 1.06f, 5.4f)
				.texOffs(210, 36).addBox(-4.4f, 4f, -2.8f, 8.8f, 1.06f, 5.6f)
				.texOffs(2, 46).addBox(-4.525f, 5f, -2.9f, 9.05f, 1.06f, 5.8f)
				.texOffs(35, 46).addBox(-4.65f, 6f, -3f, 9.3f, 1.06f, 6f)
				.texOffs(69, 46).addBox(-4.775f, 7f, -3.1f, 9.55f, 1.06f, 6.2f)
				.texOffs(104, 46).addBox(-4.9f, 8f, -3.2f, 9.8f, 1.06f, 6.4f)
				.texOffs(140, 46).addBox(-5.025f, 9f, -3.3f, 10.05f, 1.06f, 6.6f)
				.texOffs(177, 46).addBox(-5.15f, 10f, -3.4f, 10.3f, 1.06f, 6.8f)
				.texOffs(215, 46).addBox(-5.275f, 11f, -3.5f, 10.55f, 1.06f, 7f)
				.texOffs(2, 58).addBox(-5.4f, 12f, -3.6f, 10.8f, 1.06f, 7.2f)
				.texOffs(41, 58).addBox(-5.525f, 13f, -3.7f, 11.05f, 1.06f, 7.4f)
				.texOffs(81, 58).addBox(-5.65f, 14f, -3.8f, 11.3f, 1.06f, 7.6f)
				.texOffs(122, 58).addBox(-5.775f, 15f, -3.9f, 11.55f, 1.06f, 7.8f),
				PartPose.offsetAndRotation(0f, 7.8f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_gown_fold = p_body.addOrReplaceChild("right_gown_fold", CubeListBuilder.create()
				.texOffs(164, 58).addBox(-0.35f, 0f, -0.15f, 0.7f, 14.7f, 0.35f),
				PartPose.offsetAndRotation(-2.5f, 8.1f, -2.8f, -0.12f, 0f, 0.1f));
		PartDefinition p_left_gown_fold = p_body.addOrReplaceChild("left_gown_fold", CubeListBuilder.create()
				.texOffs(170, 58).addBox(-0.35f, 0f, -0.15f, 0.7f, 14.7f, 0.35f),
				PartPose.offsetAndRotation(2.5f, 8.1f, -2.8f, -0.12f, 0f, -0.1f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(108, 21).addBox(-2f, -2f, -1.5f, 3f, 4f, 3f)
				.texOffs(123, 21).addBox(-2.05f, 2f, -1.55f, 3.1f, 6.5f, 3.1f)
				.texOffs(139, 21).addBox(-2.1f, 7.6f, -1.6f, 3.2f, 0.6f, 3.2f)
				.texOffs(155, 21).addBox(-2f, 8.3f, -1.5f, 3f, 1.1f, 3f),
				PartPose.offsetAndRotation(-4.7f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(170, 21).addBox(-1f, -2f, -1.5f, 3f, 4f, 3f)
				.texOffs(185, 21).addBox(-1.05f, 2f, -1.55f, 3.1f, 6.5f, 3.1f)
				.texOffs(201, 21).addBox(-1.1f, 7.6f, -1.6f, 3.2f, 0.6f, 3.2f)
				.texOffs(217, 21).addBox(-1f, 8.3f, -1.5f, 3f, 1.1f, 3f),
				PartPose.offsetAndRotation(4.7f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_formal_handbag = p_left_arm.addOrReplaceChild("formal_handbag", CubeListBuilder.create()
				.texOffs(176, 58).addBox(-1.7f, 0.7f, -1f, 3.4f, 2.8f, 2f)
				.texOffs(190, 58).addBox(-1.8f, 1f, -0.7f, 0.4f, 2.2f, 1.4f)
				.texOffs(197, 58).addBox(-1.1f, -0.6f, -0.4f, 0.35f, 1.5f, 0.8f)
				.texOffs(203, 58).addBox(0.75f, -0.6f, -0.4f, 0.35f, 1.5f, 0.8f)
				.texOffs(209, 58).addBox(-1.1f, -0.65f, -0.4f, 2.2f, 0.4f, 0.8f)
				.texOffs(218, 58).addBox(-0.7f, 1.6f, -1.2f, 1.4f, 0.8f, 0.25f)
				.texOffs(225, 58).addBox(-0.66f, 1.3f, -1.3f, 0.32f, 0.55f, 0.25f)
				.texOffs(230, 58).addBox(-0.43f, 1.85f, -1.48f, 0.16f, 0.14f, 0.12f)
				.texOffs(234, 58).addBox(0.34f, 1.3f, -1.3f, 0.32f, 0.55f, 0.25f)
				.texOffs(239, 58).addBox(0.27f, 1.85f, -1.48f, 0.16f, 0.14f, 0.12f),
				PartPose.offsetAndRotation(1.8f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_sleeve = r.addOrReplaceChild("right_sleeve", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-5f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_sleeve = r.addOrReplaceChild("left_sleeve", CubeListBuilder.create(),
				PartPose.offsetAndRotation(5f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_pants = r.addOrReplaceChild("right_pants", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_pants = r.addOrReplaceChild("left_pants", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_jacket = r.addOrReplaceChild("jacket", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_ear = r.addOrReplaceChild("ear", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_cloak = r.addOrReplaceChild("cloak", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}
}
