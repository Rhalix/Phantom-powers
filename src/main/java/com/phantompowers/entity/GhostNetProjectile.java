package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A thrown Ghost Net: a small spinning glowing cube. Hits a ghost and springs open into a cage. */
public class GhostNetProjectile extends ThrowableItemProjectile {
	public GhostNetProjectile(EntityType<? extends GhostNetProjectile> type, Level world) {
		super(type, world);
	}

	public GhostNetProjectile(Level world, LivingEntity owner) {
		super(ModEntities.GHOST_NET_PROJECTILE, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.GHOST_NET;
	}

	@Override
	protected float getGravity() {
		return (float) (0.03);}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide && tickCount % 2 == 0) {
			level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.1, getZ(), 0, 0, 0);
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (!(level() instanceof ServerLevel w) || isRemoved()) return;
		Entity owner = getOwner();
		if (hit instanceof EntityHitResult eh) {
			Entity target = eh.getEntity();
			if (target == owner) return;
			if (GhostNetTrapEntity.canNet(target) && GhostNetTrapEntity.trap(w, target, owner)) {
				discard();
				return;
			}
		}
		// Missed (or hit something that isn't a ghost): the net falls to the ground, ready to throw again
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 10, 0.2, 0.2, 0.2, 0.1);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_FALL, SoundSource.PLAYERS, 0.8f, 1.4f);
		ItemStack drop = getItem().isEmpty() ? new ItemStack(ModItems.GHOST_NET) : getItem().copy();
		spawnAtLocation(drop, 0.1f);
		discard();
	}
}
