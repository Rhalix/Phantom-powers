package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.GhostFlags;
import com.phantompowers.compat.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Flying ghosts leave a glowing spectral streak behind them: a ribbon that's white-hot near you and fades
 * through green to teal, with a twisting thinner strand wound around it and a few sparkles.
 */
public final class GhostTrail {
	private static final int LENGTH = 26;
	private static final Map<UUID, ArrayDeque<Vec3>> TRAILS = new HashMap<>();
	private static int clock;

	private GhostTrail() {}

	public static void clear() {
		TRAILS.clear();
	}

	public static void tick(Minecraft mc) {
		clock++;
		if (mc.level == null) {
			TRAILS.clear();
			return;
		}
		List<UUID> seen = new ArrayList<>();
		for (Player p : mc.level.players()) {
			UUID id = p.getUUID();
			boolean flying = GhostFlags.CLIENT_FLYING.contains(id) && GhostFlags.CLIENT_GHOSTS.contains(id) && !p.isInvisible();
			ArrayDeque<Vec3> trail = TRAILS.get(id);
			Vec3 move = new Vec3(p.getX() - p.xo, p.getY() - p.yo, p.getZ() - p.zo);
			if (flying && move.lengthSqr() > 0.0016) {
				if (trail == null) TRAILS.put(id, trail = new ArrayDeque<>());
				Vec3 back = move.normalize().scale(-1);
				trail.addFirst(p.position().add(0, 0.55, 0).add(back.scale(0.45)));
				while (trail.size() > LENGTH) trail.removeLast();
				// a few sparkles shed off the streak
				if (clock % 3 == 0 && move.length() > 0.15) {
					Vec3 s = trail.peekLast();
					mc.level.addParticle(ParticleTypes.END_ROD, s.x, s.y, s.z, back.x * 0.01, 0.01, back.z * 0.01);
				}
			} else if (trail != null) {
				// shrink away when you stop
				trail.pollLast();
				trail.pollLast();
			}
			seen.add(id);
		}
		TRAILS.entrySet().removeIf(en -> en.getValue().isEmpty() || !seen.contains(en.getKey()));
	}

	public static void render(WorldRenderContext ctx) {
		if (TRAILS.isEmpty()) return;
		MultiBufferSource consumers = ctx.consumers();
		PoseStack ms = ctx.matrixStack();
		if (consumers == null || ms == null) return;
		float partial = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
		Vec3 cam = ctx.camera().getPosition();
		VertexConsumer vc = consumers.getBuffer(RenderType.lightning());
		ms.pushPose();
		ms.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f m = ms.last().pose();
		Minecraft mc = Minecraft.getInstance();
		for (Map.Entry<UUID, ArrayDeque<Vec3>> en : TRAILS.entrySet()) {
			List<Vec3> pts = new ArrayList<>(en.getValue());
			if (pts.size() < 3) continue;
			// stick the newest point to the player so the streak never lags behind them
			Player p = mc.level == null ? null : mc.level.getPlayerByUUID(en.getKey());
			if (p != null && GhostFlags.CLIENT_FLYING.contains(en.getKey())) {
				Vec3 now = p.getPosition(partial).add(0, 0.55, 0);
				Vec3 mv = new Vec3(p.getX() - p.xo, p.getY() - p.yo, p.getZ() - p.zo);
				if (mv.lengthSqr() > 1.0E-4) now = now.add(mv.normalize().scale(-0.45));
				pts.set(0, now);
			}
			boolean self = p == mc.player && mc.options.getCameraType().isFirstPerson();
			float fade = self ? 0.35f : 1f;
			int[] col = trailColors(SuitTextures.colorsOf(en.getKey()));
			ribbon(vc, m, pts, cam, 0.32f, fade, 0f, 0f, col);
			ribbon(vc, m, pts, cam, 0.07f, fade, 0.22f, clock + partial, col);
		}
		ms.popPose();
	}

	/** Streak colours from the suit's Trail & Glow colour: {head r,g,b, tail r,g,b}, the head washed toward white. */
	private static int[] trailColors(int[] suit) {
		int g = suit[com.phantompowers.SuitColors.GLOW];
		int r = (g >> 16) & 255, gg = (g >> 8) & 255, b = g & 255;
		return new int[]{(r + 255 * 2) / 3, (gg + 255 * 2) / 3, (b + 255 * 2) / 3, r, gg, b};
	}

	/** A camera-facing strip along the points, tapering to nothing; optionally wound around the path (twist). */

	private static void ribbon(VertexConsumer vc, Matrix4f m, List<Vec3> pts, Vec3 cam, float width, float fade, float twist, float time, int[] col) {
		int n = pts.size();
		Vec3[] left = new Vec3[n], right = new Vec3[n];
		int[] r = new int[n], g = new int[n], b = new int[n], a = new int[n];
		for (int i = 0; i < n; i++) {
			Vec3 p = pts.get(i);
			Vec3 dir = (i < n - 1 ? pts.get(i + 1) : p).subtract(i > 0 ? pts.get(i - 1) : p);
			if (dir.lengthSqr() < 1.0E-6) dir = new Vec3(0, 1, 0);
			Vec3 toCam = cam.subtract(p);
			Vec3 side = dir.cross(toCam);
			side = side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize();
			float f = (float) i / (n - 1);
			if (twist > 0) {
				Vec3 up = side.cross(dir.normalize());
				double ang = time * 0.5 - i * 0.6;
				p = p.add(side.scale(Math.cos(ang) * twist)).add(up.scale(Math.sin(ang) * twist));
			}
			double w = width * (1 - f) * (0.7 + 0.3 * (1 - f));
			left[i] = p.add(side.scale(w));
			right[i] = p.subtract(side.scale(w));
			// white-hot -> green -> teal
			r[i] = (int) Mth.lerpInt(f, col[0], col[3]);
			g[i] = (int) Mth.lerpInt(f, col[1], col[4]);
			b[i] = (int) Mth.lerpInt(f, col[2], col[5]);
			a[i] = (int) (255 * fade * (1 - f) * (twist > 0 ? 0.9f : 0.6f));
		}
		for (int i = 0; i < n - 1; i++) {
			put(vc, m, left[i], r[i], g[i], b[i], a[i]);
			put(vc, m, right[i], r[i], g[i], b[i], a[i]);
			put(vc, m, right[i + 1], r[i + 1], g[i + 1], b[i + 1], a[i + 1]);
			put(vc, m, left[i + 1], r[i + 1], g[i + 1], b[i + 1], a[i + 1]);
			put(vc, m, left[i + 1], r[i + 1], g[i + 1], b[i + 1], a[i + 1]);
			put(vc, m, right[i + 1], r[i + 1], g[i + 1], b[i + 1], a[i + 1]);
			put(vc, m, right[i], r[i], g[i], b[i], a[i]);
			put(vc, m, left[i], r[i], g[i], b[i], a[i]);
		}
	}

	private static void put(VertexConsumer vc, Matrix4f m, Vec3 p, int r, int g, int b, int a) {
		vc.vertex(m, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).endVertex();
	}
}
