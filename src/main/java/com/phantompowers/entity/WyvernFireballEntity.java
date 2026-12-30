package com.phantompowers.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A ball of ghostly fire spat by the Rage Wyvern. Bursts in a small blast that sets you alight; never burns blocks. */
public class WyvernFireballEntity extends ThrowableItemProjectile {
	private float damage = 5f;

	public WyvernFireballEntity(EntityType<? extends WyvernFireballEntity> type, Level world) {
		super(type, world);
	}

	public WyvernFireballEntity(EntityType<? extends WyvernFireballEntity> type, LivingEntity owner, Level world, float damage) {
		super(type, owner, world);
		this.damage = damage;
	}

	@Override
	protected Item getDefaultItem() {
		return Items.FIRE_CHARGE;
	}

	@Override
	protected float getGravity() {
		return (float) (0.004);}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.1, getZ(), 0, 0, 0);
			if (tickCount % 2 == 0) level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.1, getZ(), 0, 0.02, 0);
		} else if (tickCount > 100) burst((ServerLevel) level());
	}

	@Override
	protected void onHit(HitResult hit) {
		if (hit instanceof EntityHitResult eh && (eh.getEntity() == getOwner() || eh.getEntity() instanceof AbstractGhostEntity)) return;
		super.onHit(hit);
		if (level() instanceof ServerLevel w) burst(w);
	}

	private void burst(ServerLevel w) {
		Entity owner = getOwner();
		for (Entity e : w.getEntities(this, getBoundingBox().inflate(2.2), e -> e instanceof LivingEntity && e != owner
				&& !(e instanceof AbstractGhostEntity) && !(e instanceof Villager) && !(e instanceof TownspersonEntity))) {
			e.hurt(damageSources().mobProjectile(this, owner instanceof LivingEntity le ? le : null), damage);
			e.setSecondsOnFire(3);
		}
		w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 30, 0.6, 0.6, 0.6, 0.08);
		w.sendParticles(ParticleTypes.FLASH, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0f, 0.6f);
		discard();
	}
}
