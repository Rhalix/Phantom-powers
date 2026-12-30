package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModItems;
import com.phantompowers.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Rage Wyvern: what the Rage Amulet turns its wearer into when they lose their temper. A spectral wyvern of
 * teal and violet scales that circles overhead breathing ghost-fire, spitting fireballs, diving at you and lashing
 * its tail. At half health it goes Berserk: faster, hotter, and it roars to slow you down. In story mode it can't be
 * killed: beat it until it's dazed, then right-click it to pull the amulet off and turn it back into a person.
 */
public class RageWyvernEntity extends AbstractGhostEntity implements Enemy {
	public static final String STORY_TAG = "phantom_story_wyvern";
	private static final EntityDataAccessor<Boolean> BERSERK = SynchedEntityData.defineId(RageWyvernEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DAZED = SynchedEntityData.defineId(RageWyvernEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(RageWyvernEntity.class, EntityDataSerializers.INT);
	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Princess Dorathea (stage 1)").withStyle(ChatFormatting.DARK_AQUA),
			BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
	private int breathCooldown = 60, fireballCooldown = 40, diveCooldown = 160, swipeCooldown = 30, repath;
	private int breathTicks, diveTicks, swipeAnim, roarAnim;
	private double orbit;
	private Vec3 breathDir = Vec3.ZERO;
	/** Who the amulet turned into this wyvern (story mode), shown when it's pulled off. */
	private String wearer = "";
	private int wearerLook = TownspersonEntity.PAIGE;

	public RageWyvernEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 120;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 220.0)
				.add(Attributes.ARMOR, 5.0)
				.add(Attributes.MOVEMENT_SPEED, 0.35)
				.add(Attributes.FLYING_SPEED, 0.8)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(BERSERK, false);
		this.entityData.define(DAZED, false);
		this.entityData.define(DATA_POSE, 0);
	}

	public boolean berserk() {
		return entityData.get(BERSERK);
	}

	public boolean dazed() {
		return entityData.get(DAZED);
	}

	/** Client animation: 1..40 = breathing fire, 101..112 = tail swipe, 201..230 = roar, 301.. = diving. */
	public int pose() {
		return entityData.get(DATA_POSE);
	}

	public boolean storyMode() {
		return getTags().contains(STORY_TAG);
	}

	@Override
	public void setCustomName(Component name) {
		super.setCustomName(name);
		if (name != null && bossBar != null && !berserk() && !dazed()) bossBar.setName(Component.literal(name.getString() + " (stage 1)").withStyle(ChatFormatting.DARK_AQUA));
	}

	public void setWearer(String name) {
		setWearer(name, TownspersonEntity.PAIGE);
	}

