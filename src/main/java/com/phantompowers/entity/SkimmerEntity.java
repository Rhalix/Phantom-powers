package com.phantompowers.entity;

import com.phantompowers.HunterSuit;
import com.phantompowers.ModItems;
import com.phantompowers.PortalLogic;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.network.SkimmerRadarPayload;
import com.phantompowers.world.GhostZoneLife;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/**
 * The Ecto-Skimmer: a hover-shuttle for exploring the Ghost Zone. Right-click to climb in (the canopy swings up,
 * you vault into the cockpit, it seals and the engines spool up). Fly where you look, jump to climb, sprint to
 * boost, right-click to fire the nose cannon, sneak to climb out. Its scanner points the way to ghost lairs,
 * and Skimmer upgrades bolt on new gear.
 */
public class SkimmerEntity extends Entity {
	public static final int UP_CANNONS = 1, UP_THRUSTERS = 2, UP_SHIELD = 4, UP_SCANNER = 8, UP_PHASE = 16;
	public static final String[] UP_NAMES = {"Plasma Wing Cannons", "Ecto-Thrusters", "Ecto-Shield", "Deep Scanner", "Phase Drive"};
	public static final int IDLE = 0, BOARDING = 1, FLYING = 2, EXITING = 3;
	/** Boarding timeline (ticks): canopy opens, you vault in, canopy closes, engines spool up. */
	public static final int B_OPEN = 10, B_GRAB = 6, B_SEATED = 22, B_CLOSED = 32, B_READY = 38;
	public static final int E_OPEN = 6, E_HOP = 6, E_CLOSE_START = 16, E_DONE = 26;
	public static final float MAX_HEALTH = 80f;

