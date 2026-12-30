package com.phantompowers.client;

import com.phantompowers.GhostFlags;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Flying fast in ghost form, you level out like Superman: body stretched along your flight path,
 * one fist punched forward, the other arm along your side. Hover and you straighten back up.
 */
public final class SupermanFlight {
	private static final Map<UUID, float[]> LEAN = new ConcurrentHashMap<>(); // {previous, current}

	private SupermanFlight() {}

	public static boolean flying(Player p) {
		if (GhostFlags.CLIENT_GHOSTS.isEmpty() || !GhostFlags.CLIENT_GHOSTS.contains(p.getUUID())) return false;
		if (p.isPassenger() || p.isFallFlying()) return false;
		return p.isLocalPlayer() ? p.getAbilities().flying : GhostFlags.CLIENT_FLYING.contains(p.getUUID());
	}

	public static void tick(Minecraft mc) {
		if (mc.level == null) {
			LEAN.clear();
			return;
		}
		for (Player p : mc.level.players()) {
			float[] l = LEAN.computeIfAbsent(p.getUUID(), k -> new float[2]);
			double dx = p.getX() - p.xo, dz = p.getZ() - p.zo, dy = p.getY() - p.yo;
			double speed = Math.sqrt(dx * dx + dz * dz + dy * dy * 0.5);
			float target = flying(p) && speed > 0.14 ? 1f : 0f;
			l[0] = l[1];
			l[1] += (target - l[1]) * (target > l[1] ? 0.18f : 0.25f);
			if (l[1] < 0.001f && target == 0f) l[1] = 0f;
		}
		LEAN.keySet().removeIf(id -> mc.level.getPlayerByUUID(id) == null);
	}

	/** 0 = upright, 1 = fully stretched out. */
	public static float lean(Entity e, float tickDelta) {
		float[] l = LEAN.get(e.getUUID());
		return l == null ? 0f : Mth.lerp(tickDelta, l[0], l[1]);
	}
}
