package com.phantompowers.entity;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Ghost Yeti: a huge shaggy yeti of the Frostbite Tundra. Most are gentle and only fight back if you hit them;
 * some are feral and charge on sight. Feed one raw fish to befriend it: it follows you, fights whatever
 * attacks you (or whatever you attack), and sneak-right-click tells it to stay or follow.
 */
public class GhostYetiEntity extends WalkerGhostEntity {
	private static final EntityDataAccessor<Boolean> FERAL = SynchedEntityData.defineId(GhostYetiEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(GhostYetiEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(GhostYetiEntity.class, EntityDataSerializers.BOOLEAN);
	private UUID owner;
	private int slamCooldown = 60;

	public GhostYetiEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 10;
		if (!world.isClientSide) entityData.set(FERAL, random.nextFloat() < 0.25f);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 60.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.ATTACK_KNOCKBACK, 1.2)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(FERAL, false);
		this.entityData.define(SITTING, false);
		this.entityData.define(TAMED, false);
	}

	public boolean isFeral() {
		return entityData.get(FERAL);
	}

	public boolean isSitting() {
		return entityData.get(SITTING);
	}

	public boolean isTamed() {
		return entityData.get(TAMED);
	}

	public LivingEntity getOwner() {
		if (owner == null || !(level() instanceof ServerLevel w)) return null;
		return w.getPlayerByUUID(owner);
	}

