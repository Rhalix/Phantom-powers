package com.phantompowers.entity;

import com.phantompowers.ModEntities;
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
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Chef Ghoulash: the ghost of a school cook who can't stand anyone changing her menu. She hurls school lunches
 * (meatloaf, drumsticks, pies; they splat and slow you down with gravy), smacks you with her giant ladle and
 * calls up kitchen spirits to help. At half health she pulls the whole cafeteria's meat around herself and
 * becomes a hulking Meat Monster: bigger, tougher, throwing food in barrages and slamming the floor.
 * In story mode she can't be killed: beat her down until she's dazed, then trap her in a Thermos.
 */
public class ChefGhoulashEntity extends AbstractGhostEntity implements Enemy {
	public static final String STORY_TAG = "phantom_story_chef";
	/** Story round one: she's too strong to beat yet and escapes once she's been hurt enough. */
	public static final String ROUND1_TAG = "phantom_story_chef_round1";
	private static final EntityDataAccessor<Boolean> MEAT = SynchedEntityData.defineId(ChefGhoulashEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DAZED = SynchedEntityData.defineId(ChefGhoulashEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(ChefGhoulashEntity.class, EntityDataSerializers.INT);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Lunch Lady (stage 1)").withStyle(ChatFormatting.GREEN),
			BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
	private int throwCooldown = 30, barrageCooldown = 160, smackCooldown = 20, helperCooldown = 120, slamCooldown = 140, repath, tauntCooldown;
	private int throwAnim, smackAnim;

	public ChefGhoulashEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 100;
		makeWalker();   // she walks on two legs (and slips through walls now and then like any ghost)
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 180.0)
				.add(Attributes.ARMOR, 3.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(MEAT, false);
		this.entityData.define(DAZED, false);
		this.entityData.define(DATA_POSE, 0);
	}

	/** Meat Monster form (stage two). */
	public boolean meat() {
		return entityData.get(MEAT);
	}

	/** Beaten in story mode: floating there seeing stars, ready to be trapped. */
	public boolean dazed() {
		return entityData.get(DAZED);
	}

	/** Client animation: 1..14 = throwing, 101..112 = ladle smack. */
	public int pose() {
		return entityData.get(DATA_POSE);
	}

	public boolean storyMode() {
		return getTags().contains(STORY_TAG);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if (MEAT.equals(data)) {
			refreshDimensions();
			if (!isWalker()) makeWalker();
		}
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		EntityDimensions d = super.getDimensions(pose);
		return meat() ? d.scale(1.6f) : d;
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
		if (!level().isClientSide) return;
		if (dazed()) {
			double a = tickCount * 0.3;
			level().addParticle(ParticleTypes.WAX_ON, getX() + Math.cos(a) * 0.6, getY() + getBbHeight() + 0.2, getZ() + Math.sin(a) * 0.6, 0, 0, 0);
		} else if (random.nextInt(meat() ? 3 : 8) == 0) {
			level().addParticle(meat() ? ParticleTypes.FALLING_LAVA : ParticleTypes.SOUL_FIRE_FLAME, getX() + (random.nextDouble() - 0.5) * getBbWidth(),
					getY() + random.nextDouble() * getBbHeight(), getZ() + (random.nextDouble() - 0.5) * getBbWidth(), 0, 0.02, 0);
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (dazed() && !source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) return false;
		if (getTags().contains(ROUND1_TAG) && !source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) {
			boolean hit = super.hurt(source, amount);
			if (getHealth() <= getMaxHealth() * 0.6f && level() instanceof ServerLevel w && !isRemoved()) {
				// round one: she bails out, promising to be back for lunch
				say(w, "Hmph! You haven't seen the last of me! Lunch is served TOMORROW!", ChatFormatting.GREEN, false);
				w.sendParticles(com.phantompowers.GhostPowers.GREEN, getX(), getY() + 1, getZ(), 120, 0.8, 1.2, 0.8, 0.15);
				w.playSound(null, getX(), getY(), getZ(), com.phantompowers.ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2f, 1.2f);
				for (var g : w.getEntitiesOfClass(HostileGhostEntity.class, getBoundingBox().inflate(40), e -> e.getTags().contains("phantom_kitchen"))) g.discard();
				com.phantompowers.Story.onChefEscaped(w, this);
				discard();
			}
			return hit;
		}
		if (storyMode() && !source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) {
			// she can't be destroyed in the story: knocked down far enough, she gets dazed instead
			float floor = getMaxHealth() * 0.15f;
			if (getHealth() - amount <= floor) {
				boolean hit = super.hurt(source, Math.max(0, getHealth() - floor));
				setHealth(Math.max(getHealth(), floor));
				if (level() instanceof ServerLevel w) daze(w);
				return hit;
			}
		}
		return super.hurt(source, amount);
	}

	private void daze(ServerLevel w) {
		if (dazed()) return;
		entityData.set(DAZED, true);
		setTarget(null);
		bossBar.setName(Component.literal("Lunch Lady: DAZED (trap her with a Thermos!)").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.YELLOW);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.5f, 0.6f);
		say(w, "Ooogh... my soufflé... it's fallen...", ChatFormatting.YELLOW, false);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (throwAnim > 0) throwAnim--;
		if (smackAnim > 0) smackAnim--;
		entityData.set(DATA_POSE, smackAnim > 0 ? 100 + smackAnim : throwAnim);
		if (dazed()) {
			setTarget(null);
			setDeltaMovement(getDeltaMovement().multiply(0.5, 1, 0.5));
			getNavigation().stop();
			return;
		}
		if (!meat() && getHealth() <= getMaxHealth() * 0.5f) meatMonster(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		getLookControl().setLookAt(target, 30f, 30f);
		float speed = meat() ? 0.65f : 1f;
		double dist2 = distanceToSqr(target);
		// float around her "kitchen": close in for ladle smacks, back off to throw
		if (--repath <= 0) {
			repath = 25;
			boolean close = random.nextInt(3) == 0 || meat();
			Vec3 away = position().subtract(target.position()).multiply(1, 0, 1);
			away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
			away = away.yRot((float) ((random.nextDouble() - 0.5) * 1.4));
			Vec3 spot = clampToHome(target.position().add(away.scale(close ? 2.0 : 7.0)).add(0, 0, 0));
			getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, close ? 1.1 : 0.9);
		}
		if (--smackCooldown <= 0 && dist2 < (meat() ? 4.5 * 4.5 : 3.3 * 3.3)) {
			smackCooldown = (int) (30 * speed);
			ladleSmack(w, target);
		}
		if (--throwCooldown <= 0 && dist2 < 26 * 26) {
			throwCooldown = (int) (34 * speed);
			throwFood(w, target, meat() ? 2 : 1);
		}
		if (--barrageCooldown <= 0 && dist2 < 22 * 22) {
			barrageCooldown = (int) (200 * speed);
			barrage(w);
		}
		if (--helperCooldown <= 0) {
			helperCooldown = 320;
			callHelpers(w);
		}
		if (meat() && --slamCooldown <= 0 && dist2 < 10 * 10) {
			slamCooldown = 150;
			slam(w);
		}
		if (--tauntCooldown <= 0) {
			tauntCooldown = 260 + random.nextInt(200);
			String[] lines = meat()
					? new String[]{"MEAT IS BACK ON THE MENU!", "Eat your protein!", "Seconds? THIRDS!"}
					: new String[]{"Who changed my MENU?!", "Salads? SALADS?! In MY cafeteria?!", "You'll eat what I serve, and you'll LIKE it!",
					"Nobody leaves until they've cleaned their plate!"};
			say(w, lines[random.nextInt(lines.length)], meat() ? ChatFormatting.RED : ChatFormatting.GREEN, true);
		}
	}

	/** Lobs school lunches at the target. */
	public void throwFood(ServerLevel w, LivingEntity target, int count) {
		throwAnim = 14;
		for (int i = 0; i < count; i++) {
			FoodProjectileEntity f = new FoodProjectileEntity(ModEntities.FOOD_PROJECTILE, this, w, meat() ? 6f : 4f);
			Vec3 from = getEyePosition().add(getViewVector(1f).scale(0.8));
			f.setPos(from.x, from.y - 0.3, from.z);
			Vec3 to = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(from);
			double flat = Math.sqrt(to.x * to.x + to.z * to.z);
			Vec3 dir = new Vec3(to.x, to.y + flat * 0.12, to.z).normalize().yRot((float) ((i - (count - 1) / 2.0) * 0.18));
			f.shoot(dir.x, dir.y, dir.z, 1.1f, 2f);
			w.addFreshEntity(f);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.4f, 0.6f);
	}

	/** Food flies out in every direction. */
	public void barrage(ServerLevel w) {
		throwAnim = 14;
		int n = meat() ? 14 : 9;
		Vec3 from = getEyePosition();
		for (int i = 0; i < n; i++) {
			double a = i * Math.PI * 2 / n + random.nextDouble() * 0.3;
			FoodProjectileEntity f = new FoodProjectileEntity(ModEntities.FOOD_PROJECTILE, this, w, 4f);
			f.setPos(from.x, from.y - 0.3, from.z);
			f.shoot(Math.cos(a), 0.35, Math.sin(a), 0.75f, 4f);
			w.addFreshEntity(f);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.7f, 1.6f);
		say(w, "FOOD FIGHT!", meat() ? ChatFormatting.RED : ChatFormatting.GREEN, true);
	}

	/** A swing of the giant ladle. */
	public void ladleSmack(ServerLevel w, LivingEntity target) {
		smackAnim = 12;
		Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1);
		dir = dir.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : dir.normalize();
		target.hurt(damageSources().mobAttack(this), meat() ? 9f : 6f);
		target.knockback(meat() ? 1.4 : 0.9, -dir.x, -dir.z);
		target.hurtMarked = true;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.7f, 1.8f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.0f, 0.7f);
	}

	/** "Kitchen spirits, to me!" Two hostile ghosts come to help (never more than four around). */
	public void callHelpers(ServerLevel w) {
		int around = w.getEntitiesOfClass(HostileGhostEntity.class, new AABB(blockPosition()).inflate(24), e -> e.getTags().contains("phantom_kitchen")).size();
		for (int i = around; i < Math.min(4, around + 2); i++) {
			HostileGhostEntity g = ModEntities.HOSTILE_GHOST.create(w);
			if (g == null) continue;
			double a = random.nextDouble() * Math.PI * 2;
			g.moveTo(getX() + Math.cos(a) * 3, getY() + 0.5, getZ() + Math.sin(a) * 3, 0, 0);
			g.setCustomName(Component.literal("Kitchen Spirit"));
			g.addTag("phantom_kitchen");
			if (storyMode()) g.addTag("phantom_story");
			w.addFreshEntity(g);
			w.sendParticles(com.phantompowers.GhostPowers.GREEN, g.getX(), g.getY() + 1, g.getZ(), 25, 0.4, 0.6, 0.4, 0.05);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.2f, 1.3f);
		say(w, "Kitchen staff! Take their orders!", meat() ? ChatFormatting.RED : ChatFormatting.GREEN, true);
	}

	/** Meat Monster only: belly-flops onto the floor and sends a shockwave rolling out. */
	public void slam(ServerLevel w) {
		smackAnim = 12;
		Vec3 g = BossMoves.ground(w, position());
		BossMoves.groundWave(w, this, g, 9, 7f, 0xB04030);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 2f, 0.4f);
	}

	/** Stage two. */
	private void meatMonster(ServerLevel w) {
		// every scrap of food in the cafeteria comes flying in and piles onto her
		Vec3 mid = position().add(0, 1.2, 0);
		for (int i = 0; i < 40; i++) {
			double a = random.nextDouble() * Math.PI * 2, r = 4 + random.nextDouble() * 6;
			Vec3 from = mid.add(Math.cos(a) * r, random.nextDouble() * 3 - 1, Math.sin(a) * r);
			Vec3 v = mid.subtract(from).scale(0.12);
			w.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(
					i % 3 == 0 ? net.minecraft.world.item.Items.COOKED_BEEF : i % 3 == 1 ? net.minecraft.world.item.Items.COOKED_PORKCHOP : net.minecraft.world.item.Items.COOKED_CHICKEN)),
					from.x, from.y, from.z, 0, v.x, v.y, v.z, 1.0);
		}
		entityData.set(MEAT, true);
		heal(getMaxHealth() * 0.1f);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(5, 50, 15));
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("STAGE 2").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("The Meat Monster").withStyle(ChatFormatting.GOLD)));
		}
		bossBar.setName(Component.literal("Meat Monster (Lunch Lady, stage 2)").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.RED);
		w.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.5, getZ(), 6, 1, 1, 1, 0);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2f, 0.8f);
		org.slf4j.LoggerFactory.getLogger("phantom").info("Lunch Lady became the Meat Monster (stage two)");
		say(w, "You want to see MYSTERY MEAT?! I'll SHOW you mystery meat!", ChatFormatting.RED, false);
	}

	private void say(ServerLevel w, String line, ChatFormatting color, boolean actionBar) {
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("Chef Ghoulash: \"" + line + "\"").withStyle(color, ChatFormatting.BOLD), actionBar);
		}
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		throwFood(w, target, 2);
		barrage(w);
		ladleSmack(w, target);
		callHelpers(w);
		meatMonster(w);
		slam(w);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Meat", meat());
		nbt.putBoolean("Dazed", dazed());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Meat")) entityData.set(MEAT, true);
		if (nbt.getBoolean("Dazed")) entityData.set(DAZED, true);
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
		return !storyMode();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.VINDICATOR_AMBIENT;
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
