package com.phantompowers.entity;

import com.phantompowers.ModEntities;
import com.phantompowers.ModSounds;
import com.phantompowers.PhantomMod;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The Crate King: a ghost obsessed with boxes, wearing a big cardboard box for a head.
 * Stage one he hurls crates at you. At half health he pulls out Pandora's Box and turns evil:
 * dark beams, a whirling crate storm, and ghosts pouring out of the box.
 * Other tricks: Crate Rain from the sky, the Big Box Slam shockwave, boxing you in,
 * and (when evil) Pandora's Vortex that drags everyone in before it explodes.
 */
public class CrateKingEntity extends AbstractGhostEntity implements Enemy {
	private static final EntityDataAccessor<Boolean> EVIL = SynchedEntityData.defineId(CrateKingEntity.class, EntityDataSerializers.BOOLEAN);
	private static final DustParticleOptions DARK = new DustParticleOptions(new Vector3f(0.55f, 0.1f, 0.85f), 1.6f);

	private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("The Box Ghost").withStyle(ChatFormatting.GOLD),
			BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
	private int throwCooldown = 40;
	private int volleyCooldown = 160;
	private int beamCooldown = 60;
	private int stormCooldown = 140;
	private int summonCooldown = 200;
	private int boxOpen;
	private int rainCooldown = 120;
	private int slamCooldown = 180;
	private int prisonCooldown = 220;
	private int vortexCooldown = 200;

