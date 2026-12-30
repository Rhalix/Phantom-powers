package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.GhostYetiEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Renderer for the walking Ghost Zone creatures: ghosts are see-through and self-lit, yetis are solid; all get a glow layer. */
public class WalkerRenderer<T extends AbstractGhostEntity> extends MobRenderer<T, WalkerModel<T>> {
	private final ResourceLocation texture, glow;
	private final float scale;
	private final boolean ghostly;

	public WalkerRenderer(EntityRendererProvider.Context ctx, WalkerModel.Kind kind, String name, float scale, float shadow) {
		super(ctx, new WalkerModel<>(ctx.bakeLayer(layer(kind)), kind, kind != WalkerModel.Kind.YETI), shadow);
		this.texture = PhantomMod.id("textures/entity/" + name + ".png");
		this.glow = PhantomMod.id("textures/entity/" + name + "_glow.png");
		this.scale = scale;
		this.ghostly = kind != WalkerModel.Kind.YETI;
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, T e, float limbAngle, float limbDistance,
					float tickDelta, float age, float headYaw, float headPitch) {
				if (e.isInvisible()) return;
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(glow)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	private static net.minecraft.client.model.geom.ModelLayerLocation layer(WalkerModel.Kind k) {
		return switch (k) {
			case GHOUL -> WalkerModel.GHOUL;
			case KNIGHT -> WalkerModel.KNIGHT;
			case SOUL -> WalkerModel.SOUL;
			case YETI -> WalkerModel.YETI;
		};
	}

	@Override
	public void render(T e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	protected int getBlockLightLevel(T e, BlockPos pos) {
		return ghostly ? 12 : super.getBlockLightLevel(e, pos);
	}

	@Override
	protected void scale(T e, PoseStack matrices, float amount) {
		float s = scale;
		if (e instanceof GhostYetiEntity y && y.isFeral()) s *= 1.08f;
		matrices.scale(s, s, s);
	}

	@Override
	protected RenderType getRenderType(T e, boolean showBody, boolean translucent, boolean showOutline) {
		if (ghostly && showBody) return RenderType.entityTranslucent(getTextureLocation(e));
		return super.getRenderType(e, showBody, translucent, showOutline);
	}

	@Override
	public ResourceLocation getTextureLocation(T e) {
		return texture;
	}
}
