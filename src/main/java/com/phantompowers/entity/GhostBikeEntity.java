package com.phantompowers.entity;

import com.phantompowers.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rev's ghost bike (from his Bike Keys): a black sport bike you can ride. It steers where you look,
 * W to throttle, S to brake, sprint for nitro, jump to hop. Ride into mobs at speed to bowl them over.
 */
public class GhostBikeEntity extends Entity {
	private static final double TOP = 0.85, NITRO = 1.35;
	/** Set on the client from the rider's keys. */
	public static volatile boolean clientNitro, clientHop;
	private double speed;
	private float wheelRoll, prevWheelRoll;
	private final Map<UUID, Integer> bumped = new HashMap<>();

	public GhostBikeEntity(EntityType<? extends GhostBikeEntity> type, Level world) {
		super(type, world);
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public float maxUpStep() {
		return 1.1f;
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player p ? p : null;
	}

		protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
		return new Vec3(0, 0.92, -0.32);
	}

	public float wheelRoll(float delta) {
		return Mth.lerp(delta, prevWheelRoll, wheelRoll);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (player.isShiftKeyDown()) {
			if (!level().isClientSide && !isVehicle()) {
				ItemStack stack = new ItemStack(ModItems.BIKE_KEYS);
				if (!player.addItem(stack)) spawnAtLocation(stack);
				discard();
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (isVehicle()) return InteractionResult.PASS;
		if (!level().isClientSide) player.startRiding(this);
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) return false;
		if (source.getEntity() instanceof Player player && !isVehicle()) {
			if (!player.getAbilities().instabuild) spawnAtLocation(new ItemStack(ModItems.BIKE_KEYS));
			discard();
			return true;
		}
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		prevWheelRoll = wheelRoll;
		LivingEntity rider = getControllingPassenger();
		if (isControlledByLocalInstance()) {
			Vec3 v = getDeltaMovement();
			if (rider instanceof Player p) {
				// steer toward where the rider is looking
				float yaw = Mth.approachDegrees(getYRot(), p.getYRot(), 7f);
				setYRot(yaw);
				double fwd = p.zza;
				boolean nitro = level().isClientSide && p.isLocalPlayer() && clientNitro && fwd > 0;
				double top = nitro ? NITRO : TOP;
				if (fwd > 0) speed = Math.min(top, speed + (nitro ? 0.06 : 0.035));
				else if (fwd < 0) speed = Math.max(-0.25, speed - 0.06);
				else speed *= 0.96;
				if (speed > top) speed *= 0.97;
				if (onGround() && level().isClientSide && p.isLocalPlayer() && clientHop) v = new Vec3(v.x, 0.55, v.z);
				if (nitro && level().isClientSide) {
					Vec3 back = Vec3.directionFromRotation(0, getYRot()).scale(-1.2);
					level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() + back.x, getY() + 0.4, getZ() + back.z, back.x * 0.1, 0.01, back.z * 0.1);
				}
			} else {
				speed *= 0.9;
			}
			Vec3 dir = Vec3.directionFromRotation(0, getYRot());
			double vy = onGround() && v.y < 0 ? 0 : v.y - 0.08;
			v = new Vec3(dir.x * speed, vy * 0.98, dir.z * speed);
			setDeltaMovement(v);
			move(MoverType.SELF, v);
			if (horizontalCollision) speed *= 0.5;
		} else {
			setDeltaMovement(Vec3.ZERO);
		}
		double moved = Math.sqrt(Mth.square(getX() - xo) + Mth.square(getZ() - zo));
		wheelRoll += (float) moved * 2.6f;
		if (level().isClientSide) {
			Vec3 back = Vec3.directionFromRotation(0, getYRot()).scale(-1.15);
			if (tickCount % 3 == 0) level().addParticle(ParticleTypes.SMOKE, getX() + back.x, getY() + 0.35, getZ() + back.z, 0, 0.02, 0);
		} else if (level() instanceof ServerLevel w && rider != null && moved > 0.55) {
			// bowl over anything in the way
			bumped.replaceAll((k, t) -> t - 1);
			bumped.values().removeIf(t -> t <= 0);
			for (Entity e : w.getEntities(this, getBoundingBox().inflate(0.4), e -> e instanceof LivingEntity && e != rider && e.isAlive())) {
				if (bumped.containsKey(e.getUUID())) continue;
				bumped.put(e.getUUID(), 15);
				Vec3 dir = Vec3.directionFromRotation(0, getYRot());
				e.hurt(w.damageSources().mobAttack(rider), (float) (6 * moved / TOP) * com.phantompowers.HunterSuit.ghostBonus(e));
				e.push(dir.x * 1.2, 0.5, dir.z * 1.2);
				e.hurtMarked = true;
				w.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.2f, 0.7f);
			}
		}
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
