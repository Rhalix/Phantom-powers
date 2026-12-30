package com.phantompowers.compat;

import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class PlayerLookup {
	private PlayerLookup() {}

	public static Collection<ServerPlayer> all(MinecraftServer server) {
		return server.getPlayerList().getPlayers();
	}

	public static Collection<ServerPlayer> world(ServerLevel level) {
		return level.players();
	}

	public static Collection<ServerPlayer> around(ServerLevel level, Vec3 pos, double radius) {
		List<ServerPlayer> out = new ArrayList<>();
		double r2 = radius * radius;
		for (ServerPlayer p : level.players()) if (p.distanceToSqr(pos) <= r2) out.add(p);
		return out;
	}

	public static Collection<ServerPlayer> around(ServerLevel level, Vec3i pos, double radius) {
		return around(level, Vec3.atCenterOf(pos), radius);
	}

	public static Collection<ServerPlayer> tracking(Entity entity) {
		List<ServerPlayer> out = new ArrayList<>();
		if (entity.level() instanceof ServerLevel sl)
			for (ServerPlayer p : sl.players()) if (p.distanceToSqr(entity) <= 128 * 128) out.add(p);
		return out;
	}
}
