package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.ModItems;
import com.phantompowers.PhantomMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * The suit and tie in 3D: a tie with a knot that sticks out from the shirt, raised satin lapels, shirt collar
 * points, a pocket square and buttons, drawn on top of the flat suit texture.
 */
public class DanceSuitFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/dance_suit_bits.png");
	private static ModelPart bits;

	public DanceSuitFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx) {
		super(ctx);
	}

	/** Texture areas: red (0,0) tie, black satin (16,0) lapels, white (0,16) shirt, gold (16,16) buttons. */
	private static ModelPart bits() {
		if (bits != null) return bits;
		MeshDefinition data = new MeshDefinition();
		PartDefinition root = data.getRoot();
		float front = -3.05f;   // just in front of the jacket
		// the tie: knot, then the blade getting a little wider toward the tip
		root.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(0, 0).addBox(-0.8f, 0.4f, front - 0.9f, 1.6f, 1.3f, 0.9f), PartPose.ZERO);
		root.addOrReplaceChild("tie_top", CubeListBuilder.create().texOffs(0, 0).addBox(-0.6f, 1.6f, front - 0.6f, 1.2f, 3.2f, 0.5f), PartPose.ZERO);
		root.addOrReplaceChild("tie_low", CubeListBuilder.create().texOffs(0, 0).addBox(-0.8f, 4.6f, front - 0.6f, 1.6f, 2.6f, 0.5f), PartPose.ZERO);
		// shirt collar points either side of the knot
		root.addOrReplaceChild("collar_l", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5f, -0.4f, -0.3f, 1.0f, 1.4f, 0.4f),
				PartPose.offsetAndRotation(-1.3f, 0.6f, front - 0.25f, 0f, 0f, -0.6f));
		root.addOrReplaceChild("collar_r", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5f, -0.4f, -0.3f, 1.0f, 1.4f, 0.4f),
				PartPose.offsetAndRotation(1.3f, 0.6f, front - 0.25f, 0f, 0f, 0.6f));
		// raised satin lapels following the V of the jacket
		root.addOrReplaceChild("lapel_l", CubeListBuilder.create().texOffs(16, 0).addBox(-0.6f, 0f, -0.35f, 1.2f, 5.6f, 0.35f),
				PartPose.offsetAndRotation(-2.2f, 0.3f, front, 0f, 0f, -0.36f));
		root.addOrReplaceChild("lapel_r", CubeListBuilder.create().texOffs(16, 0).addBox(-0.6f, 0f, -0.35f, 1.2f, 5.6f, 0.35f),
				PartPose.offsetAndRotation(2.2f, 0.3f, front, 0f, 0f, 0.36f));
		// pocket square peeking out of the breast pocket
		root.addOrReplaceChild("pocket", CubeListBuilder.create().texOffs(0, 16).addBox(1.6f, 2.0f, front - 0.3f, 1.4f, 0.9f, 0.3f), PartPose.ZERO);
		root.addOrReplaceChild("pocket_tip", CubeListBuilder.create().texOffs(0, 0).addBox(2.0f, 1.6f, front - 0.25f, 0.6f, 0.5f, 0.25f), PartPose.ZERO);
		// buttons
		root.addOrReplaceChild("button1", CubeListBuilder.create().texOffs(16, 16).addBox(-0.35f, 8.4f, front - 0.25f, 0.7f, 0.7f, 0.25f), PartPose.ZERO);
		root.addOrReplaceChild("button2", CubeListBuilder.create().texOffs(16, 16).addBox(-0.35f, 9.9f, front - 0.25f, 0.7f, 0.7f, 0.25f), PartPose.ZERO);
		bits = LayerDefinition.create(data, 32, 32).bakeRoot();
		return bits;
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (player.isInvisible() || !player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.DANCE_JACKET)) return;
		matrices.pushPose();
		getParentModel().body.translateAndRotate(matrices);
		bits().render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
		matrices.popPose();
	}
}
