package com.phantompowers.entity;

import com.phantompowers.ModItems;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Hover Glider: stand on it and it flies where you look. W to fly, S to brake,
 * A/D to strafe, right-click to fire the twin lasers, sneak to hop off.
 */
public class GliderEntity extends Entity {
	private static final double MAX_SPEED = 1.1;
	private int fireCooldown;

	public GliderEntity(EntityType<? extends GliderEntity> type, Level world) {
		super(type, world);
		this.setNoGravity(true);
	}

	private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> PAINT =
			SynchedEntityData.defineId(GliderEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

	@Override
	protected void defineSynchedData() {
		this.entityData.define(PAINT, -1);
	}

	/** Paint job from the Hunter Workbench (-1 = factory finish). */
	public int paint() {
		return entityData.get(PAINT);
	}

	public void setPaint(int c) {
		entityData.set(PAINT, c);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		tier = nbt.getInt("GliderTier");
		setPaint(nbt.contains("GliderPaint") ? nbt.getInt("GliderPaint") : -1);
	}

	/** Upgrade tier 0-3 (from Glider Upgrade Kits): faster, harder-hitting lasers, quicker fire. */
	public int tier;

	public ItemStack asItem() {
		ItemStack stack = new ItemStack(ModItems.HOVER_GLIDER);
		if (tier > 0 || paint() >= 0) {
			CompoundTag n = new CompoundTag();
			if (tier > 0) n.putInt("GliderTier", tier);
			if (paint() >= 0) n.putInt("Paint", paint());
			com.phantompowers.compat.CustomData.set(stack, com.phantompowers.compat.CustomData.of(n));
		}
		return stack;
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		nbt.putInt("GliderTier", tier);
		if (paint() >= 0) nbt.putInt("GliderPaint", paint());
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean canBeCollidedWith() {
		return false;
	}

	public boolean shouldRiderSit() {
		return false;
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player p ? p : null;
	}

		protected Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions dimensions, float scaleFactor) {
		// Players are normally lowered into a sitting spot; lift them so they stand on the deck
		return new Vec3(0, dimensions.height + (passenger instanceof Player ? 0.6 : 0), 0);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (player.getItemInHand(hand).is(ModItems.GLIDER_UPGRADE)) {
			if (!level().isClientSide) {
				if (tier >= 3) {
					player.displayClientMessage(net.minecraft.network.chat.Component.literal("This glider is fully upgraded.").withStyle(net.minecraft.ChatFormatting.YELLOW), true);
				} else {
					tier++;
					com.phantompowers.compat.Stacks.consume(player.getItemInHand(hand), 1, player);
					player.displayClientMessage(net.minecraft.network.chat.Component.literal("Glider upgraded to tier " + tier + "! Faster, with stronger lasers.").withStyle(net.minecraft.ChatFormatting.AQUA), true);
					level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.SMITHING_TABLE_USE, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 1.2f);
				}
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (player.isShiftKeyDown()) {
			// Pick it back up
			if (!level().isClientSide && !isVehicle()) {
				ItemStack stack = asItem();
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
		if (source.getEntity() instanceof Player player) {
			if (!player.getAbilities().instabuild) spawnAtLocation(asItem());
			discard();
			return true;
		}
		return false;
	}

	/** Set on the client while the rider holds sprint: afterburners! */
	public static volatile boolean clientBoost;
	private boolean boosting;
	private float boostLevel;

	public float boostLevel() {
		return boostLevel;
	}

	@Override
	public void tick() {
		super.tick();
		if (fireCooldown > 0) fireCooldown--;
		LivingEntity rider = getControllingPassenger();
		if (isControlledByLocalInstance()) {
			Vec3 v = getDeltaMovement();
			if (rider instanceof Player p) {
				setYRot(p.getYRot());
				setXRot(p.getXRot() * 0.4f);
				Vec3 look = p.getViewVector(1f);
				Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
				Vec3 side = new Vec3(-flat.z, 0, flat.x);
				double fwd = p.zza;
				double strafe = p.xxa;
				// Sprint while flying forward: afterburners kick in
				boolean boost = level().isClientSide && p.isLocalPlayer() && clientBoost && fwd > 0;
				if (boost && !boosting) {
					level().playSound(p, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7f, 0.6f);
					level().playSound(p, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6f, 0.7f);
				}
				boosting = boost;
				boostLevel = Mth.clamp(boostLevel + (boost ? 0.12f : -0.08f), 0f, 1f);
				double thrust = 0.09 * (1 + 1.1 * boostLevel);
				Vec3 push = look.scale(fwd * thrust).add(side.scale(-strafe * 0.05));
				v = v.add(push);
				if (fwd < 0) v = v.scale(0.85);
				// Gentle hover bob when idle
				if (Math.abs(fwd) < 0.01 && Math.abs(strafe) < 0.01) v = v.add(0, Math.sin(tickCount * 0.15) * 0.004, 0);
			} else {
				v = v.add(0, -0.02, 0); // drifts down slowly when nobody is riding
			}
			v = v.scale(0.94);
			double max = MAX_SPEED * (1 + 0.15 * tier) * (1 + 0.9 * boostLevel);
			if (v.length() > max) v = v.normalize().scale(max);
			setDeltaMovement(v);
			move(MoverType.SELF, v);
			if (rider == null && onGround()) setDeltaMovement(Vec3.ZERO);
		} else {
			setDeltaMovement(Vec3.ZERO);
		}

		// Thruster exhaust
		if (level().isClientSide && (isVehicle() || tickCount % 4 == 0)) {
			Vec3 back = calculateViewVector(0, getYRot()).scale(-0.95);
			Vec3 right = new Vec3(-back.z, 0, back.x).normalize().scale(0.38);
			for (int s = -1; s <= 1; s += 2) {
				Vec3 at = position().add(back).add(right.scale(s)).add(0, 0.12, 0);
				level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, back.x * 0.05, -0.02, back.z * 0.05);
				if (getDeltaMovement().lengthSqr() > 0.05) level().addParticle(ParticleTypes.CLOUD, at.x, at.y, at.z, back.x * 0.08, 0, back.z * 0.08);
				if (boostLevel > 0.2f) {
					// Afterburner: long blue-white flame jets and a streaming trail
					for (int k = 0; k < 3; k++) {
						level().addParticle(ParticleTypes.FLAME, at.x, at.y, at.z, back.x * (0.25 + k * 0.08), 0, back.z * (0.25 + k * 0.08));
					}
					level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, back.x * 0.4, 0.01, back.z * 0.4);
					if (tickCount % 2 == 0) level().addParticle(ParticleTypes.FIREWORK, at.x, at.y, at.z, back.x * 0.15, 0, back.z * 0.15);
				}
			}
		}
	}

	/** Twin laser cannons on the nose. */
	public void fire(ServerPlayer p) {
		if (fireCooldown > 0) return;
		fireCooldown = 6 - tier;
		ServerLevel w = p.serverLevel();
		Vec3 look = p.getViewVector(1f);
		Vec3 fwd = calculateViewVector(0, getYRot());
		Vec3 right = new Vec3(-fwd.z, 0, fwd.x).normalize();
		for (int s = -1; s <= 1; s += 2) {
			Vec3 from = position().add(fwd.scale(1.0)).add(right.scale(0.35 * s)).add(0, 0.2, 0);
			Vec3 end = from.add(look.scale(48));
			BlockHitResult bh = w.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
			if (bh.getType() != HitResult.Type.MISS) end = bh.getLocation();
			AABB box = new AABB(from, end).inflate(1.0);
			EntityHitResult eh = ProjectileUtil.getEntityHitResult(p, from, end, box,
					e -> e != p && e != this && !e.isSpectator() && e.isPickable(), from.distanceToSqr(end));
			if (eh != null) {
				end = eh.getLocation();
				eh.getEntity().hurt(w.damageSources().indirectMagic(this, p), (6.0f + tier * 2f) * com.phantompowers.HunterSuit.ghostBonus(eh.getEntity()));
				if (eh.getEntity() instanceof LivingEntity le) le.knockback(0.3, -look.x, -look.z);
			}
			BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) end.x, (float) end.y, (float) end.z, 0xFF3344);
			for (ServerPlayer viewer : PlayerLookup.around(w, from, 96)) {
				if (ServerPlayNetworking.canSend(viewer, BeamPayload.ID)) ServerPlayNetworking.send(viewer, beam);
			}
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 2.0f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.4f, 2.0f);
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	public float bob(float tickDelta) {
		return Mth.sin((tickCount + tickDelta) * 0.15f) * 0.04f;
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