	public CrateKingEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 150;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 300.0)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FLYING_SPEED, 0.5)
				.add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(EVIL, false);
	}

	public boolean isEvil() {
		return entityData.get(EVIL);
	}

	/** 0..1 how far the lid of Pandora's Box is open (client animation). */
	public float lidOpen() {
		return isEvil() ? 0.35f + 0.65f * Math.min(1f, boxOpen / 10f) : 0f;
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
		if (boxOpen > 0) boxOpen--;
		if (level().isClientSide && isEvil() && tickCount % 2 == 0) {
			level().addParticle(ParticleTypes.WITCH, getX() + (random.nextDouble() - 0.5) * 2, getY() + 2.5, getZ() + (random.nextDouble() - 0.5) * 2, 0, 0.05, 0);
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossBar.setProgress(getHealth() / getMaxHealth());
		if (!(level() instanceof ServerLevel w)) return;
		if (!isEvil() && getHealth() <= getMaxHealth() * 0.5f) unbox(w);
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;

		if (--rainCooldown <= 0) {
			rainCooldown = isEvil() ? 120 : 170;
			crateRain(w, target);
		}
		if (--slamCooldown <= 0 && distanceToSqr(target) < 20 * 20) {
			slamCooldown = isEvil() ? 150 : 210;
			boxSlam(w, target);
		}
		if (isEvil() && --prisonCooldown <= 0 && distanceToSqr(target) < 20 * 20) {
			prisonCooldown = 280;
			boxIn(w, target);
		}
		if (isEvil() && --vortexCooldown <= 0) {
			vortexCooldown = 260;
			vortex(w);
		}

		if (!isEvil()) {
			if (--throwCooldown <= 0) {
				throwCooldown = 35;
				throwCrate(w, target, 0f, 5f);
			}
			if (--volleyCooldown <= 0) {
				volleyCooldown = 180;
				for (int i = -2; i <= 2; i++) throwCrate(w, target, i * 9f, 5f);
				w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOST_HOSTILE, SoundSource.HOSTILE, 2.0f, 1.4f);
			}
		} else {
			if (--throwCooldown <= 0) {
				throwCooldown = 25;
				throwCrate(w, target, 0f, 7f);
			}
			if (--beamCooldown <= 0) {
				beamCooldown = 45;
				darkBeam(w, target);
			}
			if (--stormCooldown <= 0) {
				stormCooldown = 160;
				crateStorm(w);
			}
			if (--summonCooldown <= 0) {
				summonCooldown = 260;
				boxOpen = 20;
				for (int i = 0; i < 2; i++) {
					HostileGhostEntity g = ModEntities.HOSTILE_GHOST.create(w);
					if (g == null) continue;
					g.moveTo(getX(), getY() + 2, getZ(), random.nextFloat() * 360f, 0);
					g.setTarget(target);
					w.addFreshEntity(g);
				}
				w.sendParticles(DARK, getX(), getY() + 2, getZ(), 40, 0.6, 0.6, 0.6, 0.05);
				w.playSound(null, getX(), getY(), getZ(), ModSounds.JAILER_ROAR, SoundSource.HOSTILE, 2.5f, 1.3f);
			}
		}
	}

	private void throwCrate(ServerLevel w, LivingEntity target, float yawOffset, float damage) {
		CrateProjectileEntity crate = new CrateProjectileEntity(ModEntities.CRATE_PROJECTILE, this, w, damage);
		crate.setPos(getX(), getY() + getBbHeight() * 0.55, getZ());
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(crate.position());
		Vec3 dir = to.yRot(yawOffset * 0.0174533f);
		crate.shoot(dir.x, dir.y + to.length() * 0.04, dir.z, isEvil() ? 1.5f : 1.2f, 2.0f);
		w.addFreshEntity(crate);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.WITCH_THROW, SoundSource.HOSTILE, 1.5f, 0.6f);
	}

	private void darkBeam(ServerLevel w, LivingEntity target) {
		Vec3 from = position().add(0, getBbHeight() * 0.55, 0);
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);
		boxOpen = 10;
		if (hasLineOfSight(target)) target.hurt(damageSources().indirectMagic(this, this), 7f);
		BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) to.x, (float) to.y, (float) to.z, 0x9933FF);
		for (ServerPlayer viewer : PlayerLookup.around(w, from, 96)) {
			if (ServerPlayNetworking.canSend(viewer, BeamPayload.ID)) ServerPlayNetworking.send(viewer, beam);
		}
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.5f, 0.6f);
	}

	/** A ring of crates bursts out in every direction. */
	private void crateStorm(ServerLevel w) {
		boxOpen = 15;
		for (int i = 0; i < 10; i++) {
			double a = i * Math.PI * 2 / 10;
			CrateProjectileEntity crate = new CrateProjectileEntity(ModEntities.CRATE_PROJECTILE, this, w, 6f);
			crate.setPos(getX(), getY() + getBbHeight() * 0.5, getZ());
			crate.shoot(Math.cos(a), 0.1, Math.sin(a), 1.0f, 0f);
			w.addFreshEntity(crate);
		}
		w.sendParticles(DARK, getX(), getY() + 2, getZ(), 60, 1.0, 0.8, 1.0, 0.05);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2.0f, 0.5f);
	}

	/** Crates rain down out of the sky around the target. */
	public void crateRain(ServerLevel w, LivingEntity target) {
		Vec3 spot = BossMoves.ground(w, target.position());
		BossMoves.warn(w, spot, 4.0, 18, isEvil() ? 0x9933FF : 0xFFAA33);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.GHOST_HOSTILE, SoundSource.HOSTILE, 2.0f, 0.7f);
		int count = isEvil() ? 12 : 8;
		for (int i = 0; i < count; i++) {
			final int k = i;
			BossMoves.later(10 + i * 2, () -> {
				if (!isAlive()) return;
				double a = random.nextDouble() * Math.PI * 2, r = k == 0 ? 0 : random.nextDouble() * 4;
				CrateProjectileEntity crate = new CrateProjectileEntity(ModEntities.CRATE_PROJECTILE, this, w, isEvil() ? 7f : 5f);
				crate.setPos(spot.x + Math.cos(a) * r, spot.y + 14, spot.z + Math.sin(a) * r);
				crate.shoot(0, -1, 0, 1.2f, 0f);
				w.addFreshEntity(crate);
			});
		}
	}

	/** Jumps up and lands like a ton of bricks: a shockwave rolls out. */
	public void boxSlam(ServerLevel w, LivingEntity target) {
		Vec3 spot = BossMoves.ground(w, position().add(target.position().subtract(position()).scale(0.5)));
		int color = isEvil() ? 0x9933FF : 0xFFAA33;
		BossMoves.warn(w, spot, 2.5, 16, color);
		push(0, 1.2, 0);
		hurtMarked = true;
		BossMoves.later(16, () -> {
			if (!isAlive()) return;
			moveTo(spot.x, spot.y + 0.1, spot.z, getYRot(), 0);
			BossMoves.groundWave(w, this, spot, isEvil() ? 11 : 8, isEvil() ? 10f : 7f, color);
			w.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()),
					spot.x, spot.y + 0.5, spot.z, 60, 2, 0.4, 2, 0.2);
		});
	}

	/** Boxes the target in with wooden crate walls. */
	public void boxIn(ServerLevel w, LivingEntity target) {
		boxOpen = 12;
		if (BossMoves.cage(w, target, net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS, 70) > 0 && target instanceof ServerPlayer p) {
			p.displayClientMessage(Component.literal("The Box Ghost: \"You're BOXED IN!\"").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
		}
	}

	/** Pandora's Vortex: pulls everyone toward the box, then blows them away. */
	public void vortex(ServerLevel w) {
		boxOpen = 40;
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 2.0f, 0.7f);
		for (int t = 0; t < 40; t += 2) {
			final int tt = t;
			BossMoves.later(Math.max(1, t), () -> {
				if (!isAlive()) return;
				Vec3 c = position().add(0, 2, 0);
				for (int i = 0; i < 16; i++) {
					double a = i * Math.PI * 2 / 16 + tt * 0.3;
					double r = 8 - (tt % 8);
					w.sendParticles(DARK, c.x + Math.cos(a) * r, c.y - 1 + (i % 4) * 0.5, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
				}
				for (Entity e : w.getEntities(this, getBoundingBox().inflate(14), e -> e instanceof LivingEntity && !(e instanceof AbstractGhostEntity))) {
					Vec3 pull = c.subtract(e.position()).normalize().scale(0.16);
					e.push(pull.x, pull.y * 0.5, pull.z);
					e.hurtMarked = true;
				}
			});
		}
		BossMoves.later(42, () -> {
			if (!isAlive()) return;
			Vec3 spot = BossMoves.ground(w, position());
			BossMoves.groundWave(w, this, spot, 9, 10f, 0x9933FF);
			w.sendParticles(DARK, getX(), getY() + 2, getZ(), 120, 1.5, 1.5, 1.5, 0.2);
		});
	}

	/** Used by the CI test: try every move once. */
	public void testMoves(ServerLevel w, LivingEntity target) {
		crateRain(w, target);
		boxSlam(w, target);
		boxIn(w, target);
		vortex(w);
	}

	/** Stage two: he pulls out Pandora's Box and turns evil. */
	private void unbox(ServerLevel w) {
		org.slf4j.LoggerFactory.getLogger("phantom").info("The Box Ghost opened Pandora's Box (stage two)");
		entityData.set(EVIL, true);
		boxOpen = 30;
		heal(getMaxHealth() * 0.1f);
		bossBar.setName(Component.literal("The Box Ghost, Unboxed").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
		bossBar.setColor(BossEvent.BossBarColor.PURPLE);
		addMod(Attributes.ATTACK_DAMAGE, "evil_damage", 5.0);
		addMod(Attributes.FLYING_SPEED, "evil_speed", 0.2);
		addMod(Attributes.ARMOR, "evil_armor", 4.0);
		w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 2, getZ(), 1, 0, 0, 0, 0);
		w.sendParticles(DARK, getX(), getY() + 2, getZ(), 150, 1.5, 1.5, 1.5, 0.1);
		w.playSound(null, getX(), getY(), getZ(), ModSounds.JAILER_ROAR, SoundSource.HOSTILE, 4.0f, 0.7f);
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 2.0f, 0.6f);
		for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(this) < 80 * 80)) {
			p.displayClientMessage(Component.literal("The Box Ghost opened Pandora's Box... he's not playing anymore!").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
		}
	}

	private void addMod(net.minecraft.world.entity.ai.attributes.Attribute attr, String id, double v) {
		if (attr == null) return;
		AttributeInstance inst = getAttribute(attr);
		if (inst == null || com.phantompowers.compat.Mods.get(inst, PhantomMod.id(id)) != null) return;
		inst.addPermanentModifier(com.phantompowers.compat.Mods.make(PhantomMod.id(id), v, AttributeModifier.Operation.ADDITION));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Evil", isEvil());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getBoolean("Evil")) {
			entityData.set(EVIL, true);
			bossBar.setName(Component.literal("The Box Ghost, Unboxed").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
			bossBar.setColor(BossEvent.BossBarColor.PURPLE);
		}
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
		return isEvil() ? ModSounds.JAILER_ROAR : ModSounds.GHOST_HOSTILE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.WOOD_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}
}
