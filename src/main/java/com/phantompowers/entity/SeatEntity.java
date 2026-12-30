package com.phantompowers.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** An invisible seat for chairs, stools and sofas. Vanishes as soon as nobody is sitting on it. */
public class SeatEntity extends Entity {
	public SeatEntity(EntityType<? extends SeatEntity> type, Level world) {
		super(type, world);
		setNoGravity(true);
		setInvisible(true);
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) return;
		BlockPos below = BlockPos.containing(getX(), getY() + 0.2, getZ());
		if (!isVehicle() || !(level().getBlockState(below).getBlock() instanceof com.phantompowers.FurnitureBlock)) discard();
	}

		protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
		return Vec3.ZERO;
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		Vec3 front = Vec3.directionFromRotation(0, getYRot()).scale(0.8);
		Vec3 at = position().add(front.x, 0.3, front.z);
		BlockPos bp = BlockPos.containing(at);
		if (!level().getBlockState(bp).getCollisionShape(level(), bp).isEmpty()) at = position().add(0, 0.9, 0);
		return at;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	/** 1.20.1 has no attachment points: seat the rider where getPassengerAttachmentPoint says, as 1.21 would. */
	@Override
	protected void positionRider(Entity passenger, Entity.MoveFunction move) {
		if (!hasPassenger(passenger)) return;
		Vec3 a = getPassengerAttachmentPoint(passenger, getDimensions(getPose()), 1f).yRot(-getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
		double feet = passenger instanceof net.minecraft.world.entity.player.Player ? -0.6 : 0;
		move.accept(passenger, getX() + a.x, getY() + a.y + feet, getZ() + a.z);
	}
}
