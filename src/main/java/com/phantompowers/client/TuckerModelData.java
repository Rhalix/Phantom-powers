package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model (from your updated jar). */
@SuppressWarnings("unused")
public final class TuckerModelData {
	private TuckerModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 2).addBox(-4.15f, -5f, -0.1f, 8.3f, 4.2f, 4.3f)
				.texOffs(66, 2).addBox(-3.4f, -8.85f, -3.4f, 6.8f, 0.35f, 6.8f)
				.texOffs(97, 2).addBox(-4.3f, -5.8f, 0.1f, 8.6f, 1.5f, 4.2f)
				.texOffs(126, 2).addBox(-2.8f, -5.4f, -4.35f, 1.75f, 0.4f, 0.35f)
				.texOffs(134, 2).addBox(1.05f, -5.4f, -4.35f, 1.75f, 0.4f, 0.35f)
				.texOffs(142, 2).addBox(-3.6f, -4.35f, -4.5f, 3.3f, 0.45f, 0.5f)
				.texOffs(153, 2).addBox(-3.55f, -2.45f, -4.5f, 3.2f, 0.4f, 0.5f)
				.texOffs(164, 2).addBox(-3.55f, -4.15f, -4.5f, 0.35f, 1.95f, 0.5f)
				.texOffs(169, 2).addBox(-0.7f, -4.15f, -4.5f, 0.35f, 1.95f, 0.5f)
				.texOffs(174, 2).addBox(-4.18f, -4.15f, -4.1f, 0.36f, 0.4f, 4.7f)
				.texOffs(188, 2).addBox(-4.3f, -3.9f, -0.8f, 0.6f, 1.65f, 1.4f)
				.texOffs(195, 2).addBox(0.3f, -4.35f, -4.5f, 3.3f, 0.45f, 0.5f)
				.texOffs(206, 2).addBox(0.35f, -2.45f, -4.5f, 3.2f, 0.4f, 0.5f)
				.texOffs(217, 2).addBox(0.35f, -4.15f, -4.5f, 0.35f, 1.95f, 0.5f)
				.texOffs(222, 2).addBox(3.2f, -4.15f, -4.5f, 0.35f, 1.95f, 0.5f)
				.texOffs(227, 2).addBox(3.82f, -4.15f, -4.1f, 0.36f, 0.4f, 4.7f)
				.texOffs(241, 2).addBox(3.7f, -3.9f, -0.8f, 0.6f, 1.65f, 1.4f)
				.texOffs(248, 2).addBox(-0.5f, -3.9f, -4.55f, 1f, 0.35f, 0.55f)
				.texOffs(2, 21).addBox(-0.5f, -3.4f, -4.5f, 1f, 1.05f, 0.6f)
				.texOffs(9, 21).addBox(-4.15f, -8.7f, -4.2f, 8.3f, 1.9f, 8.4f)
				.texOffs(46, 21).addBox(-4.25f, -6.85f, -4.15f, 8.5f, 1.5f, 8.3f)
				.texOffs(83, 21).addBox(-0.35f, -9.15f, -0.35f, 0.7f, 0.4f, 0.7f)
				.texOffs(89, 21).addBox(-2.3f, -8.77f, -3.4f, 0.2f, 0.18f, 6.8f)
				.texOffs(106, 21).addBox(-4.21f, -6.8f, -2f, 0.12f, 1.2f, 4.8f)
				.texOffs(119, 21).addBox(-3.65f, -4.4f, -4.75f, 3.4f, 0.25f, 0.25f)
				.texOffs(130, 21).addBox(-4.02f, -3.95f, -4.35f, 0.44f, 0.5f, 0.5f)
				.texOffs(135, 21).addBox(-3.88f, -3.85f, -4.64f, 0.16f, 0.18f, 0.12f)
				.texOffs(139, 21).addBox(-4.32f, -3.6f, -0.55f, 0.64f, 0.85f, 0.9f)
				.texOffs(146, 21).addBox(2.1f, -8.77f, -3.4f, 0.2f, 0.18f, 6.8f)
				.texOffs(163, 21).addBox(4.09f, -6.8f, -2f, 0.12f, 1.2f, 4.8f)
				.texOffs(176, 21).addBox(0.25f, -4.4f, -4.75f, 3.4f, 0.25f, 0.25f)
				.texOffs(187, 21).addBox(3.58f, -3.95f, -4.35f, 0.44f, 0.5f, 0.5f)
				.texOffs(192, 21).addBox(3.72f, -3.85f, -4.64f, 0.16f, 0.18f, 0.12f)
				.texOffs(196, 21).addBox(3.68f, -3.6f, -0.55f, 0.64f, 0.85f, 0.9f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_backward_cap_brim = p_head.addOrReplaceChild("backward_cap_brim", CubeListBuilder.create()
				.texOffs(135, 90).addBox(-4.3f, -0.25f, 0f, 8.6f, 0.65f, 2.9f)
				.texOffs(161, 90).addBox(-4.05f, -0.39f, 0.4f, 8.1f, 0.25f, 2.25f)
				.texOffs(185, 90).addBox(-3.8f, 0.35f, 0.35f, 7.6f, 0.18f, 2.2f),
				PartPose.offsetAndRotation(0f, -4.6f, 3.8f, 0.22f, 0f, 0f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(203, 21).addBox(-4.1f, 0f, -2.1f, 8.2f, 10.5f, 4.2f)
				.texOffs(2, 39).addBox(-4.2f, 10.1f, -2.2f, 8.4f, 0.55f, 4.4f)
				.texOffs(31, 39).addBox(-4.1f, 10.7f, -2.1f, 8.2f, 1.1f, 4.2f)
				.texOffs(59, 39).addBox(-0.6f, 10.75f, -2.35f, 1.2f, 0.7f, 0.3f)
				.texOffs(65, 39).addBox(-3.6f, 0.1f, 2.2f, 7.2f, 8.8f, 2.5f)
				.texOffs(88, 39).addBox(-2.6f, 3.3f, 4.6f, 5.2f, 4.2f, 0.65f)
				.texOffs(103, 39).addBox(-3.4f, 0.3f, 4.6f, 6.8f, 2.4f, 0.55f)
				.texOffs(121, 39).addBox(-1f, -0.65f, 3f, 2f, 0.55f, 0.9f)
				.texOffs(130, 39).addBox(-0.2f, 4f, 5.3f, 0.4f, 2.3f, 0.15f)
				.texOffs(135, 39).addBox(-1f, 3.85f, 5.3f, 2f, 0.4f, 0.15f)
				.texOffs(143, 39).addBox(-3.35f, -0.1f, -2.35f, 0.7f, 7.4f, 0.55f)
				.texOffs(149, 39).addBox(-3.3f, 5.5f, -2.65f, 0.6f, 0.85f, 0.25f)
				.texOffs(154, 39).addBox(2.65f, -0.1f, -2.35f, 0.7f, 7.4f, 0.55f)
				.texOffs(160, 39).addBox(2.7f, 5.5f, -2.65f, 0.6f, 0.85f, 0.25f)
				.texOffs(165, 39).addBox(-3.8f, 8.2f, 2.2f, 7.6f, 0.85f, 2.8f)
				.texOffs(189, 39).addBox(-3f, 0.15f, 4.95f, 6f, 1.7f, 0.5f)
				.texOffs(205, 39).addBox(-2.5f, 3.15f, 5.25f, 5f, 0.22f, 0.25f)
				.texOffs(219, 39).addBox(0.9f, 3.25f, 5.45f, 0.3f, 0.8f, 0.2f)
				.texOffs(223, 39).addBox(-4f, 3.5f, 2.7f, 0.8f, 3.7f, 2f)
				.texOffs(232, 39).addBox(-4.05f, 3.3f, 2.65f, 0.9f, 0.55f, 2.1f)
				.texOffs(2, 54).addBox(-3.35f, -0.32f, -2.4f, 0.7f, 0.5f, 5.7f)
				.texOffs(18, 54).addBox(-3.22f, 0.2f, -2.68f, 0.15f, 4.8f, 0.15f)
				.texOffs(22, 54).addBox(3.2f, 3.5f, 2.7f, 0.8f, 3.7f, 2f)
				.texOffs(31, 54).addBox(3.15f, 3.3f, 2.65f, 0.9f, 0.55f, 2.1f)
				.texOffs(40, 54).addBox(2.65f, -0.32f, -2.4f, 0.7f, 0.5f, 5.7f)
				.texOffs(56, 54).addBox(2.78f, 0.2f, -2.68f, 0.15f, 4.8f, 0.15f)
				.texOffs(60, 54).addBox(-1.6f, -0.2f, -2.3f, 1.3f, 0.55f, 0.4f)
				.texOffs(67, 54).addBox(0.3f, -0.2f, -2.3f, 1.3f, 0.55f, 0.4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(74, 54).addBox(-3f, -2f, -2f, 4f, 6f, 4f)
				.texOffs(93, 54).addBox(-3.1f, 3.5f, -2.1f, 4.2f, 1.25f, 4.2f)
				.texOffs(113, 54).addBox(-3f, 4.7f, -1.9f, 4f, 5.3f, 3.8f)
				.texOffs(132, 54).addBox(-2.45f, 8.3f, -2.02f, 1f, 0.65f, 0.2f)
				.texOffs(138, 54).addBox(-2.8f, 2.8f, -2.1f, 3.6f, 0.25f, 0.2f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(149, 54).addBox(-1f, -2f, -2f, 4f, 6f, 4f)
				.texOffs(168, 54).addBox(-1.1f, 3.5f, -2.1f, 4.2f, 1.25f, 4.2f)
				.texOffs(188, 54).addBox(-1f, 4.7f, -1.9f, 4f, 5.3f, 3.8f)
				.texOffs(207, 54).addBox(-0.45f, 8.3f, -2.02f, 1f, 0.65f, 0.2f)
				.texOffs(213, 54).addBox(-0.8f, 2.8f, -2.1f, 3.6f, 0.25f, 0.2f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(224, 54).addBox(-2f, -0.1f, -2f, 4f, 10.4f, 4f)
				.texOffs(243, 54).addBox(-2.18f, 3.5f, -1.25f, 0.35f, 3f, 2.5f)
				.texOffs(2, 72).addBox(-2.3f, 3.35f, -1.4f, 0.48f, 0.55f, 2.8f)
				.texOffs(12, 72).addBox(-1.85f, 6.8f, -2.15f, 3.7f, 0.3f, 0.25f)
				.texOffs(23, 72).addBox(-2.1f, 10.3f, -2.7f, 4.2f, 1.5f, 4.9f)
				.texOffs(45, 72).addBox(-2.15f, 11.7f, -2.8f, 4.3f, 0.5f, 5.1f)
				.texOffs(67, 72).addBox(-0.8f, 10.2f, -2.25f, 1.6f, 0.7f, 0.4f)
				.texOffs(74, 72).addBox(-1f, 10.65f, -2.92f, 2f, 0.12f, 0.18f)
				.texOffs(82, 72).addBox(-1f, 10.87f, -2.92f, 2f, 0.12f, 0.18f)
				.texOffs(90, 72).addBox(-1f, 11.09f, -2.92f, 2f, 0.12f, 0.18f)
				.texOffs(98, 72).addBox(-1.8f, 3.5f, -2.2f, 1.6f, 2.4f, 0.35f)
				.texOffs(105, 72).addBox(-1.65f, 3.85f, -2.5f, 1.3f, 1.8f, 0.2f)
				.texOffs(111, 72).addBox(-1.85f, 3.45f, -2.58f, 1.7f, 0.5f, 0.25f)
				.texOffs(118, 72).addBox(-1.2f, 3.6f, -2.85f, 0.25f, 0.22f, 0.12f)
				.texOffs(122, 72).addBox(-2.04f, 9.75f, -2.05f, 4.08f, 0.55f, 4.1f)
				.texOffs(142, 72).addBox(-1.9f, 10.5f, -2.92f, 3.8f, 0.8f, 0.5f)
				.texOffs(154, 72).addBox(-1.8f, 10.5f, 1.8f, 3.6f, 1.1f, 0.45f)
				.texOffs(166, 72).addBox(-1.95f, 11.62f, -3f, 3.9f, 0.35f, 0.2f),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(178, 72).addBox(-2f, -0.1f, -2f, 4f, 10.4f, 4f)
				.texOffs(197, 72).addBox(1.83f, 3.5f, -1.25f, 0.35f, 3f, 2.5f)
				.texOffs(206, 72).addBox(1.82f, 3.35f, -1.4f, 0.48f, 0.55f, 2.8f)
				.texOffs(216, 72).addBox(-1.85f, 6.8f, -2.15f, 3.7f, 0.3f, 0.25f)
				.texOffs(227, 72).addBox(-2.1f, 10.3f, -2.7f, 4.2f, 1.5f, 4.9f)
				.texOffs(2, 90).addBox(-2.15f, 11.7f, -2.8f, 4.3f, 0.5f, 5.1f)
				.texOffs(24, 90).addBox(-0.8f, 10.2f, -2.25f, 1.6f, 0.7f, 0.4f)
				.texOffs(31, 90).addBox(-1f, 10.65f, -2.92f, 2f, 0.12f, 0.18f)
				.texOffs(39, 90).addBox(-1f, 10.87f, -2.92f, 2f, 0.12f, 0.18f)
				.texOffs(47, 90).addBox(-1f, 11.09f, -2.92f, 2f, 0.12f, 0.18f)
				.texOffs(55, 90).addBox(0.25f, 3.5f, -2.2f, 1.6f, 2.4f, 0.35f)
				.texOffs(62, 90).addBox(0.4f, 3.85f, -2.5f, 1.3f, 1.8f, 0.2f)
				.texOffs(68, 90).addBox(0.2f, 3.45f, -2.58f, 1.7f, 0.5f, 0.25f)
				.texOffs(75, 90).addBox(0.85f, 3.6f, -2.85f, 0.25f, 0.22f, 0.12f)
				.texOffs(79, 90).addBox(-2.04f, 9.75f, -2.05f, 4.08f, 0.55f, 4.1f)
				.texOffs(99, 90).addBox(-1.9f, 10.5f, -2.92f, 3.8f, 0.8f, 0.5f)
				.texOffs(111, 90).addBox(-1.8f, 10.5f, 1.8f, 3.6f, 1.1f, 0.45f)
				.texOffs(123, 90).addBox(-1.95f, 11.62f, -3f, 3.9f, 0.35f, 0.2f),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_sleeve = r.addOrReplaceChild("right_sleeve", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_sleeve = r.addOrReplaceChild("left_sleeve", CubeListBuilder.create(),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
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
