package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.GhostFlags;
import com.phantompowers.PhantomMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Ghost form: a solid white suit (with gloves and boots) worn over your body like armor.
 * Your own head, face, skin color and hairstyle stay exactly as they are.
 */
public class GhostSuitFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation WIDE = new ModelLayerLocation(PhantomMod.id("ghost_suit"), "wide");
	public static final ModelLayerLocation SLIM = new ModelLayerLocation(PhantomMod.id("ghost_suit"), "slim");
	private final PlayerModel<AbstractClientPlayer> wide;
	private final PlayerModel<AbstractClientPlayer> slim;

	public GhostSuitFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx,
			ModelPart wideRoot, ModelPart slimRoot) {
		super(ctx);
		this.wide = new PlayerModel<>(wideRoot, false);
		this.slim = new PlayerModel<>(slimRoot, true);
	}

	/** A copy of the player model, puffed out a little so the suit sits on top of the skin and its outer layer. */
	public static LayerDefinition layer(boolean slimArms) {
		return LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.3f), slimArms), 64, 64);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (player.isInvisible()) return;
		LookTransition.T t = LookTransition.get(player);
		boolean preview = GhostSuitScreen.previewing && player == net.minecraft.client.Minecraft.getInstance().player;
		if (t == null || preview) {
			if (!preview && (GhostFlags.CLIENT_GHOSTS.isEmpty() || !GhostFlags.CLIENT_GHOSTS.contains(player.getUUID()))) return;
			draw(matrices, consumers, light, player, vc -> vc);
			return;
		}
		// Mid-transformation: the suit only covers what the rings have already swept over (or not yet, going human)
		double[] band = LookTransition.band(player, t, tickDelta);
		double cy = LookTransition.camY();
		double lo = band[0] - cy, hi = band[1] - cy;
		if (t.after == LookTransition.GHOST) {
			draw(matrices, consumers, light, player, vc -> new ClipConsumer(vc, lo, hi));
		}
		if (t.before == LookTransition.GHOST) {
			draw(matrices, consumers, light, player, vc -> new ClipConsumer(vc, -1e9, lo));
			draw(matrices, consumers, light, player, vc -> new ClipConsumer(vc, hi, 1e9));
		}
	}

	private void draw(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			java.util.function.UnaryOperator<VertexConsumer> wrap) {
		PlayerModel<AbstractClientPlayer> m = "slim".equals(player.getModelName()) ? slim : wide;
		getParentModel().copyPropertiesTo(m);
		m.setAllVisible(true);
		m.head.visible = false;
		m.hat.visible = false;
		m.jacket.visible = false;
		m.leftSleeve.visible = false;
		m.rightSleeve.visible = false;
		m.leftPants.visible = false;
		m.rightPants.visible = false;
		if (GhostTail.isTailed(player)) {
			m.rightLeg.visible = false;
			m.leftLeg.visible = false;
		}
		SuitTextures.Set tex = SuitTextures.of(player);
		m.renderToBuffer(matrices, wrap.apply(consumers.getBuffer(RenderType.entityCutoutNoCull(tex.suit()))), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		if (tex.glow() != null) {
			m.renderToBuffer(matrices, wrap.apply(consumers.getBuffer(RenderType.eyes(tex.glow()))), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
		// Glowing red eyes
		ResourceLocation eyes = GhostSkins.eyes(player.getSkinTextureLocation());
		if (eyes != null) {
			getParentModel().head.render(matrices, wrap.apply(consumers.getBuffer(RenderType.eyes(eyes))), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
