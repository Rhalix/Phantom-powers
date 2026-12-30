package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The boss of the Ghost Prison: a huge hooded jailer wrapped in chains.
 * Drags runaways back with spectral chains, calls guard ghosts, slams the ground with shockwaves,
 * locks you in iron cages and blinks behind you. Below half health it goes into Lockdown.
 * Beat it to free the prisoners.
 */
public class GhostJailerEntity extends AbstractGhostEntity implements Enemy {
	private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> POINTING =
			net.minecraft.network.syncher.SynchedEntityData.defineId(GhostJailerEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
	private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> CAST =
			net.minecraft.network.syncher.SynchedEntityData.defineId(GhostJailerEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
	private float pointAnim;
	private float prevPointAnim;
	private static final DustParticleOptions CHAIN = new DustParticleOptions(new Vector3f(0.6f, 0.65f, 0.7f), 1.2f);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Ghost Walker").withStyle(ChatFormatting.DARK_GREEN),
			BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
	private int chainCooldown = 60;
	private int summonCooldown = 200;
	private int slamCooldown = 100;
	private int cageCooldown = 180;
	private int blinkCooldown = 120;
	private int lockdownCooldown = 160;
	private boolean enraged;

	public GhostJailerEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 120;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(POINTING, false);
		this.entityData.define(CAST, 0);
	}

	/** 0..1: how far his fist is raised crackling with ecto energy (client animation). */
	public float casting() {
		return Math.min(1f, entityData.get(CAST) / 8f);
	}

	/** 0..1: pointing an accusing finger at you (client animation, eased). */
	public float pointing() {
		return pointAnim;
	}

	private void cast(int ticks) {
		entityData.set(CAST, Math.max(entityData.get(CAST), ticks));
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			prevPointAnim = pointAnim;
			pointAnim += ((entityData.get(POINTING) ? 1f : 0f) - pointAnim) * 0.2f;
			// Green ecto energy crackling around his fists while he powers up an attack
			if (entityData.get(CAST) > 0) {
				for (int i = 0; i < 3; i++) {
					double side = (random.nextBoolean() ? 1 : -1) * 0.8;
					Vec3 fwd = calculateViewVector(0, getVisualRotationYInDegrees()).scale(0.8);
					level().addParticle(i == 0 ? ParticleTypes.GLOW : com.phantompowers.GhostPowers.GREEN,
							getX() + fwd.x + Math.cos(Math.toRadians(getVisualRotationYInDegrees())) * side + (random.nextDouble() - 0.5) * 0.5,
							getY() + getBbHeight() * 0.62 + random.nextDouble() * 0.8,
							getZ() + fwd.z + Math.sin(Math.toRadians(getVisualRotationYInDegrees())) * side + (random.nextDouble() - 0.5) * 0.5, 0, 0.03, 0);
				}
			}
		} else if (entityData.get(CAST) > 0) {
			entityData.set(CAST, entityData.get(CAST) - 1);
		}
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 220.0)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FLYING_SPEED, 0.5)
				.add(Attributes.ATTACK_DAMAGE, 11.0)
				.add(Attributes.ATTACK_KNOCKBACK, 1.5)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new HostileGhostEntity.ChargeGoal(this));
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 20.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		LivingEntity target = getTarget();
		entityData.set(POINTING, target != null && target.isAlive() && distanceToSqr(target) < 26 * 26 && hasLineOfSight(target));
		if (!(level() instanceof ServerLevel w) || target == null) return;

		if (!enraged && getHealth() <= getMaxHealth() * 0.5f) enrage(w);
		float pace = enraged ? 0.65f : 1f;

		// Spectral chains: yank a fleeing target back
		if (--chainCooldown <= 0 && distanceToSqr(target) > 36 && distanceToSqr(target) < 900) {
			chainCooldown = (int) (80 * pace);
			chain(w, target);
		}

		// Prison Slam: marks the ground under you, leaps over, and smashes down in a shockwave
		if (--slamCooldown <= 0 && distanceToSqr(target) < 24 * 24) {
			slamCooldown = (int) (150 * pace);
			slam(w, target);
		}

		// Solitary Confinement: an iron-bar cage slams shut around you
		if (--cageCooldown <= 0 && distanceToSqr(target) < 20 * 20) {
			cageCooldown = (int) (260 * pace);
			lockUp(w, target);
		}

		// Shadow Step: vanishes and reappears right behind you
		if (--blinkCooldown <= 0 && (distanceToSqr(target) > 14 * 14 || random.nextInt(3) == 0)) {
			blinkCooldown = (int) (180 * pace);
			BossMoves.blinkBehind(w, this, target, 2.5);
		}

		// Lockdown (enraged): chains lash out at everyone nearby at once
		if (enraged && --lockdownCooldown <= 0) {
			lockdownCooldown = 200;
			for (ServerPlayer p : w.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) < 20 * 20)) chain(w, p);
			w.playSound(null, getX(), getY(), getZ(), ModSounds.JAILER_ROAR, SoundSource.HOSTILE, 3.0f, 0.7f);
		}

		// Call the guards
		if (--summonCooldown <= 0) {
			summonCooldown = (int) (300 * pace);
			AABB near = getBoundingBox().inflate(24);
			if (w.getEntitiesOfClass(HostileGhostEntity.class, near, g -> true).size() < 6) {
				for (int i = 0; i < 2; i++) {
					HostileGhostEntity g = ModEntities.HOSTILE_GHOST.create(w);
					if (g == null) continue;
					g.moveTo(getX() + random.nextInt(7) - 3, getY() + 1, getZ() + random.nextInt(7) - 3, 0, 0);
					g.setTarget(target);
					w.addFreshEntity(g);
					w.sendParticles(ParticleTypes.SOUL, g.getX(), g.getY() + 1, g.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
				}
				w.playSound(null, getX(), getY(), getZ(), ModSounds.JAILER_ROAR, SoundSource.HOSTILE, 3.0f, 1.0f);
			}
		}
	}

	private void chain(ServerLevel w, LivingEntity target) {
		cast(12);
		Vec3 from = position().add(0, getBbHeight() * 0.6, 0);
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);
		Vec3 d = to.subtract(from);
		for (double t = 0; t < 1; t += 0.04) {
			Vec3 p = from.add(d.scale(t));
			w.sendParticles(CHAIN, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
		}
		Vec3 pull = d.normalize().scale(-1.6);
		target.push(pull.x, 0.5, pull.z);
		target.hurtMarked = true;
		target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.0f, 0.6f);
	}

	public void slam(ServerLevel w, LivingEntity target) {
		cast(24);
		Vec3 spot = BossMoves.ground(w, target.position());
		BossMoves.warn(w, spot, 3.0, 22, 0x55FF99);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.JAILER_ROAR, SoundSource.HOSTILE, 3.0f, 0.8f);
		// Rise up over the marked spot...
		BossMoves.later(8, () -> {
			if (!isAlive()) return;
			w.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 30, 0.5, 1, 0.5, 0.02);
			moveTo(spot.x, spot.y + 7, spot.z, getYRot(), 0);
		});
		// ...and come crashing down
		BossMoves.later(22, () -> {
			if (!isAlive()) return;
			moveTo(spot.x, spot.y + 0.1, spot.z, getYRot(), 0);
			BossMoves.groundWave(w, this, spot, enraged ? 12 : 9, enraged ? 11f : 9f, 0x55FF99);
			w.sendParticles(CHAIN, spot.x, spot.y + 0.5, spot.z, 80, 2.5, 0.4, 2.5, 0.1);
		});
	}

	public void lockUp(ServerLevel w, LivingEntity target) {
		cast(16);
		if (BossMoves.cage(w, target, net.minecraft.world.level.block.Blocks.IRON_BARS, enraged ? 120 : 80) > 0 && target instanceof ServerPlayer p) {
			p.displayClientMessage(Component.literal("Ghost Walker: \"Back in your cell!\"").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.BOLD), true);
		}
		target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), this);
	}

	private void enrage(ServerLevel w) {
		enraged = true;
		bossBar.setName(Component.literal("Ghost Walker: LOCKDOWN").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.RED);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.JAILER_ROAR, SoundSource.HOSTILE, 4.0f, 0.6f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3.0f, 0.5f);
		w.sendParticles(CHAIN, getX(), getY() + 2, getZ(), 120, 2, 2, 2, 0.1);
		org.slf4j.LoggerFactory.getLogger("phantom").info("Ghost Walker went into Lockdown (stage two)");
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Ghost Walker: \"LOCKDOWN! Nobody escapes my prison!\"").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.BOLD), false);
		}
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		chain(w, target);
		slam(w, target);
		lockUp(w, target);
		BossMoves.blinkBehind(w, this, target, 2.5);
		enrage(w);
	}
	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity le) {
			le.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), this);
		}
		return hit;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel w) {
			// The prison falls: every caged ghost goes free
			for (AbstractGhostEntity g : w.getEntitiesOfClass(AbstractGhostEntity.class, getBoundingBox().inflate(48), g -> g != this)) {
				g.clearHome();
			}
			for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 96 * 96)) {
				p.displayClientMessage(Component.literal("The Ghost Walker is defeated! The prison cells fall open...").withStyle(ChatFormatting.GREEN), false);
			}
		}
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
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (hasCustomName()) bossBar.setName(getDisplayName());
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
		return ModSounds.JAILER_ROAR;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 300;
	}
}
