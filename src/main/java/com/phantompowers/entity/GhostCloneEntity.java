package com.phantompowers.entity;

import com.phantompowers.GhostData;
import com.phantompowers.GhostPowers;
import com.phantompowers.ModEntities;
import com.phantompowers.ModSounds;
import java.util.Optional;
import java.util.UUID;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Duplication: a ghost copy of a half-ghost player. Clones float around their owner and fight only with the
 * Ghostly Wail: they wail at whatever their owner attacks or whatever hurts their owner, and when the owner
 * wails, every clone wails at the same spot. They fade after a while.
 */
public class GhostCloneEntity extends AbstractGhostEntity {
	private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(GhostCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final EntityDataAccessor<Integer> WAILING = SynchedEntityData.defineId(GhostCloneEntity.class, EntityDataSerializers.INT);
	public static final int COUNT = 3, LIFE = 600;
	private static final float COST = 35f;
	private int slot, life = LIFE, wailCooldown = 20;

	public GhostCloneEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.4)
				.add(Attributes.FLYING_SPEED, 0.9)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(OWNER, Optional.empty());
		this.entityData.define(WAILING, 0);
	}

	public Optional<UUID> owner() {
		return entityData.get(OWNER);
	}

	/** 0..1 how hard the clone is wailing right now (client animation). */
	public float wailing() {
		return Math.min(1f, entityData.get(WAILING) / 6f);
	}

	@Override
	protected void registerGoals() {
	}

	// ------------------------------------------------------------- spawning

	/** Duplication key: split into clones, or call them back if they're out. */
	public static void toggle(ServerPlayer p, GhostData d) {
		ServerLevel w = p.serverLevel();
		if (dismiss(p) > 0) {
			GhostPowers.bar(p, "Your clones merge back into you.", ChatFormatting.GRAY);
			return;
		}
		if (d.energy < COST) {
			GhostPowers.bar(p, "Not enough ghost energy to duplicate!", ChatFormatting.RED);
			return;
		}
		d.energy -= COST;
		for (int i = 0; i < COUNT; i++) {
			GhostCloneEntity c = ModEntities.GHOST_CLONE.create(w);
			if (c == null) continue;
			c.entityData.set(OWNER, Optional.of(p.getUUID()));
			c.slot = i;
			c.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
			c.setCustomName(p.getName().copy().append(Component.literal(" (clone)")));
			c.setCustomNameVisible(false);
			w.addFreshEntity(c);
			w.sendParticles(GhostPowers.GREEN, p.getX(), p.getY() + 1, p.getZ(), 20, 0.5, 0.8, 0.5, 0.05);
		}
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.2f, 1.0f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, 1.6f);
		GhostPowers.bar(p, "Duplication! Your clones wail at whatever you fight. Press again to merge back.", ChatFormatting.GREEN);
	}

	/** Removes this player's clones; returns how many there were. */
	public static int dismiss(ServerPlayer p) {
		int n = 0;
		for (ServerLevel w : p.getServer().getAllLevels()) {
			for (GhostCloneEntity c : w.getEntitiesOfClass(GhostCloneEntity.class, p.getBoundingBox().inflate(256),
					c -> c.owner().map(p.getUUID()::equals).orElse(false))) {
				c.poof(w);
				n++;
			}
		}
		return n;
	}

	/** The owner just wailed: every clone wails at the same spot. */
	public static void wailWith(ServerPlayer p, Vec3 at) {
		ServerLevel w = p.serverLevel();
		for (GhostCloneEntity c : w.getEntitiesOfClass(GhostCloneEntity.class, p.getBoundingBox().inflate(48),
				c -> c.owner().map(p.getUUID()::equals).orElse(false))) {
			c.wailAt(w, at);
		}
	}

	// ----------------------------------------------------------------- tick

	private ServerPlayer ownerPlayer(ServerLevel w) {
		return owner().map(id -> w.getServer().getPlayerList().getPlayer(id)).orElse(null);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (!(level() instanceof ServerLevel w)) return;
		int wl = entityData.get(WAILING);
		if (wl > 0) entityData.set(WAILING, wl - 1);
		ServerPlayer p = ownerPlayer(w);
		if (p == null || !p.isAlive() || p.level() != w || --life <= 0 || distanceToSqr(p) > 64 * 64) {
			poof(w);
			return;
		}
		// pick a fight: whatever you're attacking, otherwise whatever is attacking you
		LivingEntity target = null;
		LivingEntity hit = p.getLastHurtMob();
		if (hit != null && hit.isAlive() && p.tickCount - p.getLastHurtMobTimestamp() < 200 && !(hit instanceof GhostCloneEntity)) target = hit;
		LivingEntity attacker = p.getLastHurtByMob();
		if (target == null && attacker != null && attacker.isAlive() && !(attacker instanceof GhostCloneEntity)) target = attacker;
		if (target != null && target.distanceToSqr(this) > 20 * 20) target = null;

		// float in a loose arc around you (or around the target, keeping a little distance)
		double ang = Math.toRadians(p.getYRot() + 90 + (slot - 1) * 55) + Math.sin(tickCount * 0.05 + slot) * 0.15;
		Vec3 spot = p.position().add(Math.cos(ang) * 2.4, 0.4 + Math.sin(tickCount * 0.08 + slot) * 0.25, Math.sin(ang) * 2.4);
		getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 1.3);
		if (target != null) {
			getLookControl().setLookAt(target, 30f, 30f);
			if (--wailCooldown <= 0) {
				wailCooldown = 30 + slot * 4;
				wailAt(w, target.position().add(0, target.getBbHeight() * 0.6, 0));
			}
		} else {
			setYRot(p.getYRot());
			setYHeadRot(p.getYHeadRot());
			setYBodyRot(p.getYRot());
		}
	}

	/** A small Ghostly Wail: a cone of green rings and a shove. Never hurts the owner or other clones. */
	public void wailAt(ServerLevel w, Vec3 at) {
		Vec3 from = getEyePosition();
		Vec3 dir = at.subtract(from);
		if (dir.lengthSqr() < 1.0E-4) return;
		dir = dir.normalize();
		float yaw = (float) (Mth.atan2(dir.z, dir.x) * 180 / Math.PI) - 90f;
		setYRot(yaw);
		setYHeadRot(yaw);
		setYBodyRot(yaw);
		entityData.set(WAILING, 12);
		UUID ownerId = owner().orElse(null);
		ServerPlayer p = ownerPlayer(w);
		BossMoves.wailWave(w, from.add(dir.scale(0.4)), dir, 12f);
		DamageSource src = p != null ? w.damageSources().indirectMagic(this, p) : w.damageSources().magic();
		BossMoves.coneHit(w, this, from, dir, 12, 0.82, src, 5f, 1.1,
				e -> !(e instanceof GhostCloneEntity) && (ownerId == null || !e.getUUID().equals(ownerId)));
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.PLAYERS, 0.9f, 1.25f + random.nextFloat() * 0.15f);
	}

	private void poof(ServerLevel w) {
		w.sendParticles(GhostPowers.GREEN, getX(), getY() + 1, getZ(), 25, 0.4, 0.7, 0.4, 0.05);
		w.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 6, 0.3, 0.5, 0.3, 0.05);
		discard();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		// your own hits (and your other clones') pass straight through
		Entity a = source.getEntity();
		if (a != null && (a instanceof GhostCloneEntity || owner().map(a.getUUID()::equals).orElse(false))) return false;
		return super.hurt(source, amount);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel w) w.sendParticles(GhostPowers.GREEN, getX(), getY() + 1, getZ(), 30, 0.4, 0.7, 0.4, 0.05);
	}

	@Override
	protected void dropFromLootTable(DamageSource source, boolean causedByPlayer) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
	}
}
