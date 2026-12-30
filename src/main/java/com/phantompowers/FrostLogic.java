package com.phantompowers;

import com.phantompowers.entity.BossMoves;
import com.phantompowers.entity.CrateKingEntity;
import com.phantompowers.entity.GhostJailerEntity;
import com.phantompowers.entity.VoltageEntity;
import com.phantompowers.entity.WishkeeperEntity;
import com.phantompowers.network.EntityFxPayload;
import com.phantompowers.network.ShockwavePayload;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Frost Breath: hold the key to breathe an icy blast. Whatever stays in it freezes solid,
 * and a frozen enemy on low health shatters into pieces when you punch it.
 */
public final class FrostLogic {
	public static final float START_COST = 10f;
	private static final float DRAIN = 0.45f;
	private static final int MAX_TICKS = 160;
	private static final float FREEZE_AT = 40f;
	private static final DustColorTransitionOptions FROST =
			new DustColorTransitionOptions(new Vector3f(1f, 1f, 1f), new Vector3f(0.55f, 0.85f, 1f), 1.1f);

	private static final class Freeze {
		final LivingEntity e;
		float buildup;
		int frozen;
		boolean aiSaved;
		boolean prevAi;
		Vec3 at;

		Freeze(LivingEntity e) {
			this.e = e;
		}
	}

	private static final Map<UUID, Freeze> MAP = new HashMap<>();
	private static int[] lastHosts = new int[0];
	private static int[] lastFrozen = new int[0];
	private static int syncTimer;

	private FrostLogic() {}

	public static boolean isBoss(Entity e) {
		return e instanceof GhostJailerEntity || e instanceof CrateKingEntity || e instanceof VoltageEntity || e instanceof WishkeeperEntity
				|| e instanceof com.phantompowers.entity.RevEntity || e instanceof com.phantompowers.entity.RoxyEntity
				|| (e instanceof com.phantompowers.entity.ShadeEntity s && s.isBoss()) || e instanceof com.phantompowers.entity.DoloraEntity
				|| e instanceof com.phantompowers.entity.ChefGhoulashEntity || e instanceof com.phantompowers.entity.RageWyvernEntity
				|| e instanceof com.phantompowers.entity.CollectorEntity;
	}

	public static boolean isFrozen(Entity e) {
		Freeze f = MAP.get(e.getUUID());
		return f != null && f.frozen > 0;
	}

	// ------------------------------------------------------------------ breath

