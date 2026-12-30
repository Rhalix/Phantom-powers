package com.phantompowers.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Your model for the Collector when he's dazed (the small green ghost out of his armour). */
@SuppressWarnings("unused")
public final class CollectorGreenModelData {
	private CollectorGreenModelData() {}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(2, 128).addBox(-2.7f, 1f, -1.5f, 5.4f, 9.5f, 3f),
				PartPose.offsetAndRotation(0f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_coat = p_body.addOrReplaceChild("coat", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 11f, 0f, 0.08f, 0f, 0f));
		PartDefinition p_tail = p_coat.addOrReplaceChild("tail", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 6f, 0f, 0.15f, 0f, 0f));
		PartDefinition p_pack = p_body.addOrReplaceChild("pack", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_cannon = p_body.addOrReplaceChild("cannon", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(22, 128).addBox(-3f, -8f, -1.7f, 6f, 9.5f, 3.4f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_green_leg = p_body.addOrReplaceChild("right_green_leg", CubeListBuilder.create()
				.texOffs(124, 128).addBox(-0.55f, 0f, -0.55f, 1.1f, 10.7f, 1.1f)
				.texOffs(132, 128).addBox(-1.25f, 10f, -1.9f, 2.5f, 1.2f, 3f),
				PartPose.offsetAndRotation(-1.5f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_green_leg = p_body.addOrReplaceChild("left_green_leg", CubeListBuilder.create()
				.texOffs(146, 128).addBox(-0.55f, 0f, -0.55f, 1.1f, 10.7f, 1.1f)
				.texOffs(154, 128).addBox(-1.25f, 10f, -1.9f, 2.5f, 1.2f, 3f),
				PartPose.offsetAndRotation(1.5f, 10f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(44, 128).addBox(-0.8f, -1.5f, -0.65f, 1.3f, 11.5f, 1.3f)
				.texOffs(53, 128).addBox(-1.6f, 8.8f, -1f, 2.8f, 2.7f, 2f)
				.texOffs(66, 128).addBox(-1.4f, 11f, -1f, 0.55f, 1.7f, 0.8f)
				.texOffs(72, 128).addBox(-0.6f, 11f, -1f, 0.55f, 1.7f, 0.8f)
				.texOffs(78, 128).addBox(0.2f, 11f, -1f, 0.55f, 1.7f, 0.8f),
				PartPose.offsetAndRotation(-5f, 3f, 0f, 0f, 0f, 0f));
		PartDefinition p_staff = p_right_arm.addOrReplaceChild("staff", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1f, 10f, -0.5f, -0.25f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(84, 128).addBox(0f, -1.5f, -0.65f, 1.3f, 11.5f, 1.3f)
				.texOffs(93, 128).addBox(-0.8f, 8.8f, -1f, 2.8f, 2.7f, 2f)
				.texOffs(106, 128).addBox(-0.6f, 11f, -1f, 0.55f, 1.7f, 0.8f)
				.texOffs(112, 128).addBox(0.2f, 11f, -1f, 0.55f, 1.7f, 0.8f)
				.texOffs(118, 128).addBox(1f, 11f, -1f, 0.55f, 1.7f, 0.8f),
				PartPose.offsetAndRotation(5f, 3f, 0f, 0f, 0f, 0f));
		PartDefinition p_lantern = p_left_arm.addOrReplaceChild("lantern", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1f, 11f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 256, 256);
	}
}
