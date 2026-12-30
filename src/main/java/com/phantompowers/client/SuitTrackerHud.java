package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.GhostFlags;
import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.FriendlyGhostEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.phantompowers.compat.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Ghost Hunter Suit visor tracker: a small ring around the crosshair with little arrows pointing at nearby
 * ghosts (green) and hostile mobs (red). The closest one shows its distance.
 */
public final class SuitTrackerHud {
	private static final double RANGE = 40;
	private static final int RADIUS = 21;
	private static final int MAX_ARROWS = 8;

	private SuitTrackerHud() {}

	public static void render(GuiGraphics ctx, DeltaTracker counter) {
		Minecraft mc = Minecraft.getInstance();
		Player me = mc.player;
		if (me == null || mc.level == null || mc.options.hideGui || mc.screen != null || ClientGhost.cutscene > 0) return;
		// only ghost hunters wearing their suit get the radar (M switches it off / ghosts / mobs / both)
		if (RadarSettings.mode() == RadarSettings.OFF) return;
		if (!GhostFlags.CLIENT_SUITED.contains(me.getUUID())) return;
		float partial = counter.getGameTimeDeltaPartialTick(true);

		List<LivingEntity> found = new ArrayList<>();
		for (Entity e : mc.level.entitiesForRendering()) {
			if (!(e instanceof LivingEntity le) || e == me || !e.isAlive()) continue;
			boolean ghost = e instanceof AbstractGhostEntity;
			boolean ghostPlayer = e instanceof Player && GhostFlags.CLIENT_GHOSTS.contains(e.getUUID());
			if (!((ghost || ghostPlayer) && RadarSettings.ghosts() || e instanceof Enemy && !ghost && RadarSettings.mobs())) continue;
			if (e.distanceToSqr(me) > RANGE * RANGE) continue;
			found.add(le);
		}
		int cx = ctx.guiWidth() / 2, cy = ctx.guiHeight() / 2;
		int t = me.tickCount;

		// Faint tech ring: dotted circle with four ticks, slowly turning
		PoseStack ms = ctx.pose();
		for (int i = 0; i < 36; i++) {
			if (i % 3 == 2) continue;
			double a = i * Math.PI * 2 / 36 + t * 0.01;
			int x = cx + (int) Math.round(Math.cos(a) * RADIUS), y = cy + (int) Math.round(Math.sin(a) * RADIUS);
			ctx.fill(x, y, x + 1, y + 1, i % 9 == 0 ? 0xAA66E0FF : 0x4466E0FF);
		}
		if (found.isEmpty()) return;
		found.sort(Comparator.comparingDouble(e -> e.distanceToSqr(me)));

		Vec3 eye = me.getEyePosition(partial);
		float yaw = me.getViewYRot(partial);
		for (int i = 0; i < Math.min(MAX_ARROWS, found.size()); i++) {
			LivingEntity e = found.get(i);
			Vec3 to = e.getPosition(partial).add(0, e.getBbHeight() / 2, 0).subtract(eye);
			// Angle of the target relative to where you're facing (0 = straight ahead = top of the ring)
			double targetYaw = Math.toDegrees(Math.atan2(-to.x, to.z));
			float rel = Mth.wrapDegrees((float) (targetYaw - yaw));
			boolean friendly = e instanceof FriendlyGhostEntity;
			boolean ghost = e instanceof AbstractGhostEntity || e instanceof Player;
			int color = friendly ? 0xFF66FFAA : ghost ? 0xFF33FF66 : 0xFFFF4444;
			double dist = Math.sqrt(to.lengthSqr());
			float near = (float) Mth.clamp(1 - dist / RANGE, 0.25, 1);
			int alpha = (int) (110 + 145 * near);
			color = (color & 0x00FFFFFF) | (alpha << 24);
			boolean blink = dist < 8 && (t / 4) % 2 == 0;

			ms.pushPose();
			ms.translate(cx + 0.5f, cy + 0.5f, 0);
			ms.mulPose(Axis.ZP.rotationDegrees(rel));
			// Chevron pointing outward at the top of the ring
			int r = RADIUS + 3;
			ctx.fill(-1, -r - 4, 1, -r - 3, color);
			ctx.fill(-2, -r - 3, 2, -r - 2, color);
			ctx.fill(-3, -r - 2, -1, -r - 1, color);
			ctx.fill(1, -r - 2, 3, -r - 1, color);
			if (blink) ctx.fill(-1, -r, 1, -r + 1, 0xFFFFFFFF);
			ms.popPose();

			if (i == 0) {
				// Distance readout for the closest
				double rad = Math.toRadians(rel);
				int tx = cx + (int) (Math.sin(rad) * (RADIUS + 12));
				int ty = cy - (int) (Math.cos(rad) * (RADIUS + 12));
				String s = (int) dist + "m";
				ms.pushPose();
				ms.translate(tx, ty, 0);
				ms.scale(0.5f, 0.5f, 1f);
				int w = mc.font.width(s);
				ctx.drawString(mc.font, s, -w / 2, -4, color | 0xFF000000);
				ms.popPose();
			}
		}
	}
}
