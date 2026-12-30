package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.entity.GhostCloneEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * A ghost clone looks just like its owner in ghost form (their own skin with the ghost hair and eyes, wearing
 * their chosen suit), a little see-through. It throws its head forward and arms out when it wails.
 */
public class GhostCloneRenderer extends LivingEntityRenderer<GhostCloneEntity, PlayerModel<GhostCloneEntity>> {
	private final PlayerModel<GhostCloneEntity> suit;

	public GhostCloneRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.3f);
		this.suit = new PlayerModel<>(ctx.bakeLayer(GhostSuitFeature.WIDE), false);
		this.addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, GhostCloneEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				getParentModel().copyPropertiesTo(suit);
				suit.setAllVisible(true);
				suit.head.visible = suit.hat.visible = suit.jacket.visible = false;
				suit.leftSleeve.visible = suit.rightSleeve.visible = suit.leftPants.visible = suit.rightPants.visible = false;
				SuitTextures.Set tex = SuitTextures.get(SuitTextures.colorsOf(e.owner().orElse(null)));
				suit.renderToBuffer(matrices, consumers.getBuffer(RenderType.entityTranslucent(tex.suit())), light,
						OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(0xC8FFFFFF), com.phantompowers.compat.Col.g(0xC8FFFFFF), com.phantompowers.compat.Col.b(0xC8FFFFFF), com.phantompowers.compat.Col.a(0xC8FFFFFF));
				ResourceLocation glow = tex.glow();
				if (glow != null) suit.renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(glow)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
				ResourceLocation eyes = GhostSkins.eyes(ownerSkin(e));
				if (eyes != null) getParentModel().head.render(matrices, consumers.getBuffer(RenderType.eyes(eyes)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	private static ResourceLocation ownerSkin(GhostCloneEntity e) {
		UUID id = e.owner().orElse(null);
		Minecraft mc = Minecraft.getInstance();
		if (id != null && mc.getConnection() != null) {
			PlayerInfo entry = mc.getConnection().getPlayerInfo(id);
			if (entry != null) return entry.getSkinLocation();
		}
		return id != null ? DefaultPlayerSkin.getDefaultSkin(id) : DefaultPlayerSkin.getDefaultSkin();
	}

	@Override
	public ResourceLocation getTextureLocation(GhostCloneEntity e) {
		ResourceLocation own = ownerSkin(e);
		ResourceLocation ghost = GhostSkins.skin(own);
		return ghost != null ? ghost : own;
	}

	@Override
	protected RenderType getRenderType(GhostCloneEntity e, boolean showBody, boolean translucent, boolean showOutline) {
		return RenderType.entityTranslucent(getTextureLocation(e));
	}

	@Override
	protected void setupRotations(GhostCloneEntity e, PoseStack matrices, float animationProgress, float bodyYaw, float tickDelta) {
		super.setupRotations(e, matrices, animationProgress, bodyYaw, tickDelta);
		matrices.translate(0, Mth.sin((e.tickCount + tickDelta) * 0.1f + e.getId()) * 0.06f, 0);
	}

	@Override
	protected boolean shouldShowName(GhostCloneEntity e) {
		return false;
	}
}
