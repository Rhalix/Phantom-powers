package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Draws Ecto Blast beams as glowing green rays. */
public final class ClientBeams {
	private static final int LIFE = 7;

	private static final class Beam {
		final Vec3 from;
		final Vec3 to;
		final int color;
		int age;

		Beam(Vec3 from, Vec3 to, int color) {
			this.from = from;
			this.to = to;
			this.color = color;
		}
	}

	private static final List<Beam> BEAMS = new ArrayList<>();

	private ClientBeams() {}

	public static void add(BeamPayload p) {
		Beam b = new Beam(new Vec3(p.x1(), p.y1(), p.z1()), new Vec3(p.x2(), p.y2(), p.z2()), p.color());
		DustParticleOptions dust = new DustParticleOptions(new Vector3f(((p.color() >> 16) & 255) / 255f,
				((p.color() >> 8) & 255) / 255f, (p.color() & 255) / 255f), 1.2f);
		BEAMS.add(b);
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		// Sparks along the beam and a splash where it hits
		Vec3 d = b.to.subtract(b.from);
		double len = d.length();
		Vec3 dir = len > 0 ? d.scale(1 / len) : Vec3.ZERO;
		for (double t = 0; t < len; t += 0.5) {
			Vec3 v = b.from.add(dir.scale(t));
			mc.level.addParticle(dust, v.x, v.y, v.z, 0, 0, 0);
		}
		for (int i = 0; i < 16; i++) {
			mc.level.addParticle(dust, b.to.x, b.to.y, b.to.z,
					(Math.random() - 0.5) * 0.4, Math.random() * 0.3, (Math.random() - 0.5) * 0.4);
		}
		mc.level.addParticle(ParticleTypes.FLASH, b.to.x, b.to.y, b.to.z, 0, 0, 0);
	}

	public static void tick(Minecraft client) {
		BEAMS.removeIf(b -> ++b.age > LIFE);
	}

	public static void clear() {
		BEAMS.clear();
	}

	public static void render(WorldRenderContext ctx) {
		if (BEAMS.isEmpty()) return;
		MultiBufferSource consumers = ctx.consumers();
		PoseStack ms = ctx.matrixStack();
		if (consumers == null || ms == null) return;
		Vec3 cam = ctx.camera().getPosition();
		float partial = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
		VertexConsumer vc = consumers.getBuffer(RenderType.lightning());
		ms.pushPose();
		ms.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f m = ms.last().pose();
		for (Beam b : BEAMS) {
			float fade = Math.max(0f, 1f - (b.age + partial) / LIFE);
			float grow = Math.min(1f, (b.age + partial + 1) / 2f);
			int cr = (b.color >> 16) & 255, cg = (b.color >> 8) & 255, cbl = b.color & 255;
			box(vc, m, b.from, b.to, 0.05f * grow, 200 + cr / 5, 200 + cg / 5, 200 + cbl / 5, (int) (255 * fade));
			box(vc, m, b.from, b.to, 0.13f * grow, cr, cg, cbl, (int) (170 * fade));
			box(vc, m, b.from, b.to, 0.24f * grow, cr * 3 / 4, cg * 3 / 4, cbl * 3 / 4, (int) (70 * fade));
		}
		ms.popPose();
	}

	/** A square tube from a to b, drawn from both sides. */
	private static void box(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float w, int r, int g, int bl, int alpha) {
		if (alpha <= 0) return;
		Vec3 dir = b.subtract(a).normalize();
		Vec3 u = dir.cross(new Vec3(0, 1, 0));
		if (u.lengthSqr() < 1.0E-4) u = new Vec3(1, 0, 0);
		u = u.normalize().scale(w);
		Vec3 v = dir.cross(u).normalize().scale(w);
		Vec3[] ring = {u.add(v), u.reverse().add(v), u.reverse().subtract(v), u.subtract(v)};
		for (int i = 0; i < 4; i++) {
			Vec3 c1 = ring[i];
			Vec3 c2 = ring[(i + 1) % 4];
			Vec3 p1 = a.add(c1), p2 = a.add(c2), p3 = b.add(c2), p4 = b.add(c1);
			quad(vc, m, p1, p2, p3, p4, r, g, bl, alpha);
			quad(vc, m, p4, p3, p2, p1, r, g, bl, alpha);
		}
	}

	private static void quad(VertexConsumer vc, Matrix4f m, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4, int r, int g, int b, int a) {
		vc.vertex(m, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a).endVertex();
		vc.vertex(m, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, a).endVertex();
		vc.vertex(m, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, a).endVertex();
		vc.vertex(m, (float) p4.x, (float) p4.y, (float) p4.z).color(r, g, b, a).endVertex();
	}
}
