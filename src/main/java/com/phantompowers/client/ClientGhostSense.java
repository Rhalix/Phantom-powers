package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.network.GhostSensePayload;
import com.phantompowers.compat.WorldRenderContext;
import com.phantompowers.compat.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Ghost sense: a twisting wisp of icy blue breath curls out of your mouth, with frost
 * sparkles, and the edges of your screen frost over for a moment.
 */
public final class ClientGhostSense {
	private static final int LIFE = 40;
	private static final int POINTS = 30;
	private static final DustParticleOptions ICE = new DustParticleOptions(new Vector3f(0.65f, 0.88f, 1.0f), 0.45f);

	private static final class Wisp {
		final int entityId;
		int age;

		Wisp(int entityId) {
			this.entityId = entityId;
		}
	}

	private static final List<Wisp> WISPS = new ArrayList<>();
	private static int selfFrost;

	private ClientGhostSense() {}

	public static void add(GhostSensePayload p) {
		WISPS.removeIf(w -> w.entityId == p.entityId());
		WISPS.add(new Wisp(p.entityId()));
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.player.getId() == p.entityId()) selfFrost = LIFE;
	}

	public static void clear() {
		WISPS.clear();
		selfFrost = 0;
	}

	public static void tick(Minecraft mc) {
		if (selfFrost > 0) selfFrost--;
		if (mc.level == null) {
			WISPS.clear();
			return;
		}
		for (Wisp w : WISPS) {
			Entity e = mc.level.getEntity(w.entityId);
			if (e == null || w.age > 22 || w.age % 2 == 1) continue;
			Vec3 mouth = mouth(e, 1f);
			Vec3 look = e.getViewVector(1f);
			for (int i = 0; i < 2; i++) {
				mc.level.addParticle(ParticleTypes.SNOWFLAKE, mouth.x, mouth.y, mouth.z,
						look.x * 0.06 + (Math.random() - 0.5) * 0.02, 0.01 + Math.random() * 0.02, look.z * 0.06 + (Math.random() - 0.5) * 0.02);
			}
			mc.level.addParticle(ICE, mouth.x, mouth.y, mouth.z, look.x * 0.5, 0.05, look.z * 0.5);
		}
		WISPS.removeIf(w -> ++w.age > LIFE);
	}

	private static Vec3 mouth(Entity e, float partial) {
		Vec3 look = e.getViewVector(partial);
		return e.getPosition(partial).add(0, e.getEyeHeight() - 0.15, 0).add(look.scale(0.3));
	}

	public static void render(WorldRenderContext ctx) {
		if (WISPS.isEmpty()) return;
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
		for (Wisp w : WISPS) {
			Entity e = mc.level.getEntity(w.entityId);
			if (e == null) continue;
			float t = (w.age + partial) / LIFE;
			float grow = Math.min(1f, t * 3f);
			float fade = t < 0.55f ? 1f : Math.max(0f, 1f - (t - 0.55f) / 0.45f);
			Vec3 mouth = mouth(e, partial);
			Vec3 look = e.getViewVector(partial);
			Vec3 right = look.cross(new Vec3(0, 1, 0));
			if (right.lengthSqr() < 1.0E-4) right = new Vec3(1, 0, 0);
			right = right.normalize();
			Vec3 up = right.cross(look).normalize();
			for (int strand = 0; strand < 2; strand++) {
				Vec3 prev = null;
				for (int i = 0; i <= POINTS; i++) {
					float s = (float) i / POINTS;
					if (s > grow) break;
					float len = 0.75f * s;
					double a = s * 10.0 - (w.age + partial) * 0.45 + strand * Math.PI;
					double rad = 0.015 + 0.08 * s;
					Vec3 pt = mouth.add(look.scale(len))
							.add(0, 0.15 * s * s + 0.06 * t, 0)
							.add(right.scale(Math.cos(a) * rad))
							.add(up.scale(Math.sin(a) * rad));
					if (prev != null) {
						int alpha = (int) (200 * fade * (1f - s * 0.8f));
						float width = 0.018f * (1f - s * 0.6f) + 0.006f;
						strip(vc, m, prev, pt, up, width, alpha);
						strip(vc, m, prev, pt, right, width, alpha);
					}
					prev = pt;
				}
			}
		}
		ms.popPose();
	}

	private static void strip(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 side, float w, int alpha) {
		if (alpha <= 0) return;
		Vec3 o = side.scale(w);
		Vec3 p1 = a.add(o), p2 = a.subtract(o), p3 = b.subtract(o), p4 = b.add(o);
		int r = 175, g = 228, bl = 255;
		v(vc, m, p1, r, g, bl, alpha);
		v(vc, m, p2, r, g, bl, alpha);
		v(vc, m, p3, r, g, bl, alpha);
		v(vc, m, p4, r, g, bl, alpha);
		v(vc, m, p4, r, g, bl, alpha);
		v(vc, m, p3, r, g, bl, alpha);
		v(vc, m, p2, r, g, bl, alpha);
		v(vc, m, p1, r, g, bl, alpha);
	}

	private static void v(VertexConsumer vc, Matrix4f m, Vec3 p, int r, int g, int b, int a) {
		vc.vertex(m, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).endVertex();
	}

	/** Frost creeping in from the screen edges. */
	public static void renderHud(GuiGraphics ctx, DeltaTracker counter) {
		if (selfFrost <= 0) return;
		int w = ctx.guiWidth();
		int h = ctx.guiHeight();
		float strength = Math.min(1f, selfFrost / 10f) * 0.3f;
		int steps = 7;
		for (int i = 0; i < steps; i++) {
			int alpha = (int) (strength * 255 * (1f - (float) i / steps) * (1f - (float) i / steps));
			int color = (alpha << 24) | 0xCFEFFF;
			int edge = i * 3;
			ctx.fill(edge, edge, edge + 3, h - edge, color);
			ctx.fill(w - edge - 3, edge, w - edge, h - edge, color);
			ctx.fill(edge + 3, edge, w - edge - 3, edge + 3, color);
			ctx.fill(edge + 3, h - edge - 3, w - edge - 3, h - edge, color);
		}
	}
}
