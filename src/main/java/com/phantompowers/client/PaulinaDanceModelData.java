package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model (from your updated jar). */
@SuppressWarnings("unused")
public final class PaulinaDanceModelData {
	private PaulinaDanceModelData() {}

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
				.texOffs(229, 21).addBox(-0.4f, -1.05f, -0.15f, 0.8f, 2.1f, 0.35f)
				.texOffs(235, 21).addBox(-0.2f, -0.7f, -0.3f, 0.35f, 1.35f, 0.2f),
				PartPose.offsetAndRotation(-2.85f, -7.1f, -4.55f, 0f, 0f, -0.55f));
		PartDefinition p_right_wavy_front_hair = p_head.addOrReplaceChild("right_wavy_front_hair", CubeListBuilder.create()
				.texOffs(240, 21).addBox(-0.68f, 0f, -0.25f, 1.36f, 3.1f, 1.3f)
				.texOffs(2, 36).addBox(-0.85f, 2.7f, -0.1f, 1.7f, 2.9f, 1.2f)
				.texOffs(11, 36).addBox(-0.65f, 5.1f, 0f, 1.3f, 2.6f, 1.1f)
				.texOffs(19, 36).addBox(-0.42f, 7.4f, 0.15f, 0.84f, 1.4f, 0.8f)
				.texOffs(26, 36).addBox(-0.4f, 0.45f, -0.4f, 0.25f, 2.1f, 0.2f)
				.texOffs(30, 36).addBox(0.35f, 3.1f, -0.25f, 0.2f, 1.7f, 0.2f),
				PartPose.offsetAndRotation(-2.9f, -0.1f, -2.65f, 0f, 0f, -0.04f));
		PartDefinition p_left_wavy_front_hair = p_head.addOrReplaceChild("left_wavy_front_hair", CubeListBuilder.create()
				.texOffs(34, 36).addBox(-0.68f, 0f, -0.25f, 1.36f, 3.1f, 1.3f)
				.texOffs(43, 36).addBox(-0.85f, 2.7f, -0.1f, 1.7f, 2.9f, 1.2f)
				.texOffs(52, 36).addBox(-0.65f, 5.1f, 0f, 1.3f, 2.6f, 1.1f)
				.texOffs(60, 36).addBox(-0.42f, 7.4f, 0.15f, 0.84f, 1.4f, 0.8f)
				.texOffs(67, 36).addBox(-0.4f, 0.45f, -0.4f, 0.25f, 2.1f, 0.2f)
				.texOffs(71, 36).addBox(0.35f, 3.1f, -0.25f, 0.2f, 1.7f, 0.2f),
				PartPose.offsetAndRotation(2.9f, -0.1f, -2.65f, 0f, 0f, 0.04f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(10, 21).addBox(-3.55f, 1.15f, -1.95f, 7.1f, 6.6f, 3.9f)
				.texOffs(35, 21).addBox(-3.6f, 1f, -2f, 7.2f, 0.55f, 4f)
				.texOffs(61, 21).addBox(-3.65f, 7.25f, -2.1f, 7.3f, 0.7f, 4.2f)
				.texOffs(87, 21).addBox(-1f, 1f, -2.45f, 0.6f, 0.55f, 0.45f)
				.texOffs(93, 21).addBox(-1.75f, 0.65f, -2.45f, 0.6f, 0.55f, 0.45f)
				.texOffs(99, 21).addBox(-2.5f, 0.3f, -2.45f, 0.6f, 0.55f, 0.45f)
				.texOffs(105, 21).addBox(0.4f, 1f, -2.45f, 0.6f, 0.55f, 0.45f)
				.texOffs(111, 21).addBox(1.15f, 0.65f, -2.45f, 0.6f, 0.55f, 0.45f)
				.texOffs(117, 21).addBox(1.9f, 0.3f, -2.45f, 0.6f, 0.55f, 0.45f)
				.texOffs(123, 21).addBox(-0.5f, 1f, -2.65f, 1f, 1f, 0.6f)
				.texOffs(130, 21).addBox(-0.24f, 1.2f, -2.98f, 0.48f, 0.5f, 0.1f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_formal_gown = p_body.addOrReplaceChild("formal_gown", CubeListBuilder.create()
				.texOffs(75, 36).addBox(-3.9f, 0f, -2.4f, 7.8f, 1.06f, 4.8f)
				.texOffs(104, 36).addBox(-4.025f, 1f, -2.5f, 8.05f, 1.06f, 5f)
				.texOffs(134, 36).addBox(-4.15f, 2f, -2.6f, 8.3f, 1.06f, 5.2f)
				.texOffs(164, 36).addBox(-4.275f, 3f, -2.7f, 8.55f, 1.06f, 5.4f)
				.texOffs(195, 36).addBox(-4.4f, 4f, -2.8f, 8.8f, 1.06f, 5.6f)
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
				PartPose.offsetAndRotation(0f, 7.9f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_draped_skirt = p_body.addOrReplaceChild("right_draped_skirt", CubeListBuilder.create()
				.texOffs(164, 58).addBox(-1.1f, 0f, -0.2f, 2.2f, 13.8f, 0.45f)
				.texOffs(173, 58).addBox(0.75f, 0.5f, -0.3f, 0.3f, 12.3f, 0.2f),
				PartPose.offsetAndRotation(-2.45f, 8f, -2.9f, -0.12f, 0f, 0.12f));
		PartDefinition p_left_draped_skirt = p_body.addOrReplaceChild("left_draped_skirt", CubeListBuilder.create()
				.texOffs(177, 58).addBox(-1.1f, 0f, -0.2f, 2.2f, 13.8f, 0.45f)
				.texOffs(186, 58).addBox(-1.05f, 0.5f, -0.3f, 0.3f, 12.3f, 0.2f),
				PartPose.offsetAndRotation(2.45f, 8f, -2.9f, -0.12f, 0f, -0.12f));
		PartDefinition p_center_gown_fold = p_body.addOrReplaceChild("center_gown_fold", CubeListBuilder.create()
				.texOffs(190, 58).addBox(-0.5f, 0f, -0.1f, 1f, 15.5f, 0.3f),
				PartPose.offsetAndRotation(0f, 8.1f, -2.7f, -0.12f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(135, 21).addBox(-2f, -2f, -1.5f, 3f, 2.6f, 3f)
				.texOffs(150, 21).addBox(-2.05f, 0.6f, -1.55f, 3.1f, 8.9f, 3.1f)
				.texOffs(166, 21).addBox(-2.1f, 0.5f, -1.6f, 3.2f, 0.55f, 3.2f),
				PartPose.offsetAndRotation(-4.7f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(182, 21).addBox(-1f, -2f, -1.5f, 3f, 2.6f, 3f)
				.texOffs(197, 21).addBox(-1.05f, 0.6f, -1.55f, 3.1f, 8.9f, 3.1f)
				.texOffs(213, 21).addBox(-1.1f, 0.5f, -1.6f, 3.2f, 0.55f, 3.2f),
				PartPose.offsetAndRotation(4.7f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create(),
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
