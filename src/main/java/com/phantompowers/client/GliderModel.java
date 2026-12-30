package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.GliderEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * Hover Glider: a sleek swept-back deck with a pointed nose, raised side rails,
 * two thruster pods with glowing nozzles, tail fins and twin nose cannons.
 */
public class GliderModel extends HierarchicalModel<GliderEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("hover_glider"), "main");
	private final ModelPart root;

	public GliderModel(ModelPart root) {
		super(RenderType::entityCutoutNoCull);
		this.root = root;
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition deck = r.addOrReplaceChild("deck", CubeListBuilder.create()
						// main deck plate
						.texOffs(0, 0).addBox(-6f, -1f, -10f, 12, 2, 20)
						// raised side rails
						.texOffs(0, 22).addBox(-7f, -2f, -8f, 1, 2, 16)
						.texOffs(0, 22).addBox(6f, -2f, -8f, 1, 2, 16)
						// grip strip down the middle
						.texOffs(34, 22).addBox(-2f, -1.5f, -7f, 4, 1, 14),
				PartPose.offset(0f, 22f, 0f));
		// pointed nose (stepped taper)
		deck.addOrReplaceChild("nose1", CubeListBuilder.create().texOffs(0, 40).addBox(-5f, -1f, -13f, 10, 2, 3), PartPose.ZERO);
		deck.addOrReplaceChild("nose2", CubeListBuilder.create().texOffs(26, 40).addBox(-3.5f, -1f, -15f, 7, 2, 2), PartPose.ZERO);
		deck.addOrReplaceChild("nose3", CubeListBuilder.create().texOffs(44, 40).addBox(-2f, -0.8f, -16.5f, 4, 1.6f, 1.5f), PartPose.ZERO);
		// twin nose cannons
		deck.addOrReplaceChild("cannons", CubeListBuilder.create()
				.texOffs(56, 0).addBox(-5.5f, 0.6f, -16f, 2, 2, 7)
				.texOffs(56, 0).addBox(3.5f, 0.6f, -16f, 2, 2, 7), PartPose.ZERO);
		// thruster pods under the back
		deck.addOrReplaceChild("thrusters", CubeListBuilder.create()
				.texOffs(0, 46).addBox(-7.5f, 1f, 2f, 4, 4, 9)
				.texOffs(0, 46).addBox(3.5f, 1f, 2f, 4, 4, 9), PartPose.ZERO);
		// glowing nozzles
		deck.addOrReplaceChild("nozzles", CubeListBuilder.create()
				.texOffs(28, 46).addBox(-7f, 1.5f, 11f, 3, 3, 1)
				.texOffs(28, 46).addBox(4f, 1.5f, 11f, 3, 3, 1), PartPose.ZERO);
		// tail fins
		deck.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(40, 46).addBox(-0.5f, -5f, 0f, 1, 5, 4),
				PartPose.offsetAndRotation(-5.5f, -1f, 7f, -0.35f, 0f, -0.25f));
		deck.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(40, 46).addBox(-0.5f, -5f, 0f, 1, 5, 4),
				PartPose.offsetAndRotation(5.5f, -1f, 7f, -0.35f, 0f, 0.25f));
		return LayerDefinition.create(data, 128, 64);
	}

	@Override
	public ModelPart root() {
		return root;
	}

	@Override
	public void setupAnim(GliderEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
	}
}
