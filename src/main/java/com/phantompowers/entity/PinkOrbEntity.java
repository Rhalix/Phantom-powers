package com.phantompowers.entity;

import com.phantompowers.HunterSuit;
import com.phantompowers.ModEntities;
import com.phantompowers.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** A ball of pink energy from the Ecto Launcher. Bursts on impact; built to hit ghosts especially hard. No block damage. */
public class PinkOrbEntity extends ThrowableItemProjectile {
	/** Damage multiplier from the launcher's upgrade level. */
	public float boost = 1f;

	public static final DustParticleOptions PINK = new DustParticleOptions(new Vector3f(1f, 0.35f, 0.75f), 1.6f);

	public PinkOrbEntity(EntityType<? extends PinkOrbEntity> type, Level world) {
		super(type, world);
	}

	public PinkOrbEntity(Level world, LivingEntity owner) {
		super(ModEntities.PINK_ORB, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.ECTO_LAUNCHER;
	}

	@Override
	protected float getGravity() {
		return (float) (0.006);}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide && tickCount > 80) burst((ServerLevel) level());
		if (level().isClientSide) {
			level().addParticle(PINK, getX(), getY() + 0.1, getZ(), 0, 0, 0);
			if (tickCount % 2 == 0) level().addParticle(ParticleTypes.END_ROD, getX(), getY() + 0.1, getZ(), 0, 0, 0);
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
		for (Entity e : w.getEntities(this, new AABB(c, c).inflate(3.5), e -> e instanceof LivingEntity && e.isAlive() && e != owner)) {
			double d = e.position().add(0, e.getBbHeight() / 2, 0).distanceTo(c);
			if (d > 3.5) continue;
			float dmg = (float) (10 * (1 - d / 5.0)) * HunterSuit.ghostBonus(e) * boost;
			e.hurt(damageSources().indirectMagic(this, owner), dmg);
			Vec3 push = e.position().subtract(c).normalize();
			e.push(push.x * 1.1, 0.45, push.z * 1.1);
			e.hurtMarked = true;
		}
		w.sendParticles(PINK, c.x, c.y, c.z, 60, 1.0, 1.0, 1.0, 0.2);
		w.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 30, 0.2, 0.2, 0.2, 0.25);
		w.sendParticles(ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
		w.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 2, 0.4, 0.4, 0.4, 0);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2f, 1.5f);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 1.5f, 0.6f);
		discard();
	}
}
