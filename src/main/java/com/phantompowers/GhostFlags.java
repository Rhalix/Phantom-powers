package com.phantompowers;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Who is currently phasing through things. Read by the mixins every tick, so it must be cheap. */
public final class GhostFlags {
	/** Players who turned themselves intangible (server side). */
	public static final Set<UUID> SELF = new HashSet<>();
	/** Entities a ghost turned intangible for a short time (server side). */
	public static final Map<UUID, TempPhase> TEMP = new HashMap<>();
	/** Mobs/players currently being possessed: they float and can't push or be pushed (server side). */
	public static final Set<UUID> HOSTS = new HashSet<>();
	/** Players currently inside a possessed body (server side): hostile mobs leave them alone. */
	public static final Set<UUID> POSSESSORS = new HashSet<>();
	/** Players wearing the deployed Ghost Hunter Suit, as told to this client. */
	public static final Set<UUID> CLIENT_SUITED = java.util.concurrent.ConcurrentHashMap.newKeySet();
	/** Ghost-form players who are flying right now, as told to this client. */
	public static final Set<UUID> CLIENT_FLYING = java.util.concurrent.ConcurrentHashMap.newKeySet();
	public static final net.minecraft.resources.ResourceLocation GHOST_SKIN = new net.minecraft.resources.ResourceLocation("phantom", "textures/entity/ghost_form.png");
	public static final net.minecraft.resources.ResourceLocation SUIT_SKIN = new net.minecraft.resources.ResourceLocation("phantom", "textures/entity/hunter_suit.png");

	/** The skin to draw this player with instead of their own, or null. */
	public static net.minecraft.resources.ResourceLocation clientSkinOverride(Entity e) {
		if (!(e instanceof Player)) return null;
		UUID id = e.getUUID();
		if (!CLIENT_SUITED.isEmpty() && CLIENT_SUITED.contains(id) && (CLIENT_GHOSTS.isEmpty() || !CLIENT_GHOSTS.contains(id))) return suitSkin.apply((Player) e);
		return null;
	}

	/** The (possibly repainted) hunter suit skin for a player; the client swaps in a painted version. */
	public static java.util.function.Function<Player, net.minecraft.resources.ResourceLocation> suitSkin = p -> SUIT_SKIN;

	/** Players with their Ecto Shield up, as told to this client. */
	public static final Set<UUID> CLIENT_SHIELDED = java.util.concurrent.ConcurrentHashMap.newKeySet();
	/** Each player's chosen ghost suit look (missing = classic), as told to this client. */
	public static final java.util.Map<UUID, int[]> CLIENT_SUIT_COLORS = new java.util.concurrent.ConcurrentHashMap<>();
	public static final Set<UUID> CLIENT_DARK = java.util.concurrent.ConcurrentHashMap.newKeySet();
	public static final Set<UUID> CLIENT_ACNE = java.util.concurrent.ConcurrentHashMap.newKeySet();
	public static final Set<UUID> CLIENT_CANNONS = java.util.concurrent.ConcurrentHashMap.newKeySet();
	public static final Set<UUID> CLIENT_AIMING = java.util.concurrent.ConcurrentHashMap.newKeySet();
	/** Players with Ecto Fists switched on, as told to this client. */
	public static final Set<UUID> CLIENT_FISTS = java.util.concurrent.ConcurrentHashMap.newKeySet();
	/** Players in ghost form, as told to this client (for the ghost look). */
	public static final Set<UUID> CLIENT_GHOSTS = java.util.concurrent.ConcurrentHashMap.newKeySet();
	/** Invisible ghosts (server side). */
	public static final Set<UUID> INVISIBLE = new HashSet<>();
	/** Invisible ghosts, as told to this client. Read from the render thread. */
	public static final Set<UUID> CLIENT_INVISIBLE = java.util.concurrent.ConcurrentHashMap.newKeySet();

	/** Set on the client from the sync packet: is the local player intangible? */
	public static volatile boolean clientSelfIntangible;
	/** Set on the client from the sync packet: is the local player holding something intangible? (no sinking then) */
	public static volatile boolean clientSelfHolding;

	/** Server side: players currently holding something intangible. */
	public static final Set<UUID> HOLDERS = new HashSet<>();

	public static boolean isHolding(Entity e) {
		Level w = e.level();
		if (w == null) return false;
		if (w.isClientSide) return clientSelfHolding && e instanceof Player p && p.isLocalPlayer();
		return !HOLDERS.isEmpty() && HOLDERS.contains(e.getUUID());
	}

	public static final class TempPhase {
		public final Entity entity;
		public int ticks;

		public TempPhase(Entity entity, int ticks) {
			this.entity = entity;
			this.ticks = ticks;
		}
	}

	private GhostFlags() {}

	/** Intangible = walks through blocks, takes no damage. */
	public static boolean isIntangible(Entity e) {
		Level w = e.level();
		if (w == null) return false;
		if (w.isClientSide) {
			return clientSelfIntangible && e instanceof Player p && p.isLocalPlayer();
		}
		if (SELF.isEmpty() && TEMP.isEmpty()) return false;
		UUID id = e.getUUID();
		return SELF.contains(id) || TEMP.containsKey(id);
	}

	/** Possessed hosts: float with no collision while the ghost steers them. */
	public static boolean isHost(Entity e) {
		Level w = e.level();
		return w != null && !w.isClientSide && !HOSTS.isEmpty() && HOSTS.contains(e.getUUID());
	}

	/** Should this entity get the glowing see-through ghost look on this client? */
	public static boolean clientGhostLook(Entity e) {
		// Ghost form keeps your own skin; the white suit is drawn on top as a separate layer (not see-through).
		return false;
	}

	public static void clearAll() {
		SELF.clear();
		TEMP.clear();
		HOSTS.clear();
		INVISIBLE.clear();
		POSSESSORS.clear();
		HOLDERS.clear();
	}
}
