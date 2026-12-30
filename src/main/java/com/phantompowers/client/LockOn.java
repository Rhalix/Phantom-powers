package com.phantompowers.client;

import com.phantompowers.compat.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

/**
 * Lock-on: press the key to lock your view onto the enemy nearest the middle of your screen. Your camera follows it
 * (so blasts and attacks aim at it automatically) until it dies, gets too far away or you press the key again.
 */
public final class LockOn {
	private static final double RANGE = 40, MAX_ANGLE = Math.toRadians(40);
	private static LivingEntity target;
	private static int hiddenTicks;

	private LockOn() {}

	public static LivingEntity target() {
		return target;
	}

	public static void toggle(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null) return;
		if (target != null) {
			release(mc, "Lock-on off");
			return;
		}
		Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f);
		LivingEntity best = null;
		double bestScore = Double.MAX_VALUE;
		for (Entity e : mc.level.getEntities(p, p.getBoundingBox().inflate(RANGE))) {
			if (!(e instanceof LivingEntity le) || !le.isAlive() || le.isSpectator() || le.isInvisibleTo(p)) continue;
			if (le.hasPassenger(p) || p.hasPassenger(le)) continue;
			Vec3 to = aimPoint(le).subtract(eye);
			double dist = to.length();
			if (dist > RANGE || dist < 0.5) continue;
			double angle = Math.acos(Mth.clamp(to.normalize().dot(look), -1, 1));
			if (angle > MAX_ANGLE || !p.hasLineOfSight(le)) continue;
			double score = angle + dist * 0.004 + (le instanceof Enemy || le instanceof com.phantompowers.entity.AbstractGhostEntity ? 0 : 0.35);
			if (score < bestScore) {
				bestScore = score;
				best = le;
			}
		}
		if (best == null) {
			p.displayClientMessage(Component.literal("Nothing to lock on to"), true);
			return;
		}
		target = best;
		hiddenTicks = 0;
		p.playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.7f, 1.8f);
		p.displayClientMessage(Component.literal("Locked on: " + best.getName().getString()), true);
	}

	private static void release(Minecraft mc, String why) {
		target = null;
		if (mc.player != null && why != null) mc.player.displayClientMessage(Component.literal(why), true);
	}

	private static Vec3 aimPoint(LivingEntity e) {
		return e.position().add(0, e.getBbHeight() * 0.6, 0);
	}

	public static void tick(Minecraft mc) {
		if (target == null) return;
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || target.level() != mc.level) {
			target = null;
			return;
		}
		if (!target.isAlive() || target.isRemoved()) {
			release(mc, "Target down!");
			return;
		}
		if (p.distanceToSqr(target) > (RANGE + 8) * (RANGE + 8)) {
			release(mc, "Target too far away");
			return;
		}
		hiddenTicks = p.hasLineOfSight(target) ? 0 : hiddenTicks + 1;
		if (hiddenTicks > 60) release(mc, "Lost sight of the target");
	}

	/** Every frame: turn the camera smoothly toward the target. */
	public static void frame(Minecraft mc) {
		if (target == null || mc.player == null || mc.screen != null) return;
		LocalPlayer p = mc.player;
		Vec3 to = aimPoint(target).subtract(p.getEyePosition());
		double flat = Math.sqrt(to.x * to.x + to.z * to.z);
		float wantYaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90f;
		float wantPitch = (float) -(Mth.atan2(to.y, flat) * Mth.RAD_TO_DEG);
		float dy = Mth.wrapDegrees(wantYaw - p.getYRot()), dp = wantPitch - p.getXRot();
		float k = 0.35f;
		p.setYRot(p.getYRot() + dy * k);
		p.setXRot(Mth.clamp(p.getXRot() + dp * k, -90f, 90f));
		p.setYHeadRot(p.getYRot());
	}

	/** A lock-on reticle in the middle of the screen, with the target's name and health. */
	public static void render(GuiGraphics ctx, DeltaTracker tick) {
		Minecraft mc = Minecraft.getInstance();
		if (target == null || mc.options.hideGui) return;
		int cx = ctx.guiWidth() / 2, cy = ctx.guiHeight() / 2;
		int s = 9, l = 4, col = 0xFFFF4848;
		float pulse = (mc.level.getGameTime() % 20) / 20f;
		int g = s + (int) (Math.sin(pulse * Math.PI * 2) * 1.5);
		// four corner brackets
		ctx.fill(cx - g, cy - g, cx - g + l, cy - g + 1, col);
		ctx.fill(cx - g, cy - g, cx - g + 1, cy - g + l, col);
		ctx.fill(cx + g - l + 1, cy - g, cx + g + 1, cy - g + 1, col);
		ctx.fill(cx + g, cy - g, cx + g + 1, cy - g + l, col);
		ctx.fill(cx - g, cy + g, cx - g + l, cy + g + 1, col);
		ctx.fill(cx - g, cy + g - l + 1, cx - g + 1, cy + g + 1, col);
		ctx.fill(cx + g - l + 1, cy + g, cx + g + 1, cy + g + 1, col);
		ctx.fill(cx + g, cy + g - l + 1, cx + g + 1, cy + g + 1, col);
		// name and health bar
		String name = target.getName().getString();
		int w = mc.font.width(name);
		ctx.drawString(mc.font, name, cx - w / 2, cy + g + 5, 0xFFFF8080);
		float hp = Mth.clamp(target.getHealth() / Math.max(1f, target.getMaxHealth()), 0f, 1f);
		int bw = 40, by = cy + g + 15;
		ctx.fill(cx - bw / 2 - 1, by - 1, cx + bw / 2 + 1, by + 3, 0xC0000000);
		ctx.fill(cx - bw / 2, by, cx - bw / 2 + (int) (bw * hp), by + 2, 0xFFE03030);
	}
}
