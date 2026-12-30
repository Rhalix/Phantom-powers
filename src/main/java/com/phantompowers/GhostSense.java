package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.network.GhostSensePayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Your ghost sense goes off (a wisp of icy blue breath) when a ghost comes close (ghosts, ghost bosses and other half-ghosts in ghost form only). */
public final class GhostSense {
	private static final double RANGE = 16;
	private static final int COOLDOWN = 160;
	private static final Map<UUID, Set<Integer>> SEEN = new HashMap<>();
	private static final Map<UUID, Integer> LAST = new HashMap<>();

	private GhostSense() {}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 10 != 0) return;
		GhostState st = GhostState.of(server);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			GhostData d = st.data(p.getUUID());
			if (!d.powers || !p.isAlive() || p.isSpectator()) {
				SEEN.remove(p.getUUID());
				continue;
			}
			List<Entity> near = p.serverLevel().getEntities(p, p.getBoundingBox().inflate(RANGE),
					e -> e.isAlive() && e != d.possessing && isGhost(st, p, e));
			Set<Integer> ids = new HashSet<>();
			for (Entity e : near) ids.add(e.getId());
			Set<Integer> prev = SEEN.getOrDefault(p.getUUID(), Set.of());
			boolean newcomer = false;
			for (Integer id : ids) if (!prev.contains(id)) { newcomer = true; break; }
			SEEN.put(p.getUUID(), ids);
			if (!newcomer) continue;
			int now = server.getTickCount();
			Integer last = LAST.get(p.getUUID());
			if (last != null && now - last < COOLDOWN) continue;
			LAST.put(p.getUUID(), now);
			trigger(p);
		}
	}

	/** Only real ghosts set it off: ghosts, ghost bosses, and other half-ghosts in ghost form (not zombies, creepers and the like). */
	private static boolean isGhost(GhostState st, ServerPlayer self, Entity e) {
		if (e instanceof com.phantompowers.entity.GhostCloneEntity clone && clone.owner().map(self.getUUID()::equals).orElse(false)) return false;
		if (e instanceof AbstractGhostEntity || FrostLogic.isBoss(e)) return true;
		return e instanceof ServerPlayer other && st.data(other.getUUID()).transformed;
	}

	public static void trigger(ServerPlayer p) {
		ServerLevel w = p.serverLevel();
		GhostSensePayload payload = new GhostSensePayload(p.getId());
		for (ServerPlayer viewer : PlayerLookup.around(w, p.position(), 48)) {
			if (ServerPlayNetworking.canSend(viewer, GhostSensePayload.ID)) ServerPlayNetworking.send(viewer, payload);
		}
		w.playSound(null, p.getX(), p.getEyeY(), p.getZ(), ModSounds.GHOST_SENSE, SoundSource.PLAYERS, 0.9f, 1.0f);
	}

	public static void forget(UUID id) {
		SEEN.remove(id);
		LAST.remove(id);
	}
}
