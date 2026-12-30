package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** One of Roxy's blown kisses: a glowing pink heart. It leaves you lovestruck (slow and weak); heartbreaker kisses explode. */
public class KissEntity extends ThrowableItemProjectile {
	private boolean explosive;
	private boolean fromPlayer;
	private LivingEntity homing;

	/** Thrown by a player with Roxy's Heart Charm: these ones hit ghosts too. */
	public void setFromPlayer() {
		this.fromPlayer = true;
	}

	private boolean ignores(Entity t) {
		return t == getOwner() || (!fromPlayer && t instanceof AbstractGhostEntity);
	}

	public KissEntity(EntityType<? extends KissEntity> type, Level world) {
		super(type, world);
	}

	public KissEntity(Level world, LivingEntity owner, boolean explosive) {
		super(ModEntities.KISS, owner, world);
		this.explosive = explosive;
	}

	public void setHoming(LivingEntity target) {
		this.homing = target;
	}

	@Override
	protected Item getDefaultItem() {
		return Items.PINK_DYE;
	}

	@Override
	protected float getGravity() {
		return (float) (0);}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide) {
			if (tickCount > 100) discard();
			// gently curve toward the target
			if (homing != null && homing.isAlive() && tickCount > 4 && tickCount < 50) {
				Vec3 want = homing.position().add(0, homing.getBbHeight() * 0.6, 0).subtract(position()).normalize().scale(getDeltaMovement().length());
				setDeltaMovement(getDeltaMovement().lerp(want, 0.08));
				hurtMarked = true;
			}
		} else if (tickCount % 2 == 0) {
			level().addParticle(ParticleTypes.HEART, getX(), getY(), getZ(), 0, 0.02, 0);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		Entity t = hit.getEntity();
		if (ignores(t)) return;
		Entity owner = getOwner();
		float dmg = explosive ? 6f : 5f;
		if (fromPlayer) dmg *= com.phantompowers.HunterSuit.ghostBonus(t);
		t.hurt(damageSources().indirectMagic(this, owner), dmg);
		if (t instanceof LivingEntity le) {
			le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 1));
			le.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 0));
			le.addEffect(new MobEffectInstance(MobEffects.CONFUSION, explosive ? 80 : 40, 0));
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		if (hit instanceof EntityHitResult eh && ignores(eh.getEntity())) return;
		super.onHit(hit);
		if (level() instanceof ServerLevel w && !isRemoved()) {
			w.sendParticles(ParticleTypes.HEART, getX(), getY(), getZ(), explosive ? 14 : 6, 0.4, 0.4, 0.4, 0.1);
			w.playSound(null, getX(), getY(), getZ(), com.phantompowers.ModSounds.KISS_SMOOCH, SoundSource.HOSTILE, 0.9f, 1.35f);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 0.6f, 1.8f);
			if (explosive) {
				w.sendParticles(ParticleTypes.FLASH, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
				for (Entity e : w.getEntities(this, getBoundingBox().inflate(2.5), e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
					e.hurt(damageSources().indirectMagic(this, getOwner()), 4f);
				}
			}
			discard();
		}
	}

	public boolean explosive() {
		return explosive;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Explosive", explosive);
		nbt.putBoolean("FromPlayer", fromPlayer);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		explosive = nbt.getBoolean("Explosive");
		fromPlayer = nbt.getBoolean("FromPlayer");
	}
}
