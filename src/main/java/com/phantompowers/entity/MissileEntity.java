package com.phantompowers.entity;

import com.phantompowers.HunterSuit;
import com.phantompowers.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A hunter's wrist missile: a small homing rocket that bursts in a ghost-busting blast (no block damage). */
public class MissileEntity extends ThrowableItemProjectile {
	private LivingEntity target;
	private float power = 7f;

	public MissileEntity(EntityType<? extends MissileEntity> type, Level world) {
		super(type, world);
	}

	public MissileEntity(Level world, LivingEntity owner) {
		super(ModEntities.MISSILE, owner, world);
	}

	public void setTarget(LivingEntity t) {
		this.target = t;
	}

	public void setPower(float p) {
		this.power = p;
	}

	@Override
	protected Item getDefaultItem() {
		return Items.FIREWORK_ROCKET;
	}

	@Override
	protected float getGravity() {
		return (float) (0);}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			Vec3 v = getDeltaMovement();
			level().addParticle(ParticleTypes.FLAME, getX() - v.x * 0.5, getY() - v.y * 0.5, getZ() - v.z * 0.5, 0, 0, 0);
			level().addParticle(ParticleTypes.SMOKE, getX() - v.x, getY() - v.y, getZ() - v.z, 0, 0.01, 0);
			return;
		}
		if (tickCount > 80) burst((ServerLevel) level());
		if (target != null && target.isAlive() && tickCount > 3) {
			Vec3 want = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(position()).normalize().scale(Math.max(1.1, getDeltaMovement().length()));
			setDeltaMovement(getDeltaMovement().lerp(want, 0.18));
			hurtMarked = true;
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		if (hit instanceof EntityHitResult eh && eh.getEntity() == getOwner()) return;
		super.onHit(hit);
		if (level() instanceof ServerLevel w && !isRemoved()) burst(w);
	}

	private void burst(ServerLevel w) {
		Vec3 c = position();
		Entity owner = getOwner();
		for (Entity e : w.getEntities(this, new AABB(c, c).inflate(2.6), e -> e instanceof LivingEntity && e.isAlive() && e != owner)) {
			e.hurt(damageSources().explosion(this, owner), power * HunterSuit.ghostBonus(e));
			Vec3 push = e.position().subtract(c).normalize();
			e.push(push.x * 0.8, 0.35, push.z * 0.8);
			e.hurtMarked = true;
		}
		w.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 2, 0.3, 0.3, 0.3, 0);
		w.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 20, 0.4, 0.4, 0.4, 0.08);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9f, 1.4f);
		discard();
	}
}
