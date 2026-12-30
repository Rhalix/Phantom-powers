package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.GhostFlags;
import com.phantompowers.GhostPowers;
import com.phantompowers.network.ShieldHitPayload;
import com.phantompowers.compat.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Ecto Shield: a dome of green energy all around you. Brightest at its edges (like a soap bubble), with a
 * honeycomb of glowing strands, energy bands sweeping up it, sparks orbiting, and ripples wherever it gets hit.
 */
public final class ClientShield {
	private record Hit(int entityId, Vec3 dir, int[] age) {}

	private static final List<Hit> HITS = new ArrayList<>();
	private static final Map<UUID, Integer> SHOWN = new HashMap<>();
	private static final int RINGS = 18, SEGS = 36;
	private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(0.5f, 1f, 0.7f), 0.7f);
	private static int clock;

	private ClientShield() {}

	public static void hit(ShieldHitPayload p) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		var e = mc.level.getEntity(p.entityId());
		if (e == null) return;
		Vec3 c = e.position().add(0, e.getBbHeight() / 2, 0);
		Vec3 d = new Vec3(p.x(), p.y(), p.z()).subtract(c);
		if (d.lengthSqr() < 1.0E-4) return;
		HITS.add(new Hit(p.entityId(), d.normalize(), new int[]{0}));
	}

	public static void tick(Minecraft mc) {
		clock++;
		for (Iterator<Hit> it = HITS.iterator(); it.hasNext(); ) if (++it.next().age()[0] > 16) it.remove();
		if (mc.level == null || GhostFlags.CLIENT_SHIELDED.isEmpty()) {
			SHOWN.clear();
			return;
		}
		SHOWN.keySet().removeIf(id -> !GhostFlags.CLIENT_SHIELDED.contains(id));
		for (Player p : mc.level.players()) {
			if (!GhostFlags.CLIENT_SHIELDED.contains(p.getUUID())) continue;
			SHOWN.merge(p.getUUID(), 1, Integer::sum);
			// sparks drifting round the dome
			if (clock % 2 == 0) {
				double a = clock * 0.35 + p.getId(), b = Math.sin(clock * 0.13) * 1.2;
				double r = GhostPowers.SHIELD_RADIUS;
				mc.level.addParticle(MOTE, p.getX() + Math.cos(a) * Math.cos(b) * r, p.getY() + p.getBbHeight() / 2 + Math.sin(b) * r,
						p.getZ() + Math.sin(a) * Math.cos(b) * r, 0, 0, 0);
			}
		}
	}

	public static void render(WorldRenderContext ctx) {
		if (GhostFlags.CLIENT_SHIELDED.isEmpty()) return;
		Minecraft mc = Minecraft.getInstance();
		MultiBufferSource consumers = ctx.consumers();
		PoseStack ms = ctx.matrixStack();
		if (mc.level == null || consumers == null || ms == null) return;
		float partial = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
		Vec3 cam = ctx.camera().getPosition();
		VertexConsumer vc = consumers.getBuffer(RenderType.lightning());
		ms.pushPose();
		ms.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f m = ms.last().pose();
		for (Player p : mc.level.players()) {
			if (!GhostFlags.CLIENT_SHIELDED.contains(p.getUUID()) || p.isInvisible()) continue;
			Integer shown = SHOWN.get(p.getUUID());
			float grow = Math.min(1f, ((shown == null ? 0 : shown) + partial) / 5f);
			grow = 1f - (1f - grow) * (1f - grow);
			boolean self = p == mc.player && mc.options.getCameraType().isFirstPerson();
			Vec3 c = p.getPosition(partial).add(0, p.getBbHeight() / 2, 0);
			float r = (float) (GhostPowers.SHIELD_RADIUS * grow * (1 + 0.02 * Math.sin((clock + partial) * 0.4)));
			dome(vc, m, c, r, cam, clock + partial, self ? 0.45f : 1f, p.getId());
		}
		ms.popPose();
	}

	private static void dome(VertexConsumer vc, Matrix4f m, Vec3 c, float r, Vec3 cam, float time, float fade, int id) {
		List<Hit> hits = new ArrayList<>();
		for (Hit h : HITS) if (h.entityId() == id) hits.add(h);
		for (int i = 0; i < RINGS; i++) {
			double t0 = Math.PI * i / RINGS, t1 = Math.PI * (i + 1) / RINGS;
			for (int k = 0; k < SEGS; k++) {
				double p0 = 2 * Math.PI * k / SEGS + time * 0.01, p1 = 2 * Math.PI * (k + 1) / SEGS + time * 0.01;
				Vec3 n00 = dir(t0, p0), n01 = dir(t0, p1), n11 = dir(t1, p1), n10 = dir(t1, p0);
				int a00 = alpha(n00, c, r, cam, time, i, k, hits, fade), a01 = alpha(n01, c, r, cam, time, i, k + 1, hits, fade);
				int a11 = alpha(n11, c, r, cam, time, i + 1, k + 1, hits, fade), a10 = alpha(n10, c, r, cam, time, i + 1, k, hits, fade);
				quad(vc, m, c, r, n00, n01, n11, n10, a00, a01, a11, a10);
			}
		}
	}

	private static Vec3 dir(double theta, double phi) {
		return new Vec3(Math.sin(theta) * Math.cos(phi), Math.cos(theta), Math.sin(theta) * Math.sin(phi));
	}

	/** Bright at the rim, honeycomb strands, rising energy bands and hit ripples. */
	private static int alpha(Vec3 n, Vec3 c, float r, Vec3 cam, float time, int ring, int seg, List<Hit> hits, float fade) {
		Vec3 p = c.add(n.scale(r));
		Vec3 view = cam.subtract(p).normalize();
		double rim = 1 - Math.abs(n.dot(view));
		double v = 0.06 + 0.55 * rim * rim;
		// honeycomb: offset every other ring so the cells stagger
		boolean strand = ring % 3 == 0 || ((seg + (ring / 3 % 2) * 2) % 4 == 0 && ring % 3 != 0);
		if (strand) v += 0.22;
		// energy band sweeping up the dome
		double y = n.y;
		double band = Math.sin(y * 6 - time * 0.25);
		v += 0.18 * Math.pow(Math.max(0, band), 6);
		for (Hit h : hits) {
			double ang = Math.acos(Mth.clamp(n.dot(h.dir()), -1, 1));
			double front = h.age()[0] * 0.18;
			double wave = Math.exp(-Math.pow((ang - front) * 5, 2)) * (1 - h.age()[0] / 16.0);
			v += 0.9 * wave + (ang < 0.25 ? 0.6 * (1 - h.age()[0] / 16.0) : 0);
		}
		return Mth.clamp((int) (v * 255 * fade), 0, 255);
	}

	private static void quad(VertexConsumer vc, Matrix4f m, Vec3 c, float r, Vec3 a, Vec3 b, Vec3 cc, Vec3 d,
			int aa, int ab, int ac, int ad) {
		if (aa + ab + ac + ad < 6) return;
		float[][] pts = new float[4][];
		Vec3[] ns = {a, b, cc, d};
		for (int i = 0; i < 4; i++) {
			pts[i] = new float[]{(float) (c.x + ns[i].x * r), (float) (c.y + ns[i].y * r), (float) (c.z + ns[i].z * r)};
		}
		int[] al = {aa, ab, ac, ad};
		for (int i = 0; i < 4; i++) vc.vertex(m, pts[i][0], pts[i][1], pts[i][2]).color(110, 255, 170, al[i]).endVertex();
		for (int i = 3; i >= 0; i--) vc.vertex(m, pts[i][0], pts[i][1], pts[i][2]).color(110, 255, 170, al[i]).endVertex();
	}
}