	private static final EntityDataAccessor<Integer> UPGRADES = SynchedEntityData.defineId(SkimmerEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(SkimmerEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> STATE_START = SynchedEntityData.defineId(SkimmerEntity.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(SkimmerEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> PHASING = SynchedEntityData.defineId(SkimmerEntity.class, EntityDataSerializers.BOOLEAN);

	/** Client input from the pilot (set by PhantomClient each tick). */
	public static volatile boolean clientBoost, clientUp, clientDown;
	/** Set by the client: sends a skill/action packet to the server. */
	public static java.util.function.IntConsumer sendAction = a -> {};

	private int fireCooldown, radarTimer, ramCooldown, humTimer;
	private ServerPlayer boarding, hopper;
	private float boostLevel, roll, prevRoll, thrust, prevThrust;
	private boolean boosting;

	public SkimmerEntity(EntityType<? extends SkimmerEntity> type, Level world) {
		super(type, world);
		setNoGravity(true);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(UPGRADES, 0);
		this.entityData.define(STATE, IDLE);
		this.entityData.define(STATE_START, 0L);
		this.entityData.define(HEALTH, MAX_HEALTH);
		this.entityData.define(PHASING, false);
	}

	// ------------------------------------------------------------------ data

	public int upgrades() {
		return entityData.get(UPGRADES);
	}

	public boolean has(int up) {
		return (upgrades() & up) != 0;
	}

	public void setUpgrades(int u) {
		entityData.set(UPGRADES, u);
	}

	public int state() {
		return entityData.get(STATE);
	}

	public float health() {
		return entityData.get(HEALTH);
	}

	public void setHealth(float h) {
		entityData.set(HEALTH, Mth.clamp(h, 0, MAX_HEALTH));
	}

	public boolean phasing() {
		return entityData.get(PHASING);
	}

	private void setState(int s) {
		entityData.set(STATE, s);
		entityData.set(STATE_START, level().getGameTime());
	}

	/** Ticks (with partial) since the current state began. */
	public float stateTime(float partial) {
		return Math.max(0, level().getGameTime() - entityData.get(STATE_START)) + partial;
	}

	/** 0 closed .. 1 fully open. */
	public float canopyOpen(float partial) {
		float t = stateTime(partial);
		return switch (state()) {
			case BOARDING -> t < B_OPEN ? ease(t / B_OPEN) : t < B_SEATED ? 1f : t < B_CLOSED ? 1f - ease((t - B_SEATED) / (B_CLOSED - B_SEATED)) : 0f;
			case EXITING -> t < E_OPEN ? ease(t / E_OPEN) : t < E_CLOSE_START ? 1f : t < E_DONE ? 1f - ease((t - E_CLOSE_START) / (E_DONE - E_CLOSE_START)) : 0f;
			default -> 0f;
		};
	}

	/** 0 engines cold .. 1 fully spun up. */
	public float enginePower(float partial) {
		float t = stateTime(partial);
		return switch (state()) {
			case FLYING -> 1f;
			case BOARDING -> Mth.clamp((t - (B_CLOSED - 6)) / (B_READY - B_CLOSED + 6), 0f, 1f);
			case EXITING -> Math.max(0f, 1f - t / 14f);
			default -> 0f;
		};
	}

	/** How far through vaulting into the seat the pilot is (0 at the side of the ship, 1 seated). */
	public float seatProgress(float partial) {
		if (state() != BOARDING) return 1f;
		float t = stateTime(partial);
		return Mth.clamp((t - B_GRAB) / (B_SEATED - B_GRAB), 0f, 1f);
	}

	private static float ease(float x) {
		x = Mth.clamp(x, 0f, 1f);
		return x * x * (3 - 2 * x);
	}

	public float roll(float partial) {
		return Mth.lerp(partial, prevRoll, roll);
	}

	public float thrust(float partial) {
		return Mth.lerp(partial, prevThrust, thrust);
	}

	public float boostLevel() {
		return boostLevel;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		setUpgrades(nbt.getInt("Upgrades"));
		if (nbt.contains("Hull")) setHealth(nbt.getFloat("Hull"));
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		nbt.putInt("Upgrades", upgrades());
		nbt.putFloat("Hull", health());
	}

	public ItemStack asItem() {
		ItemStack stack = new ItemStack(ModItems.ECTO_SKIMMER);
		CompoundTag n = new CompoundTag();
		n.putInt("Upgrades", upgrades());
		n.putFloat("Hull", health());
		com.phantompowers.compat.CustomData.set(stack, CustomData.of(n));
		return stack;
	}

	// ------------------------------------------------------------- riding

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean canBeCollidedWith() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return getPassengers().isEmpty() && passenger instanceof Player;
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player p ? p : null;
	}

	/** Seat position in the ship's own frame: x = left, y = up, z = forward. */
	private static final Vec3 SEAT = new Vec3(0, 0.78, 0.22), SIDE = new Vec3(2.3, 0.0, 0.3);

		protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
		float p = seatProgress(0f);
		Vec3 local;
		if (p >= 1f) {
			local = SEAT;
		} else {
			float e = ease(p);
			local = SIDE.lerp(SEAT, e).add(0, Math.sin(Math.PI * e) * 1.5, 0);
		}
		return local.yRot(-getYRot() * Mth.DEG_TO_RAD);
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		Vec3 side = new Vec3(2.4, 0.2, 0.2).yRot(-getYRot() * Mth.DEG_TO_RAD);
		Vec3 at = position().add(side);
		BlockPos bp = BlockPos.containing(at);
		if (!level().getBlockState(bp).getCollisionShape(level(), bp).isEmpty()) at = position().add(0, 2.1, 0);
		return at;
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		if (!level().isClientSide && passenger instanceof ServerPlayer p) {
			setState(EXITING);
			hopper = p;
			setPhasing(false);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 0.7f, 1.4f);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5f, 1.6f);
			if (!onGround() && getY() - groundBelow() > 3) {
				p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
			}
		}
	}

