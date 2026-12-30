package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.PhantomMod;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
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
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Flying in ghost form: your legs become a flowing ghost tail (white with black stripes, like the suit)
 * and you leave a glowing wisp trail behind you.
 */
public class GhostTail extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("ghost_tail"), "main");
	/** Hovering in place shows your legs; the tail only forms once you're actually moving. */
	private static final Map<UUID, Integer> MOVING = new ConcurrentHashMap<>();

	public static boolean moving(Entity e) {
		Integer m = MOVING.get(e.getUUID());
		return m != null && m > 0;
	}
	private static final DustParticleOptions WISP = new DustParticleOptions(new Vector3f(0.85f, 1f, 0.92f), 1.1f);
	private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(0.35f, 1f, 0.55f), 0.8f);
	/** Ticks each ghost has been off the ground (a quick hop doesn't count). */
	private static final Map<UUID, Integer> AIR = new ConcurrentHashMap<>();
	private static final int TAIL_AFTER = 4;

	private final ModelPart root, s1, s2, s3, s4;

	public GhostTail(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx, ModelPart root) {
		super(ctx);
		this.root = root;
		this.s1 = root.getChild("s1");
		this.s2 = s1.getChild("s2");
		this.s3 = s2.getChild("s3");
		this.s4 = s3.getChild("s4");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition a = r.addOrReplaceChild("s1", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, 0f, -2f, 8, 4, 4, new CubeDeformation(0.3f)),
				PartPose.offset(0f, 12f, 0f));
		PartDefinition b = a.addOrReplaceChild("s2", CubeListBuilder.create().texOffs(0, 8).addBox(-3f, 0f, -1.5f, 6, 4, 3, new CubeDeformation(0.2f)),
				PartPose.offset(0f, 4f, 0f));
		PartDefinition c = b.addOrReplaceChild("s3", CubeListBuilder.create().texOffs(0, 16).addBox(-2f, 0f, -1f, 4, 4, 2, new CubeDeformation(0.1f)),
				PartPose.offset(0f, 4f, 0f));
		c.addOrReplaceChild("s4", CubeListBuilder.create().texOffs(24, 0).addBox(-1f, 0f, -0.5f, 2, 4, 1),
				PartPose.offset(0f, 4f, 0f));
		return LayerDefinition.create(data, 64, 32);
	}

	/** Is this player in ghost form and flying (so they get a tail instead of legs)? */
	public static boolean isTailed(Entity e) {
		if (GhostSuitScreen.previewing && GhostSuitScreen.previewTail && e == Minecraft.getInstance().player) return true;
		if (!(e instanceof Player p) || GhostFlags.CLIENT_GHOSTS.isEmpty() || !GhostFlags.CLIENT_GHOSTS.contains(p.getUUID())) return false;
		if (p.isPassenger() || p.isSwimming() || p.isFallFlying()) return false;
		// Only while really flying (not for jumps or falls)
		boolean flying = p.isLocalPlayer() ? p.getAbilities().flying : GhostFlags.CLIENT_FLYING.contains(p.getUUID());
		return flying && moving(p);
	}

	public static void tick(Minecraft mc) {
		if (mc.level == null) {
			AIR.clear();
			return;
		}
		if (GhostFlags.CLIENT_GHOSTS.isEmpty()) {
			AIR.clear();
			return;
		}
		for (Player p : mc.level.players()) {
			UUID id = p.getUUID();
			if (!GhostFlags.CLIENT_GHOSTS.contains(id)) {
				AIR.remove(id);
				MOVING.remove(id);
				continue;
			}
			// moving counter with a little hysteresis: forms after ~2 ticks of motion, melts back into legs after ~8 still ticks
			double dx = p.getX() - p.xo, dy = p.getY() - p.yo, dz = p.getZ() - p.zo;
			double sp = Math.sqrt(dx * dx + dy * dy * 0.5 + dz * dz);
			int m = MOVING.getOrDefault(id, 0);
			if (sp > 0.06) m = Math.min(8, m + 4);
			else if (sp < 0.03) m = Math.max(0, m - 1);
			MOVING.put(id, m);
			AIR.merge(id, 1, Integer::sum);
			if (p.onGround() || p.isInWater()) AIR.put(id, 0);
			if (!isTailed(p) || p.isInvisible()) continue;
			// (the glowing streak behind flying ghosts is drawn by GhostTrail)
		}
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer player,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (!isTailed(player) || player.isInvisible()) return;
		// Streams back the faster you fly, waves gently when you hover
		double dx = player.getX() - player.xo, dz = player.getZ() - player.zo;
		float speed = (float) Math.min(1.0, Math.sqrt(dx * dx + dz * dz) * 2.5);
		float sway = Mth.sin(age * 0.18f);
		float sway2 = Mth.sin(age * 0.18f - 1.2f);
		// Flying Superman-style the tail trails straight out behind you; hovering it hangs and waves
		float straight = SupermanFlight.lean(player, tickDelta);
		float hang = 1f - straight;
		float wave = 0.35f + 0.65f * hang;
		s1.xRot = (0.15f + speed * 0.5f) * hang + 0.02f * straight;
		s2.xRot = (0.25f + speed * 0.2f) * hang + sway * 0.12f * wave;
		s3.xRot = (0.35f + speed * 0.15f) * hang + sway2 * 0.18f * wave;
		s4.xRot = (0.5f + speed * 0.1f) * hang + Mth.sin(age * 0.18f - 2.4f) * 0.25f * wave;
		s2.zRot = sway * 0.12f * wave;
		s3.zRot = sway2 * 0.18f * wave;
		s4.zRot = Mth.sin(age * 0.18f - 2.4f) * 0.25f * wave;
		matrices.pushPose();
		getParentModel().body.translateAndRotate(matrices);
		// The body's pivot is at the neck; the tail hangs from the hips
		root.render(matrices, consumers.getBuffer(RenderType.entityTranslucent(SuitTextures.of(player).tail())), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(0xE6FFFFFF), com.phantompowers.compat.Col.g(0xE6FFFFFF), com.phantompowers.compat.Col.b(0xE6FFFFFF), com.phantompowers.compat.Col.a(0xE6FFFFFF));
		matrices.popPose();
	}
}