	public static void start(ServerPlayer p, GhostData d) {
		if (d.frostTicks > 0) return;
		if (d.frostCooldown > 0) {
			GhostPowers.bar(p, "Your breath needs to warm up... (" + (d.frostCooldown / 20 + 1) + "s)", ChatFormatting.AQUA);
			return;
		}
		if (d.energy < START_COST) {
			GhostPowers.bar(p, "Not enough ghost energy!", ChatFormatting.RED);
			return;
		}
		d.energy -= START_COST;
		d.frostHeld = true;
		d.frostTicks = 1;
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0f, 0.6f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.POWDER_SNOW_STEP, SoundSource.PLAYERS, 1.0f, 0.7f);
		GhostPowers.bar(p, "FROST BREATH! (hold to keep breathing)", ChatFormatting.AQUA);
	}

	public static void tickBreath(ServerPlayer p, GhostData d) {
		if (d.frostCooldown > 0) d.frostCooldown--;
		if (d.frostTicks <= 0) return;
		boolean keep = d.transformed && p.isAlive() && d.energy > 0 && d.frostHeld && d.frostTicks < MAX_TICKS && d.possessing == null;
		if (!keep) {
			d.frostCooldown = 40 + d.frostTicks / 3;
			d.frostTicks = 0;
			d.frostHeld = false;
			return;
		}
		d.frostTicks++;
		d.energy = Math.max(0, d.energy - DRAIN);
		breathe(p.serverLevel(), p, p.getEyePosition().add(0, -0.18, 0), p.getViewVector(1f), d.frostTicks);
	}

	/** One tick of icy breath from {@code mouth} along {@code dir}. Used by players (and anything else that breathes frost). */
	public static void breathe(ServerLevel w, LivingEntity src, Vec3 mouth, Vec3 dir, int t) {
		Vec3 from = mouth.add(dir.scale(0.35));
		var rnd = w.random;
		// The breath: a widening cone of frost, snowflakes and icy mist
		for (int i = 0; i < 7; i++) {
			double d = rnd.nextDouble() * 8.0;
			double spread = 0.08 + d * 0.17;
			Vec3 at = from.add(dir.scale(d)).add((rnd.nextDouble() - 0.5) * spread * 2, (rnd.nextDouble() - 0.5) * spread * 2, (rnd.nextDouble() - 0.5) * spread * 2);
			w.sendParticles(FROST, at.x, at.y, at.z, 1, 0, 0, 0, 0);
			w.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 0, dir.x, dir.y, dir.z, 0.25 + rnd.nextDouble() * 0.2);
		}
		w.sendParticles(ParticleTypes.CLOUD, from.x, from.y, from.z, 0, dir.x, dir.y, dir.z, 0.15);
		if (t % 3 == 0) w.sendParticles(ParticleTypes.WHITE_ASH, from.x, from.y, from.z, 6, 0.4, 0.4, 0.4, 0.02);
		if (t % 7 == 0) {
			w.playSound(null, from.x, from.y, from.z, SoundEvents.POWDER_SNOW_STEP, SoundSource.PLAYERS, 1.2f, 0.6f);
			w.playSound(null, from.x, from.y, from.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.6f, 1.5f);
		}
		if (t % 2 != 0) return;
		// Freeze whatever is in the cone
		for (Entity e : w.getEntities(src, new AABB(from, from).inflate(8.5), e -> e instanceof LivingEntity && e.isAlive())) {
			if (GhostFlags.HOSTS.contains(e.getUUID())) continue;
			Vec3 dv = e.position().add(0, e.getBbHeight() / 2, 0).subtract(from);
			double len = dv.length();
			if (len > 8.5 || len < 0.05 || dv.scale(1 / len).dot(dir) < 0.78) continue;
			addFreeze(w, (LivingEntity) e, src, isBoss(e) ? 1.5f : 5f);
		}
		// Water in the breath freezes over
		for (int i = 1; i <= 7; i += 2) {
			BlockPos bp = BlockPos.containing(from.add(dir.scale(i)));
			for (BlockPos q : new BlockPos[]{bp, bp.below()}) {
				if (w.getBlockState(q).is(Blocks.WATER) && w.getBlockState(q).getValue(LiquidBlock.LEVEL) == 0 && w.getBlockState(q.above()).isAir()) {
					w.setBlockAndUpdate(q, Blocks.FROSTED_ICE.defaultBlockState());
				}
			}
		}
	}

	private static void addFreeze(ServerLevel w, LivingEntity e, LivingEntity by, float amount) {
		Freeze f = MAP.computeIfAbsent(e.getUUID(), k -> new Freeze(e));
		e.clearFire();
		e.setTicksFrozen(Math.max(e.getTicksFrozen(), Math.min(e.getTicksRequiredToFreeze() + 20, e.getTicksFrozen() + 12)));
		if (f.frozen > 0) {
			f.frozen = Math.max(f.frozen, isBoss(e) ? 30 : 120);
			return;
		}
		f.buildup += amount;
		e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, Math.min(4, (int) (f.buildup / 10))), by);
		if (f.buildup >= FREEZE_AT) freezeSolid(w, f, by);
	}

	private static void freezeSolid(ServerLevel w, Freeze f, LivingEntity by) {
		LivingEntity e = f.e;
		f.frozen = isBoss(e) ? 30 : 120;
		f.at = e.position();
		if (e instanceof Mob mob && !f.aiSaved) {
			f.prevAi = mob.isNoAi();
			f.aiSaved = true;
			mob.setNoAi(true);
		}
		w.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 1.5f, 0.6f);
		w.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5f, 1.4f);
		w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
				e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 30, e.getBbWidth() / 2, e.getBbHeight() / 2, e.getBbWidth() / 2, 0.1);
		if (e instanceof ServerPlayer sp) {
			sp.displayClientMessage(Component.literal("You're frozen solid!").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
		}
		if (by instanceof ServerPlayer bp && !isBoss(e)) {
			GhostPowers.bar(bp, e.getName().getString() + " is frozen solid! Punch it when it's weak to shatter it.", ChatFormatting.AQUA);
		}
	}

	private static void thaw(Freeze f) {
		LivingEntity e = f.e;
		if (e instanceof Mob mob && f.aiSaved) mob.setNoAi(f.prevAi);
		f.aiSaved = false;
		f.frozen = 0;
		f.buildup = 0;
		if (e.level() instanceof ServerLevel w && e.isAlive()) {
			w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
					e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 20, e.getBbWidth() / 2, e.getBbHeight() / 2, e.getBbWidth() / 2, 0.1);
			w.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 1.0f, 1.2f);
		}
	}

	// ------------------------------------------------------------------ shatter

	/** A punch on a frozen, badly hurt enemy shatters it. Returns true if it shattered. */
	public static boolean tryShatter(ServerPlayer attacker, LivingEntity target) {
		Freeze f = MAP.get(target.getUUID());
		if (f == null || f.frozen <= 0 || isBoss(target)) return false;
		if (target.getHealth() > Math.max(6f, target.getMaxHealth() * 0.35f)) return false;
		shatter(attacker.serverLevel(), target, attacker);
		return true;
	}

	public static void shatter(ServerLevel w, LivingEntity target, ServerPlayer by) {
		Freeze f = MAP.remove(target.getUUID());
		if (f != null && target instanceof Mob mob && f.aiSaved) mob.setNoAi(f.prevAi);
		double x = target.getX(), y = target.getY() + target.getBbHeight() / 2, z = target.getZ();
		double wd = target.getBbWidth() / 2 + 0.2, ht = target.getBbHeight() / 2 + 0.2;
		// Burst of ice chunks, glittering frost and a ring of cold
		w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()), x, y, z, 120, wd, ht, wd, 0.35);
		w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), x, y, z, 60, wd, ht, wd, 0.5);
		w.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 80, wd, ht, wd, 0.35);
		w.sendParticles(FROST, x, y, z, 60, wd * 1.5, ht, wd * 1.5, 0);
		w.sendParticles(ParticleTypes.END_ROD, x, y, z, 20, wd, ht, wd, 0.15);
		w.sendParticles(ParticleTypes.FLASH, x, y, z, 1, 0, 0, 0, 0);
		Vec3 ground = BossMoves.ground(w, target.position());
		BossMoves.send(w, new ShockwavePayload((float) ground.x, (float) ground.y, (float) ground.z, 0, 1, 0, 3.5f, 0xAEEBFF, 1));
		w.playSound(null, x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 2.0f, 0.6f);
		w.playSound(null, x, y, z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 2.0f, 0.8f);
		w.playSound(null, x, y, z, SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.5f, 0.5f);
		target.setTicksFrozen(0);
		target.hurt(by != null ? w.damageSources().playerAttack(by) : w.damageSources().freeze(), 10000f);
		if (by != null) GhostPowers.bar(by, "SHATTERED!", ChatFormatting.AQUA);
	}

	// ------------------------------------------------------------------ tick

	public static void tick(MinecraftServer server) {
		Iterator<Freeze> it = MAP.values().iterator();
		while (it.hasNext()) {
			Freeze f = it.next();
			LivingEntity e = f.e;
			if (e.isRemoved() || !e.isAlive()) {
				if (e instanceof Mob mob && f.aiSaved) mob.setNoAi(f.prevAi);
				it.remove();
				continue;
			}
			if (f.frozen > 0) {
				f.frozen--;
				e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze()));
				Vec3 v = e.getDeltaMovement();
				e.setDeltaMovement(0, Math.min(0, v.y), 0);
				e.hurtMarked = true;
				if (e instanceof ServerPlayer sp && f.at != null) {
					sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 9, false, false, false));
					sp.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 5, 4, false, false, false));
					if (sp.position().distanceToSqr(f.at) > 0.04) sp.teleportTo(f.at.x, Math.min(sp.getY(), f.at.y), f.at.z);
				}
				if (e.tickCount % 10 == 0 && e.level() instanceof ServerLevel w) {
					w.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + e.getBbHeight(), e.getZ(), 2, e.getBbWidth() / 2, 0.1, e.getBbWidth() / 2, 0.01);
				}
				if (f.frozen == 0) thaw(f);
			} else {
				f.buildup -= 0.5f;
				if (f.buildup <= 0) it.remove();
			}
		}
		syncFx(server);
	}

	/** Tells clients who is possessed (ghost eyes) and who is frozen (ice). */
	private static void syncFx(MinecraftServer server) {
		List<Integer> hosts = new ArrayList<>();
		GhostState st = GhostState.of(server);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			Entity h = st.data(p.getUUID()).possessing;
			if (h != null) hosts.add(h.getId());
		}
		List<Integer> frozen = new ArrayList<>();
		for (Freeze f : MAP.values()) if (f.frozen > 0) frozen.add(f.e.getId());
		int[] h = hosts.stream().mapToInt(Integer::intValue).toArray();
		int[] fr = frozen.stream().mapToInt(Integer::intValue).toArray();
		Arrays.sort(h);
		Arrays.sort(fr);
		boolean changed = !Arrays.equals(h, lastHosts) || !Arrays.equals(fr, lastFrozen);
		if (!changed && (--syncTimer > 0 || (h.length == 0 && fr.length == 0))) return;
		syncTimer = 40;
		lastHosts = h;
		lastFrozen = fr;
		EntityFxPayload payload = new EntityFxPayload(h, fr);
		for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
			if (ServerPlayNetworking.canSend(viewer, EntityFxPayload.ID)) ServerPlayNetworking.send(viewer, payload);
		}
	}

	public static void clearAll() {
		for (Freeze f : MAP.values()) if (f.e instanceof Mob mob && f.aiSaved) mob.setNoAi(f.prevAi);
		MAP.clear();
	}

	/** Used by the CI test. */
	public static boolean testFreezeAndShatter(ServerLevel w, LivingEntity victim, LivingEntity by) {
		for (int i = 0; i < 20 && !isFrozen(victim); i++) addFreeze(w, victim, by, 5f);
		if (!isFrozen(victim)) return false;
		victim.setHealth(2f);
		shatter(w, victim, null);
		return !victim.isAlive();
	}
}
