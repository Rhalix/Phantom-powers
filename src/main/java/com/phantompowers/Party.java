package com.phantompowers;

import com.phantompowers.network.PartyPayload;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Parties: invite other players to team up. Party members can't hurt each other (fists, powers, beams, arrows,
 * clones and all). Parties last until everyone leaves or the server restarts.
 */
public final class Party {
	public static final int REFRESH = 0, INVITE = 1, ACCEPT = 2, DECLINE = 3, LEAVE = 4, KICK = 5;
	public static final int MAX_SIZE = 8;
	private static final Map<UUID, UUID> LEADER_OF = new HashMap<>();
	private static final Map<UUID, Set<UUID>> MEMBERS = new HashMap<>();
	private static final Map<UUID, UUID> INVITES = new HashMap<>();
	private static final Map<UUID, Long> INVITE_TIME = new HashMap<>();

	private Party() {}

	public static Set<UUID> partyOf(UUID player) {
		UUID leader = LEADER_OF.get(player);
		return leader == null ? Set.of(player) : MEMBERS.getOrDefault(leader, Set.of(player));
	}

	public static boolean allies(UUID a, UUID b) {
		if (a == null || b == null || a.equals(b)) return false;
		UUID la = LEADER_OF.get(a);
		return la != null && la.equals(LEADER_OF.get(b));
	}

	/** Whoever is really behind this damage: the player, or the owner of their clone / projectile. */
	private static UUID culprit(DamageSource source) {
		Entity e = source.getEntity();
		if (e instanceof ServerPlayer p) return p.getUUID();
		if (e instanceof com.phantompowers.entity.PlayerCloneEntity c) return c.ownerId();
		if (e instanceof net.minecraft.world.entity.TraceableEntity o && o.getOwner() instanceof ServerPlayer p) return p.getUUID();
		return null;
	}

	/** Called from the damage hook: false = this hit is between party members, so cancel it. */
	public static boolean allowDamage(Entity victim, DamageSource source) {
		if (LEADER_OF.isEmpty()) return true;
		UUID target = victim instanceof ServerPlayer p ? p.getUUID()
				: victim instanceof com.phantompowers.entity.PlayerCloneEntity c ? c.ownerId() : null;
		if (target == null) return true;
		return !allies(target, culprit(source));
	}

	public static void handle(ServerPlayer p, int action, String targetName) {
		MinecraftServer server = p.getServer();
		ServerPlayer target = targetName == null || targetName.isEmpty() ? null : server.getPlayerList().getPlayerByName(targetName);
		switch (action) {
			case INVITE -> invite(p, target);
			case ACCEPT -> accept(p);
			case DECLINE -> {
				UUID from = INVITES.remove(p.getUUID());
				if (from != null) {
					ServerPlayer inviter = server.getPlayerList().getPlayer(from);
					if (inviter != null) inviter.displayClientMessage(Component.literal(p.getName().getString() + " declined your party invite.").withStyle(ChatFormatting.GRAY), false);
				}
			}
			case LEAVE -> leave(server, p.getUUID(), true);
			case KICK -> {
				UUID leader = LEADER_OF.get(p.getUUID());
				if (target != null && leader != null && leader.equals(p.getUUID()) && allies(p.getUUID(), target.getUUID())) {
					leave(server, target.getUUID(), false);
					target.displayClientMessage(Component.literal("You were removed from the party.").withStyle(ChatFormatting.YELLOW), false);
				}
			}
			default -> {}
		}
		send(p);
	}

