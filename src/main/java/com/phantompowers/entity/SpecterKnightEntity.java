package com.phantompowers.entity;

import com.phantompowers.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A knight's ghost in spectral plate armour with a glowing blade. Now and then it phase-dashes straight at you. */
public class SpecterKnightEntity extends WalkerGhostEntity implements Enemy {
	private int dashCooldown = 60;

	public SpecterKnightEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 12;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 40.0)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void registerGoals() {
		addIdleGoals();
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		LivingEntity t = getTarget();
		if (dashCooldown > 0) dashCooldown--;
		if (t != null && dashCooldown == 0) {
			double d = distanceToSqr(t);
			if (d > 25 && d < 196) {
				dashCooldown = 120 + random.nextInt(60);
				Vec3 dir = t.position().subtract(position()).normalize();
				startPhase(14);
				setDeltaMovement(dir.x * 1.4, 0.15, dir.z * 1.4);
				hurtMarked = true;
				if (level() instanceof ServerLevel w) {
					w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(), 20, 0.3, 0.6, 0.3, 0.05);
					w.playSound(null, getX(), getY(), getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.0f, 0.7f);
				}
			}
		}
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
	public float getVoicePitch() {
		return 0.45f;
	}
}
