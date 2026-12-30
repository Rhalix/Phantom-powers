package com.phantompowers.entity;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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
 * Rev's Shade: his own shadow, torn loose and alive. A smoky, long-armed thing with ember eyes that lunges and
 * claws, snatches you and drags you toward Rev, and blinds you in a cloud of darkness. It fades when Rev falls.
 */
public class ShadeEntity extends AbstractGhostEntity implements Enemy {
	private static final EntityDataAccessor<Integer> SWIPE = SynchedEntityData.defineId(ShadeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> BOSS = SynchedEntityData.defineId(ShadeEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> CLONE = SynchedEntityData.defineId(ShadeEntity.class, EntityDataSerializers.BOOLEAN);
	private final net.minecraft.server.level.ServerBossEvent bossBar = new net.minecraft.server.level.ServerBossEvent(
			net.minecraft.network.chat.Component.literal("Shadow").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE),
			net.minecraft.world.BossEvent.BossBarColor.PURPLE, net.minecraft.world.BossEvent.BossBarOverlay.NOTCHED_10);
	private boolean decided, eclipse;
	private int blinkCooldown = 120, eclipseCooldown = 200;
	private UUID owner;
	private int grabCooldown = 100, cloudCooldown = 160, swipe;

	public ShadeEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 30;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 90.0)
				.add(Attributes.MOVEMENT_SPEED, 0.36)
				.add(Attributes.FLYING_SPEED, 0.8)
				.add(Attributes.ATTACK_DAMAGE, 7.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SWIPE, 0);
		this.entityData.define(BOSS, false);
		this.entityData.define(CLONE, false);
	}

	/** Fought on its own (not as Rev's helper): a full boss. */
	public boolean isBoss() {
		return entityData.get(BOSS);
	}

	/** One of the boss's shadow clones (fades when the real one falls). */
	public boolean isClone() {
		return entityData.get(CLONE);
	}

	private void makeClone(Entity master) {
		this.owner = master.getUUID();
		entityData.set(CLONE, true);
		decided = true;
	}

	/** 0..1 claw swipe (client animation). */
	public float swipe() {
		return Math.min(1f, entityData.get(SWIPE) / 8f);
	}

	public void setOwner(RevEntity rev) {
		this.owner = rev.getUUID();
		decided = true;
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
		if (level().isClientSide) {
			if (random.nextInt(2) == 0) {
				level().addParticle(ParticleTypes.LARGE_SMOKE, getX() + (random.nextDouble() - 0.5) * 0.8, getY() + random.nextDouble() * getBbHeight(),
						getZ() + (random.nextDouble() - 0.5) * 0.8, 0, 0.02, 0);
			}
			if (random.nextInt(5) == 0) {
				level().addParticle(ParticleTypes.SMALL_FLAME, getX() + (random.nextDouble() - 0.5) * 0.6, getY() + getBbHeight() * 0.8,
						getZ() + (random.nextDouble() - 0.5) * 0.6, 0, 0.01, 0);
			}
		}
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		swipe = 8;
		boolean hit = super.doHurtTarget(target);
		if (hit && level() instanceof ServerLevel w) {
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.2f, 0.6f);
		}
		return hit;
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (swipe > 0) swipe--;
		entityData.set(SWIPE, swipe);
		if (!(level() instanceof ServerLevel w)) return;
		if (!decided) {
			decided = true;
			if (owner == null) becomeBoss();
		}
		if (isBoss()) {
			bossBar.setProgress(getHealth() / getMaxHealth());
			tickBoss(w);
		}
		Entity rev = owner == null ? null : w.getEntity(owner);
		if (owner != null && (rev == null || !rev.isAlive())) {
			fade(w);
			return;
		}
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		if (--grabCooldown <= 0 && distanceToSqr(target) < 12 * 12) {
			grabCooldown = 140;
			swipe = 8;
			// Shadow grab: a dark tendril yanks the target toward Rev (or toward the Shade)
			Vec3 toward = (rev != null ? rev.position() : position()).subtract(target.position()).normalize();
			target.push(toward.x * 1.4, 0.45, toward.z * 1.4);
			target.hurtMarked = true;
			Vec3 a = position().add(0, getBbHeight() * 0.6, 0), b = target.position().add(0, target.getBbHeight() * 0.5, 0);
			for (int i = 0; i <= 16; i++) {
				Vec3 p = a.lerp(b, i / 16.0);
				w.sendParticles(ParticleTypes.SQUID_INK, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.01);
			}
			w.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WARDEN_TENDRIL_CLICKS, SoundSource.HOSTILE, 1.5f, 0.6f);
		}
		if (--cloudCooldown <= 0 && distanceToSqr(target) < 6 * 6) {
			cloudCooldown = 200;
			w.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 80, 2.5, 1.2, 2.5, 0.02);
			for (Entity e : w.getEntities(this, getBoundingBox().inflate(4), e -> e instanceof Player)) {
				((Player) e).addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
				((Player) e).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
			}
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 0.9f, 1.5f);
		}
	}

	// ------------------------------------------------------------- boss mode

	private void becomeBoss() {
		entityData.set(BOSS, true);
		var hp = getAttribute(Attributes.MAX_HEALTH);
		if (hp != null && com.phantompowers.compat.Mods.get(hp, com.phantompowers.PhantomMod.id("shade_boss")) == null) {
			hp.addPermanentModifier(com.phantompowers.compat.Mods.make(com.phantompowers.PhantomMod.id("shade_boss"), 170,
					net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
		}
		setHealth(getMaxHealth());
		xpReward = 120;
		setPersistenceRequired();
	}

	private void tickBoss(ServerLevel w) {
		if (tickCount % 20 == 0) {
			for (net.minecraft.server.level.ServerPlayer sp : w.getPlayers(sp -> sp.distanceToSqr(this) < 64 * 64)) { if (!showcase()) bossBar.addPlayer(sp); }
		}
		if (!eclipse && getHealth() <= getMaxHealth() * 0.5f) startEclipse(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		float speed = eclipse ? 0.65f : 1f;
		if (--blinkCooldown <= 0 && distanceToSqr(target) < 24 * 24) {
			blinkCooldown = (int) (120 * speed);
			BossMoves.blinkBehind(w, this, target, 2.0);
			swipe = 8;
		}
		if (eclipse && --eclipseCooldown <= 0) {
			eclipseCooldown = 220;
			eclipsePulse(w);
		}
	}

	/** Stage two: the light goes out, and two shadow clones peel off it. */
	private void startEclipse(ServerLevel w) {
		eclipse = true;
		heal(getMaxHealth() * 0.08f);
		bossBar.setName(net.minecraft.network.chat.Component.literal("Shadow: ECLIPSE").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE, net.minecraft.ChatFormatting.BOLD));
		bossBar.setColor(net.minecraft.world.BossEvent.BossBarColor.RED);
		for (int i = 0; i < 2; i++) splitClone(w);
		eclipsePulse(w);
		org.slf4j.LoggerFactory.getLogger("phantom").info("Shadow split into the Eclipse (stage two)");
	}

	public void splitClone(ServerLevel w) {
		ShadeEntity c = com.phantompowers.ModEntities.SHADE.create(w);
		if (c == null) return;
		c.makeClone(this);
		c.moveTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, getYRot(), 0);
		var hp = c.getAttribute(Attributes.MAX_HEALTH);
		if (hp != null) hp.setBaseValue(35);
		c.setHealth(35);
		if (getTarget() != null) c.setTarget(getTarget());
		w.addFreshEntity(c);
		w.sendParticles(ParticleTypes.SQUID_INK, c.getX(), c.getY() + 1, c.getZ(), 30, 0.4, 0.8, 0.4, 0.1);
	}

	/** Darkness rolls out over everyone nearby and the shadows bite. */
	public void eclipsePulse(ServerLevel w) {
		w.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 120, 6, 1.5, 6, 0.02);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 2f, 0.7f);
		for (Player p : w.getPlayers(p -> p.distanceToSqr(this) < 24 * 24 && !p.isCreative() && !p.isSpectator())) {
			p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0));
			p.hurt(damageSources().indirectMagic(this, this), 4f);
		}
	}

	/** Used by the CI test: try the boss moves once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		if (!isBoss()) becomeBoss();
		setTarget(target);
		BossMoves.blinkBehind(w, this, target, 2.0);
		startEclipse(w);
	}

	@Override
	public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
		super.startSeenByPlayer(player);
		if (isBoss()) { if (!showcase()) bossBar.addPlayer(player); }
	}

	@Override
	public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	public boolean requiresCustomPersistence() {
		return isBoss() || super.requiresCustomPersistence();
	}

	@Override
	protected void dropFromLootTable(DamageSource source, boolean causedByPlayer) {
		// Rev's helper and the clones only leave a little ectoplasm; the boss drops its full loot table
		if (isBoss()) super.dropFromLootTable(source, causedByPlayer);
		else if (!isClone()) spawnAtLocation(new net.minecraft.world.item.ItemStack(com.phantompowers.ModItems.ECTOPLASM, 1 + random.nextInt(3)));
	}

	private void fade(ServerLevel w) {
		w.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 50, 0.5, 1.0, 0.5, 0.05);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 1.0f, 1.4f);
		discard();
	}

	@Override
	public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		if (owner != null) nbt.putUUID("Owner", owner);
		nbt.putBoolean("Boss", isBoss());
		nbt.putBoolean("Clone", isClone());
		nbt.putBoolean("Eclipse", eclipse);
		nbt.putBoolean("Decided", decided);
	}

	@Override
	public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.hasUUID("Owner")) owner = nbt.getUUID("Owner");
		if (nbt.getBoolean("Boss")) entityData.set(BOSS, true);
		if (nbt.getBoolean("Clone")) entityData.set(CLONE, true);
		eclipse = nbt.getBoolean("Eclipse");
		decided = nbt.getBoolean("Decided");
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WARDEN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.WARDEN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WARDEN_DEATH;
	}
}
