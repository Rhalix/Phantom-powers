package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.ChefGhoulashEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Chef Ghoulash in stage one, or the hulking Meat Monster (a whole different body) in stage two. */
public class ChefRenderer extends MobRenderer<ChefGhoulashEntity, HierarchicalModel<ChefGhoulashEntity>> {
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/chef_ghoulash.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/chef_ghoulash_glow.png");
	private static final ResourceLocation MEAT = PhantomMod.id("textures/entity/meat_monster.png");
	private static final ResourceLocation MEAT_GLOW = PhantomMod.id("textures/entity/meat_monster_glow.png");
	private final ChefModel chef;
	private final ChefMeatModel meat;

	public ChefRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new ChefModel(ctx.bakeLayer(ChefModel.LAYER)), 0.6f);
		this.chef = (ChefModel) this.model;
		this.meat = new ChefMeatModel(ctx.bakeLayer(ChefMeatModel.LAYER));
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, ChefGhoulashEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(e.meat() ? MEAT_GLOW : GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	@Override
	public void render(ChefGhoulashEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		this.model = e.meat() ? meat : chef;
		this.shadowRadius = e.meat() ? 1.2f : 0.6f;
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(ChefGhoulashEntity e) {
		return e.meat() ? MEAT : TEXTURE;
	}

	@Override
	protected void scale(ChefGhoulashEntity e, PoseStack matrices, float amount) {
		float s = e.meat() ? 1.1f : 1.0f;
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(ChefGhoulashEntity e, BlockPos pos) {
		return 15;
	}
}