	public void setWearer(String name, int look) {
		this.wearer = name;
		this.wearerLook = look;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			if (dazed()) {
				double a = tickCount * 0.3;
				level().addParticle(ParticleTypes.WAX_ON, getX() + Math.cos(a) * 0.9, getY() + getBbHeight() + 0.3, getZ() + Math.sin(a) * 0.9, 0, 0, 0);
			} else if (random.nextInt(berserk() ? 2 : 5) == 0) {
				level().addParticle(berserk() ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME, getX() + (random.nextDouble() - 0.5) * getBbWidth(),
						getY() + random.nextDouble() * getBbHeight(), getZ() + (random.nextDouble() - 0.5) * getBbWidth(), 0, 0.01, 0);
			}
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (dazed() && !source.is(DamageTypes.GENERIC_KILL)) return false;
		if (storyMode() && !source.is(DamageTypes.GENERIC_KILL)) {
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
		breathTicks = 0;
		diveTicks = 0;
		bossBar.setName(Component.literal(getName().getString() + ": DAZED (right-click it to pull off the amulet!)").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.YELLOW);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_HURT, SoundSource.HOSTILE, 1.6f, 1.3f);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("The wyvern is dazed! The amulet on its chest is flickering. Right-click it to pull it off!").withStyle(ChatFormatting.YELLOW), false);
		}
	}

	/** Right-click a dazed wyvern: rip the Rage Amulet off its chest, and whoever was inside comes back. */
	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!dazed()) return super.mobInteract(player, hand);
		if (level() instanceof ServerLevel w && player instanceof ServerPlayer sp) pullAmulet(w, sp);
		return InteractionResult.SUCCESS;
	}

	public void pullAmulet(ServerLevel w, ServerPlayer by) {
		if (isRemoved()) return;
		w.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
		w.sendParticles(com.phantompowers.GhostPowers.GREEN, getX(), getY() + 1, getZ(), 120, 1.4, 1.2, 1.4, 0.15);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2f, 0.6f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.2f, 1.8f);
		if (!wearer.isEmpty()) {
			TownspersonEntity v = com.phantompowers.ModEntities.TOWNSPERSON.create(w);
			if (v != null) {
				v.setVariant(wearerLook);
				Vec3 g = BossMoves.ground(w, position());
				v.moveTo(g.x, g.y, g.z, getYRot(), 0);
				v.setCustomName(Component.literal(wearer));
				v.setPersistenceRequired();
				v.addTag("phantom_dance");
				w.addFreshEntity(v);
				by.displayClientMessage(Component.literal(wearer + ": \"Ugh... my head. What happened? ...Did I just ruin the whole dance?\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
			}
		}
		ItemStack amulet = new ItemStack(ModItems.RAGE_AMULET);
		if (!by.addItem(amulet)) by.drop(amulet, false);
		by.displayClientMessage(Component.literal("You pulled off the Rage Amulet!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
		if (storyMode()) com.phantompowers.Story.onAmuletPulled(w, by, this);
		discard();
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (swipeAnim > 0) swipeAnim--;
		if (roarAnim > 0) roarAnim--;
		entityData.set(DATA_POSE, breathTicks > 0 ? breathTicks : swipeAnim > 0 ? 100 + swipeAnim : roarAnim > 0 ? 200 + roarAnim : diveTicks > 0 ? 300 + diveTicks : 0);
		if (dazed()) {
			// sinks down and hovers just off the ground, wobbling
			setTarget(null);
			Vec3 g = BossMoves.ground(w, position());
			double dy = (g.y + 0.6) - getY();
			setDeltaMovement(getDeltaMovement().scale(0.6).add(0, dy * 0.05, 0));
			return;
		}
		if (!berserk() && getHealth() <= getMaxHealth() * 0.5f) goBerserk(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		getLookControl().setLookAt(target, 30f, 30f);
		float speed = berserk() ? 0.65f : 1f;
		double dist2 = distanceToSqr(target);
		if (breathTicks > 0) {
			// hover in place and sweep the fire across the target
			breathTicks--;
			setDeltaMovement(getDeltaMovement().scale(0.7));
			Vec3 mouth = getEyePosition().add(getViewVector(1f).scale(3.0));
			Vec3 want = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(mouth).normalize();
			breathDir = breathDir.lengthSqr() < 0.01 ? want : breathDir.scale(0.8).add(want.scale(0.2)).normalize();
			fancyFlames(w, mouth);
			if (breathTicks % 5 == 0) {
				BossMoves.coneHit(w, this, mouth, breathDir, berserk() ? 13 : 10, 0.86, damageSources().mobAttack(this), berserk() ? 4f : 3f, 0.2,
						e -> !(e instanceof AbstractGhostEntity) && !(e instanceof Villager) && !(e instanceof TownspersonEntity));
				for (Entity e : w.getEntities(this, getBoundingBox().expandTowards(breathDir.scale(12)).inflate(1.5),
						e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity) && !(e instanceof Villager) && !(e instanceof TownspersonEntity))) {
					Vec3 to = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(mouth);
					if (to.lengthSqr() < 13 * 13 && to.normalize().dot(breathDir) > 0.86) e.setSecondsOnFire(4);
				}
			}
			if (breathTicks % 8 == 0) w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_BURN, SoundSource.HOSTILE, 1.6f, 0.6f);
			return;
		}
		if (diveTicks > 0) {
			// swoop straight at the target, then pull back up
			diveTicks--;
			Vec3 to = target.position().add(0, 1, 0).subtract(position());
			if (diveTicks > 8) setDeltaMovement(to.normalize().scale(berserk() ? 1.25 : 1.0));
			else setDeltaMovement(getDeltaMovement().scale(0.8).add(0, 0.12, 0));
			for (Entity e : w.getEntities(this, getBoundingBox().inflate(0.6), e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity) && !(e instanceof Villager) && !(e instanceof TownspersonEntity))) {
				if (e.hurt(damageSources().mobAttack(this), berserk() ? 11f : 8f)) {
					Vec3 push = e.position().subtract(position()).multiply(1, 0, 1).normalize();
					e.push(push.x * 1.4, 0.7, push.z * 1.4);
					e.hurtMarked = true;
					diveTicks = Math.min(diveTicks, 8);
				}
			}
			return;
		}
		// circle overhead
		if (--repath <= 0) {
			repath = 12;
			orbit += (berserk() ? 0.55 : 0.4) * (random.nextBoolean() || orbit == 0 ? 1 : 1);
			double r = 8.5 + Math.sin(tickCount * 0.03) * 1.5;
			Vec3 spot = clampToHome(target.position().add(Math.cos(orbit) * r, 5.5 + Math.sin(tickCount * 0.05), Math.sin(orbit) * r));
			getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 1.2);
		}
		if (--swipeCooldown <= 0 && dist2 < 4.5 * 4.5) {
			swipeCooldown = (int) (40 * speed);
			tailSwipe(w);
		}
		if (--breathCooldown <= 0 && dist2 < 16 * 16) {
			breathCooldown = (int) (150 * speed);
			breathe(w);
			return;
		}
		if (--fireballCooldown <= 0 && dist2 < 32 * 32) {
			fireballCooldown = (int) (45 * speed);
			fireballs(w, target, berserk() ? 3 : 1);
		}
		if (--diveCooldown <= 0) {
			diveCooldown = (int) (190 * speed);
			dive(w);
		}
	}

	/** A long, sweeping stream of ghost-fire. */
	private static final net.minecraft.core.particles.DustParticleOptions TEAL = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.2f, 0.95f, 0.85f), 1.6f),
			VIOLET = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.65f, 0.3f, 1.0f), 1.4f),
			EMBER = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1.0f, 0.55f, 0.1f), 1.5f),
			CRIMSON = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1.0f, 0.15f, 0.1f), 1.4f);

	/**
	 * The breath: a roaring core of fire, two ribbons of coloured flame twisting around it, sparks and embers
	 * spraying out, a burst of light at the mouth and smoke curling off the end.
	 */
	private void fancyFlames(ServerLevel w, Vec3 mouth) {
		Vec3 dir = breathDir;
		Vec3 side = dir.cross(new Vec3(0, 1, 0));
		if (side.lengthSqr() < 1.0E-4) side = new Vec3(1, 0, 0);
		side = side.normalize();
		Vec3 up = side.cross(dir).normalize();
		boolean rage = berserk();
		var core = rage ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME;
		// the core stream
		for (int i = 0; i < 10; i++) {
			Vec3 v = dir.scale(0.75 + random.nextDouble() * 0.6).add(side.scale((random.nextDouble() - 0.5) * 0.3)).add(up.scale((random.nextDouble() - 0.5) * 0.3));
			w.sendParticles(core, mouth.x, mouth.y, mouth.z, 0, v.x, v.y, v.z, 1.0);
		}
		// two ribbons spiralling around it
		double spin = tickCount * 0.9;
		for (int k = 0; k < 14; k++) {
			double t = k * 0.85 + 0.6;
			for (int strand = 0; strand < 2; strand++) {
				double a = spin + t * 0.9 + strand * Math.PI;
				double r = 0.3 + t * 0.09;
				Vec3 pt = mouth.add(dir.scale(t)).add(side.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r));
				w.sendParticles(rage ? (strand == 0 ? EMBER : CRIMSON) : (strand == 0 ? TEAL : VIOLET), pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
			}
		}
		// sparks, embers and smoke
		for (int i = 0; i < 3; i++) {
			double t = 2 + random.nextDouble() * 9;
			Vec3 pt = mouth.add(dir.scale(t)).add(side.scale((random.nextDouble() - 0.5) * 1.6)).add(up.scale((random.nextDouble() - 0.5) * 1.6));
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, pt.x, pt.y, pt.z, 1, 0.1, 0.1, 0.1, 0.08);
			w.sendParticles(rage ? ParticleTypes.LAVA : ParticleTypes.SOUL, pt.x, pt.y, pt.z, 1, 0.2, 0.2, 0.2, 0.02);
		}
		Vec3 tail = mouth.add(dir.scale(11));
		w.sendParticles(ParticleTypes.LARGE_SMOKE, tail.x, tail.y, tail.z, 2, 0.6, 0.4, 0.6, 0.02);
		if (tickCount % 4 == 0) w.sendParticles(ParticleTypes.FLASH, mouth.x, mouth.y, mouth.z, 1, 0, 0, 0, 0);
		w.sendParticles(rage ? ParticleTypes.FLAME : ParticleTypes.DRAGON_BREATH, mouth.x, mouth.y, mouth.z, 4, 0.25, 0.25, 0.25, 0.03);
	}

	public void breathe(ServerLevel w) {
		breathTicks = 40;
		breathDir = Vec3.ZERO;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 2f, 0.8f);
	}

	public void fireballs(ServerLevel w, LivingEntity target, int count) {
		Vec3 from = getEyePosition().add(getViewVector(1f).scale(3.0));
		for (int i = 0; i < count; i++) {
			WyvernFireballEntity f = new WyvernFireballEntity(ModEntities.WYVERN_FIREBALL, this, w, berserk() ? 6f : 5f);
			f.setPos(from.x, from.y, from.z);
			Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from).normalize().yRot((float) ((i - (count - 1) / 2.0) * 0.22));
			f.shoot(dir.x, dir.y, dir.z, 1.1f, 1f);
			w.addFreshEntity(f);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.6f, 0.5f);
	}

	public void dive(ServerLevel w) {
		diveTicks = 30;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2f, 0.6f);
	}

	/** Spins and lashes everything nearby with its tail. */
	public void tailSwipe(ServerLevel w) {
		swipeAnim = 12;
		for (Entity e : w.getEntities(this, getBoundingBox().inflate(3.5), e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity) && !(e instanceof Villager) && !(e instanceof TownspersonEntity))) {
			e.hurt(damageSources().mobAttack(this), berserk() ? 9f : 7f);
			Vec3 push = e.position().subtract(position()).multiply(1, 0, 1);
			push = push.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : push.normalize();
			e.push(push.x * 1.6, 0.5, push.z * 1.6);
			e.hurtMarked = true;
		}
		w.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 0.8, getZ(), 6, 2, 0.3, 2, 0);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.6f, 0.5f);
	}

	/** Stage two: Berserk. */
	private void goBerserk(ServerLevel w) {
		entityData.set(BERSERK, true);
		roarAnim = 30;
		heal(getMaxHealth() * 0.1f);
		bossBar.setName(Component.literal(getName().getString() + ": BERSERK (stage 2)").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.RED);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.5f, 0.9f);
		w.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 80, 1.5, 1, 1.5, 0.12);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(5, 50, 15));
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("STAGE 2").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
			p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("The wyvern goes Berserk!").withStyle(ChatFormatting.GOLD)));
		}
		org.slf4j.LoggerFactory.getLogger("phantom").info("The Princess Dorathea went Berserk (stage two)");
	}

	@Override
	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean causedByPlayer) {
		super.dropCustomDeathLoot(source, looting, causedByPlayer);
		spawnAtLocation(new ItemStack(ModItems.RAGE_AMULET));
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		breathe(w);
		fireballs(w, target, 3);
		dive(w);
		tailSwipe(w);
		goBerserk(w);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Berserk", berserk());
		nbt.putBoolean("Dazed", dazed());
		nbt.putString("Wearer", wearer);
		nbt.putInt("WearerLook", wearerLook);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Berserk")) entityData.set(BERSERK, true);
		if (nbt.getBoolean("Dazed")) entityData.set(DAZED, true);
		wearer = nbt.getString("Wearer");
		if (nbt.contains("WearerLook")) wearerLook = nbt.getInt("WearerLook");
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
		return SoundEvents.ENDER_DRAGON_AMBIENT;
	}

	@Override
	protected float getSoundVolume() {
		return 0.8f;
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
