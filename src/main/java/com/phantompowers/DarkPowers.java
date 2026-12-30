package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.BossMoves;
import com.phantompowers.entity.EctoConstructEntity;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.network.TornadoPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Iterator;
import java.util.UUID;

/**
 * The dark half-ghost: how you become it (the prototype portal and its ecto acne) and its four powers:
 * Ecto Constructs, Tornado Spin, Ghost Stinger and Energy Absorption.
 */
public final class DarkPowers {
	public static final int ACNE_TICKS = 6000; // five minutes
	private static final float SPIN_DRAIN = 0.35f;

	private DarkPowers() {}

	// ------------------------------------------------------- becoming dark

	/** Prototype portal cutscene length, and the tick the blast goes off. */
	public static final int PORTAL_TICKS = 84, PORTAL_BLAST = 46;

	/** How far you've been pushed back from your starting spot (negative = leaning in toward the portal). Shared with the client. */
	public static double portalKnock(int elapsed) {
		if (elapsed < PORTAL_BLAST) return -Math.min(0.35, elapsed * 0.012);
		double t = elapsed - PORTAL_BLAST;
		return -0.35 + 3.0 * (1 - Math.exp(-t * 0.28));
	}

	/** The little hop as the blast throws you back. */
	public static double portalLift(int elapsed) {
		double t = elapsed - PORTAL_BLAST;
		return t > 0 && t < 11 ? Math.sin(Math.PI * t / 11.0) * 0.7 : 0;
	}

