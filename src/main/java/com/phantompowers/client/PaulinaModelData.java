package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model (from your updated jar). */
@SuppressWarnings("unused")
public final class PaulinaModelData {
	private PaulinaModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 2).addBox(-4.3f, -8.4f, -4.25f, 8.6f, 1.3f, 8.5f)
				.texOffs(75, 2).addBox(-4.3f, -7.6f, 2.7f, 8.6f, 12.5f, 1.8f)
				.texOffs(99, 2).addBox(-3.8f, 4.4f, 2.9f, 7.6f, 3.4f, 1.55f)
				.texOffs(121, 2).addBox(-2.9f, 7.5f, 3f, 5.8f, 2.1f, 1.35f)
				.texOffs(139, 2).addBox(-4.6f, -7.2f, -3.8f, 1.2f, 7.7f, 7f)
				.texOffs(159, 2).addBox(-2.7f, -6.8f, 4.4f, 0.4f, 13.1f, 0.2f)
				.texOffs(164, 2).addBox(3.4f, -7.2f, -3.8f, 1.2f, 7.7f, 7f)
				.texOffs(184, 2).addBox(2.3f, -6.8f, 4.4f, 0.4f, 13.1f, 0.2f)
				.texOffs(189, 2).addBox(-3.9f, -7.45f, -4.45f, 7.8f, 0.85f, 0.55f)
				.texOffs(209, 2).addBox(-3.5f, -6.8f, -4.58f, 6.5f, 0.18f, 0.2f)
				.texOffs(226, 2).addBox(-4.6f, -0.4f, 2.6f, 1.2f, 4.4f, 1.8f)
				.texOffs(235, 2).addBox(-3.85f, 4.1f, 3.4f, 1.1f, 3.3f, 1.35f)
				.texOffs(243, 2).addBox(3.4f, -0.4f, 2.6f, 1.2f, 4.4f, 1.8f)
				.texOffs(2, 21).addBox(2.75f, 4.1f, 3.4f, 1.1f, 3.3f, 1.35f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_pink_hair_clip = p_head.addOrReplaceChild("pink_hair_clip", CubeListBuilder.create()
				.texOffs(144, 52).addBox(-0.4f, -1.05f, -0.15f, 0.8f, 2.1f, 0.35f)
				.texOffs(150, 52).addBox(-0.2f, -0.7f, -0.3f, 0.35f, 1.35f, 0.2f),
				PartPose.offsetAndRotation(-2.85f, -7.1f, -4.55f, 0f, 0f, -0.55f));
		PartDefinition p_right_wavy_front_hair = p_head.addOrReplaceChild("right_wavy_front_hair", CubeListBuilder.create()
				.texOffs(155, 52).addBox(-0.68f, 0f, -0.25f, 1.36f, 3.1f, 1.3f)
				.texOffs(164, 52).addBox(-0.85f, 2.7f, -0.1f, 1.7f, 2.9f, 1.2f)
				.texOffs(173, 52).addBox(-0.65f, 5.1f, 0f, 1.3f, 2.6f, 1.1f)
				.texOffs(181, 52).addBox(-0.42f, 7.4f, 0.15f, 0.84f, 1.4f, 0.8f)
				.texOffs(188, 52).addBox(-0.4f, 0.45f, -0.4f, 0.25f, 2.1f, 0.2f)
				.texOffs(192, 52).addBox(0.35f, 3.1f, -0.25f, 0.2f, 1.7f, 0.2f),
				PartPose.offsetAndRotation(-2.9f, -0.1f, -2.65f, 0f, 0f, -0.04f));
		PartDefinition p_left_wavy_front_hair = p_head.addOrReplaceChild("left_wavy_front_hair", CubeListBuilder.create()
				.texOffs(196, 52).addBox(-0.68f, 0f, -0.25f, 1.36f, 3.1f, 1.3f)
				.texOffs(205, 52).addBox(-0.85f, 2.7f, -0.1f, 1.7f, 2.9f, 1.2f)
				.texOffs(214, 52).addBox(-0.65f, 5.1f, 0f, 1.3f, 2.6f, 1.1f)
				.texOffs(222, 52).addBox(-0.42f, 7.4f, 0.15f, 0.84f, 1.4f, 0.8f)
				.texOffs(229, 52).addBox(-0.4f, 0.45f, -0.4f, 0.25f, 2.1f, 0.2f)
				.texOffs(233, 52).addBox(0.35f, 3.1f, -0.25f, 0.2f, 1.7f, 0.2f),
				PartPose.offsetAndRotation(2.9f, -0.1f, -2.65f, 0f, 0f, 0.04f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(10, 21).addBox(-3.65f, 0f, -1.95f, 7.3f, 4.8f, 3.9f)
				.texOffs(36, 21).addBox(-3.35f, 4.7f, -1.85f, 6.7f, 2.5f, 3.7f)
				.texOffs(60, 21).addBox(-3.4f, 6.65f, -1.9f, 6.8f, 0.55f, 3.8f)
				.texOffs(85, 21).addBox(-3.35f, 7.2f, -1.75f, 6.7f, 3.9f, 3.5f)
				.texOffs(109, 21).addBox(-3.5f, 11.1f, -1.9f, 7f, 1f, 3.8f)
				.texOffs(134, 21).addBox(-3.28f, 0.2f, -2.06f, 0.26f, 3f, 0.18f)
				.texOffs(138, 21).addBox(3.02f, 0.2f, -2.06f, 0.26f, 3f, 0.18f)
				.texOffs(142, 21).addBox(-3.5f, 11.1f, -2f, 7f, 0.16f, 0.15f)
				.texOffs(160, 21).addBox(-0.15f, 11.3f, -2.1f, 0.3f, 0.3f, 0.15f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(164, 21).addBox(-2.1f, -2.1f, -1.6f, 3.2f, 2.6f, 3.2f)
				.texOffs(180, 21).addBox(-2.12f, 0.05f, -1.62f, 3.24f, 0.55f, 3.24f)
				.texOffs(196, 21).addBox(-2f, 0.6f, -1.5f, 3f, 8.9f, 3f)
				.texOffs(211, 21).addBox(-2.18f, 0.45f, -1.68f, 3.36f, 0.25f, 3.36f),
				PartPose.offsetAndRotation(-4.7f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(228, 21).addBox(-1.1f, -2.1f, -1.6f, 3.2f, 2.6f, 3.2f)
				.texOffs(2, 36).addBox(-1.12f, 0.05f, -1.62f, 3.24f, 0.55f, 3.24f)
				.texOffs(18, 36).addBox(-1f, 0.6f, -1.5f, 3f, 8.9f, 3f)
				.texOffs(33, 36).addBox(-1.18f, 0.45f, -1.68f, 3.36f, 0.25f, 3.36f),
				PartPose.offsetAndRotation(4.7f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(50, 36).addBox(-1.65f, -0.05f, -1.7f, 3.3f, 8.8f, 3.4f)
				.texOffs(67, 36).addBox(-1.65f, 6.8f, -1.8f, 3.3f, 0.5f, 0.2f)
				.texOffs(77, 36).addBox(-1.5f, 8.7f, -1.5f, 3f, 2.25f, 3f)
				.texOffs(92, 36).addBox(-1.75f, 10.9f, -2.3f, 3.5f, 0.9f, 4.1f)
				.texOffs(111, 36).addBox(-1.8f, 11.7f, -2.4f, 3.6f, 0.5f, 4.3f)
				.texOffs(130, 36).addBox(-1.4f, 11.05f, -2.5f, 2.8f, 0.65f, 0.35f)
				.texOffs(140, 36).addBox(-0.1f, 0.55f, -1.82f, 0.18f, 7.7f, 0.18f)
				.texOffs(144, 36).addBox(-1.25f, 0.8f, 1.68f, 2.5f, 1.8f, 0.18f)
				.texOffs(153, 36).addBox(-1.05f, 1f, 1.85f, 2.1f, 1.4f, 0.12f)
				.texOffs(161, 36).addBox(-1.72f, 8.25f, -1.77f, 3.44f, 0.5f, 3.54f)
				.texOffs(178, 36).addBox(-0.85f, 10.65f, -1.85f, 1.7f, 0.7f, 0.4f)
				.texOffs(186, 36).addBox(-1f, 10.7f, -2.02f, 2f, 0.12f, 0.18f)
				.texOffs(194, 36).addBox(-1f, 10.9f, -2.02f, 2f, 0.12f, 0.18f)
				.texOffs(202, 36).addBox(-1f, 11.1f, -2.02f, 2f, 0.12f, 0.18f)
				.texOffs(210, 36).addBox(-1.82f, 11f, -1.8f, 0.18f, 0.6f, 2.8f),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(219, 36).addBox(-1.65f, -0.05f, -1.7f, 3.3f, 8.8f, 3.4f)
				.texOffs(236, 36).addBox(-1.65f, 6.8f, -1.8f, 3.3f, 0.5f, 0.2f)
				.texOffs(2, 52).addBox(-1.5f, 8.7f, -1.5f, 3f, 2.25f, 3f)
				.texOffs(17, 52).addBox(-1.75f, 10.9f, -2.3f, 3.5f, 0.9f, 4.1f)
				.texOffs(36, 52).addBox(-1.8f, 11.7f, -2.4f, 3.6f, 0.5f, 4.3f)
				.texOffs(55, 52).addBox(-1.4f, 11.05f, -2.5f, 2.8f, 0.65f, 0.35f)
				.texOffs(65, 52).addBox(-1.6f, 0.55f, -1.82f, 0.18f, 7.7f, 0.18f)
				.texOffs(69, 52).addBox(-1.25f, 0.8f, 1.68f, 2.5f, 1.8f, 0.18f)
				.texOffs(78, 52).addBox(-1.05f, 1f, 1.85f, 2.1f, 1.4f, 0.12f)
				.texOffs(86, 52).addBox(-1.72f, 8.25f, -1.77f, 3.44f, 0.5f, 3.54f)
				.texOffs(103, 52).addBox(-0.85f, 10.65f, -1.85f, 1.7f, 0.7f, 0.4f)
				.texOffs(111, 52).addBox(-1f, 10.7f, -2.02f, 2f, 0.12f, 0.18f)
				.texOffs(119, 52).addBox(-1f, 10.9f, -2.02f, 2f, 0.12f, 0.18f)
				.texOffs(127, 52).addBox(-1f, 11.1f, -2.02f, 2f, 0.12f, 0.18f)
				.texOffs(135, 52).addBox(-1.82f, 11f, -1.8f, 0.18f, 0.6f, 2.8f),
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
