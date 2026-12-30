package com.phantompowers.entity;

import com.phantompowers.ModBlocks;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A crate hurled by the Crate King. Smashes into splinters on impact. */
public class CrateProjectileEntity extends ThrowableItemProjectile {
	private float damage = 5f;

	public CrateProjectileEntity(EntityType<? extends CrateProjectileEntity> type, Level world) {
		super(type, world);
	}

	public CrateProjectileEntity(EntityType<? extends CrateProjectileEntity> type, LivingEntity owner, Level world, float damage) {
		super(type, owner, world);
		this.damage = damage;
	}

	@Override
	protected Item getDefaultItem() {
		return ModBlocks.GHOST_CRATE_ITEM;
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		LivingEntity owner = getOwner() instanceof LivingEntity le ? le : null;
		if (hit.getEntity() == owner) return;
		hit.getEntity().hurt(damageSources().mobProjectile(this, owner), damage);
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level() instanceof ServerLevel w) {
			if (hit instanceof EntityHitResult eh && eh.getEntity() == getOwner()) return;
			w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.GHOST_CRATE.defaultBlockState()),
					getX(), getY(), getZ(), 25, 0.35, 0.35, 0.35, 0.15);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8f, 1.3f);
			discard();
		}
	}

	@Override
	protected float getGravity() {
		return (float) (0.02);}
}
