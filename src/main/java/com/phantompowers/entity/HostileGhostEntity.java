package com.phantompowers.entity;

import com.phantompowers.ModSounds;
import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A mean ghost that hunts players, phasing through walls to get to them. */
public class HostileGhostEntity extends AbstractGhostEntity implements Enemy {
	public HostileGhostEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 22.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected boolean alwaysPhases() {
		return false;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new ChargeGoal(this));
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity le) {
			le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), this);
		}
		return hit;
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return true;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.GHOST_HOSTILE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	/** Swoop at the target and claw at them up close. */
	public static class ChargeGoal extends Goal {
		private final AbstractGhostEntity ghost;
		private int cooldown;

		public ChargeGoal(AbstractGhostEntity ghost) {
			this.ghost = ghost;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity t = ghost.getTarget();
			return t != null && t.isAlive();
		}

		@Override
		public void start() {
			ghost.setAggressive(true);
		}

		@Override
		public void stop() {
			ghost.setAggressive(false);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			LivingEntity t = ghost.getTarget();
			if (t == null) return;
			ghost.getLookControl().setLookAt(t, 30f, 30f);
			Vec3 aim = t.position().add(0, t.getBbHeight() * 0.5, 0);
			ghost.flyTo(aim, 1.0);
			if (cooldown > 0) cooldown--;
			if (cooldown == 0 && ghost.distanceToSqr(t) < 3.2 && ghost.hasLineOfSight(t)) {
				ghost.swing(ghost.getUsedItemHand());
				ghost.doHurtTarget(t);
				cooldown = 20;
			}
		}
	}
}