	@Override
	protected void registerGoals() {
		addIdleGoals();
		this.goalSelector.addGoal(1, new StayGoal());
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
		this.goalSelector.addGoal(4, new FollowOwnerGoal());
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new DefendOwnerGoal(false));
		this.targetSelector.addGoal(3, new DefendOwnerGoal(true));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, e -> isFeral() && !isTamed()));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
				e -> isTamed() && e instanceof Enemy && !(e instanceof GhostYetiEntity) && ownerNear(e, 14)));
	}

	private boolean ownerNear(Entity e, double r) {
		LivingEntity o = getOwner();
		return o != null && o.distanceToSqr(e) < r * r;
	}

	@Override
	public void setTarget(LivingEntity target) {
		if (target != null && isTamed() && target.getUUID().equals(owner)) return;
		if (target instanceof GhostYetiEntity y && y.isTamed() && owner != null && owner.equals(y.owner)) return;
		super.setTarget(target);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean fish = stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD) || stack.is(Items.COOKED_SALMON);
		if (level().isClientSide) return fish || isTamed() ? InteractionResult.SUCCESS : InteractionResult.PASS;
		ServerLevel w = (ServerLevel) level();
		if (isTamed() && player.getUUID().equals(owner)) {
			if (fish && getHealth() < getMaxHealth()) {
				com.phantompowers.compat.Stacks.consume(stack, 1, player);
				heal(12f);
				w.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.4, getZ(), 3, 0.4, 0.2, 0.4, 0);
				return InteractionResult.CONSUME;
			}
			if (player.isShiftKeyDown()) {
				boolean sit = !isSitting();
				entityData.set(SITTING, sit);
				getNavigation().stop();
				setTarget(null);
				player.displayClientMessage(Component.literal(sit ? "Your yeti plops down and waits." : "Your yeti gets up and follows you.").withStyle(ChatFormatting.AQUA), true);
				return InteractionResult.CONSUME;
			}
			return InteractionResult.PASS;
		}
		if (fish && !isTamed()) {
			com.phantompowers.compat.Stacks.consume(stack, 1, player);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 1.2f, 0.6f);
			if (random.nextInt(isFeral() ? 6 : 3) == 0) {
				owner = player.getUUID();
				entityData.set(TAMED, true);
				entityData.set(FERAL, false);
				setTarget(null);
				setLastHurtByMob(null);
				setPersistenceRequired();
				getNavigation().stop();
				w.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.4, getZ(), 8, 0.6, 0.3, 0.6, 0);
				w.playSound(null, getX(), getY(), getZ(), SoundEvents.POLAR_BEAR_AMBIENT, SoundSource.NEUTRAL, 1.5f, 0.6f);
				player.displayClientMessage(Component.literal("The Ghost Yeti is your friend now! It will follow you and fight by your side. (Sneak + right-click: stay / follow)")
						.withStyle(ChatFormatting.AQUA), false);
			} else {
				w.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 2.4, getZ(), 6, 0.4, 0.2, 0.4, 0.01);
			}
			return InteractionResult.CONSUME;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (slamCooldown > 0) slamCooldown--;
		LivingEntity t = getTarget();
		// ground slam: frost bursts out and everything nearby (but friends) is knocked back and slowed
		if (t != null && slamCooldown == 0 && distanceToSqr(t) < 12 && onGround()) {
			slamCooldown = 100 + random.nextInt(60);
			ServerLevel w = (ServerLevel) level();
			swing(InteractionHand.MAIN_HAND);
			w.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 0.2, getZ(), 60, 2.0, 0.2, 2.0, 0.08);
			w.sendParticles(ParticleTypes.ITEM_SNOWBALL, getX(), getY() + 0.3, getZ(), 30, 1.5, 0.2, 1.5, 0.1);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 1.2f, 0.7f);
			for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3.5, 1, 3.5), e -> e != this && e.isAlive())) {
				if (isTamed() && (e.getUUID().equals(owner) || e instanceof GhostYetiEntity)) continue;
				if (!isTamed() && !isFeral() && e != t) continue;
				e.hurt(damageSources().mobAttack(this), 6f);
				Vec3 push = e.position().subtract(position()).normalize();
				e.push(push.x * 1.1, 0.5, push.z * 1.1);
				e.hurtMarked = true;
				e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
			}
		}
		// keep up with the owner (even if they run far ahead)
		LivingEntity o = getOwner();
		if (o != null && !isSitting() && distanceToSqr(o) > 30 * 30 && o.level() == level()) {
			Vec3 at = o.position().add(o.getLookAngle().scale(-2));
			moveTo(at.x, o.getY(), at.z, getYRot(), getXRot());
			getNavigation().stop();
		}
		if (isTamed() && tickCount % 100 == 0 && getHealth() < getMaxHealth()) heal(1f);
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit) {
			target.push(0, 0.35, 0);
			target.hurtMarked = true;
		}
		return hit;
	}

	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return !isTamed() && super.removeWhenFarAway(distanceSquared);
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Feral", isFeral());
		nbt.putBoolean("Sitting", isSitting());
		if (owner != null) nbt.putUUID("Owner", owner);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		entityData.set(FERAL, nbt.getBoolean("Feral"));
		entityData.set(SITTING, nbt.getBoolean("Sitting"));
		if (nbt.hasUUID("Owner")) {
			owner = nbt.getUUID("Owner");
			entityData.set(TAMED, true);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.POLAR_BEAR_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
		return SoundEvents.POLAR_BEAR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.POLAR_BEAR_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.55f + random.nextFloat() * 0.1f;
	}

	// ---------------------------------------------------------------- goals

	/** Sitting yetis stay put. */
	class StayGoal extends Goal {
		StayGoal() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return isTamed() && isSitting();
		}

		@Override
		public void start() {
			getNavigation().stop();
		}
	}

	class FollowOwnerGoal extends Goal {
		private int repath;

		FollowOwnerGoal() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity o = getOwner();
			return o != null && !isSitting() && getTarget() == null && distanceToSqr(o) > 36;
		}

		@Override
		public boolean canContinueToUse() {
			LivingEntity o = getOwner();
			return o != null && !isSitting() && getTarget() == null && distanceToSqr(o) > 9;
		}

		@Override
		public void tick() {
			LivingEntity o = getOwner();
			if (o == null) return;
			getLookControl().setLookAt(o, 10f, getMaxHeadXRot());
			if (--repath <= 0) {
				repath = 10;
				getNavigation().moveTo(o, 1.2);
			}
		}

		@Override
		public void stop() {
			getNavigation().stop();
		}
	}

	/** Attack whatever hurt the owner (or whatever the owner is attacking). */
	class DefendOwnerGoal extends TargetGoal {
		private final boolean ownersTarget;
		private LivingEntity found;
		private int lastTime;

		DefendOwnerGoal(boolean ownersTarget) {
			super(GhostYetiEntity.this, false);
			this.ownersTarget = ownersTarget;
			setFlags(EnumSet.of(Flag.TARGET));
		}

		@Override
		public boolean canUse() {
			LivingEntity o = getOwner();
			if (o == null || isSitting()) return false;
			found = ownersTarget ? o.getLastHurtMob() : o.getLastHurtByMob();
			int time = ownersTarget ? o.getLastHurtMobTimestamp() : o.getLastHurtByMobTimestamp();
			if (found == null || found == GhostYetiEntity.this || time == lastTime) return false;
			if (found instanceof GhostYetiEntity y && owner.equals(y.owner)) return false;
			return canAttack(found, TargetingConditions.DEFAULT);
		}

		@Override
		public void start() {
			mob.setTarget(found);
			LivingEntity o = getOwner();
			if (o != null) lastTime = ownersTarget ? o.getLastHurtMobTimestamp() : o.getLastHurtByMobTimestamp();
			super.start();
		}
	}
}
