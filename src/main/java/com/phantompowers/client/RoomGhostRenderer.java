package com.phantompowers.client;

import com.phantompowers.PhantomMod;
import com.phantompowers.entity.RoomGhostEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Each room's ghost gets its own look. */
public class RoomGhostRenderer extends MobRenderer<RoomGhostEntity, GhostModel<RoomGhostEntity>> {
	private static final ResourceLocation[] TEXTURES = new ResourceLocation[RoomGhostEntity.NAMES.length];

	static {
		for (int i = 0; i < TEXTURES.length; i++) TEXTURES[i] = PhantomMod.id("textures/entity/room_ghost_" + i + ".png");
	}

	public RoomGhostRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new GhostModel<>(ctx.bakeLayer(GhostModel.LAYER)), 0.0f);
	}

	@Override
	public ResourceLocation getTextureLocation(RoomGhostEntity e) {
		return TEXTURES[e.getVariant()];
	}

	@Override
	protected int getBlockLightLevel(RoomGhostEntity e, BlockPos pos) {
		return 15;
	}
}
