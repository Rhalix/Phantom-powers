package com.phantompowers.entity;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** School lunch, thrown by Chef Ghoulash: meatloaf, drumsticks, pies... It splats and leaves you slowed down with gravy. */
public class FoodProjectileEntity extends ThrowableItemProjectile {
	private static final Item[] FOOD = {Items.COOKED_BEEF, Items.COOKED_CHICKEN, Items.COOKED_PORKCHOP, Items.PUMPKIN_PIE,
			Items.BAKED_POTATO, Items.COOKED_MUTTON, Items.BREAD, Items.MUSHROOM_STEW};
	private float damage = 4f;

	public FoodProjectileEntity(EntityType<? extends FoodProjectileEntity> type, Level world) {
		super(type, world);
	}

	public FoodProjectileEntity(EntityType<? extends FoodProjectileEntity> type, LivingEntity owner, Level world, float damage) {
		super(type, owner, world);
		this.damage = damage;
		setItem(new ItemStack(FOOD[world.random.nextInt(FOOD.length)]));
	}

	@Override
	protected Item getDefaultItem() {
		return Items.COOKED_BEEF;
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		LivingEntity owner = getOwner() instanceof LivingEntity le ? le : null;
		if (hit.getEntity() == owner || hit.getEntity() instanceof AbstractGhostEntity) return;
		hit.getEntity().hurt(damageSources().mobProjectile(this, owner), damage);
		if (hit.getEntity() instanceof LivingEntity le) le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), owner);
	}

	@Override
	protected void onHit(HitResult hit) {
		if (hit instanceof EntityHitResult eh && (eh.getEntity() == getOwner() || eh.getEntity() instanceof AbstractGhostEntity)) return;
		super.onHit(hit);
		if (level() instanceof ServerLevel w) {
			w.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()), getX(), getY(), getZ(), 18, 0.25, 0.25, 0.25, 0.12);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 1.0f, 0.8f);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 0.8f, 1.2f);
			discard();
		}
	}

	@Override
	protected float getGravity() {
		return (float) (0.03);}
}
