package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phantompowers.network.EntityFxPayload;
import com.phantompowers.compat.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Possessed bodies get the possessor's glowing ghost eyes; frozen enemies are encased in a block of ice.
 */
public final class ClientEntityFx {
	private static final ResourceLocation ICE = new ResourceLocation("textures/block/ice.png");
	private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(1f, 0.15f, 0.1f), 0.6f);
	private static int[] hosts = new int[0];
	private static int[] frozen = new int[0];

	private ClientEntityFx() {}

	public static void update(EntityFxPayload p) {
		hosts = p.hosts();
		frozen = p.frozen();
	}

	public static void clear() {
		hosts = new int[0];
		frozen = new int[0];
	}

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || hosts.length == 0) return;
		// A faint red wisp trails from possessed eyes
		for (int id : hosts) {
			Entity e = mc.level.getEntity(id);
			if (!(e instanceof LivingEntity le) || mc.level.random.nextInt(3) != 0) continue;
			Vec3[] eyes = eyePositions(le, 1f);
			Vec3 at = eyes[mc.level.random.nextInt(2)];
			mc.level.addParticle(RED, at.x, at.y, at.z, 0, 0.01, 0);
		}
	}

	public static void render(WorldRenderContext ctx) {
		if (hosts.length == 0 && frozen.length == 0) return;
		Minecraft mc = Minecraft.getInstance();
		MultiBufferSource consumers = ctx.consumers();
		PoseStack ms = ctx.matrixStack();
		if (mc.level == null || consumers == null || ms == null) return;
		float partial = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
		Vec3 cam = ctx.camera().getPosition();
		ms.pushPose();
		ms.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f m = ms.last().pose();

		if (frozen.length > 0) {
			VertexConsumer ice = consumers.getBuffer(RenderType.entityTranslucent(ICE));
			for (int id : frozen) {
				Entity e = mc.level.getEntity(id);
				if (e == null) continue;
				Vec3 pos = e.getPosition(partial);
				AABB b = e.getBoundingBox().move(pos.subtract(e.position())).inflate(0.18, 0.12, 0.18);
				int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(e.getEyePosition()));
				iceBox(ice, ms.last(), b, light);
			}
		}

		if (hosts.length > 0) {
			VertexConsumer glow = consumers.getBuffer(RenderType.lightning());
			for (int id : hosts) {
				Entity e = mc.level.getEntity(id);
				if (!(e instanceof LivingEntity le) || (e == mc.player && mc.options.getCameraType().isFirstPerson())) continue;
				Vec3[] eyes = eyePositions(le, partial);
				Vec3 fwd = facing(le, partial);
				float size = e instanceof Player ? 0.055f : Mth.clamp(e.getBbWidth() * 0.07f, 0.04f, 0.12f);
				float pulse = 0.85f + 0.15f * Mth.sin((e.tickCount + partial) * 0.4f);
				for (Vec3 eye : eyes) {
					square(glow, m, eye, fwd, size * 2.6f, 255, 40, 30, (int) (90 * pulse));   // halo
					square(glow, m, eye, fwd, size, 255, 70, 60, (int) (255 * pulse));         // eye
					square(glow, m, eye.add(fwd.scale(0.002)), fwd, size * 0.45f, 255, 230, 220, 255); // hot core
				}
			}
		}
		ms.popPose();
	}

	private static Vec3 facing(LivingEntity e, float partial) {
		float yaw = Mth.rotLerp(partial, e.yHeadRotO, e.yHeadRot) * Mth.DEG_TO_RAD;
		float pitch = Mth.lerp(partial, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD;
		return new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch));
	}

	/** Where the two eyes are: on a player's face exactly, on mobs a good guess from their size and head direction. */
	private static Vec3[] eyePositions(LivingEntity e, float partial) {
		Vec3 pos = e.getPosition(partial);
		Vec3 fwd = facing(e, partial);
		Vec3 flat = new Vec3(fwd.x, 0, fwd.z);
		flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : flat.normalize();
		Vec3 side = new Vec3(-flat.z, 0, flat.x);
		double eyeY;
		double ahead;
		double apart;
		if (e instanceof Player) {
			eyeY = e.getBbHeight() * (1.72 / 1.8);
			ahead = 0.26;
			apart = 0.125;
		} else {
			boolean fourLegs = e.getBbHeight() < e.getBbWidth() * 1.25;
			eyeY = e.getEyeHeight() + 0.02;
			ahead = fourLegs ? e.getBbWidth() * 0.82 : e.getBbWidth() * 0.5 + 0.02;
			apart = Mth.clamp(e.getBbWidth() * 0.18, 0.08, 0.35);
		}
		Vec3 base = pos.add(0, eyeY, 0).add(fwd.scale(ahead));
		return new Vec3[]{base.add(side.scale(apart)), base.subtract(side.scale(apart))};
	}

	/** A small glowing square facing along {@code fwd}. */
	private static void square(VertexConsumer vc, Matrix4f m, Vec3 c, Vec3 fwd, float s, int r, int g, int b, int a) {
		Vec3 u = fwd.cross(new Vec3(0, 1, 0));
		if (u.lengthSqr() < 1.0E-4) u = new Vec3(1, 0, 0);
		u = u.normalize().scale(s);
		Vec3 v = u.cross(fwd).normalize().scale(s);
		Vec3 p1 = c.add(u).add(v), p2 = c.subtract(u).add(v), p3 = c.subtract(u).subtract(v), p4 = c.add(u).subtract(v);
		vtx(vc, m, p1, r, g, b, a); vtx(vc, m, p2, r, g, b, a); vtx(vc, m, p3, r, g, b, a); vtx(vc, m, p4, r, g, b, a);
		vtx(vc, m, p4, r, g, b, a); vtx(vc, m, p3, r, g, b, a); vtx(vc, m, p2, r, g, b, a); vtx(vc, m, p1, r, g, b, a);
	}

	private static void vtx(VertexConsumer vc, Matrix4f m, Vec3 p, int r, int g, int b, int a) {
		vc.vertex(m, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).endVertex();
	}

	/** A translucent block of ice around a box. */
	private static void iceBox(VertexConsumer vc, PoseStack.Pose entry, AABB b, int light) {
		float x0 = (float) b.minX, y0 = (float) b.minY, z0 = (float) b.minZ, x1 = (float) b.maxX, y1 = (float) b.maxY, z1 = (float) b.maxZ;
		float h = y1 - y0;
		// north (-z), south (+z), west (-x), east (+x), up, down
		face(vc, entry, light, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, x1 - x0, h);
		face(vc, entry, light, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, x1 - x0, h);
		face(vc, entry, light, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, z1 - z0, h);
		face(vc, entry, light, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, z1 - z0, h);
		face(vc, entry, light, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, x1 - x0, z1 - z0);
		face(vc, entry, light, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, x1 - x0, z1 - z0);
	}

	private static void face(VertexConsumer vc, PoseStack.Pose e, int light,
			float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz,
			float nx, float ny, float nz, float uw, float vh) {
		Matrix4f m = e.pose();
		float u = Math.max(1f, uw), v = Math.max(1f, vh);
		int a = 175;
		vc.vertex(m, ax, ay, az).color(200, 230, 255, a).uv(0, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), nx, ny, nz).endVertex();
		vc.vertex(m, bx, by, bz).color(200, 230, 255, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), nx, ny, nz).endVertex();
		vc.vertex(m, cx, cy, cz).color(200, 230, 255, a).uv(u, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), nx, ny, nz).endVertex();
		vc.vertex(m, dx, dy, dz).color(200, 230, 255, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), nx, ny, nz).endVertex();
	}
}
