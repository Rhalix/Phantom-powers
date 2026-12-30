package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.ModItems;
import com.phantompowers.PhantomMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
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
 * The Ghost Hunter Suit before it's deployed: a compact armored pack on your back with
 * twin side canisters, a glowing core and an antenna. It vanishes when the suit wraps around you.
 */
public class BackpackFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("suit_pack"), "main");
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/suit_pack.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/suit_pack_glow.png");
	private final ModelPart pack;

	public BackpackFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx, ModelPart pack) {
		super(ctx);
		this.pack = pack;
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		r.addOrReplaceChild("pack", CubeListBuilder.create()
				// main shell
				.texOffs(0, 0).addBox(-4f, 0.5f, 2f, 8, 10, 4)
				// top flap
				.texOffs(24, 0).addBox(-4.5f, -0.5f, 1.5f, 9, 2, 5)
				// side canisters
				.texOffs(0, 14).addBox(-6f, 2f, 2.5f, 2, 7, 3)
				.texOffs(0, 14).mirror().addBox(4f, 2f, 2.5f, 2, 7, 3)
				// glowing core window
				.texOffs(10, 14).addBox(-1.5f, 3f, 6f, 3, 4, 0.5f)
				// bottom thruster
				.texOffs(20, 14).addBox(-2.5f, 10.5f, 2.5f, 5, 1.5f, 3)
				// antenna
				.texOffs(36, 14).addBox(2.5f, -4.5f, 3.5f, 0.5f, 4, 0.5f),
				PartPose.ZERO);
		return LayerDefinition.create(data, 64, 32);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (!player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.HUNTER_SUIT)) return;
		if (GhostFlags.CLIENT_SUITED.contains(player.getUUID()) || GhostFlags.CLIENT_GHOSTS.contains(player.getUUID())) return;
		if (player.isInvisible()) return;
		matrices.pushPose();
		getParentModel().body.translateAndRotate(matrices);
		ModelPart p = pack.getChild("pack");
		int paint = com.phantompowers.HunterPaint.paint(player.getItemBySlot(EquipmentSlot.CHEST));
		ResourceLocation tex = paint >= 0 ? PaintTextures.painted(TEXTURE, paint) : TEXTURE;
		p.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(tex)), light, OverlayTexture.NO_OVERLAY);
		p.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY);
		matrices.popPose();
	}
}