	/** Right-click a placed prototype portal: step up to it, it hums and charges... and blasts you right in the face. */
	public static void startPortalCutscene(ServerPlayer p, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction facing) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.cutscene > 0) return;
		if (d.transformed) GhostPowers.endForm(p, d);
		Vec3 front = Vec3.atBottomCenterOf(pos).add(facing.getStepX() * 2.3, 0, facing.getStepZ() * 2.3);
		float yaw = facing.getOpposite().toYRot();
		p.stopRiding();
		p.connection.teleport(front.x, front.y, front.z, yaw, 12f);
		p.setDeltaMovement(Vec3.ZERO);
		d.cutscene = PORTAL_TICKS;
		d.cutsceneKind = 3;
		d.cutsceneToGhost = false;
		d.cutsceneAnchor = front;
		d.portalCenter = Vec3.atCenterOf(pos);
		GhostPowers.syncNow(p);
	}

	public static void tickPortalCutscene(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = PORTAL_TICKS - d.cutscene;
		Vec3 c = d.portalCenter, a = d.cutsceneAnchor;
		if (c == null || a == null) {
			d.cutscene = 0;
			GhostPowers.syncNow(p);
			return;
		}
		ServerLevel w = p.serverLevel();
		Vec3 back = new Vec3(a.x - c.x, 0, a.z - c.z);
		back = back.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : back.normalize();
		Vec3 side = new Vec3(-back.z, 0, back.x);
		Vec3 want = a.add(back.scale(portalKnock(e))).add(0, portalLift(e), 0);
		// the client moves you smoothly along the path; only step in if you really drift off it
		if (p.position().distanceToSqr(want) > 16) p.teleportTo(want.x, want.y, want.z);
		p.fallDistance = 0;
		Vec3 face = p.getEyePosition();
		if (e < PORTAL_BLAST) {
			// it powers up: a swirl of ecto in the frame, crackling sparks, a rising hum
			float k = e / (float) PORTAL_BLAST;
			int n = 2 + (int) (k * 8);
			for (int i = 0; i < n; i++) {
				double ang = e * 0.45 + i * Math.PI * 2 / n;
				double r = 0.12 + 0.22 * ((e + i * 3) % 10) / 10.0;
				Vec3 at = c.add(side.scale(Math.cos(ang) * r)).add(0, Math.sin(ang) * r * 1.4, 0);
				w.sendParticles(GhostPowers.GREEN, at.x, at.y, at.z, 1, 0, 0, 0, 0);
			}
			if (e % 3 == 0) w.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 0.3, c.z, 1 + (int) (k * 5), 0.35, 0.45, 0.35, 0.15);
			if (e == 1) w.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2f, 0.5f);
			if (e % 8 == 0) w.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.4f, 0.6f + k * 1.3f);
			if (e == PORTAL_BLAST - 14) w.playSound(null, c.x, c.y, c.z, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.3f, 1.2f);
			if (e == PORTAL_BLAST - 6) w.playSound(null, c.x, c.y, c.z, SoundEvents.CREEPER_PRIMED, SoundSource.BLOCKS, 1.0f, 1.4f);
		} else if (e < PORTAL_BLAST + 8) {
			// KA-BLAM: a beam of raw ghost energy right in the face
			Vec3 from = c.add(back.scale(0.15));
			beam(w, from, face, 0x55FF88);
			beam(w, from.add(0, 0.12, 0), face.add(side.scale(0.1)), 0xD0FFE0);
			beam(w, from.add(0, -0.12, 0), face.add(side.scale(-0.1)), 0x22DD66);
			if (e == PORTAL_BLAST) {
				w.sendParticles(ParticleTypes.FLASH, face.x, face.y, face.z, 1, 0, 0, 0, 0);
				w.sendParticles(GhostPowers.GREEN, face.x, face.y, face.z, 120, 0.4, 0.4, 0.4, 0.35);
				w.sendParticles(ParticleTypes.ELECTRIC_SPARK, face.x, face.y, face.z, 50, 0.3, 0.3, 0.3, 0.5);
				w.playSound(null, face.x, face.y, face.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2f, 1.5f);
				w.playSound(null, face.x, face.y, face.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.0f, 1.3f);
				w.playSound(null, face.x, face.y, face.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2f, 0.6f);
			}
		} else if (e < PORTAL_BLAST + 32 && e % 2 == 0) {
			// smoking, singed and glowing
			w.sendParticles(ParticleTypes.LARGE_SMOKE, face.x, face.y + 0.1, face.z, 1, 0.15, 0.1, 0.15, 0.01);
			w.sendParticles(GhostPowers.GREEN, face.x, face.y, face.z, 2, 0.2, 0.2, 0.2, 0.01);
			if (e % 6 == 0) w.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 3, 0.3, 0.6, 0.3, 0.1);
		}
		if (e == PORTAL_BLAST + 22) applyBlast(p, d);
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			d.cutsceneAnchor = null;
			d.portalCenter = null;
			GhostPowers.syncNow(p);
		}
	}

	private static void beam(ServerLevel w, Vec3 from, Vec3 to, int color) {
		BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) to.x, (float) to.y, (float) to.z, color);
		for (ServerPlayer viewer : PlayerLookup.around(w, from, 96)) {
			if (ServerPlayNetworking.canSend(viewer, BeamPayload.ID)) ServerPlayNetworking.send(viewer, beam);
		}
	}

	/** What the blast does to you: humans and half-ghosts alike get ecto acne, and five minutes later turn into the dark half-ghost. */
	public static void applyBlast(ServerPlayer p, GhostData d) {
		GhostState st = GhostState.of(p.getServer());
		ServerLevel w = p.serverLevel();
		p.hurt(w.damageSources().magic(), Math.min(4f, Math.max(0f, p.getHealth() - 1f)));
		p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
		p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
		if (d.dark) {
			p.displayClientMessage(Component.literal("The prototype crackles... your dark side is already awake.").withStyle(ChatFormatting.DARK_RED), false);
			return;
		}
		if (d.acneTicks > 0) {
			p.displayClientMessage(Component.literal("Your ecto acne flares up even worse... just wait it out.").withStyle(ChatFormatting.GREEN), false);
			return;
		}
		d.acneTicks = ACNE_TICKS;
		st.setDirty();
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("ECTO ACNE!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(d.powers
				? "The unstable blast is changing you... wait 5 minutes"
				: "Ghost energy is seeping into you... wait 5 minutes").withStyle(ChatFormatting.GRAY)));
		if (!d.powers) p.displayClientMessage(Component.literal("Your face is covered in glowing green zits... and something inside you is changing.").withStyle(ChatFormatting.GREEN), false);
		GhostPowers.broadcastStates(p.getServer());
		GhostPowers.syncNow(p);
	}

	/** Clear ecto acne. finish = skip the wait and turn dark right now; otherwise it just goes away (no change). */
	public static void endAcne(ServerPlayer p, boolean finish) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.acneTicks <= 0 && !finish) return;
		d.acneTicks = 0;
		st.setDirty();
		if (finish) {
			if (!d.dark) finishAcne(p, d);
		} else {
			ServerLevel w = p.serverLevel();
			w.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getEyeY(), p.getZ(), 12, 0.3, 0.3, 0.3, 0);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 1f, 1.2f);
			p.displayClientMessage(Component.literal("Your ecto acne clears right up. Whatever it was doing to you has stopped.").withStyle(ChatFormatting.GREEN), false);
			GhostPowers.broadcastStates(p.getServer());
		}
		GhostPowers.syncNow(p);
	}

	private static void finishAcne(ServerPlayer p, GhostData d) {
		boolean wasHuman = !d.powers;
		if (wasHuman) GhostPowers.grantPowers(p);
		d.dark = true;
		d.darkMode = true;
		d.suitColors = SuitColors.VILLAIN.clone();
		ServerLevel w = p.serverLevel();
		w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 80, 0.6, 1, 0.6, 0.1);
		w.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 60, 0.6, 1, 0.6, 0.05);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.8f, 1.4f);
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Your dark side awakens").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("New dark powers can be unlocked in Ghost Skills").withStyle(ChatFormatting.GRAY)));
		if (wasHuman) p.displayClientMessage(Component.literal("The blast turned you into a half-ghost... a DARK one. Press V to go ghost!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
		p.displayClientMessage(Component.literal("The ecto acne is gone... and so is your old self. Go ghost to take your dark form. "
				+ "(You can switch back in Ghost Skills.)").withStyle(ChatFormatting.DARK_RED), false);
		GhostPowers.broadcastStates(p.getServer());
	}

	public static void toggleDarkMode(ServerPlayer p, GhostData d) {
		if (!d.dark) return;
		d.darkMode = !d.darkMode;
		if (d.transformed) GhostPowers.endForm(p, d);
		GhostPowers.bar(p, d.darkMode ? "You'll go ghost in your DARK form." : "You'll go ghost in your hero form.", d.darkMode ? ChatFormatting.DARK_RED : ChatFormatting.GREEN);
		GhostPowers.broadcastStates(p.getServer());
		GhostPowers.syncNow(p);
	}

	// ----------------------------------------------------------------- tick

	public static void tick(ServerPlayer p, GhostData d) {
		if (d.constructCooldown > 0) d.constructCooldown--;
		if (d.stingCooldown > 0) d.stingCooldown--;
		if (d.absorbCooldown > 0) d.absorbCooldown--;
		ServerLevel w = p.serverLevel();
		if (d.acneTicks > 0) {
			d.acneTicks--;
			// the acne flares: little bursts, dizzy spells, and your powers glitch
			if (p.tickCount % 120 == 0) w.sendParticles(GhostPowers.GREEN, p.getX(), p.getEyeY(), p.getZ(), 8, 0.2, 0.15, 0.2, 0.02);
			if (p.tickCount % 900 == 450) {
				p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
				GhostPowers.bar(p, "Your ecto acne throbs... (" + (d.acneTicks / 1200 + 1) + " min left)", ChatFormatting.GREEN);
			}
			if (d.acneTicks % 1200 == 0 && d.acneTicks > 0) GhostPowers.syncNow(p);
			if (d.acneTicks == 0) finishAcne(p, d);
		}
		if (d.spinCooldown > 0) d.spinCooldown--;
		if (d.dashTarget != null) tickDash(p, d, w);
		if (d.stingTarget != null) tickSting(p, d, w);
		if (d.absorbTicks > 0) {
			d.absorbTicks--;
			Vec3 c = p.position().add(0, 1, 0);
			for (int i = 0; i < 3; i++) {
				double a = w.random.nextDouble() * Math.PI * 2, b = (w.random.nextDouble() - 0.5) * Math.PI;
				Vec3 from = c.add(Math.cos(a) * Math.cos(b) * 2.2, Math.sin(b) * 2.2, Math.sin(a) * Math.cos(b) * 2.2);
				Vec3 v = c.subtract(from).scale(0.15);
				w.sendParticles(ParticleTypes.END_ROD, from.x, from.y, from.z, 0, v.x, v.y, v.z, 1);
			}
			// soak up projectiles flying at you
			for (Projectile pr : w.getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(3), pr -> pr.getOwner() != p)) {
				w.sendParticles(ParticleTypes.END_ROD, pr.getX(), pr.getY(), pr.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
				pr.discard();
				gain(p, d, 4f);
			}
			if (d.absorbTicks == 0) GhostPowers.bar(p, "Energy absorption fades.", ChatFormatting.GRAY);
		}
	}

	public static void endForm(ServerPlayer p, GhostData d) {
		d.spinning = false;
		d.stingTarget = null;
		d.dashTarget = null;
		d.absorbTicks = 0;
	}

	// ------------------------------------------------------- ecto constructs

	public static void construct(ServerPlayer p, GhostData d) {
		if (d.constructCooldown > 0) {
			GhostPowers.bar(p, "Your constructs need a moment... (" + (d.constructCooldown / 20 + 1) + "s)", ChatFormatting.GRAY);
			return;
		}
		if (d.energy < 25) {
			GhostPowers.bar(p, "Not enough ghost energy!", ChatFormatting.RED);
			return;
		}
		d.energy -= 25;
		d.constructCooldown = 60;
		ServerLevel w = p.serverLevel();
		Entity target = GhostPowers.aimEntity(p, d, 28);
		Vec3 at = target != null ? target.position() : GhostPowers.aimPoint(p, 28);
		at = BossMoves.ground(w, at);
		EctoConstructEntity c = com.phantompowers.ModEntities.ECTO_CONSTRUCT.create(w);
		if (c == null) return;
		c.setup(p, d.constructKind, at, target instanceof LivingEntity le ? le : null);
		d.constructKind = (d.constructKind + 1) % EctoConstructEntity.KINDS;
		w.addFreshEntity(c);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.2f, 0.7f);
		w.playSound(null, at.x, at.y, at.z, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.2f, 0.8f);
	}

	// ----------------------------------------------------------- tornado spin

	/** Dark Tornado: fly round and round in a tight circle to whip up a twister, then send it off. */
	public static final int SPIN_TICKS = 56;
	public static final double SPIN_RADIUS = 3.2;
	/** The pink colour of every dark-form beam and ring. */
	public static final int PINK = 0xFF4FC8;

	/** Where the circling player should be at a given tick (shared with the client so it moves smoothly). */
	public static Vec3 spinPos(Vec3 center, int elapsed) {
		double a = elapsed * 0.42;
		double r = SPIN_RADIUS * Math.min(1.0, 0.4 + elapsed / 10.0);
		double lift = Math.min(2.2, elapsed * 0.06);
		return center.add(Math.cos(a) * r, lift, Math.sin(a) * r);
	}

	public static void toggleSpin(ServerPlayer p, GhostData d) {
		if (d.cutscene > 0) return;
		if (d.spinCooldown > 0) {
			GhostPowers.bar(p, "Your next tornado needs a moment... (" + (d.spinCooldown / 20 + 1) + "s)", ChatFormatting.GRAY);
			return;
		}
		if (d.energy < 30) {
			GhostPowers.bar(p, "Not enough ghost energy!", ChatFormatting.RED);
			return;
		}
		d.energy -= 30;
		d.spinCooldown = 240;
		Vec3 look = p.getViewVector(1f);
		Vec3 flat = new Vec3(look.x, 0, look.z);
		flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : flat.normalize();
		d.spinDir = flat;
		// circle around a spot just in front of you
		d.cutsceneAnchor = p.position().add(flat.scale(SPIN_RADIUS));
		d.cutscene = SPIN_TICKS;
		d.cutsceneKind = 4;
		d.cutsceneToGhost = false;
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.WAIL_TORNADO, SoundSource.PLAYERS, 1.2f, 0.8f);
		GhostPowers.syncNow(p);
	}

	public static void tickSpinCutscene(ServerPlayer p, GhostData d) {
		d.cutscene--;
		int e = SPIN_TICKS - d.cutscene;
		Vec3 c = d.cutsceneAnchor;
		if (c == null) {
			d.cutscene = 0;
			return;
		}
		ServerLevel w = p.serverLevel();
		Vec3 want = spinPos(c, e);
		if (p.position().distanceToSqr(want) > 25) p.teleportTo(want.x, want.y, want.z);
		p.fallDistance = 0;
		float scale = 0.25f + 0.75f * e / (float) SPIN_TICKS;
		sendTwister(w, 1_000_000 + p.getId(), c, e, false, scale);
		// a pink streak follows you round the circle
		w.sendParticles(PINK_DUST, p.getX(), p.getY() + 1, p.getZ(), 3, 0.2, 0.3, 0.2, 0);
		if (e % 6 == 0) w.playSound(null, c.x, c.y, c.z, SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 0.6f, 0.8f + e / 80f);
		pull(w, p, c, 2.5 + 3.0 * scale, e % 8 == 0 ? 3f : 0f);
		if (d.cutscene <= 0) {
			d.cutscene = 0;
			d.cutsceneAnchor = null;
			TWISTERS.add(new Twister(p.getUUID(), w, 1_000_000 + p.getId(), c, d.spinDir, 110));
			w.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.2f, 0.6f);
			GhostPowers.bar(p, "Your tornado tears off across the ground!", ChatFormatting.LIGHT_PURPLE);
			GhostPowers.syncNow(p);
		}
	}

	private static final net.minecraft.core.particles.DustParticleOptions PINK_DUST =
			new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1f, 0.31f, 0.78f), 1.4f);

	/** A launched tornado roaming forward on its own. */
	private static final class Twister {
		final UUID owner;
		final ServerLevel world;
		final int id;
		Vec3 pos, dir;
		int life, age;

		Twister(UUID owner, ServerLevel world, int id, Vec3 pos, Vec3 dir, int life) {
			this.owner = owner;
			this.world = world;
			this.id = id;
			this.pos = pos;
			this.dir = dir;
			this.life = life;
		}
	}

	private static final java.util.List<Twister> TWISTERS = new java.util.ArrayList<>();

	/** Moves the launched tornadoes (called every server tick). */
	public static void tickTwisters() {
		var it = TWISTERS.iterator();
		while (it.hasNext()) {
			Twister t = it.next();
			t.age++;
			// drift forward, weaving a little, hugging the ground
			Vec3 side = new Vec3(-t.dir.z, 0, t.dir.x).scale(Math.sin(t.age * 0.15) * 0.12);
			Vec3 next = t.pos.add(t.dir.scale(0.32)).add(side);
			Vec3 ground = com.phantompowers.entity.BossMoves.ground(t.world, next);
			t.pos = new Vec3(next.x, ground.y, next.z);
			boolean done = t.age >= t.life;
			sendTwister(t.world, t.id, t.pos, SPIN_TICKS + t.age, done, done ? 1f : 1f);
			ServerPlayer owner = t.world.getServer().getPlayerList().getPlayer(t.owner);
			pull(t.world, owner, t.pos, 5.5, t.age % 8 == 0 ? 4f : 0f);
			if (t.age % 10 == 0) t.world.playSound(null, t.pos.x, t.pos.y, t.pos.z, SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 0.9f, 0.7f);
			if (done) it.remove();
		}
	}

	private static void sendTwister(ServerLevel w, int id, Vec3 at, int age, boolean done, float scale) {
		TornadoPayload msg = new TornadoPayload(id, at.x, at.y - 0.3, at.z, age, done, scale);
		for (ServerPlayer v : PlayerLookup.around(w, at, 128)) {
			if (ServerPlayNetworking.canSend(v, TornadoPayload.ID)) ServerPlayNetworking.send(v, msg);
		}
	}

	/** Suck things in and whirl them round (never the tornado's owner or their clones). */
	private static void pull(ServerLevel w, ServerPlayer owner, Vec3 c, double radius, float damage) {
		for (Entity e : w.getEntities(owner, new AABB(c, c).inflate(radius, 6, radius), e -> (e instanceof LivingEntity || e instanceof net.minecraft.world.entity.item.ItemEntity)
				&& !(e instanceof com.phantompowers.entity.GhostCloneEntity) && !(e instanceof com.phantompowers.entity.PlayerCloneEntity))) {
			if (e instanceof Player pl && pl.isCreative()) continue;
			Vec3 to = new Vec3(c.x - e.getX(), 0, c.z - e.getZ());
			double dist = Math.max(0.3, to.length());
			if (dist > radius) continue;
			Vec3 in = to.scale(1 / dist), around = new Vec3(-in.z, 0, in.x);
			e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(in.x * 0.18 + around.x * 0.5, 0.2, in.z * 0.18 + around.z * 0.5));
			e.hurtMarked = true;
			e.fallDistance = 0;
			if (damage > 0 && e instanceof LivingEntity) e.hurt(owner != null ? w.damageSources().indirectMagic(owner, owner) : w.damageSources().magic(), damage);
		}
	}

	// ----------------------------------------------------------- ghost stinger

	/** Ghost Stinger: lock onto someone, dash straight at them, grab them and shock them with ecto-electricity. */
	public static void stinger(ServerPlayer p, GhostData d) {
		if (d.stingCooldown > 0) {
			GhostPowers.bar(p, "The stinger is recharging... (" + (d.stingCooldown / 20 + 1) + "s)", ChatFormatting.GRAY);
			return;
		}
		if (d.stingTarget != null || d.dashTarget != null) return;
		Entity t = GhostPowers.aimEntity(p, d, 20);
		if (!(t instanceof LivingEntity) || t.distanceToSqr(p) > 400) {
			GhostPowers.bar(p, "Look at someone to dash at them.", ChatFormatting.GRAY);
			return;
		}
		if (d.energy < 20) {
			GhostPowers.bar(p, "Not enough ghost energy!", ChatFormatting.RED);
			return;
		}
		d.energy -= 20;
		d.stingCooldown = 160;
		d.dashTarget = t;
		d.dashTicks = 16;
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.2f, 1.4f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.PLAYERS, 1.2f, 1.2f);
	}

	/** The dash: rocket toward the target, leaving a pink streak; grab them when you get there. */
	private static void tickDash(ServerPlayer p, GhostData d, ServerLevel w) {
		Entity t = d.dashTarget;
		if (t == null || t.isRemoved() || !t.isAlive() || !d.transformed || --d.dashTicks < 0) {
			d.dashTarget = null;
			if (t != null && d.dashTicks < 0) GhostPowers.bar(p, "They slipped away!", ChatFormatting.GRAY);
			return;
		}
		Vec3 to = t.position().add(0, t.getBbHeight() * 0.4, 0).subtract(p.position().add(0, 0.9, 0));
		double dist = to.length();
		if (dist < 2.4) {
			d.dashTarget = null;
			grab(p, d, t);
			return;
		}
		Vec3 v = to.scale(Math.min(1.9, dist) / dist);
		p.setDeltaMovement(v);
		p.hurtMarked = true;
		p.fallDistance = 0;
		w.sendParticles(PINK_DUST, p.getX(), p.getY() + 1, p.getZ(), 6, 0.25, 0.4, 0.25, 0);
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 3, 0.2, 0.3, 0.2, 0.05);
	}

	private static void grab(ServerPlayer p, GhostData d, Entity t) {
		d.stingTarget = t;
		d.stingTicks = 40;
		p.setDeltaMovement(Vec3.ZERO);
		p.hurtMarked = true;
		if (t instanceof Mob m) m.setNoAi(true);
		if (t instanceof ServerPlayer tp) tp.displayClientMessage(Component.literal(p.getName().getString() + " grabbed you with a Ghost Stinger!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1.2f, 1.6f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.2f, 0.7f);
	}

	private static void tickSting(ServerPlayer p, GhostData d, ServerLevel w) {
		Entity t = d.stingTarget;
		if (t.isRemoved() || !t.isAlive() || t.level() != w || --d.stingTicks < 0 || !d.transformed) {
			release(p, d, t, false);
			return;
		}
		// hold them up in front of you
		Vec3 hold = p.getEyePosition().add(p.getViewVector(1f).scale(2.0)).subtract(0, t.getBbHeight() * 0.6, 0);
		if (t instanceof ServerPlayer tp) {
			if (tp.distanceToSqr(hold) > 0.09) tp.teleportTo(hold.x, hold.y, hold.z);
		} else {
			t.moveTo(hold.x, hold.y, hold.z, t.getYRot(), t.getXRot());
		}
		t.setDeltaMovement(Vec3.ZERO);
		t.fallDistance = 0;
		if (d.stingTicks % 4 == 0) {
			Vec3 hand = p.getEyePosition().add(p.getViewVector(1f).scale(0.7)).add(0, -0.3, 0);
			Vec3 mid = t.position().add(0, t.getBbHeight() * 0.5, 0);
			BeamPayload beam = new BeamPayload((float) hand.x, (float) hand.y, (float) hand.z, (float) mid.x, (float) mid.y, (float) mid.z, PINK);
			for (ServerPlayer v : PlayerLookup.around(w, hand, 64)) if (ServerPlayNetworking.canSend(v, BeamPayload.ID)) ServerPlayNetworking.send(v, beam);
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, mid.x, mid.y, mid.z, 12, 0.4, 0.5, 0.4, 0.2);
			w.sendParticles(PINK_DUST, mid.x, mid.y, mid.z, 6, 0.3, 0.4, 0.3, 0.05);
			t.hurt(w.damageSources().indirectMagic(p, p), 2.5f);
			w.playSound(null, mid.x, mid.y, mid.z, ModSounds.NET_ZAP, SoundSource.PLAYERS, 0.9f, 0.8f + w.random.nextFloat() * 0.3f);
		}
		if (d.stingTicks == 0) release(p, d, t, true);
	}

	private static void release(ServerPlayer p, GhostData d, Entity t, boolean finished) {
		d.stingTarget = null;
		if (t instanceof Mob m) m.setNoAi(false);
		if (!finished || t == null || !t.isAlive()) return;
		Vec3 push = t.position().subtract(p.position()).normalize();
		t.push(push.x * 1.2, 0.4, push.z * 1.2);
		t.hurtMarked = true;
		// a half-ghost gets shocked right out of ghost form
		if (t instanceof ServerPlayer tp) {
			GhostData td = GhostState.of(tp.getServer()).data(tp.getUUID());
			if (td.transformed) {
				GhostPowers.endForm(tp, td);
				td.exhaust = Math.max(td.exhaust, 200);
				tp.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Shocked human!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
				p.displayClientMessage(Component.literal("You shocked " + tp.getName().getString() + " right out of ghost form!").withStyle(ChatFormatting.DARK_RED), true);
				GhostPowers.syncNow(tp);
			}
		}
	}

	// ------------------------------------------------------ energy absorption

	public static void absorb(ServerPlayer p, GhostData d) {
		if (d.absorbCooldown > 0) {
			GhostPowers.bar(p, "Can't absorb again yet... (" + (d.absorbCooldown / 20 + 1) + "s)", ChatFormatting.GRAY);
			return;
		}
		d.absorbTicks = 120;
		d.absorbCooldown = 360;
		GhostPowers.bar(p, "Energy Absorption! Magic, fire, blasts and lightning now feed you.", ChatFormatting.DARK_GREEN);
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.2f, 0.5f);
	}

	private static void gain(ServerPlayer p, GhostData d, float amount) {
		d.energy = Math.min(GhostPowers.MAX_ENERGY, d.energy + amount * 4f);
		p.heal(amount * 0.5f);
		d.syncTimer = 0;
	}

	/** While absorbing, energy-type hits are eaten instead of hurting. Returns true when the hit was absorbed. */
	public static boolean absorbs(ServerPlayer p, DamageSource source, float amount) {
		GhostData d = GhostState.of(p.getServer()).data(p.getUUID());
		if (d.absorbTicks <= 0 || amount <= 0) return false;
		boolean energy = source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)
				|| source.is(DamageTypeTags.IS_LIGHTNING) || source.is(DamageTypeTags.WITCH_RESISTANT_TO)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.SONIC_BOOM) || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC);
		if (!energy) return false;
		gain(p, d, amount);
		ServerLevel w = p.serverLevel();
		w.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 12, 0.5, 0.6, 0.5, 0.05);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2f, 0.6f);
		p.clearFire();
		return true;
	}

	@SuppressWarnings("unused")
	private static boolean isGhost(Entity e) {
		return e instanceof AbstractGhostEntity;
	}

	@SuppressWarnings("unused")
	private static AABB box(Vec3 c, double r) {
		return new AABB(c, c).inflate(r);
	}
}