	private static void invite(ServerPlayer p, ServerPlayer target) {
		if (target == null || target == p) {
			p.displayClientMessage(Component.literal("That player isn't online.").withStyle(ChatFormatting.RED), true);
			return;
		}
		if (allies(p.getUUID(), target.getUUID())) {
			p.displayClientMessage(Component.literal(target.getName().getString() + " is already in your party.").withStyle(ChatFormatting.YELLOW), true);
			return;
		}
		if (partyOf(p.getUUID()).size() >= MAX_SIZE) {
			p.displayClientMessage(Component.literal("Your party is full (" + MAX_SIZE + ").").withStyle(ChatFormatting.RED), true);
			return;
		}
		INVITES.put(target.getUUID(), p.getUUID());
		INVITE_TIME.put(target.getUUID(), p.getServer().getTickCount() + 20L * 120);
		p.displayClientMessage(Component.literal("Party invite sent to " + target.getName().getString() + ".").withStyle(ChatFormatting.GREEN), true);
		Component accept = Component.literal("[Accept]").setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).withBold(true)
				.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party accept")));
		Component decline = Component.literal("[Decline]").setStyle(Style.EMPTY.withColor(ChatFormatting.RED)
				.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party decline")));
		target.displayClientMessage(Component.literal(p.getName().getString() + " invited you to their party! ").withStyle(ChatFormatting.AQUA)
				.append(accept).append(Component.literal(" ")).append(decline), false);
		target.serverLevel().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1f, 1.4f);
		send(target);
	}

	private static void accept(ServerPlayer p) {
		UUID from = INVITES.remove(p.getUUID());
		Long until = INVITE_TIME.remove(p.getUUID());
		MinecraftServer server = p.getServer();
		if (from == null || until == null || server.getTickCount() > until) {
			p.displayClientMessage(Component.literal("You don't have a party invite (or it ran out).").withStyle(ChatFormatting.RED), true);
			return;
		}
		ServerPlayer inviter = server.getPlayerList().getPlayer(from);
		if (inviter == null) {
			p.displayClientMessage(Component.literal("They've left the game.").withStyle(ChatFormatting.RED), true);
			return;
		}
		leave(server, p.getUUID(), true);
		UUID leader = LEADER_OF.computeIfAbsent(from, k -> from);
		Set<UUID> set = MEMBERS.computeIfAbsent(leader, k -> new LinkedHashSet<>(List.of(leader)));
		if (set.size() >= MAX_SIZE) {
			p.displayClientMessage(Component.literal("That party is full.").withStyle(ChatFormatting.RED), true);
			return;
		}
		set.add(p.getUUID());
		LEADER_OF.put(p.getUUID(), leader);
		for (UUID id : set) {
			ServerPlayer m = server.getPlayerList().getPlayer(id);
			if (m == null) continue;
			m.displayClientMessage(Component.literal(p.getName().getString() + " joined the party!").withStyle(ChatFormatting.GREEN), false);
			m.serverLevel().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.5f);
			send(m);
		}
	}

	public static void leave(MinecraftServer server, UUID id, boolean announce) {
		UUID leader = LEADER_OF.remove(id);
		if (leader == null) return;
		Set<UUID> set = MEMBERS.get(leader);
		if (set == null) return;
		set.remove(id);
		if (leader.equals(id) && !set.isEmpty()) {
			// hand the party to the next member
			UUID next = set.iterator().next();
			MEMBERS.remove(leader);
			MEMBERS.put(next, set);
			for (UUID m : set) LEADER_OF.put(m, next);
			leader = next;
		}
		if (set.size() <= 1) {
			for (UUID m : set) LEADER_OF.remove(m);
			MEMBERS.remove(leader);
		}
		ServerPlayer me = server.getPlayerList().getPlayer(id);
		String name = me != null ? me.getName().getString() : "Someone";
		for (UUID m : new ArrayList<>(set)) {
			ServerPlayer sp = server.getPlayerList().getPlayer(m);
			if (sp == null) continue;
			if (announce) sp.displayClientMessage(Component.literal(name + " left the party.").withStyle(ChatFormatting.YELLOW), false);
			send(sp);
		}
		if (me != null) send(me);
	}

	public static void send(ServerPlayer p) {
		if (!ServerPlayNetworking.canSend(p, PartyPayload.ID)) return;
		MinecraftServer server = p.getServer();
		List<String> members = new ArrayList<>();
		for (UUID id : partyOf(p.getUUID())) {
			ServerPlayer m = server.getPlayerList().getPlayer(id);
			members.add(m != null ? m.getName().getString() : "(offline)");
		}
		UUID leader = LEADER_OF.get(p.getUUID());
		ServerPlayer lp = leader == null ? null : server.getPlayerList().getPlayer(leader);
		List<String> others = new ArrayList<>();
		for (ServerPlayer o : server.getPlayerList().getPlayers()) {
			if (o != p && !allies(p.getUUID(), o.getUUID())) others.add(o.getName().getString());
		}
		UUID from = INVITES.get(p.getUUID());
		ServerPlayer inviter = from == null ? null : server.getPlayerList().getPlayer(from);
		ServerPlayNetworking.send(p, new PartyPayload(members, lp != null ? lp.getName().getString() : "",
				inviter != null ? inviter.getName().getString() : "", others));
	}

	public static void onLeaveGame(ServerPlayer p) {
		leave(p.getServer(), p.getUUID(), true);
		INVITES.remove(p.getUUID());
	}
}
