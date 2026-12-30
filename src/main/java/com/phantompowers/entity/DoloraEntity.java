package com.phantompowers.entity;

import com.phantompowers.ModSounds;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/**
 * Dolora, the emotion eater. She starts out as "Counselor Penelope Spectra", a prim, smiling school counselor with a clipboard
 * and a lot of discouraging advice. Hurt her and the disguise tears away into THE MISERY, a shadow wraith in a cracked
 * porcelain mask that latches onto you and feeds on your despair, growing bigger the more it eats. Beat that and she
 * shows her true self: DOLORA, QUEEN OF SORROW, crowned and gowned, raining tears and breaking hearts.
 */
public class DoloraEntity extends AbstractGhostEntity implements Enemy {
	public static final int HUMAN = 0, WRAITH = 1, QUEEN = 2;
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(DoloraEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> CHANGING = SynchedEntityData.defineId(DoloraEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> FED = SynchedEntityData.defineId(DoloraEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> DRAIN = SynchedEntityData.defineId(DoloraEntity.class, EntityDataSerializers.INT);
	private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.65f, 0.4f, 1f), 1.4f);
	private static final DustParticleOptions TEAR = new DustParticleOptions(new Vector3f(0.45f, 0.75f, 1f), 1.2f);
	private static final String[] ADVICE = {"Have you considered just... giving up?", "Nobody will remember this, you know.",
			"Your friends only pretend to like you.", "Let's talk about your failures. All of them.", "That's a very small sword. Compensating?",
			"I'm writing down 'hopeless'. Is that spelled with one S?"};
	private static final String[] FEAST = {"Mmm... your despair is DELICIOUS!", "Feel sad for me. Feel SO sad.", "Your misery makes me stronger!"};

	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Counselor Penelope Spectra").withStyle(ChatFormatting.LIGHT_PURPLE),
			BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_10);
	private int adviceCooldown = 60, drainCooldown = 80, wispCooldown = 200, rainCooldown = 100, waveCooldown = 160, pulseCooldown = 240, remarkCooldown = 40;
	private int drainTicks;
	private LivingEntity drainTarget;

