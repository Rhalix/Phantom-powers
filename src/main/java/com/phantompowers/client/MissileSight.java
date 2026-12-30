package com.phantompowers.client;

import com.phantompowers.GhostFlags;
import com.phantompowers.compat.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Wrist missile targeting: while you hold R the view zooms in a touch and a red hunter HUD appears:
 * a spinning reticle, range readout, and lock-on brackets that snap shut around whatever you aim at.
 */
public final class MissileSight {
	private static float amount, prevAmount, lock, prevLock;
	private static Entity target;

	private MissileSight() {}

	private static boolean aiming(Minecraft mc) {
		return mc.player != null && !GhostFlags.CLIENT_AIMING.isEmpty() && GhostFlags.CLIENT_AIMING.contains(mc.player.getUUID());
	}

	public static void tick(Minecraft mc) {
		prevAmount = amount;
		prevLock = lock;
		boolean on = aiming(mc);
		amount = Mth.clamp(amount + (on ? 0.2f : -0.3f), 0f, 1f);
		Entity t = null;
		if (on && mc.player != null) {
			Vec3 eye = mc.player.getEyePosition(), end = eye.add(mc.player.getViewVector(1f).scale(48));
			EntityHitResult hit = ProjectileUtil.getEntityHitResult(mc.player, eye, end, new AABB(eye, end).inflate(1.0),
					e -> e instanceof LivingEntity && e != mc.player && !e.isSpectator() && e.isAlive(), 48 * 48);
			if (hit != null) t = hit.getEntity();
		}
		if (t != target) lock = 0f;
		target = t;
		lock = t == null ? 0f : Math.min(1f, lock + 0.12f);
		if (on && mc.level != null && mc.player != null && mc.player.tickCount % 2 == 0) {
			// laser dot where you're pointing
			HitResult h = mc.player.pick(48, 1f, false);
			Vec3 at = t != null ? t.getBoundingBox().getCenter() : h.getLocation();
			mc.level.addParticle(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1f, 0.1f, 0.1f), 0.7f), at.x, at.y, at.z, 0, 0, 0);
		}
	}

	public static float fovMultiplier() {
		return 1f - 0.18f * amount;
	}

	public static void render(GuiGraphics ctx, DeltaTracker counter) {
		Minecraft mc = Minecraft.getInstance();
		float pt = counter.getGameTimeDeltaPartialTick(true);
		float a = Mth.lerp(pt, prevAmount, amount);
		if (a <= 0.02f || mc.player == null || mc.options.hideGui) return;
		int w = ctx.guiWidth(), h = ctx.guiHeight();
		int cx = w / 2, cy = h / 2;
		float time = mc.player.tickCount + pt;
		float l = Mth.lerp(pt, prevLock, lock);
		boolean locked = l >= 1f;
		int col = locked ? 0xFF4040 : 0xFF6A6A;
		int alpha = (int) (a * 230);
		int c = alpha << 24 | col;
		int dim = (alpha / 2) << 24 | col;
		// faint red vignette at the edges
		int edge = (int) (a * 70) << 24 | 0x400000;
		ctx.fillGradient(0, 0, w, h / 6, edge, 0);
		ctx.fillGradient(0, h - h / 6, w, h, 0, edge);
		// spinning reticle ring (8 segments)
		int r = 22;
		for (int i = 0; i < 48; i++) {
			if (i % 6 > 3) continue;
			double ang = i * Math.PI * 2 / 48 + time * 0.05;
			int x = cx + (int) Math.round(Math.cos(ang) * r), y = cy + (int) Math.round(Math.sin(ang) * r);
			ctx.fill(x, y, x + 1, y + 1, c);
		}
		ctx.fill(cx - 12, cy, cx - 4, cy + 1, c);
		ctx.fill(cx + 5, cy, cx + 13, cy + 1, c);
		ctx.fill(cx, cy - 12, cx + 1, cy - 4, c);
		ctx.fill(cx, cy + 5, cx + 1, cy + 13, c);
		ctx.fill(cx - 1, cy - 1, cx + 2, cy + 2, c);
		// lock-on brackets close in as the lock builds
		if (target != null) {
			int b = (int) Mth.lerpInt(l, 34, 14);
			int k = 5;
			ctx.fill(cx - b, cy - b, cx - b + k, cy - b + 1, c);
			ctx.fill(cx - b, cy - b, cx - b + 1, cy - b + k, c);
			ctx.fill(cx + b - k + 1, cy - b, cx + b + 1, cy - b + 1, c);
			ctx.fill(cx + b, cy - b, cx + b + 1, cy - b + k, c);
			ctx.fill(cx - b, cy + b, cx - b + k, cy + b + 1, c);
			ctx.fill(cx - b, cy + b - k + 1, cx - b + 1, cy + b + 1, c);
			ctx.fill(cx + b - k + 1, cy + b, cx + b + 1, cy + b + 1, c);
			ctx.fill(cx + b, cy + b - k + 1, cx + b + 1, cy + b + 1, c);
			String name = target.getName().getString().toUpperCase();
			String status = locked ? ((int) (time / 4) % 2 == 0 ? "LOCKED" : "") : "LOCKING...";
			ctx.drawString(mc.font, name, cx + 30, cy - 18, c);
			ctx.drawString(mc.font, status, cx + 30, cy - 8, locked ? 0xFFFF3030 : dim);
			String rng = String.format("%.1fm", target.distanceTo(mc.player));
			ctx.drawString(mc.font, rng, cx + 30, cy + 2, dim);
		}
		String hint = "WRIST MISSILES  -  release [" + PhantomClient.keyName(PhantomClient.gadgetKey(com.phantompowers.Slots.G_MISSILES)) + "] to fire";
		ctx.pose().pushPose();
		ctx.pose().translate(cx, cy + 34, 0);
		ctx.pose().scale(0.75f, 0.75f, 1f);
		ctx.drawCenteredString(mc.font, hint, 0, 0, dim);
		ctx.pose().popPose();
	}
}
