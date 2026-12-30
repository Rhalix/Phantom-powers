package com.phantompowers.entity;

import com.phantompowers.GhostPowers;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.network.RingPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

/**
 * A clone grown from your DNA in a Cloning Pod: looks like you (as a girl or a boy, whichever you picked),
 * follows you around, and when a fight starts it goes ghost and joins in with punches and ecto blasts.
 */
public class PlayerCloneEntity extends PathfinderMob {
	private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(PlayerCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final EntityDataAccessor<Boolean> FEMALE = SynchedEntityData.defineId(PlayerCloneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> GHOST = SynchedEntityData.defineId(PlayerCloneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DARK = SynchedEntityData.defineId(PlayerCloneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> STAYING = SynchedEntityData.defineId(PlayerCloneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final String[] LINES = {"Ready when you are!", "I've got your back.", "Weird... I remember things I never did.",
			"Going ghost? Me too!", "Do you think I'm the original?", "Race you!"};
	private int blastCooldown = 40;

	public PlayerCloneEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 0;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 30.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 5.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(OWNER, Optional.empty());
		this.entityData.define(FEMALE, false);
		this.entityData.define(GHOST, false);
		this.entityData.define(STAYING, false);
		this.entityData.define(DARK, false);
	}

	public void setup(UUID owner, String name, boolean female) {
		setup(owner, name, female, false);
	}

	/** Grown from ghost DNA: the clone always comes out in ghost form (evil ghost form for evil half-ghost DNA). */
	public void setup(UUID owner, String name, boolean female, boolean dark) {
		entityData.set(OWNER, Optional.of(owner));
		entityData.set(FEMALE, female);
		entityData.set(DARK, dark);
		entityData.set(GHOST, true);
		formHold = 100;
		setCustomName(Component.literal(name + "'s " + (dark ? "Evil " : "") + "Clone"));
	}

	public boolean isDark() {
		return entityData.get(DARK);
	}

	public UUID ownerId() {
		return entityData.get(OWNER).orElse(null);
	}

	public boolean isFemale() {
		return entityData.get(FEMALE);
	}

	public boolean isGhostForm() {
		return entityData.get(GHOST);
	}

	public boolean isStaying() {
		return entityData.get(STAYING);
	}

	public LivingEntity getOwner() {
		UUID id = ownerId();
		if (id == null || !(level() instanceof ServerLevel w)) return null;
		return w.getPlayerByUUID(id);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new StayGoal());
		goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true) {
			@Override
			public boolean canUse() {
				return !isGhostForm() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !isGhostForm() && super.canContinueToUse();
			}
		});
		goalSelector.addGoal(4, new FollowOwnerGoal());
		goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8) {
			@Override
			public boolean canUse() {
				return !isGhostForm() && super.canUse();
			}
		});
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new DefendOwnerGoal(false));
		targetSelector.addGoal(3, new DefendOwnerGoal(true));
		targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
				e -> e instanceof Enemy && ownerNear(e, 16)));
	}

	private boolean ownerNear(Entity e, double r) {
		LivingEntity o = getOwner();
		return o != null && o.distanceToSqr(e) < r * r;
	}

	@Override
	public void setTarget(LivingEntity target) {
		if (target != null && target.getUUID().equals(ownerId())) return;
		if (target instanceof PlayerCloneEntity c && c.ownerId() != null && c.ownerId().equals(ownerId())) return;
		if (target instanceof GhostCloneEntity gc && gc.owner().map(id -> id.equals(ownerId())).orElse(false)) return;
		super.setTarget(target);
	}

	private int formHold, skills, meleeCooldown, frostCd = 60, wailCd = 120, stingCd = 80, spinCd = 160, tornadoCd = 200, invisCd;
	private boolean ownerDark;

	private boolean can(int skill) {
		return (skills & (1 << skill)) != 0;
	}

	/** Evil powers if it was grown from evil DNA, or if its original is the evil half-ghost right now. */
	private boolean evil() {
		return isDark() || ownerDark;
	}

	private int color() {
		return isDark() ? 0xFF4FC8 : 0x33FF77;
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		ServerLevel w = (ServerLevel) level();
		LivingEntity o = getOwner();
		// Copy the original: its powers, and whether it's in ghost form right now
		if (o instanceof ServerPlayer sp && tickCount % 20 == 0) {
			com.phantompowers.GhostData d = com.phantompowers.GhostState.of(sp.getServer()).data(sp.getUUID());
			skills = d.unlocked | 1;
			ownerDark = d.dark && d.darkMode;
			if (formHold > 0) formHold = Math.max(0, formHold - 20);
			else if (d.transformed != isGhostForm()) switchForm(w, d.transformed);
		}
		LivingEntity t = getTarget();
		if (t != null && !t.isAlive()) setTarget(t = null);
		if (meleeCooldown > 0) meleeCooldown--;
		if (blastCooldown > 0) blastCooldown--;
		if (frostCd > 0) frostCd--;
		if (wailCd > 0) wailCd--;
		if (stingCd > 0) stingCd--;
		if (spinCd > 0) spinCd--;
		if (tornadoCd > 0) tornadoCd--;
		if (invisCd > 0) invisCd--;
		setNoGravity(isGhostForm());
		if (isGhostForm()) {
			fallDistance = 0;
			fly(o, t);
			if (t != null) usePowers(w, t);
		}
		if (o != null && !isStaying() && distanceToSqr(o) > 32 * 32 && o.level() == level()) {
			Vec3 at = o.position().add(o.getLookAngle().scale(-2));
			moveTo(at.x, o.getY(), at.z, getYRot(), getXRot());
			getNavigation().stop();
		}
		if (tickCount % 80 == 0 && getHealth() < getMaxHealth()) heal(1f);
	}

	/** Going ghost (or back to human) along with the original: the same rings sweep over the clone. */
	private void switchForm(ServerLevel w, boolean ghost) {
		entityData.set(GHOST, ghost);
		var ring = new com.phantompowers.network.RingPayload(getId(), 20, ghost ? 0 : 4);
		for (ServerPlayer v : PlayerLookup.around(w, position(), 96)) {
			if (ServerPlayNetworking.canSend(v, com.phantompowers.network.RingPayload.ID)) ServerPlayNetworking.send(v, ring);
		}
		w.playSound(null, getX(), getY(), getZ(), ghost ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.NEUTRAL, 0.7f, 1.7f);
		if (!ghost) {
			setNoGravity(false);
			setInvisible(false);
		}
	}

	/** Ghost form flies: hovers beside you, follows you into the air, and swoops at whatever it's fighting. */
	private void fly(LivingEntity o, LivingEntity t) {
		getNavigation().stop();
		Vec3 dest = null;
		if (t != null) {
			Vec3 away = position().subtract(t.position());
			away = new Vec3(away.x, 0, away.z);
			away = away.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : away.normalize();
			dest = t.position().add(away.scale(1.6)).add(0, t.getBbHeight() * 0.25, 0);
			getLookControl().setLookAt(t, 30f, 30f);
			if (distanceToSqr(t) < 4.5 && meleeCooldown == 0) {
				meleeCooldown = 12;
				swing(InteractionHand.MAIN_HAND);
				doHurtTarget(t);
				if (can(com.phantompowers.GhostPowers.FISTS)) {
					t.hurt(damageSources().mobAttack(this), 3f);
					((ServerLevel) level()).sendParticles(isDark() ? PINK : GhostPowers.GREEN, t.getX(), t.getY() + 1, t.getZ(), 10, 0.3, 0.3, 0.3, 0);
				}
			}
		} else if (o != null && !isStaying() && o.level() == level()) {
			float side = (getId() % 2 == 0 ? 120f : -120f);
			Vec3 off = Vec3.directionFromRotation(0, o.getYRot() + side).scale(2.0);
			dest = o.position().add(off).add(0, o.onGround() ? 0.3 : 0.2, 0);
			if (distanceToSqr(o) < 64) getLookControl().setLookAt(o, 10f, 10f);
		}
		Vec3 v = getDeltaMovement();
		if (dest != null) {
			Vec3 d = dest.subtract(position());
			double len = d.length();
			Vec3 want = len > 0.25 ? d.scale(Math.min(0.75, len * 0.2) / len) : Vec3.ZERO;
			v = v.lerp(want, 0.35);
			if (len > 0.5) {
				float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90f;
				if (t == null) setYRot(Mth.approachDegrees(getYRot(), yaw, 15f));
			}
		} else {
			v = v.scale(0.6);
		}
		v = v.add(0, Mth.sin(tickCount * 0.15f) * 0.006, 0);
		setDeltaMovement(v);
		yBodyRot = getYRot();
		if (tickCount % 3 == 0) ((ServerLevel) level()).sendParticles(isDark() ? PINK : GhostPowers.GREEN, getX(), getY() + 0.2, getZ(), 1, 0.15, 0.05, 0.15, 0);
	}

	private static final net.minecraft.core.particles.DustParticleOptions PINK = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1f, 0.31f, 0.78f), 1.3f);

	private void beam(ServerLevel w, Vec3 from, Vec3 to, int color) {
		BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) to.x, (float) to.y, (float) to.z, color);
		for (ServerPlayer v : PlayerLookup.around(w, from, 64)) {
			if (ServerPlayNetworking.canSend(v, BeamPayload.ID)) ServerPlayNetworking.send(v, beam);
		}
	}

	/** The same powers as the original (whatever it has unlocked), hero or evil. */
	private void usePowers(ServerLevel w, LivingEntity t) {
		if (!hasLineOfSight(t)) return;
		double d = distanceToSqr(t);
		Vec3 from = getEyePosition().add(getLookAngle().scale(0.5));
		Vec3 to = t.getBoundingBox().getCenter();
		float bonus = com.phantompowers.HunterSuit.ghostBonus(t);
		// Dark: stinger dash and shock
		if (evil() && can(com.phantompowers.GhostPowers.STINGER) && stingCd == 0 && d < 16 * 16) {
			stingCd = 140;
			Vec3 at = to.add(position().subtract(t.position()).normalize().scale(1.2));
			moveTo(at.x, t.getY(), at.z, getYRot(), getXRot());
			beam(w, getEyePosition(), to, 0xFF4FC8);
			t.hurt(damageSources().indirectMagic(this, getOwner()), 7f * bonus);
			t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
			w.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 25, 0.4, 0.6, 0.4, 0.3);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.NEUTRAL, 0.6f, 1.6f);
			return;
		}
		// Dark: spin, flinging everything nearby away
		if (evil() && can(com.phantompowers.GhostPowers.SPIN) && spinCd == 0 && d < 9) {
			spinCd = 260;
			for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.5), this::enemy)) {
				e.hurt(damageSources().mobAttack(this), 5f * com.phantompowers.HunterSuit.ghostBonus(e));
				Vec3 push = e.position().subtract(position()).normalize();
				e.knockback(1.4, -push.x, -push.z);
			}
			w.sendParticles(PINK, getX(), getY() + 1, getZ(), 60, 2, 0.6, 2, 0.1);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.8f, 0.8f);
			return;
		}
		// Ghostly wail: a cone of sound that blasts enemies back
		if (can(com.phantompowers.GhostPowers.WAIL) && wailCd == 0 && d < 8 * 8) {
			wailCd = 280;
			Vec3 dir = to.subtract(from).normalize();
			BossMoves.send(w, new com.phantompowers.network.ShockwavePayload((float) from.x, (float) from.y, (float) from.z,
					(float) dir.x, (float) dir.y, (float) dir.z, 9f, color(), 0));
			for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::enemy)) {
				Vec3 to2 = e.position().subtract(position());
				if (to2.normalize().dot(dir) < 0.6) continue;
				e.hurt(damageSources().indirectMagic(this, getOwner()), 6f * com.phantompowers.HunterSuit.ghostBonus(e));
				e.knockback(1.6, -dir.x, -dir.z);
			}
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.NEUTRAL, 0.6f, 1.6f);
			return;
		}
		// Tornado: a whirlwind that drags enemies round and hurts them
		if (can(com.phantompowers.GhostPowers.TORNADO) && tornadoCd == 0 && d < 12 * 12) {
			tornadoCd = 360;
			for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(5), this::enemy)) {
				Vec3 pull = t.position().subtract(e.position());
				e.setDeltaMovement(e.getDeltaMovement().add(pull.scale(0.15)).add(0, 0.6, 0));
				e.hurtMarked = true;
				e.hurt(damageSources().mobAttack(this), 4f);
			}
			w.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, t.getX(), t.getY() + 1, t.getZ(), 50, 1.5, 1.5, 1.5, 0.15);
			w.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 1f, 0.8f);
			return;
		}
		// Ice beam
		if (can(com.phantompowers.GhostPowers.FROST) && frostCd == 0 && d < 16 * 16) {
			frostCd = 140;
			beam(w, from, to, 0xAEEBFF);
			t.hurt(damageSources().freeze(), 4f * bonus);
			t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
			t.setTicksFrozen(Math.max(t.getTicksFrozen(), 200));
			w.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, to.x, to.y, to.z, 30, 0.4, 0.6, 0.4, 0.05);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.6f, 1.6f);
			return;
		}
		// Ecto blast (everyone has this)
		if (blastCooldown == 0 && d > 9 && d < 18 * 18) {
			blastCooldown = 30;
			beam(w, from, to, color());
			t.hurt(damageSources().indirectMagic(this, getOwner()), 5f * bonus);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.NEUTRAL, 0.6f, 1.6f);
		}
	}

	private boolean enemy(LivingEntity e) {
		if (e == this || !e.isAlive() || e.getUUID().equals(ownerId())) return false;
		if (e instanceof PlayerCloneEntity c && ownerId() != null && ownerId().equals(c.ownerId())) return false;
		if (e instanceof Player) return e == getTarget();
		return e instanceof Enemy || e == getTarget() || e instanceof AbstractGhostEntity;
	}

	@Override
	public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
		if (isGhostForm() && !level().isClientSide) {
			if (can(com.phantompowers.GhostPowers.INTANGIBLE) && random.nextFloat() < 0.2f) return false;  // phased right through it
			if (can(com.phantompowers.GhostPowers.SHIELD)) amount *= 0.6f;
			if (evil() && can(com.phantompowers.GhostPowers.ABSORB)) heal(amount * 0.25f);
			if (can(com.phantompowers.GhostPowers.INVISIBLE) && invisCd == 0 && getHealth() - amount < getMaxHealth() * 0.4f) {
				invisCd = 600;
				addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, 100, 0, false, false));
			}
		}
		return super.hurt(source, amount);
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, net.minecraft.world.damagesource.DamageSource damageSource) {
		return !isGhostForm() && super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (level().isClientSide) return InteractionResult.SUCCESS;
		if (!player.getUUID().equals(ownerId())) {
			player.displayClientMessage(Component.literal(getName().getString() + ": \"You're not my original.\"").withStyle(ChatFormatting.GREEN), false);
			return InteractionResult.CONSUME;
		}
		if (player.isShiftKeyDown()) {
			boolean stay = !isStaying();
			entityData.set(STAYING, stay);
			getNavigation().stop();
			setTarget(null);
			player.displayClientMessage(Component.literal(stay ? "Your clone waits here." : "Your clone follows you.").withStyle(ChatFormatting.GREEN), true);
		} else {
			player.displayClientMessage(Component.literal(getName().getString() + ": \"" + LINES[random.nextInt(LINES.length)] + "\"").withStyle(ChatFormatting.GREEN), false);
		}
		((ServerLevel) level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2, getZ(), 3, 0.3, 0.2, 0.3, 0);
		return InteractionResult.CONSUME;
	}

	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		if (ownerId() != null) nbt.putUUID("CloneOwner", ownerId());
		nbt.putBoolean("Female", isFemale());
		nbt.putBoolean("Staying", isStaying());
		nbt.putBoolean("DarkClone", isDark());
		nbt.putBoolean("GhostForm", isGhostForm());
		nbt.putInt("Skills", skills);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.hasUUID("CloneOwner")) entityData.set(OWNER, Optional.of(nbt.getUUID("CloneOwner")));
		entityData.set(FEMALE, nbt.getBoolean("Female"));
		entityData.set(STAYING, nbt.getBoolean("Staying"));
		entityData.set(DARK, nbt.getBoolean("DarkClone"));
		entityData.set(GHOST, !nbt.contains("GhostForm") || nbt.getBoolean("GhostForm"));
		skills = nbt.getInt("Skills");
	}

	// ---------------------------------------------------------------- goals

	class StayGoal extends Goal {
		StayGoal() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return isStaying();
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
			return o != null && !isGhostForm() && !isStaying() && getTarget() == null && distanceToSqr(o) > 25;
		}

		@Override
		public boolean canContinueToUse() {
			LivingEntity o = getOwner();
			return o != null && !isGhostForm() && !isStaying() && getTarget() == null && distanceToSqr(o) > 6;
		}

		@Override
		public void tick() {
			LivingEntity o = getOwner();
			if (o == null) return;
			getLookControl().setLookAt(o, 10f, getMaxHeadXRot());
			if (--repath <= 0) {
				repath = 10;
				getNavigation().moveTo(o, distanceToSqr(o) > 144 ? 1.45 : 1.15);
			}
		}

		@Override
		public void stop() {
			getNavigation().stop();
		}
	}

	class DefendOwnerGoal extends TargetGoal {
		private final boolean ownersTarget;
		private LivingEntity found;
		private int lastTime;

		DefendOwnerGoal(boolean ownersTarget) {
			super(PlayerCloneEntity.this, false);
			this.ownersTarget = ownersTarget;
			setFlags(EnumSet.of(Flag.TARGET));
		}

		@Override
		public boolean canUse() {
			LivingEntity o = getOwner();
			if (o == null || isStaying()) return false;
			found = ownersTarget ? o.getLastHurtMob() : o.getLastHurtByMob();
			int time = ownersTarget ? o.getLastHurtMobTimestamp() : o.getLastHurtByMobTimestamp();
			if (found == null || found == PlayerCloneEntity.this || time == lastTime) return false;
			if (found instanceof PlayerCloneEntity c && ownerId() != null && ownerId().equals(c.ownerId())) return false;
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
