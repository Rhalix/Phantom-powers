package com.phantompowers;

import com.phantompowers.entity.BossMoves;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The bigger cutscenes: the dark half-ghost's evil transformation (kind 5) and the origin story, getting
 * your powers inside the Ghost Portal (kind 6). Movement paths are shared with the client so it stays smooth.
 */
public final class Cutscenes {
	public static final int DARK_TICKS = 90, DARK_CHANGE = 80;
	public static final int ORIGIN_TICKS = 110, ORIGIN_BLAST = 58;
	/** 3D tumbling sparks spiralling round the player (drawn by the client). */
	static void sparkSwirl(ServerPlayer p, float band, int color, int count) {
		sendSparks(p.serverLevel(), p.position(), new com.phantompowers.network.SparkPayload(1, p.getId(), 0, 0, 0, color, count, band));
	}

	/** A burst of 3D shards flying out from a point. */
	static void sparkBurst(ServerLevel w, double x, double y, double z, int color, int count) {
		sendSparks(w, new net.minecraft.world.phys.Vec3(x, y, z), new com.phantompowers.network.SparkPayload(0, -1, (float) x, (float) y, (float) z, color, count, 0));
	}

	private static void sendSparks(ServerLevel w, net.minecraft.world.phys.Vec3 at, com.phantompowers.network.SparkPayload pl) {
		for (ServerPlayer v : com.phantompowers.compat.PlayerLookup.around(w, at, 96)) {
			if (com.phantompowers.compat.ServerPlayNetworking.canSend(v, com.phantompowers.network.SparkPayload.ID))
				com.phantompowers.compat.ServerPlayNetworking.send(v, pl);
		}
	}

	private static final DustParticleOptions PINK = new DustParticleOptions(new Vector3f(1f, 0.31f, 0.78f), 1.6f);
	private static final DustParticleOptions BLACK = new DustParticleOptions(new Vector3f(0.08f, 0.02f, 0.1f), 2.0f);

	private Cutscenes() {}

	/** How high you float during the evil transformation. */
	public static double darkLift(int e) {
		return e < DARK_CHANGE ? Math.min(1.4, e * 0.02) : 1.4 * Math.max(0, 1 - (e - DARK_CHANGE) / 10.0);
	}

	/** Origin: lifted up by the surge, then blown out of the portal (distance forward, height). */
	public static double originForward(int e) {
		if (e < ORIGIN_BLAST) return 0;
		double t = e - ORIGIN_BLAST;
		return 2.6 * (1 - Math.exp(-t * 0.25));
	}

	public static double originLift(int e) {
		if (e < 18) return 0;
		if (e < ORIGIN_BLAST) return Math.min(0.7, (e - 18) * 0.03);
		double t = e - ORIGIN_BLAST;
		return Math.max(0, 0.7 + Math.sin(Math.min(Math.PI, t * 0.25)) * 0.5 - t * 0.04);
	}

	// ---------------------------------------------------------------- dark transformation

