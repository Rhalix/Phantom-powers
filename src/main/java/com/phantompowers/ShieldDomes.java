package com.phantompowers;

import com.phantompowers.network.DomeHitPayload;
import com.phantompowers.network.DomePayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server side of the Ecto-Shield: every raised dome, and the barrier that shocks and shoves back any ghost
 * (ghost mobs, ghost bosses and half-ghosts in ghost form) that tries to cross it, from either side.
 */
public final class ShieldDomes {
	public static final int MIN_RADIUS = 4, MAX_RADIUS = 40, SINGLE_RADIUS = 6, MAX_EMITTERS = 16;

	public static final class Dome {
		public final int id;
		public final ResourceKey<Level> world;
		public final List<BlockPos> emitters;
		public Vec3 center;
		public double radius;
		final Map<UUID, Boolean> inside = new HashMap<>();
		final Map<UUID, Integer> zapCooldown = new HashMap<>();
		int age;

		Dome(int id, ResourceKey<Level> world, List<BlockPos> emitters) {
			this.id = id;
			this.world = world;
			this.emitters = emitters;
			reshape();
		}

		/** Centre over the middle of the emitters; big enough to cover all of them with room to spare. */
		void reshape() {
			int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE, minY = Integer.MAX_VALUE;
			for (BlockPos p : emitters) {
				minX = Math.min(minX, p.getX());
				maxX = Math.max(maxX, p.getX());
				minZ = Math.min(minZ, p.getZ());
				maxZ = Math.max(maxZ, p.getZ());
				minY = Math.min(minY, p.getY());
			}
			center = new Vec3((minX + maxX) / 2.0 + 0.5, minY, (minZ + maxZ) / 2.0 + 0.5);
			double r = 0;
			for (BlockPos p : emitters) r = Math.max(r, Math.hypot(p.getX() + 0.5 - center.x, p.getZ() + 0.5 - center.z));
			radius = emitters.size() == 1 ? SINGLE_RADIUS : Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, r + 2.5));
		}
	}

	private static final Map<Integer, Dome> DOMES = new HashMap<>();

	private ShieldDomes() {}

	public static Dome get(int id) {
		return DOMES.get(id);
	}

	public static boolean isUp(int id) {
		return DOMES.containsKey(id);
	}

	/** The dome (if any) this emitter is part of. */
	public static Dome containing(ServerLevel w, BlockPos pos) {
		for (Dome d : DOMES.values()) if (d.world.equals(w.dimension()) && d.emitters.contains(pos)) return d;
		return null;
	}

	public static int count() {
		return DOMES.size();
	}

	/** Raise a dome over these emitters. Returns null (and does nothing) if none of them are usable. */
	public static Dome raise(ServerLevel w, int id, List<BlockPos> links) {
		lower(w.getServer(), id, false);
		List<BlockPos> ok = new ArrayList<>();
		for (BlockPos p : links) {
			if (ok.size() >= MAX_EMITTERS) break;
			if (w.hasChunkAt(p) && w.getBlockState(p).is(ModBlocks.SHIELD_EMITTER)) ok.add(p.immutable());
		}
		if (ok.isEmpty()) return null;
		Dome d = new Dome(id, w.dimension(), ok);
		DOMES.put(id, d);
		for (BlockPos p : ok) w.setBlockAndUpdate(p, w.getBlockState(p).setValue(ShieldEmitterBlock.ACTIVE, true));
		w.playSound(null, d.center.x, d.center.y, d.center.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0f, 1.3f);
		w.playSound(null, d.center.x, d.center.y, d.center.z, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 1.6f, 1.2f);
		for (BlockPos p : ok) {
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 20, 0.2, 0.3, 0.2, 0.2);
		}
		sync(w, d, true);
		return d;
	}

	/** Drop a dome (if it's up). */
	public static void lower(MinecraftServer server, int id, boolean loud) {
		Dome d = DOMES.remove(id);
		if (d == null) return;
		ServerLevel w = server.getLevel(d.world);
		if (w == null) return;
		for (BlockPos p : d.emitters) {
			BlockState s = w.getBlockState(p);
			if (w.hasChunkAt(p) && s.is(ModBlocks.SHIELD_EMITTER) && s.getValue(ShieldEmitterBlock.ACTIVE)) {
				w.setBlockAndUpdate(p, s.setValue(ShieldEmitterBlock.ACTIVE, false));
			}
		}
		if (loud) {
			w.playSound(null, d.center.x, d.center.y, d.center.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0f, 1.2f);
		}
		sync(w, d, false);
	}

	/** An emitter was broken: the dome it was part of collapses. */
	public static void onEmitterGone(ServerLevel w, BlockPos pos) {
		for (Dome d : new ArrayList<>(DOMES.values())) {
			if (d.world.equals(w.dimension()) && d.emitters.contains(pos)) {
				d.emitters.remove(pos);
				lower(w.getServer(), d.id, true);
				w.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.3);
			}
		}
	}

	public static void clearAll(MinecraftServer server) {
		for (Integer id : new ArrayList<>(DOMES.keySet())) lower(server, id, false);
	}

	/** Is this entity something the dome keeps out? Ghost mobs, ghost bosses and half-ghosts in ghost form. */
	public static boolean isGhost(Entity e) {
		if (!(e instanceof LivingEntity) || !e.isAlive()) return false;
		if (e instanceof ServerPlayer p) {
			if (p.isSpectator() || p.isCreative()) return false;
			return GhostState.of(p.getServer()).data(p.getUUID()).transformed;
		}
		return HunterSuit.ghostBonus(e) > 1f;
	}

	public static void tick(MinecraftServer server) {
		if (DOMES.isEmpty()) return;
		Iterator<Dome> it = DOMES.values().iterator();
		List<Integer> dead = new ArrayList<>();
		while (it.hasNext()) {
			Dome d = it.next();
			ServerLevel w = server.getLevel(d.world);
			if (w == null) {
				dead.add(d.id);
				continue;
			}
			d.age++;
			if (d.age % 20 == 0) sync(w, d, true);
			if (d.age % 10 == 0) {
				for (BlockPos p : d.emitters) {
					if (w.hasChunkAt(p) && !w.getBlockState(p).is(ModBlocks.SHIELD_EMITTER)) {
						dead.add(d.id);
						break;
					}
				}
			}
			if (d.age % 50 == 0) {
				w.playSound(null, d.center.x, d.center.y + 1, d.center.z, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.8f, 1.4f);
			}
			barrier(w, d);
		}
		for (int id : dead) lower(server, id, true);
	}

	private static void barrier(ServerLevel w, Dome d) {
		double r = d.radius;
		AABB box = new AABB(d.center, d.center).inflate(r + 4);
		d.zapCooldown.replaceAll((k, v) -> v - 1);
		d.zapCooldown.values().removeIf(v -> v <= 0);
		for (Entity e : w.getEntities((net.minecraft.world.entity.Entity) null, box, ShieldDomes::isGhost)) {
			if (e.isPassenger()) continue;
			Vec3 c = e.getBoundingBox().getCenter();
			Vec3 off = c.subtract(d.center);
			double dist = off.length();
			Boolean wasInside = d.inside.get(e.getUUID());
			if (wasInside == null) {
				// First look at it. Ghost mobs caught inside when the dome goes up get thrown out.
				wasInside = dist < r;
				if (wasInside && !(e instanceof ServerPlayer)) wasInside = false;
				d.inside.put(e.getUUID(), wasInside);
			}
			Vec3 dir = dist < 1e-3 ? new Vec3(1, 0, 0) : off.scale(1 / dist);
			if (!wasInside && dist < r + 0.7) {
				repel(w, d, e, dir, r + 1.3, true);
			} else if (wasInside && dist > r - 0.7) {
				repel(w, d, e, dir, r - 1.3, false);
			}
		}
		if (d.age % 100 == 0) d.inside.keySet().removeIf(id -> w.getEntity(id) == null);
	}

	/** Zap! Put the ghost back on its own side and fling it away from the wall. */
	private static void repel(ServerLevel w, Dome d, Entity e, Vec3 dir, double keepAt, boolean outward) {
		Vec3 c = e.getBoundingBox().getCenter();
		Vec3 hit = d.center.add(dir.scale(d.radius));
		Vec3 push = (outward ? dir : dir.reverse());
		double dist = c.distanceTo(d.center);
		if (outward ? dist < keepAt : dist > keepAt) {
			Vec3 target = d.center.add(dir.scale(keepAt)).subtract(0, e.getBbHeight() / 2, 0);
			if (target.y < e.getY() - 4) target = new Vec3(target.x, e.getY(), target.z);
			if (e instanceof ServerPlayer p) p.connection.teleport(target.x, target.y, target.z, p.getYRot(), p.getXRot());
			else e.moveTo(target);
		}
		e.setDeltaMovement(push.x * 1.1, Math.max(0.25, push.y * 0.8 + 0.3), push.z * 1.1);
		e.hurtMarked = true;
		e.fallDistance = 0;
		if (!d.zapCooldown.containsKey(e.getUUID())) {
			d.zapCooldown.put(e.getUUID(), 10);
			e.hurt(w.damageSources().lightningBolt(), 3.0f);
			if (e instanceof LivingEntity le) le.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
			w.playSound(null, hit.x, hit.y, hit.z, SoundEvents.GUARDIAN_ATTACK, SoundSource.BLOCKS, 0.7f, 2.0f);
			w.playSound(null, hit.x, hit.y, hit.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 0.8f, 1.8f);
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 40, 0.4, 0.6, 0.4, 0.6);
			w.sendParticles(GhostPowers.GREEN, hit.x, hit.y, hit.z, 25, 0.5, 0.8, 0.5, 0);
			if (e instanceof ServerPlayer p) {
				p.displayClientMessage(net.minecraft.network.chat.Component.literal("ZAP! An Ecto-Shield blocks ghosts from passing.").withStyle(net.minecraft.ChatFormatting.GREEN), true);
			}
			DomeHitPayload hp = new DomeHitPayload(d.id, (float) hit.x, (float) hit.y, (float) hit.z);
			for (ServerPlayer viewer : PlayerLookup.around(w, hit, 128)) {
				if (ServerPlayNetworking.canSend(viewer, DomeHitPayload.ID)) ServerPlayNetworking.send(viewer, hp);
			}
		}
	}

	private static void sync(ServerLevel w, Dome d, boolean up) {
		DomePayload pl = new DomePayload(d.id, (float) d.center.x, (float) d.center.y, (float) d.center.z, (float) d.radius, up, d.emitters);
		for (ServerPlayer p : w.players()) {
			if (ServerPlayNetworking.canSend(p, DomePayload.ID)) ServerPlayNetworking.send(p, pl);
		}
	}
}
