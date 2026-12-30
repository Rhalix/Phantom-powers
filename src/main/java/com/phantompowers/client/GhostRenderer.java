package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.entity.AbstractGhostEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Draws ghosts see-through and glowing. */
public class GhostRenderer<T extends AbstractGhostEntity> extends MobRenderer<T, GhostModel<T>> {
	private final ResourceLocation texture;
	private final float scale;

	public GhostRenderer(EntityRendererProvider.Context ctx, ResourceLocation texture, float scale) {
		super(ctx, new GhostModel<>(ctx.bakeLayer(GhostModel.LAYER)), 0.0f);
		this.texture = texture;
		this.scale = scale;
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return texture;
	}

	@Override
	protected void scale(T entity, PoseStack matrices, float amount) {
		matrices.scale(scale, scale, scale);
	}

	@Override
	protected int getBlockLightLevel(T entity, BlockPos pos) {
		return 15;
	}
}