	public static boolean startDark(ServerPlayer p, GhostData d) {
		if (!(d.dark && d.darkMode) || d.transformed) return false;
		d.cutscene = DARK_TICKS;
		if (p.isUsingItem()) p.releaseUsingItem();
		d.cutsceneKind = 5;
		d.cutsceneToGhost = true;
		d.cutsceneAnchor = p.position();
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 1.0f, 0.5f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(), SoundSource.PLAYERS, 1.5f, 0.6f);
		GhostPowers.syncNow(p);
		return true;
	}

	public static void tickDark(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = DARK_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		Vec3 a = d.cutsceneAnchor == null ? p.position() : d.cutsceneAnchor;
		Vec3 want = a.add(0, darkLift(e), 0);
		if (p.position().distanceToSqr(want) > 4) p.teleportTo(want.x, want.y, want.z);
		p.fallDistance = 0;
		if (e < DARK_CHANGE) {
			// a dark aura winds up around you: black smoke and pink flames spiralling skyward
			float k = e / (float) DARK_CHANGE;
			sparkSwirl(p, (e * 0.045f) % 1f, DarkPowers.PINK, 1 + (int) (k * 3));
			if (e % 2 == 0) {
				double ang = e * 0.35;
				w.sendParticles(BLACK, p.getX() + Math.cos(ang) * 1.2, p.getY() + (e * 0.07) % 2.4, p.getZ() + Math.sin(ang) * 1.2, 1, 0, 0, 0, 0);
			}
			if (e % 3 == 0) w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 0.1, p.getZ(), 4, 0.6, 0.05, 0.6, 0.03);
			if (e % 4 == 0) w.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), a.y + 0.1, p.getZ(), 6, 1.2, 0.05, 1.2, 0.02);
			if (e % 16 == 0) BossMoves.warn(w, a, 1.5 + k * 3.5, 14, DarkPowers.PINK);
			if (e == 20) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.4f, 0.6f);
			if (e == 45) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.4f, 0.5f);
			if (e == 34 || e == 56 || e == 70) strike(w, a.add((w.random.nextDouble() - 0.5) * 7, 0, (w.random.nextDouble() - 0.5) * 7));
			if (e == DARK_CHANGE - 6) GhostPowers.sendRings(p, 20, 0);
		}
		if (e == DARK_CHANGE) {
			// the change: a pink blast rolls outward and you're in your dark form
			GhostPowers.forceTransform(p, d);
			w.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
			w.sendParticles(PINK, p.getX(), p.getY() + 1, p.getZ(), 50, 2.5, 1.2, 2.5, 0.2);
			sparkBurst(w, p.getX(), p.getY() + 1, p.getZ(), DarkPowers.PINK, 70);
			w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 60, 1.5, 1, 1.5, 0.15);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.9f, 1.3f);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8f, 0.8f);
			for (Entity en : w.getEntities(p, new AABB(p.blockPosition()).inflate(5), x -> x instanceof LivingEntity)) {
				Vec3 push = en.position().subtract(p.position()).normalize();
				en.push(push.x * 1.2, 0.5, push.z * 1.2);
				en.hurtMarked = true;
			}
		}
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			d.cutsceneAnchor = null;
			GhostPowers.syncNow(p);
		}
	}

	private static void strike(ServerLevel w, Vec3 at) {
		LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(w);
		if (bolt == null) return;
		bolt.setVisualOnly(true);
		bolt.moveTo(BossMoves.ground(w, at));
		w.addFreshEntity(bolt);
	}

	// ---------------------------------------------------------------- hero transformation

	public static final int HERO_TICKS = 80, HERO_CHANGE = 64;
	private static final DustParticleOptions ECTO = new DustParticleOptions(new Vector3f(0.3f, 1f, 0.5f), 1.6f);
	private static final DustParticleOptions WHITE = new DustParticleOptions(new Vector3f(0.9f, 1f, 0.95f), 1.3f);

	public static double heroLift(int e) {
		return e < HERO_CHANGE ? Math.min(0.9, e * 0.016) : 0.9 * Math.max(0, 1 - (e - HERO_CHANGE) / 14.0);
	}

	/** The hero's own transformation: a calm, building aura, then "I'M GOING GHOST!" and the rings. */
	public static void startHero(ServerPlayer p, GhostData d) {
		d.cutscene = HERO_TICKS;
		if (p.isUsingItem()) p.releaseUsingItem();
		d.cutsceneKind = 7;
		d.cutsceneToGhost = true;
		d.cutsceneAnchor = p.position();
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 1.5f, 0.7f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.0f, 0.8f);
		GhostPowers.syncNow(p);
	}

	public static void tickHero(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = HERO_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		Vec3 a = d.cutsceneAnchor == null ? p.position() : d.cutsceneAnchor;
		Vec3 want = a.add(0, heroLift(e), 0);
		if (p.position().distanceToSqr(want) > 4) p.teleportTo(want.x, want.y, want.z);
		p.fallDistance = 0;
		if (e < HERO_CHANGE) {
			// green energy wells up from the ground and swirls up around you, the wind picking up
			float k = e / (float) HERO_CHANGE;
			sparkSwirl(p, (e * 0.05f) % 1f, 0x5AFF96, 1 + (int) (k * 3));
			if (e % 3 == 0) w.sendParticles(ParticleTypes.END_ROD, p.getX(), a.y + 0.1, p.getZ(), 2, 0.8, 0.05, 0.8, 0.04);
			if (e % 5 == 0) w.sendParticles(ParticleTypes.CLOUD, p.getX(), a.y + 0.1, p.getZ(), 4, 1.0, 0.02, 1.0, 0.03);
			if (e % 16 == 0) BossMoves.warn(w, a, 1.5 + k * 3, 14, 0x55FF88);
			if (e == 30) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.4f, 1.0f);
			if (e == HERO_CHANGE - 10) {
				GhostPowers.sendRings(p, 18, 0);
				w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.PLAYERS, 1.2f, 1.2f);
			}
		}
		if (e == HERO_CHANGE) {
			GhostPowers.forceTransform(p, d);
			w.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
			w.sendParticles(ECTO, p.getX(), p.getY() + 1, p.getZ(), 45, 2.2, 1.2, 2.2, 0.2);
			sparkBurst(w, p.getX(), p.getY() + 1, p.getZ(), 0x5AFF96, 70);
			w.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 40, 0.6, 1, 0.6, 0.3);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.4f, 1.0f);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.7f, 1.4f);
		}
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			d.cutsceneAnchor = null;
			GhostPowers.syncNow(p);
		}
	}

	// ---------------------------------------------------------------- suit up

	public static final int SUIT_TICKS = 84, SUIT_PLATES = 14, SUIT_DONE = 70;

	/** Suiting up: the pack hums to life on your back, then armour plates unfold out of it and lock on around you. */
	public static void startSuit(ServerPlayer p, GhostData d) {
		d.cutscene = SUIT_TICKS;
		if (p.isUsingItem()) p.releaseUsingItem();
		d.cutsceneKind = 8;
		d.cutsceneToGhost = true;
		d.cutsceneAnchor = p.position();
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0f, 1.6f);
		GhostPowers.syncNow(p);
	}

	public static void tickSuit(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = SUIT_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		Vec3 a = d.cutsceneAnchor == null ? p.position() : d.cutsceneAnchor;
		if (p.position().distanceToSqr(a) > 4) p.teleportTo(a.x, a.y, a.z);
		p.fallDistance = 0;
		Vec3 back = p.position().add(Vec3.directionFromRotation(0, p.getVisualRotationYInDegrees()).scale(-0.35)).add(0, 1.2, 0);
		if (e < SUIT_PLATES) {
			// the pack powers up: whirring, sparks and cyan light
			if (e % 2 == 0) w.sendParticles(ParticleTypes.ELECTRIC_SPARK, back.x, back.y, back.z, 3, 0.15, 0.2, 0.15, 0.05);
			if (e == 2) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.0f, 1.4f);
			if (e == 8) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.6f);
		}
		if (e == SUIT_PLATES) GhostPowers.sendRings(p, SUIT_DONE - SUIT_PLATES, 6);
		if (e > SUIT_PLATES && e < SUIT_DONE && e % 4 == 0) {
			// clank... clank... each plate locking into place
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.7f, 0.8f + (e % 12) * 0.05f);
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 0.3 + (e - SUIT_PLATES) / 30.0, p.getZ(), 3, 0.3, 0.1, 0.3, 0.05);
		}
		if (e == SUIT_DONE) {
			if (!d.suitOn) HunterSuit.toggle(p, d, false);
			w.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1.6, p.getZ(), 1, 0, 0, 0, 0);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.8f);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.2f, 0.7f);
		}
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			d.cutsceneAnchor = null;
			GhostPowers.syncNow(p);
		}
	}

	// ---------------------------------------------------------------- changing back (hold V / hold U)

	public static final int HERO_OFF_TICKS = 60, HERO_OFF_CHANGE = 44;
	public static final int DARK_OFF_TICKS = 70, DARK_OFF_CHANGE = 54;
	public static final int SUIT_OFF_TICKS = 70, SUIT_OFF_DONE = 58;

	/** Hero going human: floating gently down while the ghost energy drains out into the ground. */
	public static double heroOffLift(int e) {
		return e < HERO_OFF_CHANGE ? 0.6 * (1 - e / (double) HERO_OFF_CHANGE) : 0;
	}

	/** Dark form letting go: hangs in the air fighting it, then drops. */
	public static double darkOffLift(int e) {
		if (e < 20) return Math.min(0.8, e * 0.04);
		if (e < DARK_OFF_CHANGE) return 0.8;
		return 0.8 * Math.max(0, 1 - (e - DARK_OFF_CHANGE) / 5.0);
	}

	private static void begin(ServerPlayer p, GhostData d, int ticks, int kind) {
		d.cutscene = ticks;
		if (p.isUsingItem()) p.releaseUsingItem();
		d.cutsceneKind = kind;
		d.cutsceneToGhost = false;
		d.cutsceneAnchor = p.position();
		GhostPowers.syncNow(p);
	}

	private static void hold(ServerPlayer p, GhostData d, double lift) {
		Vec3 a = d.cutsceneAnchor == null ? p.position() : d.cutsceneAnchor;
		Vec3 want = a.add(0, lift, 0);
		if (p.position().distanceToSqr(want) > 4) p.teleportTo(want.x, want.y, want.z);
		p.fallDistance = 0;
	}

	private static void finish(ServerPlayer p, GhostData d) {
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			d.cutsceneAnchor = null;
			GhostPowers.syncNow(p);
		}
	}

	public static void startHeroOff(ServerPlayer p, GhostData d) {
		begin(p, d, HERO_OFF_TICKS, 9);
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0f, 1.2f);
	}

	public static void tickHeroOff(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = HERO_OFF_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		hold(p, d, heroOffLift(e));
		if (e < HERO_OFF_CHANGE) {
			// the glow drains down out of you and soaks into the ground
			if (e % 2 == 0) sparkSwirl(p, 1f - (e * 0.04f) % 1f, 0x5AFF96, 2);
			if (e % 4 == 0) w.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.05, p.getZ(), 3, 0.6, 0.02, 0.6, 0.02);
			if (e == HERO_OFF_CHANGE - 18) GhostPowers.sendRings(p, 18, 4);
		}
		if (e == HERO_OFF_CHANGE) {
			GhostPowers.forceHuman(p, d);
			w.sendParticles(WHITE, p.getX(), p.getY() + 1, p.getZ(), 15, 0.5, 0.9, 0.5, 0.02);
			sparkBurst(w, p.getX(), p.getY() + 1, p.getZ(), 0xE8FFF0, 30);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.PLAYERS, 0.8f, 0.6f);
		}
		finish(p, d);
	}

	public static void startDarkOff(ServerPlayer p, GhostData d) {
		begin(p, d, DARK_OFF_TICKS, 10);
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5f, 0.6f);
	}

	public static void tickDarkOff(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = DARK_OFF_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		hold(p, d, darkOffLift(e));
		if (e < DARK_OFF_CHANGE) {
			// the darkness fights to stay: smoke and pink flame tearing off you, a heartbeat, flickers
			float k = e / (float) DARK_OFF_CHANGE;
			w.sendParticles(BLACK, p.getX(), p.getY() + 1, p.getZ(), 3, 0.4, 0.8, 0.4, 0.04);
			w.sendParticles(PINK, p.getX(), p.getY() + 1.2, p.getZ(), 2 + (int) (k * 4), 0.3 + k, 0.6, 0.3 + k, 0.08);
			if (e % 3 == 0) w.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1.6, p.getZ(), 2, 0.3, 0.3, 0.3, 0.05);
			if (e % 12 == 0) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.4f, 0.6f + k * 0.4f);
			if (e == 30) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.7f, 0.6f);
			if (e == DARK_OFF_CHANGE - 16) GhostPowers.sendRings(p, 16, 4);
		}
		if (e == DARK_OFF_CHANGE) {
			// it lets go all at once: the dark aura bursts off you and scatters
			GhostPowers.forceHuman(p, d);
			w.sendParticles(PINK, p.getX(), p.getY() + 1, p.getZ(), 30, 1.5, 1, 1.5, 0.2);
			sparkBurst(w, p.getX(), p.getY() + 1, p.getZ(), DarkPowers.PINK, 50);
			w.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 40, 1, 1, 1, 0.08);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.8f, 0.5f);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.0f, 0.8f);
		}
		finish(p, d);
	}

	public static void startSuitOff(ServerPlayer p, GhostData d) {
		begin(p, d, SUIT_OFF_TICKS, 11);
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.9f, 1.6f);
		GhostPowers.sendRings(p, SUIT_OFF_DONE - 6, 7);
	}

	public static void tickSuitOff(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = SUIT_OFF_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		hold(p, d, 0);
		Vec3 back = p.position().add(Vec3.directionFromRotation(0, p.getVisualRotationYInDegrees()).scale(-0.35)).add(0, 1.2, 0);
		if (e < SUIT_OFF_DONE && e % 4 == 2) {
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.6f, 1.4f - (e % 12) * 0.04f);
		}
		if (e > SUIT_OFF_DONE - 14 && e < SUIT_OFF_DONE + 8 && e % 2 == 0) {
			// the pack vents steam as it folds everything away
			w.sendParticles(ParticleTypes.CLOUD, back.x, back.y + 0.2, back.z, 2, 0.1, 0.05, 0.1, 0.03);
			w.sendParticles(ParticleTypes.CLOUD, back.x, back.y, back.z, 2, 0.12, 0.05, 0.12, 0.02);
		}
		if (e == SUIT_OFF_DONE) {
			if (d.suitOn) HunterSuit.toggle(p, d, false);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 1.0f, 1.2f);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.6f);
		}
		finish(p, d);
	}

	// ---------------------------------------------------------------- origin story

	/** Standing in the portal when it switches on: it surges through you... and you come out half ghost. */
	public static void startOrigin(ServerPlayer p, Vec3 portalCenter, Vec3 front) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.cutscene > 0) return;
		Vec3 out = new Vec3(front.x - portalCenter.x, 0, front.z - portalCenter.z);
		out = out.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : out.normalize();
		Vec3 stand = new Vec3(portalCenter.x, Math.floor(p.getY()), portalCenter.z);
		float yaw = (float) (Math.toDegrees(Math.atan2(-out.x, out.z)));
		p.connection.teleport(stand.x, stand.y, stand.z, yaw, 0f);
		d.cutscene = ORIGIN_TICKS;
		if (p.isUsingItem()) p.releaseUsingItem();
		d.cutsceneKind = 6;
		d.cutsceneToGhost = true;
		d.cutsceneAnchor = stand;
		d.portalCenter = portalCenter;
		st.setDirty();
		GhostPowers.syncNow(p);
	}

	public static void tickOrigin(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = ORIGIN_TICKS - d.cutscene;
		ServerLevel w = p.serverLevel();
		Vec3 a = d.cutsceneAnchor == null ? p.position() : d.cutsceneAnchor;
		Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
		Vec3 want = a.add(look.scale(originForward(e))).add(0, originLift(e), 0);
		if (e < ORIGIN_BLAST && p.position().distanceToSqr(want) > 9) p.teleportTo(want.x, want.y, want.z);
		if (e == ORIGIN_BLAST || e == ORIGIN_BLAST + 2) {
			// the portal blasts you out: a real launch, so you fly across the lab (and stop if you hit something)
			PortalLogic.blockTravel(p, ORIGIN_TICKS);
			p.setDeltaMovement(look.scale(2.4).add(0, 0.85, 0));
			p.hurtMarked = true;
		}
		p.fallDistance = 0;
		Vec3 mid = p.position().add(0, 1, 0);
		if (e < 18) {
			if (e % 3 == 0) w.sendParticles(ParticleTypes.ELECTRIC_SPARK, mid.x, mid.y, mid.z, 4, 0.8, 1, 0.8, 0.1);
			if (e == 1) w.playSound(null, mid.x, mid.y, mid.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 0.6f);
		} else if (e < ORIGIN_BLAST) {
			// green lightning arcs from the frame into you
			if (e % 2 == 0) {
				Vec3 side = new Vec3(-look.z, 0, look.x);
				for (int s = -1; s <= 1; s += 2) {
					Vec3 from = a.add(side.scale(1.4 * s)).add(0, 0.3 + w.random.nextDouble() * 2.4, 0);
					BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) mid.x, (float) mid.y, (float) mid.z, 0x55FF88);
					for (ServerPlayer v : PlayerLookup.around(w, mid, 64)) if (ServerPlayNetworking.canSend(v, BeamPayload.ID)) ServerPlayNetworking.send(v, beam);
				}
			}
			w.sendParticles(GhostPowers.GREEN, mid.x, mid.y, mid.z, 6, 0.4, 0.8, 0.4, 0.05);
			if (e % 5 == 0) w.playSound(null, mid.x, mid.y, mid.z, ModSounds.NET_ZAP, SoundSource.PLAYERS, 1.2f, 0.6f + w.random.nextFloat() * 0.6f);
			if (e == 22) w.playSound(null, mid.x, mid.y, mid.z, SoundEvents.PLAYER_HURT_ON_FIRE, SoundSource.PLAYERS, 1.4f, 0.8f);
		} else if (e == ORIGIN_BLAST) {
			w.sendParticles(ParticleTypes.FLASH, mid.x, mid.y, mid.z, 1, 0, 0, 0, 0);
			w.sendParticles(GhostPowers.GREEN, mid.x, mid.y, mid.z, 50, 1.2, 1.5, 1.2, 0.3);
			sparkBurst(w, mid.x, mid.y, mid.z, 0x5AFF96, 80);
			w.playSound(null, mid.x, mid.y, mid.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2f, 1.4f);
			w.playSound(null, mid.x, mid.y, mid.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2f, 1.0f);
			strike(w, a);
		} else if (e == ORIGIN_BLAST + 18) {
			// you come out of it... different
			GhostPowers.grantPowers(p);
			GhostPowers.forceTransform(p, d);
			GhostPowers.sendRings(p, 20, 0);
			p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("You're half ghost!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
			p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Press V to go ghost / go human").withStyle(ChatFormatting.WHITE)));
			p.displayClientMessage(Component.literal("The portal's energy rewrote you. You have ghost powers!").withStyle(ChatFormatting.GREEN), false);
			p.displayClientMessage(Component.literal("V = go ghost / go human.  R, C, X, Z = your power slots.  G = lock on.  K = Ghost Skills (unlock powers with stat points).").withStyle(ChatFormatting.GRAY), false);
			w.playSound(null, mid.x, mid.y, mid.z, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.PLAYERS, 1.2f, 0.6f);
		}
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			PortalLogic.blockTravel(p, 60);
			p.fallDistance = 0;
			d.cutsceneAnchor = null;
			d.portalCenter = null;
			GhostPowers.syncNow(p);
		}
	}
}