	private double groundBelow() {
		BlockHitResult hit = level().clip(new ClipContext(position(), position().add(0, -40, 0),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
		return hit.getType() == HitResult.Type.MISS ? getY() - 40 : hit.getLocation().y;
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (held.getItem() instanceof com.phantompowers.SkimmerUpgradeItem up) {
			if (!level().isClientSide) {
				if (has(up.bit)) {
					player.displayClientMessage(Component.literal("This Skimmer already has " + up.title + ".").withStyle(ChatFormatting.YELLOW), true);
				} else {
					setUpgrades(upgrades() | up.bit);
					com.phantompowers.compat.Stacks.consume(held, 1, player);
					player.displayClientMessage(Component.literal("Installed " + up.title + "! " + up.blurb).withStyle(ChatFormatting.AQUA), false);
					level().playSound(null, getX(), getY(), getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.NEUTRAL, 1f, 1.1f);
					level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 0.8f, 1.5f);
					((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2, getZ(), 40, 1.0, 0.6, 1.0, 0.3);
				}
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (held.is(net.minecraft.world.item.Items.IRON_INGOT) && health() < MAX_HEALTH) {
			if (!level().isClientSide) {
				setHealth(health() + 20);
				com.phantompowers.compat.Stacks.consume(held, 1, player);
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.6f, 1.5f);
				player.displayClientMessage(Component.literal("Hull repaired: " + Math.round(health() / MAX_HEALTH * 100) + "%").withStyle(ChatFormatting.GREEN), true);
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (player.isShiftKeyDown()) {
			if (!level().isClientSide && !isVehicle() && state() != BOARDING) {
				ItemStack stack = asItem();
				if (!player.addItem(stack)) spawnAtLocation(stack);
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.NEUTRAL, 1f, 0.8f);
				discard();
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (isVehicle() || state() == BOARDING) return InteractionResult.PASS;
		if (!level().isClientSide && player instanceof ServerPlayer sp) {
			// Canopy up... then the pilot vaults in
			boarding = sp;
			setYRot(getYRot());
			setState(BOARDING);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 0.8f, 1.2f);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.6f, 1.8f);
		}
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	// ------------------------------------------------------------- damage

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) return false;
		if (source.getEntity() == getFirstPassenger()) return false;
		if (source.getEntity() instanceof Player p && p.getAbilities().instabuild) {
			if (!isVehicle()) discard();
			return true;
		}
		if (has(UP_SHIELD)) {
			amount *= 0.5f;
			((ServerLevel) level()).sendParticles(com.phantompowers.GhostPowers.GREEN, getX(), getY() + 1, getZ(), 20, 1.4, 0.8, 1.4, 0);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 0.8f, 1.4f);
		}
		setHealth(health() - amount);
		level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_HURT, SoundSource.NEUTRAL, 0.7f, 1.3f);
		if (health() <= 0) {
			ServerLevel w = (ServerLevel) level();
			w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
			w.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 40, 1.2, 0.8, 1.2, 0.05);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 1.2f, 1.0f);
			ejectPassengers();
			// the wreck can be salvaged: you get the Skimmer back, upgrades and all, with a battered hull
			setHealth(MAX_HEALTH * 0.25f);
			spawnAtLocation(asItem());
			discard();
		}
		return true;
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	public static boolean pilotProtected(Entity e, DamageSource source) {
		if (!(e.getVehicle() instanceof SkimmerEntity s)) return false;
		if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) return true;
		if (source.is(net.minecraft.world.damagesource.DamageTypes.FLY_INTO_WALL)) return true;
		// the cockpit keeps the pilot safe: hits land on the hull instead
		if (source.getEntity() != null || source.getDirectEntity() != null) {
			if (!e.level().isClientSide) s.hurt(source, 0.5f);
			return s.has(UP_SHIELD) || source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile;
		}
		return false;
	}

	// --------------------------------------------------------------- tick

	@Override
	public void tick() {
		super.tick();
		if (fireCooldown > 0) fireCooldown--;
		if (ramCooldown > 0) ramCooldown--;
		prevRoll = roll;
		prevThrust = thrust;
		Level w = level();

		if (!w.isClientSide) serverStateTick((ServerLevel) w);

		LivingEntity rider = getControllingPassenger();
		boolean flying = state() == FLYING && rider instanceof Player;
		if (isControlledByLocalInstance()) {
			Vec3 v = getDeltaMovement();
			if (flying) {
				Player p = (Player) rider;
				// Steer: the nose swings round toward where you look
				float want = p.getYRot();
				float diff = Mth.wrapDegrees(want - getYRot());
				float turn = Mth.clamp(diff, -7.5f, 7.5f) * (boostLevel > 0.5f ? 0.7f : 1f);
				setYRot(getYRot() + turn);
				roll = Mth.lerp(0.25f, roll, Mth.clamp(-turn * 4f, -28f, 28f));
				float pitchWant = Mth.clamp(p.getXRot(), -45f, 45f) * 0.5f;
				setXRot(Mth.lerp(0.2f, getXRot(), pitchWant));

				double fwd = p.zza, strafe = p.xxa;
				boolean boost = w.isClientSide && p.isLocalPlayer() && clientBoost && fwd > 0;
				if (boost && !boosting) {
					w.playSound(p, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8f, 0.5f);
					w.playSound(p, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.8f, 0.7f);
				}
				if (w.isClientSide && p.isLocalPlayer() && has(UP_PHASE) && boost != boosting) {
					sendAction.accept(boost ? com.phantompowers.GhostPowers.A_SKIMMER_PHASE_ON : com.phantompowers.GhostPowers.A_SKIMMER_PHASE_OFF);
				}
				boosting = boost;
				boostLevel = Mth.clamp(boostLevel + (boost ? 0.1f : -0.06f), 0f, 1f);
				double accel = 0.075 * (has(UP_THRUSTERS) ? 1.35 : 1.0) * (1 + 1.2 * boostLevel);
				Vec3 facing = Vec3.directionFromRotation(Mth.clamp(p.getXRot(), -60f, 60f), getYRot());
				Vec3 side = Vec3.directionFromRotation(0, getYRot() - 90f);
				v = v.add(facing.scale(fwd * accel)).add(side.scale(strafe * 0.05));
				if (w.isClientSide && p.isLocalPlayer()) {
					if (clientUp) v = v.add(0, 0.06, 0);
					if (clientDown) v = v.add(0, -0.06, 0);
				}
				if (fwd < 0) v = v.scale(0.88);
				thrust = Mth.lerp(0.15f, thrust, (float) Math.max(0, fwd) * (1 + boostLevel));
				if (Math.abs(fwd) < 0.01 && Math.abs(strafe) < 0.01) v = v.add(0, Math.sin(tickCount * 0.12) * 0.003, 0);
				v = v.scale(0.93);
				double max = 0.95 * (has(UP_THRUSTERS) ? 1.35 : 1.0) * (1 + 0.85 * boostLevel);
				if (v.length() > max) v = v.normalize().scale(max);
			} else {
				roll = Mth.lerp(0.2f, roll, 0f);
				thrust = Mth.lerp(0.2f, thrust, 0f);
				boostLevel = Math.max(0f, boostLevel - 0.1f);
				setXRot(Mth.lerp(0.2f, getXRot(), 0f));
				// settle down gently onto its pads
				double ground = groundBelow();
				boolean holding = state() == BOARDING || state() == EXITING;
				if (holding) v = v.scale(0.6);
				else if (getY() - ground > 0.05) v = new Vec3(v.x * 0.8, Math.max(-0.25, v.y - 0.02), v.z * 0.8);
				else v = Vec3.ZERO;
			}
			noPhysics = phasing() || (w.isClientSide && flying && has(UP_PHASE) && boostLevel > 0.3f);
			setDeltaMovement(v);
			move(MoverType.SELF, v);
		}
		if (w.isClientSide) clientFx();
	}

	private void serverStateTick(ServerLevel w) {
		float t = stateTime(0);
		switch (state()) {
			case BOARDING -> {
				if (boarding == null || !boarding.isAlive() || boarding.level() != w || boarding.distanceToSqr(this) > 64) {
					boarding = null;
					setState(IDLE);
					break;
				}
				if (t >= B_GRAB && !isVehicle()) boarding.startRiding(this, true);
				if (t == B_SEATED) {
					w.playSound(null, getX(), getY(), getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.8f, 1.1f);
				}
				if (t == B_CLOSED - 6) {
					w.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 1.0f, 1.6f);
					w.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.8f, 0.7f);
				}
				if (t >= B_READY) {
					boarding = null;
					setState(isVehicle() ? FLYING : IDLE);
					if (getFirstPassenger() instanceof ServerPlayer sp) welcome(sp);
				}
			}
			case EXITING -> {
				if (t == E_HOP && hopper != null && hopper.isAlive()) {
					Vec3 out = new Vec3(0.35, 0.42, 0.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
					hopper.setDeltaMovement(out);
					hopper.hurtMarked = true;
				}
				if (t == E_CLOSE_START) w.playSound(null, getX(), getY(), getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.7f, 1.2f);
				if (t >= E_DONE) {
					hopper = null;
					setState(IDLE);
				}
			}
			case FLYING -> {
				if (!isVehicle()) setState(IDLE);
			}
			default -> {}
		}
		if (state() == FLYING && getFirstPassenger() instanceof ServerPlayer pilot) {
			if (++humTimer >= 30) {
				humTimer = 0;
				w.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.NEUTRAL, 1.2f, 0.6f + (float) getDeltaMovement().length() * 0.6f);
			}
			if (++radarTimer >= 20) {
				radarTimer = 0;
				sendRadar(w, pilot);
			}
			if (has(UP_SHIELD) && ramCooldown == 0 && getDeltaMovement().length() > 0.45) ram(w, pilot);
		}
	}

	private void welcome(ServerPlayer p) {
		p.displayClientMessage(Component.literal("Ecto-Skimmer online.").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), true);
		p.displayClientMessage(Component.literal("W/S fly where you look, A/D strafe, Space up, Ctrl/sprint boost, Right-click fire, Sneak climb out.").withStyle(ChatFormatting.GRAY), false);
		if (!level().dimension().equals(PortalLogic.GHOST_ZONE)) {
			p.displayClientMessage(Component.literal("The lair scanner only picks up signals inside the Ghost Zone.").withStyle(ChatFormatting.DARK_GRAY), false);
		}
	}

	public void setPhasing(boolean on) {
		if (on && !has(UP_PHASE)) return;
		if (phasing() == on) return;
		entityData.set(PHASING, on);
		noPhysics = on;
		level().playSound(null, getX(), getY(), getZ(), on ? SoundEvents.ILLUSIONER_MIRROR_MOVE : SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.NEUTRAL, 1f, on ? 1.4f : 0.9f);
	}

	/** With the Ecto-Shield up, ramming ghosts at speed knocks them flying. */
	private void ram(ServerLevel w, ServerPlayer pilot) {
		AABB box = getBoundingBox().inflate(0.6);
		for (Entity e : w.getEntities(this, box, e -> e != pilot && e instanceof LivingEntity && e.isAlive())) {
			LivingEntity le = (LivingEntity) e;
			le.hurt(w.damageSources().mobAttack(pilot), 8f * HunterSuit.ghostBonus(le));
			Vec3 push = getDeltaMovement().normalize();
			le.knockback(1.6, -push.x, -push.z);
			w.sendParticles(com.phantompowers.GhostPowers.GREEN, le.getX(), le.getY() + 1, le.getZ(), 25, 0.5, 0.6, 0.5, 0);
			w.playSound(null, le.getX(), le.getY(), le.getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.NEUTRAL, 1f, 1.2f);
			ramCooldown = 10;
		}
	}

	private void sendRadar(ServerLevel w, ServerPlayer pilot) {
		List<SkimmerRadarPayload.Blip> blips = new ArrayList<>();
		boolean zone = w.dimension().equals(PortalLogic.GHOST_ZONE);
		int ghosts = -1;
		if (zone) {
			List<GhostZoneLife.LairSignal> lairs = GhostZoneLife.lairSignals(w, blockPosition());
			lairs.sort((a, b) -> Double.compare(a.pos().distToCenterSqr(position()), b.pos().distToCenterSqr(position())));
			int keep = has(UP_SCANNER) ? lairs.size() : Math.min(2, lairs.size());
			for (int i = 0; i < keep; i++) {
				GhostZoneLife.LairSignal l = lairs.get(i);
				blips.add(new SkimmerRadarPayload.Blip(l.name(), l.pos().getX(), l.pos().getY(), l.pos().getZ()));
			}
		}
		if (has(UP_SCANNER)) {
			ghosts = w.getEntities(this, getBoundingBox().inflate(64), e -> e instanceof AbstractGhostEntity && e.isAlive()).size();
		}
		SkimmerRadarPayload pl = new SkimmerRadarPayload(zone, ghosts, blips);
		if (ServerPlayNetworking.canSend(pilot, SkimmerRadarPayload.ID)) ServerPlayNetworking.send(pilot, pl);
	}

	/** Nose cannon (and the wing cannons, if fitted). */
	public void fire(ServerPlayer p) {
		if (fireCooldown > 0 || state() != FLYING) return;
		fireCooldown = has(UP_CANNONS) ? 5 : 7;
		ServerLevel w = p.serverLevel();
		Vec3 look = p.getViewVector(1f);
		float rad = -getYRot() * Mth.DEG_TO_RAD;
		shoot(w, p, position().add(new Vec3(0, 0.25, 2.6).yRot(rad)), look, 8f, 0x55FF99);
		if (has(UP_CANNONS)) {
			for (int s = -1; s <= 1; s += 2) {
				shoot(w, p, position().add(new Vec3(1.4 * s, 0.95, 1.6).yRot(rad)), look, 6f, 0xAAFFE0);
			}
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8f, 1.6f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.6f, 1.8f);
	}

	private void shoot(ServerLevel w, ServerPlayer p, Vec3 from, Vec3 look, float dmg, int color) {
		Vec3 end = from.add(look.scale(64));
		BlockHitResult bh = w.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		if (bh.getType() != HitResult.Type.MISS) end = bh.getLocation();
		AABB box = new AABB(from, end).inflate(1.0);
		EntityHitResult eh = ProjectileUtil.getEntityHitResult(p, from, end, box, e -> e != p && e != this && !e.isSpectator() && e.isPickable(), from.distanceToSqr(end));
		if (eh != null) {
			end = eh.getLocation();
			eh.getEntity().hurt(w.damageSources().indirectMagic(this, p), dmg * HunterSuit.ghostBonus(eh.getEntity()));
			if (eh.getEntity() instanceof LivingEntity le) le.knockback(0.4, -look.x, -look.z);
			w.sendParticles(com.phantompowers.GhostPowers.GREEN, end.x, end.y, end.z, 12, 0.3, 0.3, 0.3, 0);
		} else if (bh.getType() != HitResult.Type.MISS) {
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 10, 0.2, 0.2, 0.2, 0.2);
		}
		BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) end.x, (float) end.y, (float) end.z, color);
		for (ServerPlayer viewer : PlayerLookup.around(w, from, 128)) {
			if (ServerPlayNetworking.canSend(viewer, BeamPayload.ID)) ServerPlayNetworking.send(viewer, beam);
		}
	}

	// ------------------------------------------------------------ client fx

	private void clientFx() {
		Level w = level();
		float power = enginePower(0);
		float rad = -getYRot() * Mth.DEG_TO_RAD;
		if (power > 0.05f) {
			Vec3 back = new Vec3(0, 0, -1).yRot(rad);
			Vec3[] nozzles = {new Vec3(0.31, 1.12, -2.12), new Vec3(-0.31, 1.12, -2.12), new Vec3(0, 0.69, -2.0), new Vec3(1.06, 0.88, -1.4), new Vec3(-1.06, 0.88, -1.4)};
			for (Vec3 n : nozzles) {
				Vec3 at = position().add(n.yRot(rad));
				double sp = 0.05 + 0.25 * thrust;
				w.addParticle(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, back.x * sp, 0, back.z * sp);
				if (boostLevel > 0.2f) {
					w.addParticle(ParticleTypes.FLAME, at.x, at.y, at.z, back.x * (sp + 0.2), 0, back.z * (sp + 0.2));
					if (tickCount % 2 == 0) w.addParticle(ParticleTypes.FIREWORK, at.x, at.y, at.z, back.x * 0.15, 0, back.z * 0.15);
				}
			}
			// hover pads wash
			if (tickCount % 2 == 0) {
				Vec3 pad = new Vec3((random.nextBoolean() ? 0.56 : -0.56), 0.02, random.nextBoolean() ? 1.1 : -1.1).yRot(rad);
				w.addParticle(com.phantompowers.GhostPowers.GREEN, getX() + pad.x, getY(), getZ() + pad.z, 0, -0.05, 0);
			}
		}
		// steam hissing out when the canopy pops
		float open = canopyOpen(0);
		if (open > 0.05f && open < 0.95f && tickCount % 2 == 0) {
			Vec3 c = position().add(new Vec3(0, 1.7, 0.6).yRot(rad));
			w.addParticle(ParticleTypes.CLOUD, c.x + random.nextGaussian() * 0.4, c.y, c.z + random.nextGaussian() * 0.4, 0, 0.05, 0);
		}
		if (phasing() && tickCount % 2 == 0) {
			w.addParticle(ParticleTypes.GLOW, getX() + random.nextGaussian(), getY() + 1 + random.nextGaussian() * 0.5, getZ() + random.nextGaussian(), 0, 0, 0);
		}
	}

	public float dishSpin(float partial) {
		return (tickCount + partial) * (state() == FLYING ? 0.12f : 0.02f);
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
