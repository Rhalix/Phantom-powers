package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.GhostFlags;
import com.phantompowers.PhantomMod;
import net.minecraft.client.Minecraft;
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
import net.minecraft.util.Mth;

/** Ecto Fists: a pulsing green energy aura wrapped around the forearms and fists. */
public class FistGlowFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation WIDE = new ModelLayerLocation(PhantomMod.id("ecto_fists"), "wide");
	public static final ModelLayerLocation SLIM = new ModelLayerLocation(PhantomMod.id("ecto_fists"), "slim");
	public static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/ecto_fists.png");
	private static int clock;

	private final PlayerModel<AbstractClientPlayer> wide, slim;

	public FistGlowFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx,
			ModelPart wideRoot, ModelPart slimRoot) {
		super(ctx);
		this.wide = new PlayerModel<>(wideRoot, false);
		this.slim = new PlayerModel<>(slimRoot, true);
	}

	public static LayerDefinition layer(boolean slimArms) {
		return LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.55f), slimArms), 64, 64);
	}

	public static void tick(Minecraft mc) {
		clock++;
	}

	public static boolean active(AbstractClientPlayer p) {
		return !GhostFlags.CLIENT_FISTS.isEmpty() && GhostFlags.CLIENT_FISTS.contains(p.getUUID()) && !p.isInvisible();
	}

	/** Brightness pulse, as a color multiplier. */
	public static int pulse(float partial) {
		float b = 0.72f + 0.28f * Mth.sin((clock + partial) * 0.35f);
		int v = (int) (255 * b);
		return 0xFF000000 | v << 16 | v << 8 | v;
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (!active(player)) return;
		PlayerModel<AbstractClientPlayer> m = "slim".equals(player.getModelName()) ? slim : wide;
		getParentModel().copyPropertiesTo(m);
		m.setAllVisible(false);
		m.rightArm.visible = true;
		m.leftArm.visible = true;
		var vc = consumers.getBuffer(RenderType.eyes(TEXTURE));
		int color = pulse(tickDelta);
		m.renderToBuffer(matrices, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(color), com.phantompowers.compat.Col.g(color), com.phantompowers.compat.Col.b(color), com.phantompowers.compat.Col.a(color));
		// A tight inner glow right on the skin too
		getParentModel().rightArm.render(matrices, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(color), com.phantompowers.compat.Col.g(color), com.phantompowers.compat.Col.b(color), com.phantompowers.compat.Col.a(color));
		getParentModel().leftArm.render(matrices, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(color), com.phantompowers.compat.Col.g(color), com.phantompowers.compat.Col.b(color), com.phantompowers.compat.Col.a(color));
	}
}
