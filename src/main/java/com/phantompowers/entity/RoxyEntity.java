package com.phantompowers.entity;

import com.phantompowers.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Roxy: a punk ghost biker who fights with blown kisses (glowing hearts that leave you lovestruck and sluggish)
 * and ear-splitting sonic shrieks. Below 40% she turns Heartbreaker: faster, and her kisses explode.
 * In the Biker Couple fight she starts out riding on the back of Rev's bike.
 */
public class RoxyEntity extends AbstractGhostEntity implements Enemy {
	private static final EntityDataAccessor<Boolean> HEARTBREAK = SynchedEntityData.defineId(RoxyEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(RoxyEntity.class, EntityDataSerializers.INT);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Kitty").withStyle(ChatFormatting.LIGHT_PURPLE),
			BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_10);
	private int kissCooldown = 40, volleyCooldown = 140, shriekCooldown = 90, repath;
	/** Animation timers (synced): kiss pose and shriek pose. */
	private int kissAnim, shriekAnim;
	/** Rev, if this is the Biker Couple fight. */
	private java.util.UUID partner;
	private boolean vengeful;

	public void setCoupleMode(java.util.UUID rev) {
		this.partner = rev;
	}

	/** Standing on the back seat during Ride or Die (client animation). */
	public boolean standingOnBike() {
		return getVehicle() instanceof RevEntity rev && rev.rideOrDie();
	}

