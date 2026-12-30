package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModSounds;
import com.phantompowers.PhantomMod;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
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
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
 * Voltage: a punk-rock ghost with crackling electric hair and a lightning guitar.
 * Power chords blast sound waves, her solos call down lightning, and her fans show up to fight for her.
 * Amp Blasts send rolling sound shockwaves along the ground, and she Stage Dives onto you with a lightning crash.
 * Below 40% health she goes into an Encore: faster, louder, wilder, and the floor itself gets electrified.
 */
public class VoltageEntity extends AbstractGhostEntity implements Enemy {
	private static final EntityDataAccessor<Boolean> ENCORE = SynchedEntityData.defineId(VoltageEntity.class, EntityDataSerializers.BOOLEAN);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Voltage").withStyle(ChatFormatting.LIGHT_PURPLE),
			BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_10);
	private int chordCooldown = 40;
	private int boltCooldown = 80;
	private int fanCooldown = 200;
	private int strum;
	private int ampCooldown = 120;
	private int diveCooldown = 200;
	private int floorCooldown = 140;

	public VoltageEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 140;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 260.0)
				.add(Attributes.ARMOR, 5.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(ENCORE, false);
	}

	public boolean isEncore() {
		return entityData.get(ENCORE);
	}

	/** 0..1, how hard she's strumming right now (client animation). */
	public float strum() {
		return Math.min(1f, strum / 8f);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new HostileGhostEntity.ChargeGoal(this));
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	public void tick() {
		super.tick();
		if (strum > 0) strum--;
		if (level().isClientSide && random.nextInt(isEncore() ? 2 : 5) == 0) {
			level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() + (random.nextDouble() - 0.5) * 1.5,
					getY() + getBbHeight() * 0.95, getZ() + (random.nextDouble() - 0.5) * 1.5, 0, 0.1, 0);
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (!isEncore() && getHealth() <= getMaxHealth() * 0.4f) encore(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		float speed = isEncore() ? 0.6f : 1f;

		if (--chordCooldown <= 0 && distanceToSqr(target) < 16 * 16) {
			chordCooldown = (int) (55 * speed);
			powerChord(w, target);
		}
		if (--boltCooldown <= 0) {
			boltCooldown = (int) (90 * speed);
			lightning(w, target.position());
			if (isEncore()) lightning(w, target.position().add(random.nextInt(7) - 3, 0, random.nextInt(7) - 3));
		}
		if (--ampCooldown <= 0 && distanceToSqr(target) < 18 * 18) {
			ampCooldown = (int) (170 * speed);
			ampBlast(w);
		}
		if (--diveCooldown <= 0 && distanceToSqr(target) < 24 * 24) {
			diveCooldown = (int) (220 * speed);
			stageDive(w, target);
		}
		if (isEncore() && --floorCooldown <= 0) {
			floorCooldown = 150;
			electricFloor(w);
		}
		if (--fanCooldown <= 0) {
			fanCooldown = (int) (260 * speed);
			for (int i = 0; i < 2; i++) {
				HostileGhostEntity fan = ModEntities.HOSTILE_GHOST.create(w);
				if (fan == null) continue;
				fan.moveTo(getX() + random.nextInt(5) - 2, getY() + 1, getZ() + random.nextInt(5) - 2, 0, 0);
				fan.setCustomName(Component.literal("Screaming Fan"));
				fan.setTarget(target);
				w.addFreshEntity(fan);
			}
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.HOSTILE, 1.5f, 0.6f);
		}
	}

	/** A sonic blast of sound straight at the target. */
	private void powerChord(ServerLevel w, LivingEntity target) {
		strum = 10;
		Vec3 from = position().add(0, getBbHeight() * 0.5, 0);
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);
		Vec3 dir = to.subtract(from).normalize();
		for (Entity e : w.getEntities(this, getBoundingBox().inflate(16), e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
			Vec3 d = e.position().add(0, e.getBbHeight() / 2, 0).subtract(from);
			double len = d.length();
			if (len > 16 || len < 0.1 || d.scale(1 / len).dot(dir) < 0.85) continue;
			e.hurt(damageSources().sonicBoom(this), isEncore() ? 9f : 7f);
			e.push(dir.x * 1.3, 0.35, dir.z * 1.3);
			e.hurtMarked = true;
		}
		BossMoves.soundWave(w, from, dir, 16f, isEncore() ? 0xFF33CC : 0xFF66FF);
		playChord(w, 0.8f);
	}

	/** Her amps boom: three sound shockwaves roll out across the floor. Jump over them! */
	public void ampBlast(ServerLevel w) {
		strum = 12;
		for (int i = 0; i < 3; i++) {
			BossMoves.later(1 + i * 12, () -> {
				if (!isAlive()) return;
				Vec3 spot = BossMoves.ground(w, position());
				BossMoves.groundWave(w, this, spot, 13, isEncore() ? 7f : 5f, 0xFF66FF);
				playChord(w, 0.6f);
			});
		}
	}

	/** Leaps off the stage and crashes down on the target in a burst of lightning. */
	public void stageDive(ServerLevel w, LivingEntity target) {
		Vec3 spot = BossMoves.ground(w, target.position());
		BossMoves.warn(w, spot, 3.0, 20, 0xFFEE55);
		strum = 10;
		push(0, 1.4, 0);
		hurtMarked = true;
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("Voltage: \"STAGE DIVE!\"").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
		}
		BossMoves.later(20, () -> {
			if (!isAlive()) return;
			moveTo(spot.x, spot.y + 0.1, spot.z, getYRot(), 0);
			lightning(w, spot);
			BossMoves.groundWave(w, this, spot, 8, isEncore() ? 11f : 9f, 0xFFEE55);
		});
	}

	/** Encore only: lightning bursts out of the floor in rings around her. */
	public void electricFloor(ServerLevel w) {
		strum = 14;
		for (int ring = 0; ring < 3; ring++) {
			final double r = 4 + ring * 4;
			final int n = 5 + ring * 3;
			BossMoves.later(1 + ring * 10, () -> {
				if (!isAlive()) return;
				double off = random.nextDouble() * Math.PI;
				for (int i = 0; i < n; i++) {
					double a = off + i * Math.PI * 2 / n;
					Vec3 at = BossMoves.ground(w, position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
					lightning(w, at);
				}
			});
		}
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		powerChord(w, target);
		ampBlast(w);
		stageDive(w, target);
		electricFloor(w);
	}

	private void lightning(ServerLevel w, Vec3 at) {
		strum = 6;
		LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(w);
		if (bolt != null) {
			bolt.setVisualOnly(true);
			bolt.moveTo(at);
			w.addFreshEntity(bolt);
		}
		for (Entity e : w.getEntities(this, new net.minecraft.world.phys.AABB(at, at).inflate(2.5, 3, 2.5),
				e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
			e.hurt(damageSources().lightningBolt(), isEncore() ? 9f : 7f);
		}
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.5, at.z, 40, 1.0, 0.5, 1.0, 0.3);
		playChord(w, 1.2f);
	}

	private int musicCooldown;

	/** Real guitar riffs (not too often, so they don't pile up on each other). */
	private void playChord(ServerLevel w, float pitch) {
		if (tickCount < musicCooldown) {
			w.playSound(null, getX(), getY(), getZ(), ModSounds.GUITAR_HIT, SoundSource.HOSTILE, 2.0f, pitch < 1 ? 1f : 1.12f);
			return;
		}
		musicCooldown = tickCount + 50;
		w.playSound(null, getX(), getY(), getZ(), pitch > 1 ? ModSounds.GUITAR_SOLO : ModSounds.GUITAR_RIFF, SoundSource.HOSTILE, 3.0f, 1.0f);
	}

	private void encore(ServerLevel w) {
		entityData.set(ENCORE, true);
		heal(getMaxHealth() * 0.1f);
		bossBar.setName(Component.literal("Voltage: ENCORE!").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.PURPLE);
		AttributeInstance speed = getAttribute(Attributes.FLYING_SPEED);
		if (speed != null && com.phantompowers.compat.Mods.get(speed, PhantomMod.id("encore")) == null) {
			speed.addPermanentModifier(com.phantompowers.compat.Mods.make(PhantomMod.id("encore"), 0.25, AttributeModifier.Operation.ADDITION));
		}
		for (int i = 0; i < 4; i++) lightning(w, position().add(random.nextInt(11) - 5, 0, random.nextInt(11) - 5));
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 3.0f, 1.3f);
		org.slf4j.LoggerFactory.getLogger("phantom").info("Voltage started her Encore (stage two)");
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Voltage: \"You want an ENCORE? You got one!\"").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), false);
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Encore", isEncore());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Encore")) entityData.set(ENCORE, true);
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
		return ModSounds.GUITAR_HIT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}
}
