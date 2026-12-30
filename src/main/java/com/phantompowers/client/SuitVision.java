package com.phantompowers.client;

import com.phantompowers.GhostFlags;
import com.phantompowers.entity.AbstractGhostEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Ghost Hunter Suit visor: ghosts that have turned invisible show up as a glowing
 * infrared outline, through walls too. Visible ghosts look normal.
 */
public final class SuitVision {
	/** Infrared orange-red. */
	public static final int INFRARED = 0xFF4A1A;
	private static final double RANGE = 64;

	private SuitVision() {}

	/** Is the local player wearing the deployed suit (and human, not in ghost form)? */
	public static boolean active() {
		Minecraft mc = Minecraft.getInstance();
		Player me = mc.player;
		if (me == null || GhostFlags.CLIENT_SUITED.isEmpty()) return false;
		return GhostFlags.CLIENT_SUITED.contains(me.getUUID()) && !GhostFlags.CLIENT_GHOSTS.contains(me.getUUID());
	}

	public static boolean isGhost(Entity e) {
		if (e instanceof AbstractGhostEntity) return true;
		return e instanceof Player p && !p.isLocalPlayer() && !GhostFlags.CLIENT_GHOSTS.isEmpty() && GhostFlags.CLIENT_GHOSTS.contains(p.getUUID());
	}

	/** Should this entity get the infrared outline for the local player? Only ghosts that have turned invisible. */
	public static boolean sees(Entity e) {
		if (!isGhost(e) || !e.isAlive() || !active()) return false;
		if (!isInvisibleGhost(e) && !e.isInvisible()) return false;
		Player me = Minecraft.getInstance().player;
		return me != null && e.distanceToSqr(me) < RANGE * RANGE;
	}

	/** Players who used Invisibility: nothing of them should show (unless a suit is looking). */
	public static boolean isInvisibleGhost(Entity e) {
		return e instanceof Player p && !GhostFlags.CLIENT_INVISIBLE.isEmpty() && GhostFlags.CLIENT_INVISIBLE.contains(p.getUUID());
	}
}