	public RoxyEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 140;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 210.0)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FLYING_SPEED, 0.65)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(HEARTBREAK, false);
		this.entityData.define(DATA_POSE, 0);
	}

	public boolean heartbreak() {
		return entityData.get(HEARTBREAK);
	}

	/** Client animation: 1..16 = blowing a kiss, 101..120 = shrieking. */
	public int pose() {
		return entityData.get(DATA_POSE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide && random.nextInt(6) == 0) {
			level().addParticle(ParticleTypes.HEART, getX() + (random.nextDouble() - 0.5), getY() + getBbHeight() * 0.9,
					getZ() + (random.nextDouble() - 0.5), 0, 0.05, 0);
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (kissAnim > 0) kissAnim--;
		if (shriekAnim > 0) shriekAnim--;
		entityData.set(DATA_POSE, shriekAnim > 0 ? 100 + shriekAnim : kissAnim);
		if (partner == null && getVehicle() instanceof RevEntity rev) partner = rev.getUUID();
		boolean together = getVehicle() instanceof RevEntity rev2 && rev2.rideOrDie();
		if (partner != null && !vengeful && !(w.getEntity(partner) instanceof RevEntity r && r.isAlive())) goVengeful(w);
		if (!together && !heartbreak() && getHealth() <= getMaxHealth() * 0.4f) heartbreaker(w);
		// in the couple fight she stays on the bike until Ride or Die; Rev handles the combo moves then
		if (together) return;
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		float speed = heartbreak() ? 0.65f : 1f;
		getLookControl().setLookAt(target, 30f, 30f);
		// Keep a flirty distance: hover 7-10 blocks away, a little above
		if (!isPassenger() && --repath <= 0) {
			repath = 20;
			Vec3 away = position().subtract(target.position()).multiply(1, 0, 1);
			away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
			away = away.yRot((float) ((random.nextDouble() - 0.5) * 1.6));
			Vec3 spot = clampToHome(target.position().add(away.scale(8.5)).add(0, 2.5, 0));
			getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 1.0);
		}
		if (--kissCooldown <= 0 && distanceToSqr(target) < 28 * 28) {
			kissCooldown = (int) (45 * speed);
			blowKiss(w, target, heartbreak() ? 2 : 1);
		}
		if (--volleyCooldown <= 0 && distanceToSqr(target) < 24 * 24) {
			volleyCooldown = (int) (170 * speed);
			kissVolley(w, target);
		}
		if (--shriekCooldown <= 0 && distanceToSqr(target) < 14 * 14) {
			shriekCooldown = (int) (100 * speed);
			shriek(w, target);
		}
	}

	/** Blows a kiss: a glowing heart that homes in on the target. */
	public void blowKiss(ServerLevel w, LivingEntity target, int count) {
		kissAnim = 16;
		for (int i = 0; i < count; i++) {
			KissEntity kiss = new KissEntity(w, this, heartbreak());
			Vec3 from = getEyePosition().add(getViewVector(1f).scale(0.6));
			kiss.setPos(from.x, from.y - 0.2, from.z);
			Vec3 to = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(from).normalize();
			to = to.yRot((float) ((i - (count - 1) / 2.0) * 0.25));
			kiss.shoot(to.x, to.y, to.z, 0.75f, 0f);
			kiss.setHoming(target);
			w.addFreshEntity(kiss);
		}
		w.playSound(null, getX(), getY(), getZ(), com.phantompowers.ModSounds.KISS_SMOOCH, SoundSource.HOSTILE, 1.6f, 1.0f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.4f, 1.8f);
	}

	/** A fan of hearts in every direction. */
	public void kissVolley(ServerLevel w, LivingEntity target) {
		kissAnim = 16;
		int n = heartbreak() ? 12 : 8;
		Vec3 from = getEyePosition();
		for (int i = 0; i < n; i++) {
			Vec3 dir = new Vec3(Math.cos(i * Math.PI * 2 / n), -0.15, Math.sin(i * Math.PI * 2 / n));
			KissEntity kiss = new KissEntity(w, this, heartbreak());
			kiss.setPos(from.x, from.y - 0.2, from.z);
			kiss.shoot(dir.x, dir.y, dir.z, 0.55f, 0f);
			w.addFreshEntity(kiss);
		}
		w.playSound(null, getX(), getY(), getZ(), com.phantompowers.ModSounds.KISS_SMOOCH, SoundSource.HOSTILE, 1.8f, 0.9f);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("Kitty: \"Kisses for everyone!\"").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
		}
	}

	/** An ear-splitting shriek: a cone of sound waves that blasts you back. */
	public void shriek(ServerLevel w, LivingEntity target) {
		shriekAnim = 20;
		Vec3 from = getEyePosition();
		Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from).normalize();
		BossMoves.soundWave(w, from, dir, 14f, 0xFF66CC);
		BossMoves.later(6, () -> {
			if (isAlive()) BossMoves.soundWave(w, getEyePosition(), dir, 14f, 0xFF99DD);
		});
		BossMoves.coneHit(w, this, from, dir, 14, 0.8, damageSources().sonicBoom(this), heartbreak() ? 9f : 7f, 1.3,
				e -> !(e instanceof AbstractGhostEntity));
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2.5f, 1.55f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.0f, 1.6f);
	}

	/** Rev fell: Roxy goes Vengeful. */
	private void goVengeful(ServerLevel w) {
		vengeful = true;
		if (isPassenger()) stopRiding();
		heal(getMaxHealth() * 0.25f);
		kissCooldown = 10;
		bossBar.setName(Component.literal("Kitty: VENGEFUL").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.RED);
		if (!heartbreak()) entityData.set(HEARTBREAK, true);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Kitty: \"REV!! ...Nobody hurts my guy!\"").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
		}
	}

	private void heartbreaker(ServerLevel w) {
		entityData.set(HEARTBREAK, true);
		bossBar.setName(Component.literal("Kitty: Heartbreaker").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.RED);
		heal(getMaxHealth() * 0.08f);
		if (isPassenger()) stopRiding();
		w.sendParticles(ParticleTypes.DAMAGE_INDICATOR, getX(), getY() + 1, getZ(), 30, 0.8, 1, 0.8, 0.1);
		org.slf4j.LoggerFactory.getLogger("phantom").info("Kitty became the Heartbreaker (stage two)");
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("Kitty: \"Okay. Now you've broken my heart.\"").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), false);
		}
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		blowKiss(w, target, 2);
		kissVolley(w, target);
		shriek(w, target);
		heartbreaker(w);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Heartbreak", heartbreak());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Heartbreak")) entityData.set(HEARTBREAK, true);
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		{ if (!showcase()) bossBar.addPlayer(player); }
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return true;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}
}
