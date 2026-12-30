package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModSounds;
import com.phantompowers.PhantomMod;
import org.joml.Vector3f;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Wishkeeper: an ancient genie ghost (flowing black hair, jeweled headband, sky-blue silks and a curling smoke tail) who grants
 * wishes... the wrong way. Say you want to fly and she'll throw you into the sky. Want to be strong? Enjoy being slow.
 * She fires homing wish orbs, vanishes in smoke, and below half health calls up a Wish Storm
 * and grants herself one last wish.
 */
public class WishkeeperEntity extends AbstractGhostEntity implements Enemy {
	private static final EntityDataAccessor<Boolean> STORM = SynchedEntityData.defineId(WishkeeperEntity.class, EntityDataSerializers.BOOLEAN);
	private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1f, 0.82f, 0.25f), 1.4f);
	private static final DustParticleOptions TEAL = new DustParticleOptions(new Vector3f(0.25f, 0.95f, 0.85f), 1.6f);

	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Desiree").withStyle(ChatFormatting.GOLD),
			BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
	private int wishCooldown = 60;
	private int orbCooldown = 40;
	private int blinkCooldown = 140;
	private int sandCooldown = 160;
	private int stormCooldown = 120;
	private int cast;
	private boolean selfWish;

	public WishkeeperEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 150;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 260.0)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FLYING_SPEED, 0.55)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(STORM, false);
	}

	public boolean isStorm() {
		return entityData.get(STORM);
	}

	/** 0..1, how hard she's casting right now (client animation). */
	public float casting() {
		return Math.min(1f, cast / 10f);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new HostileGhostEntity.ChargeGoal(this));
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	public void tick() {
		super.tick();
		if (cast > 0) cast--;
		if (level().isClientSide) {
			// Smoke trail where her tail fades away, and glittering gold
			level().addParticle(ParticleTypes.SMOKE, getX() + (random.nextDouble() - 0.5) * 0.6, getY() + 0.3,
					getZ() + (random.nextDouble() - 0.5) * 0.6, 0, -0.02, 0);
			if (random.nextInt(3) == 0) {
				level().addParticle(isStorm() ? ParticleTypes.ENCHANT : ParticleTypes.WAX_OFF, getX() + (random.nextDouble() - 0.5) * 1.5,
						getY() + 1 + random.nextDouble() * 2, getZ() + (random.nextDouble() - 0.5) * 1.5, 0, 0.05, 0);
			}
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (!isStorm() && getHealth() <= getMaxHealth() * 0.5f) wishStorm(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		float pace = isStorm() ? 0.65f : 1f;

		if (--wishCooldown <= 0) {
			wishCooldown = (int) (130 * pace);
			twistedWish(w, target);
		}
		if (--orbCooldown <= 0 && distanceToSqr(target) < 32 * 32) {
			orbCooldown = (int) (70 * pace);
			wishOrbs(w, target);
		}
		if (--blinkCooldown <= 0 && (distanceToSqr(target) > 16 * 16 || random.nextInt(3) == 0)) {
			blinkCooldown = (int) (170 * pace);
			BossMoves.blinkBehind(w, this, target, 3.0);
			w.sendParticles(TEAL, getX(), getY() + 1.5, getZ(), 40, 0.6, 1, 0.6, 0.02);
		}
		if (--sandCooldown <= 0 && distanceToSqr(target) < 20 * 20) {
			sandCooldown = (int) (200 * pace);
			sandCyclone(w, target);
		}
		if (isStorm() && --stormCooldown <= 0) {
			stormCooldown = 180;
			summonPhantoms(w, target);
		}
		if (isStorm() && !selfWish && getHealth() <= getMaxHealth() * 0.25f) {
			selfWish = true;
			heal(getMaxHealth() * 0.2f);
			say(w, "\"I wish... to be WHOLE again!\"");
			w.sendParticles(GOLD, getX(), getY() + 2, getZ(), 120, 1.2, 1.5, 1.2, 0.1);
			w.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0f, 1.4f);
		}
	}

	private void say(ServerLevel w, String line) {
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
			p.displayClientMessage(Component.literal("Desiree: ").withStyle(ChatFormatting.GOLD).append(Component.literal(line).withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC)), false);
		}
	}

	/** She "grants" a wish to the target, twisted into a curse. */
	public void twistedWish(ServerLevel w, LivingEntity target) {
		cast = 20;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_WOLOLO, SoundSource.HOSTILE, 2.0f, 1.3f);
		Vec3 from = position().add(0, getBbHeight() * 0.7, 0), to = target.position().add(0, target.getBbHeight() / 2, 0);
		for (double t = 0; t < 1; t += 0.05) {
			Vec3 p = from.lerp(to, t);
			w.sendParticles(GOLD, p.x, p.y + Math.sin(t * Math.PI) * 1.5, p.z, 1, 0, 0, 0, 0);
		}
		switch (random.nextInt(5)) {
			case 0 -> {
				say(w, "\"You wish you could fly? Granted!\"");
				target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 70, 2), this);
			}
			case 1 -> {
				say(w, "\"You wish to be strong? Then carry THIS weight!\"");
				target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3), this);
				target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1), this);
			}
			case 2 -> {
				say(w, "\"You wish for riches? Take them ALL!\"");
				Vec3 c = target.position();
				for (int i = 0; i < 6; i++) {
					final int k = i;
					BossMoves.later(6 + i * 5, () -> {
						if (!isAlive()) return;
						Vec3 at = c.add(random.nextGaussian() * 2.5, 0.2, random.nextGaussian() * 2.5);
						w.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM,
								new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET)), at.x, at.y + 2, at.z, 20, 0.5, 0.5, 0.5, 0.15);
						w.explode(this, at.x, at.y, at.z, 1.6f + k * 0.1f, Level.ExplosionInteraction.NONE);
					});
				}
			}
			case 3 -> {
				say(w, "\"You wish to disappear? Now you can't see a thing!\"");
				target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0), this);
				target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0), this);
			}
			default -> {
				say(w, "\"You wish to be safe? Then stay in your golden cage!\"");
				BossMoves.cage(w, target, Blocks.GOLD_BLOCK, isStorm() ? 90 : 60);
			}
		}
	}

	/** Homing golden orbs that lift you into the air. */
	public void wishOrbs(ServerLevel w, LivingEntity target) {
		cast = 12;
		int n = isStorm() ? 3 : 2;
		for (int i = 0; i < n; i++) {
			ShulkerBullet orb = new ShulkerBullet(w, this, target, Direction.Axis.values()[i % 3]);
			orb.setPos(getX() + (i - (n - 1) / 2.0) * 1.2, getY() + getBbHeight() * 0.75, getZ());
			w.addFreshEntity(orb);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.SHULKER_SHOOT, SoundSource.HOSTILE, 2.0f, 0.8f);
	}

	/** A spinning cyclone of golden sand: blinds and blasts everyone around. */
	public void sandCyclone(ServerLevel w, LivingEntity target) {
		cast = 20;
		Vec3 c = BossMoves.ground(w, position());
		BossMoves.warn(w, c, 4.0, 14, 0xFFCC44);
		for (int t = 0; t < 30; t += 2) {
			final int tt = t;
			BossMoves.later(Math.max(1, t), () -> {
				if (!isAlive()) return;
				for (int i = 0; i < 20; i++) {
					double a = i * Math.PI * 2 / 20 + tt * 0.4;
					double r = 1 + tt * 0.25;
					w.sendParticles(GOLD, getX() + Math.cos(a) * r, getY() + (i % 6) * 0.6, getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
				}
				w.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
						getX(), getY() + 2, getZ(), 15, 3, 2, 3, 0);
			});
		}
		BossMoves.later(16, () -> {
			if (!isAlive()) return;
			BossMoves.groundWave(w, this, BossMoves.ground(w, position()), isStorm() ? 11 : 8, isStorm() ? 10f : 7f, 0xFFCC44);
			for (Entity e : w.getEntities(this, getBoundingBox().inflate(9), e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
				((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0), this);
			}
		});
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 2.0f, 0.6f);
	}

	/** Wish Storm: smoky copies of herself appear to help. */
	public void summonPhantoms(ServerLevel w, LivingEntity target) {
		cast = 20;
		for (int i = 0; i < 2; i++) {
			HostileGhostEntity g = ModEntities.HOSTILE_GHOST.create(w);
			if (g == null) continue;
			g.moveTo(getX() + random.nextInt(7) - 3, getY() + 1, getZ() + random.nextInt(7) - 3, 0, 0);
			g.setCustomName(Component.literal("Wish Phantom"));
			g.setTarget(target);
			w.addFreshEntity(g);
			w.sendParticles(TEAL, g.getX(), g.getY() + 1, g.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 2.0f, 0.7f);
	}

	private void wishStorm(ServerLevel w) {
		entityData.set(STORM, true);
		heal(getMaxHealth() * 0.1f);
		bossBar.setName(Component.literal("Desiree: WISH STORM").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.PURPLE);
		AttributeInstance speed = getAttribute(Attributes.FLYING_SPEED);
		if (speed != null && com.phantompowers.compat.Mods.get(speed, PhantomMod.id("wish_storm")) == null) {
			speed.addPermanentModifier(com.phantompowers.compat.Mods.make(PhantomMod.id("wish_storm"), 0.2, AttributeModifier.Operation.ADDITION));
		}
		w.sendParticles(GOLD, getX(), getY() + 2, getZ(), 200, 2, 2, 2, 0.2);
		w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 2, getZ(), 1, 0, 0, 0, 0);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2.5f, 1.5f);
		org.slf4j.LoggerFactory.getLogger("phantom").info("Desiree called up a Wish Storm (stage two)");
		say(w, "\"Enough! I wish for a STORM!\"");
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		for (int i = 0; i < 5; i++) twistedWish(w, target);
		wishOrbs(w, target);
		sandCyclone(w, target);
		summonPhantoms(w, target);
		wishStorm(w);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Storm", isStorm());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Storm")) entityData.set(STORM, true);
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
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel w) say(w, "\"No... my wishes... all used up...\"");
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
		return SoundEvents.EVOKER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 1.35f;
	}
}
