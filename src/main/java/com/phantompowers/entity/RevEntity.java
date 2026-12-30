package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModSounds;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rev: a ghost biker on a black sport bike. He circles you, revs up and rams straight through you,
 * leaves rings of ghost-fire with his burnouts, and once he's hurt badly enough his living shadow
 * tears loose and fights at his side. Roxy sometimes rides on the back (the Biker Couple fight).
 */
public class RevEntity extends AbstractGhostEntity implements Enemy {
	private static final EntityDataAccessor<Boolean> SHADOW_PHASE = SynchedEntityData.defineId(RevEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(RevEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> RIDE_OR_DIE = SynchedEntityData.defineId(RevEntity.class, EntityDataSerializers.BOOLEAN);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Johnny 13").withStyle(ChatFormatting.GRAY),
			BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);
	private int ramCooldown = 70, burnCooldown = 160, shadeCooldown;
	private int ramTicks;
	private Vec3 ramDir = Vec3.ZERO;
	private double orbit;
	private UUID shade;
	// ---- the Biker Couple fight (Roxy started on the back seat)
	private UUID partner;
	private boolean vengeful;
	private int lapCooldown = 60, jumpCooldown = 160, heartTrailCooldown = 110;
	private int lapTicks, jumpTicks;
	private double lapAngle;

	public RevEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 150;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 250.0)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.34)
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHADOW_PHASE, false);
		this.entityData.define(CHARGE, 0);
		this.entityData.define(RIDE_OR_DIE, false);
	}

	/** The couple's special second stage: Roxy stands up on the back seat and they fight as one. */
	public boolean rideOrDie() {
		return entityData.get(RIDE_OR_DIE);
	}

	public boolean shadowPhase() {
		return entityData.get(SHADOW_PHASE);
	}

	/** 0..1: revving up (rising), then 1 while ramming (client animation). */
	public float charge() {
		return Math.min(1f, entityData.get(CHARGE) / 10f);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	// Roxy rides on the back seat, and she doesn't get to steer
	@Override
	public LivingEntity getControllingPassenger() {
		return null;
	}

		protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
		// in Ride or Die she stands up on the seat
		return rideOrDie() ? new Vec3(0, 0.95, -0.55) : new Vec3(0, 0.32, -0.62);
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return passenger instanceof RoxyEntity && getPassengers().isEmpty();
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			// exhaust smoke, ghost-fire when ramming
			Vec3 back = Vec3.directionFromRotation(0, getVisualRotationYInDegrees()).scale(-1.1);
			level().addParticle(charge() > 0.5f ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE,
					getX() + back.x + 0.15, getY() + 0.55, getZ() + back.z, back.x * 0.05, 0.02, back.z * 0.05);
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		RoxyEntity roxy = partner(w);
		if (partner == null && getFirstPassenger() instanceof RoxyEntity r) partner = r.getUUID();
		if (partner != null) {
			coupleTick(w, roxy);
			if (rideOrDie() && roxy != null) {
				if (tickRideOrDie(w, roxy)) return;
			}
		}
		if (!shadowPhase() && !rideOrDie() && partner == null && getHealth() <= getMaxHealth() * 0.5f) startShadowPhase(w);
		if (shadowPhase() && --shadeCooldown <= 0 && shadeGone(w)) {
			shadeCooldown = 600;
			summonShade(w);
		}
		LivingEntity target = getTarget();
		Vec3 ground = BossMoves.ground(w, position());
		if (ramTicks > 0) {
			tickRam(w, ground);
			return;
		}
		int ch = entityData.get(CHARGE);
		if (ch > 0) {
			// revving: wheel spinning, smoke pouring, then GO
			entityData.set(CHARGE, ch + 1);
			setDeltaMovement(Vec3.ZERO);
			w.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3, getZ(), 2, 0.4, 0.1, 0.4, 0.02);
			if (ch >= 18) {
				ramTicks = 22;
				w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2f, 0.5f);
			}
			return;
		}
		if (target == null || !target.isAlive()) {
			setDeltaMovement(getDeltaMovement().scale(0.8));
			return;
		}
		float speed = shadowPhase() ? 1.3f : 1f;
		// Circle the target at a distance, hugging the ground
		orbit += 0.035 * speed;
		Vec3 around = new Vec3(Math.cos(orbit), 0, Math.sin(orbit)).scale(9);
		Vec3 goal = target.position().add(around);
		Vec3 to = goal.subtract(position());
		Vec3 flat = new Vec3(to.x, 0, to.z);
		Vec3 v = flat.lengthSqr() > 1 ? flat.normalize().scale(0.42 * speed) : flat.scale(0.3);
		double dy = (ground.y - getY()) * 0.3;
		setDeltaMovement(v.x, dy, v.z);
		faceAlong(v);
		if (--ramCooldown <= 0 && distanceToSqr(target) < 30 * 30) {
			ramCooldown = (int) (70 / speed);
			startRam(w, target);
		}
		if (--burnCooldown <= 0 && distanceToSqr(target) < 16 * 16) {
			burnCooldown = (int) (200 / speed);
			burnout(w);
		}
	}

	private void faceAlong(Vec3 v) {
		if (v.horizontalDistanceSqr() < 1.0E-4) return;
		float yaw = (float) (Mth.atan2(v.z, v.x) * (180 / Math.PI)) - 90f;
		setYRot(yaw);
		setYBodyRot(yaw);
		setYHeadRot(yaw);
	}

	/** Rev the engine, then floor it straight at the target. */
	public void startRam(ServerLevel w, LivingEntity target) {
		ramDir = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ());
		ramDir = ramDir.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, getYRot()) : ramDir.normalize();
		faceAlong(ramDir);
		entityData.set(CHARGE, 1);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.8f, 1.6f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5f, 0.5f);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("Johnny 13: \"Outta my way!\"").withStyle(ChatFormatting.GRAY, ChatFormatting.BOLD), true);
		}
	}

	private void tickRam(ServerLevel w, Vec3 ground) {
		ramTicks--;
		double sp = shadowPhase() ? 1.15 : 0.95;
		setDeltaMovement(ramDir.x * sp, (ground.y - getY()) * 0.4, ramDir.z * sp);
		faceAlong(ramDir);
		w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 4, 0.3, 0.05, 0.3, 0.01);
		for (Entity e : w.getEntities(this, getBoundingBox().inflate(0.6), e -> e instanceof LivingEntity && e.isAlive()
				&& !(e instanceof AbstractGhostEntity) && e != getFirstPassenger())) {
			e.hurt(damageSources().mobAttack(this), shadowPhase() ? 13f : 10f);
			e.push(ramDir.x * 1.6, 0.6, ramDir.z * 1.6);
			e.hurtMarked = true;
			w.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.5f, 0.6f);
		}
		if (ramTicks == 0) entityData.set(CHARGE, 0);
	}

	/** Spins the back wheel in a tight circle, leaving a ring of ghost-fire that burns anyone inside. */
	public void burnout(ServerLevel w) {
		Vec3 c = BossMoves.ground(w, position());
		BossMoves.warn(w, c, 6.0, 16, 0x66FFAA);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5f, 1.9f);
		for (int i = 0; i < 4; i++) {
			BossMoves.later(16 + i * 8, () -> {
				if (!isAlive()) return;
				for (int k = 0; k < 24; k++) {
					double a = k * Math.PI * 2 / 24;
					w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x + Math.cos(a) * 5.5, c.y + 0.2, c.z + Math.sin(a) * 5.5, 2, 0.1, 0.3, 0.1, 0.02);
				}
				w.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 0.3, c.z, 12, 3, 0.2, 3, 0.02);
				for (Entity e : w.getEntities(this, new net.minecraft.world.phys.AABB(c, c).inflate(6, 2, 6),
						e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
					if (e.distanceToSqr(c) < 36) e.hurt(damageSources().inFire(), 4f);
				}
			});
		}
	}

	// ---------------------------------------------------------- biker couple

	private RoxyEntity partner(ServerLevel w) {
		if (partner == null) return null;
		return w.getEntity(partner) instanceof RoxyEntity r && r.isAlive() ? r : null;
	}

	/** Fighting together: at half their combined health they go Ride or Die. If one falls, the other goes Vengeful. */
	private void coupleTick(ServerLevel w, RoxyEntity roxy) {
		if (roxy == null) {
			if (!vengeful) goVengeful(w);
			return;
		}
		float both = (getHealth() + roxy.getHealth()) / (getMaxHealth() + roxy.getMaxHealth());
		if (rideOrDie()) {
			bossBar.setProgress(both);
			if (!roxy.isPassenger()) roxy.startRiding(this, true);
		} else if (both <= 0.5f) {
			startRideOrDie(w, roxy);
		}
	}

	public void startRideOrDie(ServerLevel w, RoxyEntity roxy) {
		entityData.set(RIDE_OR_DIE, true);
		entityData.set(SHADOW_PHASE, true);
		if (!roxy.isPassenger()) roxy.startRiding(this, true);
		roxy.setCoupleMode(getUUID());
		heal(getMaxHealth() * 0.12f);
		roxy.heal(roxy.getMaxHealth() * 0.12f);
		summonShade(w);
		shadeCooldown = 500;
		bossBar.setName(Component.literal("The Biker Couple: RIDE OR DIE").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.PINK);
		bossBar.setOverlay(BossEvent.BossBarOverlay.NOTCHED_20);
		w.sendParticles(ParticleTypes.HEART, getX(), getY() + 2, getZ(), 30, 1.5, 1, 1.5, 0.1);
		w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 80, 2.5, 0.2, 2.5, 0.05);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5f, 1.4f);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2.5f, 1.5f);
		org.slf4j.LoggerFactory.getLogger("phantom").info("The Biker Couple went Ride or Die (couple stage two)");
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Kitty: \"Ride or die, babe!\"").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), false);
			p.displayClientMessage(Component.literal("Johnny 13: \"Hang on tight. Shadow, you too!\"").withStyle(ChatFormatting.GRAY, ChatFormatting.BOLD), false);
		}
	}

	/** One of them fell: the other gets a burst of rage. */
	private void goVengeful(ServerLevel w) {
		vengeful = true;
		entityData.set(RIDE_OR_DIE, false);
		heal(getMaxHealth() * 0.25f);
		var speed = getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null && com.phantompowers.compat.Mods.get(speed, com.phantompowers.PhantomMod.id("vengeful")) == null) {
			speed.addPermanentModifier(com.phantompowers.compat.Mods.make(com.phantompowers.PhantomMod.id("vengeful"), 0.1,
					net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
		}
		ramCooldown = 20;
		bossBar.setName(Component.literal("Johnny 13: VENGEFUL").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.RED);
		if (!shadowPhase()) startShadowPhase(w);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Johnny 13: \"ROXY!! ...You're gonna pay for that.\"").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
		}
	}

	/** Ride or Die combo moves. Returns true if a move is steering the bike this tick. */
	private boolean tickRideOrDie(ServerLevel w, RoxyEntity roxy) {
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return false;
		Vec3 ground = BossMoves.ground(w, position());
		if (jumpTicks > 0) {
			// Heartbreak Jump: a big arc through the air, landing with a pink and ghost-fire blast
			jumpTicks--;
			double arc = Math.sin((30 - jumpTicks) / 30.0 * Math.PI) * 6;
			Vec3 to = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ());
			Vec3 v = to.lengthSqr() > 1 ? to.normalize().scale(0.45) : Vec3.ZERO;
			setDeltaMovement(v.x, (ground.y + arc - getY()) * 0.5, v.z);
			faceAlong(v);
			if (jumpTicks == 15) roxy.shriek(w, target);
			if (jumpTicks == 0) {
				BossMoves.groundWave(w, this, ground, 9, 10f, 0xFF66CC);
				w.sendParticles(ParticleTypes.HEART, getX(), getY() + 1, getZ(), 20, 2, 0.5, 2, 0.1);
			}
			return true;
		}
		if (lapTicks > 0) {
			// Love Lap: a fast circle around you while Roxy throws kisses inward
			lapTicks--;
			lapAngle += 0.11;
			Vec3 spot = target.position().add(Math.cos(lapAngle) * 8, 0, Math.sin(lapAngle) * 8);
			Vec3 to = spot.subtract(position()).multiply(1, 0, 1);
			Vec3 v = to.lengthSqr() > 0.01 ? to.normalize().scale(Math.min(1.1, to.length())) : Vec3.ZERO;
			setDeltaMovement(v.x, (ground.y - getY()) * 0.3, v.z);
			faceAlong(v);
			w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 2, 0.2, 0.05, 0.2, 0.01);
			if (lapTicks % 12 == 0) roxy.blowKiss(w, target, 1);
			return true;
		}
		if (--lapCooldown <= 0) {
			lapCooldown = 150;
			lapTicks = 70;
			lapAngle = Math.atan2(getZ() - target.getZ(), getX() - target.getX());
			for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
				p.displayClientMessage(Component.literal("Kitty: \"Love lap!\"").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
			}
			return true;
		}
		if (--jumpCooldown <= 0) {
			jumpCooldown = 190;
			jumpTicks = 30;
			BossMoves.warn(w, BossMoves.ground(w, target.position()), 4.0, 30, 0xFF66CC);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2f, 1.2f);
			return true;
		}
		if (--heartTrailCooldown <= 0) {
			heartTrailCooldown = 130;
			kissOfFire(w, target);
		}
		return false;
	}

	/** Kiss of Fire: Roxy blows a kiss into Rev's exhaust and a line of burning hearts sweeps toward you. */
	public void kissOfFire(ServerLevel w, LivingEntity target) {
		Vec3 start = BossMoves.ground(w, position());
		Vec3 dir = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ());
		dir = dir.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : dir.normalize();
		final Vec3 d = dir;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2f, 0.7f);
		for (int i = 1; i <= 10; i++) {
			final int k = i;
			BossMoves.later(i * 2, () -> {
				if (!isAlive()) return;
				Vec3 at = BossMoves.ground(w, start.add(d.scale(k * 1.8)));
				w.sendParticles(ParticleTypes.HEART, at.x, at.y + 0.5, at.z, 3, 0.4, 0.3, 0.4, 0.05);
				w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.2, at.z, 10, 0.5, 0.4, 0.5, 0.03);
				for (Entity e : w.getEntities(this, new net.minecraft.world.phys.AABB(at, at).inflate(1.6, 2, 1.6),
						e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
					e.hurt(damageSources().inFire(), 7f);
					e.setSecondsOnFire(3);
				}
			});
		}
	}

	public boolean isVengeful() {
		return vengeful;
	}

	// ---------------------------------------------------------------- shadow

	private void startShadowPhase(ServerLevel w) {
		entityData.set(SHADOW_PHASE, true);
		bossBar.setName(Component.literal("Johnny 13 & his Shadow").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.PURPLE);
		heal(getMaxHealth() * 0.08f);
		summonShade(w);
		shadeCooldown = 600;
		// in the couple fight, Roxy hops off and fights on her own
		Entity rider = getFirstPassenger();
		if (rider instanceof RoxyEntity roxy) {
			roxy.stopRiding();
			roxy.push(0, 0.6, 0);
			roxy.hurtMarked = true;
		}
		org.slf4j.LoggerFactory.getLogger("phantom").info("Johnny 13 let his Shadow loose (stage two)");
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Johnny 13: \"Shadow! Sic 'em!\"").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
		}
	}

	private boolean shadeGone(ServerLevel w) {
		if (shade == null) return true;
		Entity e = w.getEntity(shade);
		return e == null || !e.isAlive();
	}

	public void summonShade(ServerLevel w) {
		ShadeEntity s = ModEntities.SHADE.create(w);
		if (s == null) return;
		Vec3 at = position().add(0, 0.3, 0);
		s.moveTo(at.x, at.y, at.z, getYRot(), 0);
		s.setOwner(this);
		if (getTarget() != null) s.setTarget(getTarget());
		w.addFreshEntity(s);
		shade = s.getUUID();
		w.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1, at.z, 60, 0.6, 1.2, 0.6, 0.05);
		w.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 1, at.z, 40, 0.5, 1.0, 0.5, 0.1);
		w.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.4f, 1.3f);
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		startRam(w, target);
		burnout(w);
		startShadowPhase(w);
		kissOfFire(w, target);
	}

	public boolean hasShade(ServerLevel w) {
		return !shadeGone(w);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel w && shade != null) {
			Entity e = w.getEntity(shade);
			if (e != null) e.discard();
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		// the bike takes the brunt of hits from the front
		return super.hurt(source, amount);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("ShadowPhase", shadowPhase());
		nbt.putBoolean("RideOrDie", rideOrDie());
		nbt.putBoolean("Vengeful", vengeful);
		if (partner != null) nbt.putUUID("Partner", partner);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("ShadowPhase")) entityData.set(SHADOW_PHASE, true);
		if (nbt.getBoolean("RideOrDie")) entityData.set(RIDE_OR_DIE, true);
		vengeful = nbt.getBoolean("Vengeful");
		if (nbt.hasUUID("Partner")) partner = nbt.getUUID("Partner");
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		{ if (!showcase()) bossBar.addPlayer(player); }
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return true;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.RAVAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	/** 1.20.1 has no attachment points: seat the rider where getPassengerAttachmentPoint says, as 1.21 would. */
	@Override
	protected void positionRider(Entity passenger, Entity.MoveFunction move) {
		if (!hasPassenger(passenger)) return;
		Vec3 a = getPassengerAttachmentPoint(passenger, getDimensions(getPose()), 1f).yRot(-getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
		double feet = passenger instanceof net.minecraft.world.entity.player.Player ? -0.6 : 0;
		move.accept(passenger, getX() + a.x, getY() + a.y + feet, getZ() + a.z);
	}
}