	public DoloraEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		makeWalker();
		this.xpReward = 150;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 260.0)
				.add(Attributes.MOVEMENT_SPEED, 0.26)
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.ATTACK_DAMAGE, 7.0)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(PHASE, HUMAN);
		this.entityData.define(CHANGING, 0);
		this.entityData.define(FED, 0f);
		this.entityData.define(DRAIN, -1);
	}

	public int phase() {
		return entityData.get(PHASE);
	}

	/** Ticks left in a transformation (client: how far through the change she is). */
	public int changing() {
		return entityData.get(CHANGING);
	}

	/** How much misery she's eaten (0..1): the wraith swells as it feeds. */
	public float fed() {
		return entityData.get(FED);
	}

	/** Entity id she's draining right now, or -1 (the client draws the tether). */
	public int drainId() {
		return entityData.get(DRAIN);
	}

	@Override
	protected boolean alwaysPhases() {
		return false;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
			@Override
			public boolean canUse() {
				return phase() == HUMAN && changing() == 0 && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new HostileGhostEntity.ChargeGoal(this) {
			@Override
			public boolean canUse() {
				return phase() != HUMAN && changing() == 0 && drainTicks == 0 && super.canUse();
			}
		});
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			int ph = phase();
			if (ph == WRAITH && random.nextInt(2) == 0) level().addParticle(ParticleTypes.LARGE_SMOKE,
					getX() + (random.nextDouble() - 0.5), getY() + random.nextDouble() * getBbHeight(), getZ() + (random.nextDouble() - 0.5), 0, 0.02, 0);
			if (ph == QUEEN && random.nextInt(3) == 0) level().addParticle(TEAR,
					getX() + (random.nextDouble() - 0.5) * 1.2, getY() + 1.5 + random.nextDouble(), getZ() + (random.nextDouble() - 0.5) * 1.2, 0, -0.05, 0);
			if (changing() > 0) for (int i = 0; i < 4; i++) level().addParticle(VIOLET,
					getX() + (random.nextDouble() - 0.5) * 2, getY() + random.nextDouble() * 2.5, getZ() + (random.nextDouble() - 0.5) * 2, 0, 0.05, 0);
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (!(level() instanceof ServerLevel w)) return;
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (tickCount % 20 == 0) for (ServerPlayer sp : w.getPlayers(sp -> sp.distanceToSqr(this) < 64 * 64)) { if (!showcase()) bossBar.addPlayer(sp); }
		// transformations
		int ch = changing();
		if (ch > 0) {
			entityData.set(CHANGING, ch - 1);
			setDeltaMovement(getDeltaMovement().scale(0.5));
			getNavigation().stop();
			if (ch % 5 == 0) w.sendParticles(VIOLET, getX(), getY() + 1.2, getZ(), 20, 0.8, 1.2, 0.8, 0.05);
			if (ch == 1) finishChange(w);
			return;
		}
		int ph = phase();
		if (ph == HUMAN && getHealth() <= getMaxHealth() * 0.7f) {
			startChange(w, WRAITH);
			return;
		}
		if (ph == WRAITH && getHealth() <= getMaxHealth() * 0.35f) {
			startChange(w, QUEEN);
			return;
		}
		LivingEntity t = getTarget();
		tickDrain(w);
		if (t == null || !t.isAlive()) return;
		switch (ph) {
			case HUMAN -> human(w, t);
			case WRAITH -> wraith(w, t);
			default -> queen(w, t);
		}
	}

	// ------------------------------------------------------------- phase 1

	private void human(ServerLevel w, LivingEntity t) {
		if (--adviceCooldown <= 0 && distanceToSqr(t) < 20 * 20) {
			adviceCooldown = 90;
			say(w, ADVICE[random.nextInt(ADVICE.length)], ChatFormatting.LIGHT_PURPLE);
			t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), this);
			t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0), this);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.VILLAGER_NO, SoundSource.HOSTILE, 1.0f, 1.5f);
		}
		// a "snide remark": a little bolt of gloom from her clipboard
		if (--remarkCooldown <= 0 && distanceToSqr(t) > 16 && distanceToSqr(t) < 18 * 18 && hasLineOfSight(t)) {
			remarkCooldown = 50;
			Vec3 from = getEyePosition().add(getLookAngle().scale(0.4)).add(0, -0.4, 0);
			beam(w, from, t.getBoundingBox().getCenter(), 0xC080FF);
			t.hurt(damageSources().indirectMagic(this, this), 4f);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 1.4f, 0.8f);
		}
	}

	// ------------------------------------------------------------- phase 2

	private void wraith(ServerLevel w, LivingEntity t) {
		if (drainTicks == 0 && --drainCooldown <= 0 && distanceToSqr(t) < 16 * 16 && hasLineOfSight(t)) {
			drainCooldown = 140;
			startDrain(w, t, 60);
		}
		if (--wispCooldown <= 0) {
			wispCooldown = 260;
			for (int i = 0; i < 2 + random.nextInt(2); i++) {
				HostileGhostEntity g = com.phantompowers.ModEntities.HOSTILE_GHOST.create(w);
				if (g == null) continue;
				g.moveTo(getX() + random.nextInt(5) - 2, getY() + 1, getZ() + random.nextInt(5) - 2, 0, 0);
				g.setTarget(t);
				w.addFreshEntity(g);
				w.sendParticles(ParticleTypes.SQUID_INK, g.getX(), g.getY() + 1, g.getZ(), 20, 0.3, 0.5, 0.3, 0.05);
			}
			say(w, "Go, my little sorrows! Make them weep!", ChatFormatting.DARK_PURPLE);
		}
	}

	// ------------------------------------------------------------- phase 3

	private void queen(ServerLevel w, LivingEntity t) {
		if (drainTicks == 0 && --drainCooldown <= 0 && distanceToSqr(t) < 18 * 18 && hasLineOfSight(t)) {
			drainCooldown = 200;
			startDrain(w, t, 40);
		}
		if (--rainCooldown <= 0) {
			rainCooldown = 110;
			tearRain(w);
		}
		if (--waveCooldown <= 0 && distanceToSqr(t) < 10 * 10) {
			waveCooldown = 150;
			BossMoves.groundWave(w, this, BossMoves.ground(w, position()), 9, 7f, 0xB070FF);
			say(w, "Heartbreak!", ChatFormatting.DARK_PURPLE);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.2f, 1.3f);
		}
		if (--pulseCooldown <= 0) {
			pulseCooldown = 260;
			despairPulse(w);
		}
	}

	/** Tears fall from the sky: warning circles under everyone nearby, then a splash of sorrow. */
	private void tearRain(ServerLevel w) {
		List<ServerPlayer> ps = w.getPlayers(p -> p.distanceToSqr(this) < 28 * 28 && !p.isSpectator() && !p.isCreative());
		for (Player p : ps) {
			for (int i = 0; i < 3; i++) {
				Vec3 at = BossMoves.ground(w, p.position().add(random.nextGaussian() * 2.5, 0, random.nextGaussian() * 2.5));
				BossMoves.warn(w, at, 1.6, 22, 0x70B0FF);
				BossMoves.later(22, () -> {
					w.sendParticles(TEAR, at.x, at.y + 0.3, at.z, 30, 0.5, 0.6, 0.5, 0.1);
					w.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.2, at.z, 30, 0.6, 0.1, 0.6, 0.1);
					w.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 0.9f, 1.4f);
					for (Entity e : w.getEntities(this, new net.minecraft.world.phys.AABB(at, at).inflate(1.6, 2, 1.6), e -> e instanceof LivingEntity && !(e instanceof DoloraEntity))) {
						e.hurt(damageSources().indirectMagic(this, this), 6f);
						((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
					}
				});
			}
		}
		say(w, "Cry for me!", ChatFormatting.BLUE);
	}

	/** A wave of despair: darkness and sluggishness for everyone, and she drinks it all in. */
	private void despairPulse(ServerLevel w) {
		int fed = 0;
		for (Player p : w.getPlayers(p -> p.distanceToSqr(this) < 22 * 22 && !p.isSpectator() && !p.isCreative())) {
			p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0), this);
			p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 120, 0), this);
			p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0), this);
			fed++;
		}
		heal(8f * fed);
		w.sendParticles(VIOLET, getX(), getY() + 1.5, getZ(), 150, 5, 2, 5, 0.05);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2f, 0.6f);
		if (fed > 0) say(w, FEAST[random.nextInt(FEAST.length)], ChatFormatting.DARK_PURPLE);
	}

	// ----------------------------------------------------------- emotion drain

	private void startDrain(ServerLevel w, LivingEntity t, int ticks) {
		drainTarget = t;
		drainTicks = ticks;
		entityData.set(DRAIN, t.getId());
		say(w, FEAST[random.nextInt(FEAST.length)], ChatFormatting.DARK_PURPLE);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_TENDRIL_CLICKS, SoundSource.HOSTILE, 2f, 0.6f);
	}

	/** Latched on: every half second it draws out your feelings, hurting you and healing (and growing) her. */
	private void tickDrain(ServerLevel w) {
		if (drainTicks <= 0) return;
		LivingEntity t = drainTarget;
		if (t == null || !t.isAlive() || distanceToSqr(t) > 24 * 24) {
			stopDrain();
			return;
		}
		drainTicks--;
		setDeltaMovement(getDeltaMovement().scale(0.6));
		getLookControl().setLookAt(t);
		Vec3 a = position().add(0, getBbHeight() * 0.7, 0), b = t.getBoundingBox().getCenter();
		if (drainTicks % 2 == 0) {
			// misery flows from you to her
			for (int i = 0; i < 3; i++) {
				Vec3 p = b.lerp(a, random.nextDouble());
				w.sendParticles(VIOLET, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
			}
		}
		if (drainTicks % 10 == 0) {
			// it hurts more when you're already low: she feeds hardest on the hopeless
			float hurt = t.getHealth() < t.getMaxHealth() * 0.4f ? 3f : 2f;
			t.hurt(damageSources().indirectMagic(this, this), hurt);
			t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0), this);
			if (t instanceof Player p) p.getFoodData().addExhaustion(4f);
			heal(hurt * 2f);
			entityData.set(FED, Math.min(1f, fed() + 0.05f));
			beam(w, b, a, 0x9060FF);
		}
		if (drainTicks == 0) stopDrain();
	}

	private void stopDrain() {
		drainTicks = 0;
		drainTarget = null;
		entityData.set(DRAIN, -1);
	}

	// --------------------------------------------------------- transformations

	private void startChange(ServerLevel w, int to) {
		stopDrain();
		entityData.set(CHANGING, 60);
		entityData.set(PHASE, to);
		setInvulnerable(true);
		if (to == WRAITH) {
			say(w, "You thought I was here to HELP you? I'm here to EAT. Your sadness, your fear... all of it!", ChatFormatting.DARK_PURPLE);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.2f, 1.4f);
		} else {
			say(w, "Enough hiding. Behold Penelope Spectra, QUEEN OF SORROW!", ChatFormatting.DARK_PURPLE);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.5f, 0.8f);
		}
		org.slf4j.LoggerFactory.getLogger("phantom").info("Penelope Spectra changed to phase {}", to);
	}

	private void finishChange(ServerLevel w) {
		setInvulnerable(false);
		int ph = phase();
		// from here on she floats
		setFlying();
		heal(getMaxHealth() * 0.05f);
		if (ph == WRAITH) {
			bossBar.setName(Component.literal("The Misery").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
			bossBar.setColor(BossEvent.BossBarColor.PURPLE);
		} else {
			bossBar.setName(Component.literal("Penelope Spectra, Queen of Sorrow").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
			bossBar.setColor(BossEvent.BossBarColor.BLUE);
		}
		w.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
		w.sendParticles(VIOLET, getX(), getY() + 1.2, getZ(), 120, 1.2, 1.5, 1.2, 0.1);
		despairPulse(w);
	}

	// ------------------------------------------------------------------ misc

	private void say(ServerLevel w, String line, ChatFormatting color) {
		String who = phase() == HUMAN ? "Counselor Penelope Spectra" : phase() == WRAITH ? "The Misery" : "Penelope Spectra";
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 40 * 40)) {
			p.displayClientMessage(Component.literal(who + ": \"" + line + "\"").withStyle(color), false);
		}
	}

	private static void beam(ServerLevel w, Vec3 from, Vec3 to, int color) {
		BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) to.x, (float) to.y, (float) to.z, color);
		for (ServerPlayer v : PlayerLookup.around(w, from, 96)) {
			if (ServerPlayNetworking.canSend(v, BeamPayload.ID)) ServerPlayNetworking.send(v, beam);
		}
	}

	/** Used by the CI test: run through all three phases and every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		setTarget(target);
		human(w, target);
		startChange(w, WRAITH);
		finishChange(w);
		startDrain(w, target, 20);
		tickDrain(w);
		wraith(w, target);
		startChange(w, QUEEN);
		finishChange(w);
		tearRain(w);
		despairPulse(w);
		stopDrain();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (changing() > 0) return false;
		return super.hurt(source, amount);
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
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putInt("Phase", phase());
		nbt.putFloat("Fed", fed());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		entityData.set(PHASE, nbt.getInt("Phase"));
		entityData.set(FED, nbt.getFloat("Fed"));
		if (phase() != HUMAN) setFlying();
		if (phase() == WRAITH) bossBar.setName(Component.literal("The Misery").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
		if (phase() == QUEEN) bossBar.setName(Component.literal("Penelope Spectra, Queen of Sorrow").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return phase() == HUMAN ? SoundEvents.VILLAGER_AMBIENT : ModSounds.GHOST_HOSTILE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return phase() == HUMAN ? SoundEvents.PLAYER_HURT : ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return phase() == HUMAN ? 1.3f : phase() == WRAITH ? 0.6f : 1.0f;
	}
}
