package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model for Lena's townsperson (player-shaped, slim arms). */
@SuppressWarnings("unused")
public final class SamModelData {
	private SamModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 2).addBox(-4.3f, -8.3f, 1.8f, 8.6f, 8.5f, 2.6f)
				.texOffs(63, 2).addBox(-4.3f, -8.5f, -4.25f, 8.6f, 1.5f, 8.5f)
				.texOffs(101, 2).addBox(-4.65f, -7.5f, -3.9f, 1.3f, 8f, 7.9f)
				.texOffs(123, 2).addBox(-4.72f, -3.3f, -3.6f, 1.44f, 1.25f, 7.3f)
				.texOffs(144, 2).addBox(3.35f, -7.5f, -3.9f, 1.3f, 8f, 7.9f)
				.texOffs(166, 2).addBox(3.28f, -3.3f, -3.6f, 1.44f, 1.25f, 7.3f)
				.texOffs(187, 2).addBox(-4.35f, -4f, -4.3f, 1.1f, 4.6f, 0.7f)
				.texOffs(194, 2).addBox(3.25f, -3.7f, -4.3f, 1.1f, 4.3f, 0.7f)
				.texOffs(201, 2).addBox(-3.2f, -6.5f, -4.57f, 2.7f, 0.35f, 0.2f)
				.texOffs(210, 2).addBox(-1.3f, -9.2f, -0.6f, 2.6f, 1f, 2.6f)
				.texOffs(224, 2).addBox(-1.85f, -11.2f, -1.15f, 3.7f, 2f, 3.7f)
				.texOffs(242, 2).addBox(-1.8f, -11.25f, -1.2f, 1f, 0.35f, 3.7f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_fringe = p_head.addOrReplaceChild("right_fringe", CubeListBuilder.create()
				.texOffs(158, 38).addBox(-2f, -0.6f, -0.15f, 4f, 2.1f, 0.6f),
				PartPose.offsetAndRotation(-1.7f, -7f, -4.35f, 0f, 0f, -0.12f));
		PartDefinition p_left_fringe = p_head.addOrReplaceChild("left_fringe", CubeListBuilder.create()
				.texOffs(171, 38).addBox(-2f, -0.6f, -0.15f, 4f, 2.1f, 0.6f),
				PartPose.offsetAndRotation(1.7f, -7f, -4.35f, 0f, 0f, 0.12f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 21).addBox(-3.65f, 0f, -2f, 7.3f, 5.5f, 4f)
				.texOffs(28, 21).addBox(-3.3f, 5.4f, -1.9f, 6.6f, 3.3f, 3.8f)
				.texOffs(52, 21).addBox(-3.3f, 8.7f, -1.8f, 6.6f, 1.4f, 3.6f)
				.texOffs(76, 21).addBox(-4.3f, 10f, -2.4f, 8.6f, 4.5f, 4.8f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(106, 21).addBox(-2f, -2f, -1.5f, 3f, 10.5f, 3f)
				.texOffs(121, 21).addBox(-2.15f, 6.1f, -1.65f, 3.3f, 1.15f, 3.3f)
				.texOffs(138, 21).addBox(-2f, 8.4f, -1.55f, 3f, 1.2f, 3.1f),
				PartPose.offsetAndRotation(-5f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(154, 21).addBox(-1f, -2f, -1.5f, 3f, 10.5f, 3f)
				.texOffs(169, 21).addBox(-1.15f, 6.1f, -1.65f, 3.3f, 1.15f, 3.3f)
				.texOffs(186, 21).addBox(-1f, 8.4f, -1.55f, 3f, 1.2f, 3.1f),
				PartPose.offsetAndRotation(5f, 2.5f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(202, 21).addBox(-1.65f, 1f, -1.65f, 3.3f, 5f, 3.3f)
				.texOffs(219, 21).addBox(-1.8f, 5.7f, -1.8f, 3.6f, 5.7f, 3.6f)
				.texOffs(237, 21).addBox(-0.85f, 6f, -1.95f, 0.65f, 4.3f, 0.25f)
				.texOffs(2, 38).addBox(-1.9f, 10.5f, -2.9f, 3.8f, 1.5f, 4.8f)
				.texOffs(23, 38).addBox(-1.15f, 6.2f, -2.1f, 2.3f, 0.4f, 0.3f)
				.texOffs(32, 38).addBox(-0.75f, 6.25f, -2.3f, 1.5f, 0.2f, 0.2f)
				.texOffs(39, 38).addBox(-1.95f, 11.65f, -2.95f, 3.9f, 0.6f, 4.9f),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(60, 38).addBox(-1.65f, 1f, -1.65f, 3.3f, 5f, 3.3f)
				.texOffs(77, 38).addBox(-1.8f, 5.7f, -1.8f, 3.6f, 5.7f, 3.6f)
				.texOffs(95, 38).addBox(-0.85f, 6f, -1.95f, 0.65f, 4.3f, 0.25f)
				.texOffs(100, 38).addBox(-1.9f, 10.5f, -2.9f, 3.8f, 1.5f, 4.8f)
				.texOffs(121, 38).addBox(-1.15f, 6.2f, -2.1f, 2.3f, 0.4f, 0.3f)
				.texOffs(130, 38).addBox(-0.75f, 6.25f, -2.3f, 1.5f, 0.2f, 0.2f)
				.texOffs(137, 38).addBox(-1.95f, 11.65f, -2.95f, 3.9f, 0.6f, 4.9f),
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
