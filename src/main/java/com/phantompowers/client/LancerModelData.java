package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model for Mr. Pemberton's townsperson (player-shaped). */
@SuppressWarnings("unused")
public final class LancerModelData {
	private LancerModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(2, 2).addBox(-4f, -8f, -4f, 8f, 8f, 8f)
				.texOffs(37, 2).addBox(-0.55f, -3.6f, -4.65f, 1.1f, 1.35f, 0.85f)
				.texOffs(44, 2).addBox(-1.35f, -0.95f, -4.35f, 2.7f, 1.1f, 0.45f)
				.texOffs(54, 2).addBox(-4.3f, -4.6f, -0.9f, 0.6f, 1.8f, 1.25f)
				.texOffs(61, 2).addBox(3.7f, -4.6f, -0.9f, 0.6f, 1.8f, 1.25f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_hat = r.addOrReplaceChild("hat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(68, 2).addBox(-4.35f, 0f, -2.3f, 8.7f, 11.6f, 4.6f)
				.texOffs(98, 2).addBox(-3.6f, 11.5f, -2.25f, 7.2f, 0.65f, 4.5f)
				.texOffs(125, 2).addBox(-0.25f, 0.9f, -2.4f, 0.5f, 10.5f, 0.2f)
				.texOffs(130, 2).addBox(-1.7f, -0.1f, -2.55f, 1.2f, 1.3f, 0.35f)
				.texOffs(137, 2).addBox(0.55f, -0.1f, -2.55f, 1.2f, 1.3f, 0.35f)
				.texOffs(144, 2).addBox(-0.65f, 0.7f, -2.75f, 1.3f, 1f, 0.45f)
				.texOffs(151, 2).addBox(-0.55f, 1.65f, -2.75f, 1.1f, 6.8f, 0.4f)
				.texOffs(157, 2).addBox(-0.65f, 8.3f, -2.75f, 1.3f, 0.8f, 0.4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(164, 2).addBox(-3f, -2f, -2f, 4f, 5.9f, 4f)
				.texOffs(183, 2).addBox(-3.15f, 3.3f, -2.15f, 4.3f, 1.1f, 4.3f)
				.texOffs(204, 2).addBox(-3f, 4.4f, -1.95f, 4f, 5.6f, 3.9f)
				.texOffs(223, 2).addBox(-2.35f, 8.7f, -2.05f, 1f, 0.8f, 0.15f),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(229, 2).addBox(-1f, -2f, -2f, 4f, 5.9f, 4f)
				.texOffs(2, 22).addBox(-1.15f, 3.3f, -2.15f, 4.3f, 1.1f, 4.3f)
				.texOffs(23, 22).addBox(-1f, 4.4f, -1.95f, 4f, 5.6f, 3.9f)
				.texOffs(42, 22).addBox(-0.35f, 8.7f, -2.05f, 1f, 0.8f, 0.15f),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(48, 22).addBox(-2f, 0f, -2f, 4f, 10.5f, 4f)
				.texOffs(67, 22).addBox(-2.1f, 10.5f, -2.65f, 4.2f, 1.5f, 4.8f)
				.texOffs(88, 22).addBox(-1.8f, 11f, -2.8f, 3.6f, 0.25f, 0.25f),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(99, 22).addBox(-2f, 0f, -2f, 4f, 10.5f, 4f)
				.texOffs(118, 22).addBox(-2.1f, 10.5f, -2.65f, 4.2f, 1.5f, 4.8f)
				.texOffs(139, 22).addBox(-1.8f, 11f, -2.8f, 3.6f, 0.25f, 0.25f),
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
