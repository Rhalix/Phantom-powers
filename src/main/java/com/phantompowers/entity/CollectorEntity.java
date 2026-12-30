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
import net.minecraft.world.damagesource.DamageTypes;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Collector: a gaunt ghost explorer in a pith helmet, with a backpack of glowing specimen jars, a giant net on a
 * pole and a lantern-trap, who hunts down rare creatures for his collection. A half-ghost is the rarest catch of all.
 * He throws sticky specimen jars, cages you in bars, yanks you towards him with his net and swipes with it up close.
 * At half health he plugs a stolen tablet into his gear and becomes Upgraded: armour plating, a shoulder rocket
 * launcher and blinking short-range teleports. In story mode he can't be destroyed: beat him until he's dazed, then
 * trap him. Round one of the story he's simply too well armoured to hurt.
 */
public class CollectorEntity extends AbstractGhostEntity implements Enemy {
	public static final String STORY_TAG = "phantom_story_collector";
	/** Story round one: untouchable; he chases you until you reach safety. */
	public static final String CHASE_TAG = "phantom_story_collector_chase";
	private static final EntityDataAccessor<Boolean> UPGRADED = SynchedEntityData.defineId(CollectorEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DAZED = SynchedEntityData.defineId(CollectorEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(CollectorEntity.class, EntityDataSerializers.INT);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Skulker (stage 1)").withStyle(ChatFormatting.GOLD),
			BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
	private int jarCooldown = 30, cageCooldown = 160, yankCooldown = 90, swipeCooldown = 20, rocketCooldown = 70, blinkCooldown = 120, repath, tauntCooldown = 60;
	private int throwAnim, swipeAnim;

	public CollectorEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 120;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 200.0)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FLYING_SPEED, 0.7)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(UPGRADED, false);
		this.entityData.define(DAZED, false);
		this.entityData.define(DATA_POSE, 0);
	}

	public boolean upgraded() {
		return entityData.get(UPGRADED);
	}

	public boolean dazed() {
		return entityData.get(DAZED);
	}

	/** Client animation: 1..14 = throwing, 101..112 = net swipe. */
	public int pose() {
		return entityData.get(DATA_POSE);
	}

	public boolean storyMode() {
		return getTags().contains(STORY_TAG);
	}

	public boolean chasing() {
		return getTags().contains(CHASE_TAG);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0f));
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
		} else if (upgraded() && random.nextInt(3) == 0) {
			level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() + (random.nextDouble() - 0.5), getY() + 1.2 + random.nextDouble(), getZ() + (random.nextDouble() - 0.5), 0, 0, 0);
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.GENERIC_KILL)) return super.hurt(source, amount);
		if (dazed()) return false;
		if (chasing()) {
			// round one: his armour shrugs everything off
			if (source.getEntity() instanceof ServerPlayer p && tickCount % 10 == 0)
				p.displayClientMessage(Component.literal("Your attacks bounce off his armour! Run for the Ghost Lab!").withStyle(ChatFormatting.RED), true);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1f, 1.2f);
			return false;
		}
		if (storyMode()) {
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
		bossBar.setName(Component.literal("Skulker: DAZED (trap him with a Thermos!)").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.YELLOW);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.HOSTILE, 1.5f, 0.7f);
		say(w, "My armour... my beautiful collection...", ChatFormatting.YELLOW, false);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (throwAnim > 0) throwAnim--;
		if (swipeAnim > 0) swipeAnim--;
		entityData.set(DATA_POSE, swipeAnim > 0 ? 100 + swipeAnim : throwAnim);
		if (dazed()) {
			setTarget(null);
			setDeltaMovement(getDeltaMovement().scale(0.5).add(0, Math.sin(tickCount * 0.15) * 0.01, 0));
			return;
		}
		if (!upgraded() && !chasing() && getHealth() <= getMaxHealth() * 0.5f) upgrade(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		getLookControl().setLookAt(target, 30f, 30f);
		float speed = upgraded() ? 0.65f : 1f;
		double dist2 = distanceToSqr(target);
		if (--repath <= 0) {
			repath = 20;
			// stalk: circle at net's length, sometimes closing in
			boolean close = chasing() || random.nextInt(3) == 0;
			Vec3 away = position().subtract(target.position()).multiply(1, 0, 1);
			away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
			away = away.yRot((float) ((random.nextDouble() - 0.5) * 1.2));
			Vec3 spot = clampToHome(target.position().add(away.scale(close ? 2.5 : 7.0)).add(0, 1.0, 0));
			getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, chasing() ? 0.9 : 1.1);
		}
		if (--swipeCooldown <= 0 && dist2 < 3.5 * 3.5) {
			swipeCooldown = (int) (28 * speed);
			netSwipe(w, target);
		}
		if (--jarCooldown <= 0 && dist2 < 24 * 24) {
			jarCooldown = (int) ((chasing() ? 50 : 36) * speed);
			throwJars(w, target, upgraded() ? 3 : 1);
		}
		if (!chasing() && --yankCooldown <= 0 && dist2 < 14 * 14 && dist2 > 4 * 4) {
			yankCooldown = (int) (120 * speed);
			yank(w, target);
		}
		if (!chasing() && --cageCooldown <= 0 && dist2 < 12 * 12) {
			cageCooldown = (int) (240 * speed);
			cage(w, target);
		}
		if (upgraded()) {
			if (--rocketCooldown <= 0 && dist2 < 30 * 30) {
				rocketCooldown = 70;
				rockets(w, target);
			}
			if (--blinkCooldown <= 0) {
				blinkCooldown = 110;
				blink(w, target);
			}
		}
		if (--tauntCooldown <= 0) {
			tauntCooldown = 240 + random.nextInt(200);
			String[] lines = chasing()
					? new String[]{"Run, little rarity! It only makes the hunt sweeter!", "A half-ghost! The jewel of my collection!", "Nowhere to hide, specimen!"}
					: upgraded()
					? new String[]{"Your friend's gadget makes a FINE upgrade!", "Scheduled capture in three... two...", "Upgraded and unstoppable!"}
					: new String[]{"Hold still! I only need you in one piece... mostly.", "Rare. Unique. MINE.", "You'll look splendid in a jar."};
			say(w, lines[random.nextInt(lines.length)], upgraded() ? ChatFormatting.AQUA : ChatFormatting.GOLD, true);
		}
	}

	/** Sticky specimen jars: they shatter into goo that slows you down. */
	public void throwJars(ServerLevel w, LivingEntity target, int count) {
		throwAnim = 14;
		for (int i = 0; i < count; i++) {
			FoodProjectileEntity jar = new FoodProjectileEntity(ModEntities.FOOD_PROJECTILE, this, w, upgraded() ? 5f : chasing() ? 2f : 4f);
			jar.setItem(new ItemStack(Items.GLASS_BOTTLE));
			Vec3 from = getEyePosition().add(getViewVector(1f).scale(0.8));
			jar.setPos(from.x, from.y - 0.3, from.z);
			Vec3 to = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(from);
			double flat = Math.sqrt(to.x * to.x + to.z * to.z);
			Vec3 dir = new Vec3(to.x, to.y + flat * 0.12, to.z).normalize().yRot((float) ((i - (count - 1) / 2.0) * 0.2));
			jar.shoot(dir.x, dir.y, dir.z, 1.1f, 2f);
			w.addFreshEntity(jar);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.HOSTILE, 1.4f, 0.8f);
	}

	/** A sweep of the big net. */
	public void netSwipe(ServerLevel w, LivingEntity target) {
		swipeAnim = 12;
		target.hurt(damageSources().mobAttack(this), chasing() ? 3f : upgraded() ? 8f : 6f);
		Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1);
		dir = dir.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : dir.normalize();
		target.knockback(0.8, -dir.x, -dir.z);
		target.hurtMarked = true;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2f, 0.8f);
	}

	/** Snags you in the net and hauls you in. */
	public void yank(ServerLevel w, LivingEntity target) {
		swipeAnim = 12;
		Vec3 pull = position().subtract(target.position()).normalize().scale(1.6);
		target.setDeltaMovement(pull.x, 0.5, pull.z);
		target.hurtMarked = true;
		for (int i = 0; i < 12; i++) {
			Vec3 p = target.position().lerp(position(), i / 12.0).add(0, 1.2, 0);
			w.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.HOSTILE, 1.5f, 0.7f);
		say(w, "Gotcha!", upgraded() ? ChatFormatting.AQUA : ChatFormatting.GOLD, true);
	}

	/** Bars spring up around you, like a specimen cage. */
	public void cage(ServerLevel w, LivingEntity target) {
		BossMoves.cage(w, target, Blocks.IRON_BARS, 60);
		w.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.HOSTILE, 1.5f, 0.8f);
		say(w, "Into the cage with you!", upgraded() ? ChatFormatting.AQUA : ChatFormatting.GOLD, true);
	}

	/** Upgraded only: a volley from the shoulder launcher. */
	public void rockets(ServerLevel w, LivingEntity target) {
		Vec3 from = getEyePosition().add(0, 0.3, 0);
		for (int i = 0; i < 2; i++) {
			WyvernFireballEntity r = new WyvernFireballEntity(ModEntities.WYVERN_FIREBALL, this, w, 5f);
			r.setPos(from.x, from.y, from.z);
			Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from).normalize().yRot((i - 0.5f) * 0.25f);
			r.shoot(dir.x, dir.y, dir.z, 1.2f, 1f);
			w.addFreshEntity(r);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.HOSTILE, 1.6f, 0.7f);
	}

	/** Upgraded only: the tablet glitches him to wherever "the schedule" says you'll be. */
	public void blink(ServerLevel w, LivingEntity target) {
		w.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1, getZ(), 30, 0.4, 0.8, 0.4, 0.3);
		BossMoves.blinkBehind(w, this, target, 3.0);
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1, getZ(), 30, 0.4, 0.8, 0.4, 0.2);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2f, 1.4f);
	}

	/** Stage two. */
	private void upgrade(ServerLevel w) {
		entityData.set(UPGRADED, true);
		heal(getMaxHealth() * 0.1f);
		bossBar.setName(Component.literal("Skulker: UPGRADED (stage 2)").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.BLUE);
		w.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2, getZ(), 80, 0.8, 1, 0.8, 0.3);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2f, 1.4f);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(5, 50, 15));
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("STAGE 2").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("Skulker is Upgraded!").withStyle(ChatFormatting.AQUA)));
		}
		org.slf4j.LoggerFactory.getLogger("phantom").info("Skulker got Upgraded (stage two)");
		say(w, "Let's see what this little gadget can do... OH, how DELIGHTFUL!", ChatFormatting.AQUA, false);
	}

	private void say(ServerLevel w, String line, ChatFormatting color, boolean actionBar) {
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("The Collector: \"" + line + "\"").withStyle(color, ChatFormatting.BOLD), actionBar);
		}
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		throwJars(w, target, 2);
		netSwipe(w, target);
		yank(w, target);
		upgrade(w);
		rockets(w, target);
		blink(w, target);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Upgraded", upgraded());
		nbt.putBoolean("Dazed", dazed());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Upgraded")) entityData.set(UPGRADED, true);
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
		return SoundEvents.PILLAGER_AMBIENT;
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
