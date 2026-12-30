package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model for Paige's townsperson (player-shaped, slim arms). */
@SuppressWarnings("unused")
public final class PrincessModelData {
	private PrincessModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 2).addBox(-4.3f, -8.5f, -4.3f, 8.6f, 1.5f, 8.6f)
				.texOffs(75, 2).addBox(-4.25f, -7.8f, 2.5f, 8.5f, 8.3f, 1.9f)
				.texOffs(99, 2).addBox(-4.6f, -7.4f, -3.7f, 1.2f, 7.8f, 6.4f)
				.texOffs(118, 2).addBox(3.4f, -7.4f, -3.7f, 1.2f, 7.8f, 6.4f)
				.texOffs(137, 2).addBox(-4.45f, -7.5f, -4.45f, 8.9f, 0.85f, 8.9f)
				.texOffs(176, 2).addBox(-3.5f, -9.4f, -3.4f, 7f, 1f, 6.8f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_braid = p_head.addOrReplaceChild("braid", CubeListBuilder.create()
				.texOffs(164, 21).addBox(-1.6f, 0f, 0f, 2.8f, 1.65f, 1.6f)
				.texOffs(176, 21).addBox(-1.09f, 1.25f, 0f, 2.58f, 1.65f, 1.6f)
				.texOffs(188, 21).addBox(-1.38f, 2.5f, 0f, 2.36f, 1.65f, 1.6f)
				.texOffs(199, 21).addBox(-0.87f, 3.75f, 0f, 2.14f, 1.65f, 1.6f)
				.texOffs(210, 21).addBox(-1.16f, 5f, 0f, 1.92f, 1.65f, 1.6f)
				.texOffs(221, 21).addBox(-0.65f, 6.25f, 0f, 1.7f, 1.65f, 1.6f)
				.texOffs(231, 21).addBox(-0.94f, 7.5f, 0f, 1.48f, 1.65f, 1.6f)
				.texOffs(241, 21).addBox(-0.65f, 8.3f, -0.1f, 1.3f, 0.55f, 1.8f)
				.texOffs(2, 37).addBox(-0.6f, 8.7f, 0.1f, 1.2f, 1.3f, 1.3f),
				PartPose.offsetAndRotation(0f, -2.5f, 4.15f, 0f, 0f, 0f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(207, 2).addBox(-3.8f, 0f, -2.1f, 7.6f, 9.8f, 4.2f)
				.texOffs(2, 21).addBox(-3.9f, 9f, -2.2f, 7.8f, 1f, 4.4f)
				.texOffs(30, 21).addBox(-2.5f, 0.1f, -2.35f, 5f, 1f, 0.35f)
				.texOffs(44, 21).addBox(-2.35f, 1.1f, -2.5f, 0.7f, 1.6f, 0.4f)
				.texOffs(50, 21).addBox(1.65f, 1.1f, -2.5f, 0.7f, 1.6f, 0.4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_gown = p_body.addOrReplaceChild("gown", CubeListBuilder.create()
				.texOffs(10, 37).addBox(-4f, 0f, -2.5f, 8f, 3f, 5f)
				.texOffs(39, 37).addBox(-4.65f, 3f, -3f, 9.3f, 3f, 6f)
				.texOffs(73, 37).addBox(-5.3f, 6f, -3.5f, 10.6f, 3f, 7f)
				.texOffs(112, 37).addBox(-6f, 9f, -4f, 12f, 3f, 8f)
				.texOffs(155, 37).addBox(-6.5f, 11f, -4.4f, 13f, 1f, 8.8f),
				PartPose.offsetAndRotation(0f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(56, 21).addBox(-2.4f, -2f, -1.7f, 3.3f, 8.7f, 3.4f)
				.texOffs(73, 21).addBox(-2.8f, 6f, -2f, 4.1f, 1.8f, 4f)
				.texOffs(93, 21).addBox(-2.4f, 7.7f, -1.7f, 3.3f, 1.7f, 3.4f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(110, 21).addBox(-0.9f, -2f, -1.7f, 3.3f, 8.7f, 3.4f)
				.texOffs(127, 21).addBox(-1.3f, 6f, -2f, 4.1f, 1.8f, 4f)
				.texOffs(147, 21).addBox(-0.9f, 7.7f, -1.7f, 3.3f, 1.7f, 3.4f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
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
