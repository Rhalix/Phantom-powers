package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.HunterGear;
import com.phantompowers.PhantomMod;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/**
 * The wrist missile launcher: an armored bracer (white plates, a glowing energy strip, a little status screen) on the
 * hunter suit's right forearm. Hold R and the four-tube missile pod slides forward along its rail over your hand,
 * the hazard-striped cover flips open, and the laser sight and exhaust vents light up.
 */
public class WristGadgetFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("wrist_launcher"), "main");
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/wrist_launcher.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/wrist_launcher_glow.png");
	/** Aim progress per player: {previous, current}, 0 = arm down .. 1 = arm up and pod open. */
	private static final Map<UUID, float[]> AIM = new ConcurrentHashMap<>();
	private final ModelPart root, pod, cover;

	public WristGadgetFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx, ModelPart root) {
		super(ctx);
		this.root = root;
		this.pod = root.getChild("bracer").getChild("pod");
		this.cover = pod.getChild("cover");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_bracer = r.addOrReplaceChild("bracer", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.5f, 4.5f, -2.5f, 5f, 5f, 5f, new CubeDeformation(-0.1f, 0f, -0.1f))
				.texOffs(10, 17).addBox(-3.5f, 5f, -3.1f, 5f, 4f, 1f, new CubeDeformation(-0.3f, 0f, -0.2f))
				.texOffs(20, 0).addBox(-4.1f, 5f, -2f, 1f, 4f, 4f, new CubeDeformation(-0.2f, 0f, 0f))
				.texOffs(48, 10).addBox(0.65f, 5.5f, -1.5f, 1f, 3f, 3f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(0, 10).addBox(-4f, 9f, -3f, 6f, 1f, 6f, new CubeDeformation(-0.4f, 0f, -0.4f))
				.texOffs(24, 10).addBox(-4f, 4.1f, -3f, 6f, 1f, 6f, new CubeDeformation(-0.35f, -0.1f, -0.35f))
				.texOffs(26, 17).addBox(-4.45f, 6.1f, -1f, 1f, 2f, 2f, new CubeDeformation(-0.4f, -0.1f, -0.1f))
				.texOffs(56, 10).addBox(-2f, 4.5f, -3.6f, 2f, 5f, 1f, new CubeDeformation(-0.2f, -0.1f, -0.3f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_pod = p_bracer.addOrReplaceChild("pod", CubeListBuilder.create()
				.texOffs(30, 0).addBox(-2f, -0.3f, -2.6f, 4f, 5f, 3f, new CubeDeformation(0f, -0.3f, -0.4f))
				.texOffs(40, 17).addBox(-2f, 4.2f, -2.05f, 4f, 1f, 2f, new CubeDeformation(-0.3f, -0.2f, -0.05f))
				.texOffs(4, 23).addBox(-1.9f, 4.9f, -2.02f, 2f, 1f, 1f, new CubeDeformation(-0.3f, 0f, -0.08f))
				.texOffs(10, 23).addBox(-0.1f, 4.9f, -2.02f, 2f, 1f, 1f, new CubeDeformation(-0.3f, 0f, -0.08f))
				.texOffs(16, 23).addBox(-1.9f, 4.9f, -1.07f, 2f, 1f, 1f, new CubeDeformation(-0.3f, 0f, -0.08f))
				.texOffs(22, 23).addBox(-0.1f, 4.9f, -1.07f, 2f, 1f, 1f, new CubeDeformation(-0.3f, 0f, -0.08f))
				.texOffs(28, 23).addBox(-1.4f, 5.35f, -2f, 1f, 1f, 1f, new CubeDeformation(-0.15f, -0.25f, -0.25f))
				.texOffs(32, 23).addBox(0.4f, 5.35f, -2f, 1f, 1f, 1f, new CubeDeformation(-0.15f, -0.25f, -0.25f))
				.texOffs(36, 23).addBox(-1.4f, 5.35f, -1.05f, 1f, 1f, 1f, new CubeDeformation(-0.15f, -0.25f, -0.25f))
				.texOffs(40, 23).addBox(0.4f, 5.35f, -1.05f, 1f, 1f, 1f, new CubeDeformation(-0.15f, -0.25f, -0.25f))
				.texOffs(52, 17).addBox(-2f, -0.8f, -2.15f, 4f, 1f, 2f, new CubeDeformation(-0.4f, -0.2f, -0.25f))
				.texOffs(32, 17).addBox(-2.65f, 0.8f, -1.6f, 1f, 3f, 1f, new CubeDeformation(-0.35f, -0.2f, 0f))
				.texOffs(36, 17).addBox(1.65f, 0.8f, -1.6f, 1f, 3f, 1f, new CubeDeformation(-0.35f, -0.2f, 0f))
				.texOffs(22, 17).addBox(-0.5f, 0.2f, -3f, 1f, 4f, 1f, new CubeDeformation(-0.1f, -0.4f, -0.2f))
				.texOffs(0, 23).addBox(0.75f, -1.7f, -2.65f, 1f, 2f, 1f, new CubeDeformation(-0.35f, -0.1f, -0.35f)),
				PartPose.offsetAndRotation(-1f, 4.6f, -3.3f, 0f, 0f, 0f));
		PartDefinition p_cover = p_pod.addOrReplaceChild("cover", CubeListBuilder.create()
				.texOffs(0, 17).addBox(-2f, -0.3f, -0.7f, 4f, 5f, 1f, new CubeDeformation(0f, -0.3f, -0.3f)),
				PartPose.offsetAndRotation(0f, 0f, -2.2f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static boolean wearing(Player p) {
		return !GhostFlags.CLIENT_SUITED.isEmpty() && GhostFlags.CLIENT_SUITED.contains(p.getUUID())
				&& HunterGear.hasMissiles(p.getItemBySlot(EquipmentSlot.CHEST));
	}

	public static void tick(Minecraft mc) {
		if (mc.level == null) {
			AIM.clear();
			return;
		}
		for (Player p : mc.level.players()) {
			boolean aiming = !GhostFlags.CLIENT_AIMING.isEmpty() && GhostFlags.CLIENT_AIMING.contains(p.getUUID());
			float[] a = AIM.get(p.getUUID());
			if (a == null) {
				if (!aiming) continue;
				a = new float[2];
				AIM.put(p.getUUID(), a);
			}
			a[0] = a[1];
			a[1] = Mth.clamp(a[1] + (aiming ? 0.25f : -0.2f), 0f, 1f);
			if (!aiming && a[0] == 0f && a[1] == 0f) AIM.remove(p.getUUID());
		}
	}

	public static void clear() {
		AIM.clear();
	}

	/** Smoothed aim amount for posing the arm. */
	public static float aim(Entity e, float partial) {
		float[] a = AIM.get(e.getUUID());
		if (a == null) return 0f;
		float t = Mth.lerp(partial, a[0], a[1]);
		return t * t * (3 - 2 * t);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer p,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (p.isInvisible() || !wearing(p)) return;
		float e = aim(p, tickDelta);
		// pod slides forward over the back of the hand, the cover flips open
		pod.y = 4.6f + 3f * e;
		cover.xRot = -1.0f * e;
		matrices.pushPose();
		getParentModel().rightArm.translateAndRotate(matrices);
		if ("slim".equals(p.getModelName())) {
			matrices.translate(0.5f / 16f, 0, 0);
			matrices.scale(0.82f, 1f, 1f);
		}
		root.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
		if (e > 0.05f) {
			int a = (int) (255 * e);
			root.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(a << 24 | 0xFFFFFF), com.phantompowers.compat.Col.g(a << 24 | 0xFFFFFF), com.phantompowers.compat.Col.b(a << 24 | 0xFFFFFF), com.phantompowers.compat.Col.a(a << 24 | 0xFFFFFF));
		}
		matrices.popPose();
	}
}
