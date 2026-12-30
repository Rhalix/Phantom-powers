package com.phantompowers.entity;

import com.phantompowers.FrostLogic;
import com.phantompowers.GhostData;
import com.phantompowers.GhostFlags;
import com.phantompowers.GhostPowers;
import com.phantompowers.GhostState;
import com.phantompowers.ModEntities;
import com.phantompowers.ModItems;
import com.phantompowers.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A Ghost Net that has sprung open around a ghost: a crackling cube cage that holds them in place.
 * Ghosts stay stuck until it fizzles out; half-ghost players can spam jump to tear it apart.
 */
public class GhostNetTrapEntity extends Entity {
	private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(GhostNetTrapEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> STRUGGLE = SynchedEntityData.defineId(GhostNetTrapEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> BOX_W = SynchedEntityData.defineId(GhostNetTrapEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> BOX_H = SynchedEntityData.defineId(GhostNetTrapEntity.class, EntityDataSerializers.FLOAT);

	public static final int PLAYER_FREE = 18;
	private Entity target;
	private Vec3 anchor;
	private boolean prevAi;
	private int life, maxLife, struggle;
	private Entity owner;

	public GhostNetTrapEntity(EntityType<? extends GhostNetTrapEntity> type, Level world) {
		super(type, world);
		this.noPhysics = true;
	}

	// ------------------------------------------------------------------ rules

	public static boolean canNet(Entity e) {
		if (e instanceof AbstractGhostEntity || e instanceof Vex || e instanceof Phantom || FrostLogic.isBoss(e)) return !isNetted(e);
		if (e instanceof ServerPlayer sp) {
			GhostData d = GhostState.of(sp.getServer()).data(sp.getUUID());
			return d.transformed && d.possessing == null && !GhostFlags.HOSTS.contains(sp.getUUID()) && !isNetted(e) && !sp.isCreative();
		}
		return false;
	}

	public static boolean isNetted(Entity e) {
		return find(e) != null;
	}

	public static GhostNetTrapEntity find(Entity e) {
		if (!(e.level() instanceof ServerLevel w)) return null;
		for (GhostNetTrapEntity t : w.getEntitiesOfClass(GhostNetTrapEntity.class, e.getBoundingBox().inflate(3), x -> x.target == e)) return t;
		return null;
	}

	public static boolean trap(ServerLevel w, Entity target, Entity owner) {
		GhostNetTrapEntity net = new GhostNetTrapEntity(ModEntities.GHOST_NET_TRAP, w);
		net.target = target;
		net.owner = owner;
		net.anchor = target.position();
		boolean boss = FrostLogic.isBoss(target);
		net.maxLife = target instanceof ServerPlayer ? 260 : boss ? 70 : 220;
		net.entityData.set(TARGET, target.getId());
		net.entityData.set(BOX_W, target.getBbWidth() + 0.5f);
		net.entityData.set(BOX_H, target.getBbHeight() + 0.4f);
		net.moveTo(target.getX(), target.getY(), target.getZ(), 0, 0);
		if (target instanceof Mob m) {
			net.prevAi = m.isNoAi();
			m.setNoAi(true);
		}
		if (!w.addFreshEntity(net)) return false;
		Vec3 c = target.position().add(0, target.getBbHeight() / 2, 0);
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 40, 0.6, 0.8, 0.6, 0.3);
		w.sendParticles(GhostPowers.GREEN, c.x, c.y, c.z, 30, 0.6, 0.8, 0.6, 0.05);
		w.sendParticles(ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
		w.playSound(null, c.x, c.y, c.z, ModSounds.NET_ZAP, SoundSource.PLAYERS, 1.4f, 1.0f);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.2f, 0.7f);
		if (target instanceof ServerPlayer tp) {
			tp.displayClientMessage(Component.literal("You're caught in a Ghost Net! SPAM JUMP to tear free!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
		}
		if (owner instanceof ServerPlayer op) {
			op.displayClientMessage(Component.literal("Netted " + target.getName().getString() + "!").withStyle(ChatFormatting.AQUA), true);
		}
		return true;
	}

	/** A netted half-ghost pressed jump. */
	public static void struggle(ServerPlayer p) {
		GhostNetTrapEntity net = find(p);
		if (net == null) return;
		net.struggle++;
		ServerLevel w = p.serverLevel();
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 6, 0.4, 0.6, 0.4, 0.15);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 0.7f, 0.9f + net.struggle * 0.04f);
	}

	// ------------------------------------------------------------------ tick

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) return;
		ServerLevel w = (ServerLevel) level();
		if (target == null || target.isRemoved() || !target.isAlive() || target.level() != w) {
			end(w, false, true);
			return;
		}
		life++;
		// Hold them in place
		if (target instanceof ServerPlayer tp) {
			if (tp.position().distanceToSqr(anchor) > 0.04) tp.teleportTo(anchor.x, anchor.y, anchor.z);
			tp.setDeltaMovement(Vec3.ZERO);
			tp.fallDistance = 0;
			if (life % 10 == 0 && struggle > 0) struggle--; // stop struggling and it tightens again
			int bars = Math.min(20, struggle * 20 / PLAYER_FREE);
			tp.displayClientMessage(Component.literal("GHOST NET! SPAM JUMP  ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
					.append(Component.literal("|".repeat(bars)).withStyle(ChatFormatting.AQUA))
					.append(Component.literal("|".repeat(20 - bars)).withStyle(ChatFormatting.DARK_GRAY)), true);
			entityData.set(STRUGGLE, Math.min(100, struggle * 100 / PLAYER_FREE));
			if (struggle >= PLAYER_FREE) {
				tp.displayClientMessage(Component.literal("You tore the Ghost Net apart!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), true);
				end(w, true, false);
				return;
			}
		} else {
			target.moveTo(anchor.x, anchor.y, anchor.z, target.getYRot() + (w.random.nextFloat() - 0.5f) * 6f, target.getXRot());
			target.setDeltaMovement(Vec3.ZERO);
			// Ghosts thrash around in it
			if (life % 6 == 0) entityData.set(STRUGGLE, Math.min(100, life * 100 / maxLife));
		}
		moveTo(target.getX(), target.getY(), target.getZ(), 0, 0);

		// The mesh zaps whatever's inside
		if (life % 20 == 0 && target instanceof LivingEntity le) {
			DamageSource src = owner instanceof LivingEntity o ? w.damageSources().indirectMagic(this, o) : w.damageSources().magic();
			le.hurt(src, 1.5f * com.phantompowers.HunterSuit.ghostBonus(le));
			Vec3 c = target.position().add(0, target.getBbHeight() / 2, 0);
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 14, 0.5, 0.7, 0.5, 0.2);
			w.playSound(null, c.x, c.y, c.z, ModSounds.NET_ZAP, SoundSource.PLAYERS, 0.6f, 1.2f + w.random.nextFloat() * 0.3f);
		}
		if (life >= maxLife) end(w, false, false);
	}

	/** Release whoever is inside. Torn apart = big burst; otherwise it fizzles (and drops back if the ghost is gone). */
	private void end(ServerLevel w, boolean torn, boolean targetGone) {
		if (target instanceof Mob m && !m.isRemoved()) m.setNoAi(prevAi);
		Vec3 c = position().add(0, entityData.get(BOX_H) / 2, 0);
		if (torn) {
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 60, 0.8, 1.0, 0.8, 0.4);
			w.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 1, 0, 0, 0, 0);
			w.playSound(null, c.x, c.y, c.z, SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 1.4f, 0.7f);
			if (target != null) {
				target.push(0, 0.5, 0);
				target.hurtMarked = true;
			}
		} else {
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 20, 0.6, 0.8, 0.6, 0.1);
			w.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8f, 1.8f);
			if (targetGone && target != null) spawnAtLocation(new ItemStack(ModItems.GHOST_NET), 0.2f);
		}
		discard();
	}

	public int targetId() {
		return entityData.get(TARGET);
	}

	public float struggleAmount() {
		return entityData.get(STRUGGLE) / 100f;
	}

	public float boxWidth() {
		return entityData.get(BOX_W);
	}

	public float boxHeight() {
		return entityData.get(BOX_H);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(TARGET, -1);
		this.entityData.define(STRUGGLE, 0);
		this.entityData.define(BOX_W, 1f);
		this.entityData.define(BOX_H, 2f);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		return false;
	}
}
