package com.phantompowers.entity;

import com.phantompowers.ModItems;
import com.phantompowers.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * The ghost that haunts a Ghost Zone room. Each room theme has its own ghost with its own look,
 * temper and trick. Variant numbers match the room themes in RoomBuilder.
 */
public class RoomGhostEntity extends AbstractGhostEntity {
	public static final String[] NAMES = {"Librarian Specter", "Frost Wraith", "Cinder Spirit", "Bloom Sprite",
			"Miser Ghost", "Shackled Soul", "Gearwork Ghost", "Box Hoarder", "Cloud Wisp", "Drowned Phantom", "Spirit Monk"};
	/** Which variants are hostile. The rest are friendly. */
	public static final boolean[] HOSTILE = {false, true, true, false, true, true, true, true, false, false, false};
	private static final String[] GREETINGS = {
			"Shhh! ...Oh, a reader. Take this, and keep your voice down.",
			"", "", "The garden is happy you came! Have something sweet.", "", "", "", "",
			"Floaty floaty... here, you'll need this up here!",
			"Blub... you can breathe again with this.",
			"Peace, traveler. May fortune walk beside you."};

	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(RoomGhostEntity.class, EntityDataSerializers.INT);
	private boolean gifted;

	public RoomGhostEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 24.0)
				.add(Attributes.MOVEMENT_SPEED, 0.28)
				.add(Attributes.FLYING_SPEED, 0.55)
				.add(Attributes.ATTACK_DAMAGE, 5.0)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(VARIANT, 0);
	}

	public int getVariant() {
		return Math.floorMod(entityData.get(VARIANT), NAMES.length);
	}

	public void setVariant(int v) {
		entityData.set(VARIANT, Math.floorMod(v, NAMES.length));
	}

	public boolean isHostile() {
		return HOSTILE[getVariant()];
	}

	@Override
	protected Component getTypeName() {
		return Component.literal(NAMES[getVariant()]);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new HostileGhostEntity.ChargeGoal(this) {
			@Override
			public boolean canUse() {
				return isHostile() && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new FriendlyGhostEntity.FollowPlayerGoal(this) {
			@Override
			public boolean canUse() {
				return !isHostile() && super.canUse();
			}
		});
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, p -> isHostile()));
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (!hit || !(target instanceof LivingEntity le)) return hit;
		switch (getVariant()) {
			case 1 -> { le.setTicksFrozen(Math.min(le.getTicksRequiredToFreeze() + 60, le.getTicksFrozen() + 80)); le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this); }
			case 2 -> le.setSecondsOnFire(4);
			case 4 -> { if (le instanceof Player p && p.experienceLevel > 0) p.giveExperiencePoints(-8); }
			case 5 -> le.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
			case 6 -> le.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 1), this);
			case 7 -> { le.push(0, 0.6, 0); le.hurtMarked = true; }
			default -> { }
		}
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if (level() instanceof ServerLevel w && tickCount % 100 == 0 && getVariant() == 3) {
			// The Bloom Sprite heals players near it
			for (Player p : w.getPlayers(p -> p.distanceToSqr(this) < 64)) {
				p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0), this);
			}
			w.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 10, 1.5, 0.5, 1.5, 0);
		}
		if (level().isClientSide && tickCount % 4 == 0) {
			switch (getVariant()) {
				case 1 -> level().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY() + 1, getZ(), 0, -0.02, 0);
				case 2 -> level().addParticle(ParticleTypes.SMALL_FLAME, getX(), getY() + 1.6, getZ(), 0, 0.02, 0);
				case 9 -> level().addParticle(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.2, getZ(), 0, 0.03, 0);
				case 10 -> level().addParticle(ParticleTypes.END_ROD, getX(), getY() + 2.1, getZ(), 0, 0.01, 0);
				default -> { }
			}
		}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (isHostile() || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		if (level().isClientSide) return InteractionResult.SUCCESS;
		if (gifted) {
			player.displayClientMessage(Component.literal(NAMES[getVariant()] + ": I've nothing more to give... but thank you for visiting.").withStyle(ChatFormatting.AQUA), false);
			return InteractionResult.SUCCESS;
		}
		gifted = true;
		player.displayClientMessage(Component.literal(NAMES[getVariant()] + ": " + GREETINGS[getVariant()]).withStyle(ChatFormatting.AQUA), false);
		ItemStack gift = switch (getVariant()) {
			case 0 -> new ItemStack(Items.EXPERIENCE_BOTTLE, 5);
			case 3 -> new ItemStack(Items.GOLDEN_CARROT, 6);
			case 8 -> new ItemStack(Items.FEATHER, 8);
			case 9 -> new ItemStack(Items.HEART_OF_THE_SEA);
			case 10 -> new ItemStack(Items.AMETHYST_SHARD, 6);
			default -> new ItemStack(ModItems.ECTOPLASM, 3);
		};
		if (getVariant() == 8) player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 1200, 0));
		if (getVariant() == 9) player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 2400, 0));
		if (getVariant() == 10) player.addEffect(new MobEffectInstance(MobEffects.LUCK, 6000, 0));
		if (!player.addItem(gift)) player.drop(gift, false);
		if (level() instanceof ServerLevel sw) sw.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(), 5, 0.4, 0.3, 0.4, 0);
		playSound(ModSounds.GHOST_FRIENDLY, 1.0f, 1.3f);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putInt("Variant", getVariant());
		nbt.putBoolean("Gifted", gifted);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		setVariant(nbt.getInt("Variant"));
		gifted = nbt.getBoolean("Gifted");
	}

	@Override
	protected void dropFromLootTable(DamageSource source, boolean causedByPlayer) {
		super.dropFromLootTable(source, causedByPlayer);
		if (random.nextFloat() < 0.3f) {
			spawnAtLocation(new ItemStack(isHostile() ? ModItems.ESSENCES[0] : ModItems.ESSENCES[1]));
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isHostile() ? ModSounds.GHOST_HOSTILE : ModSounds.GHOST_FRIENDLY;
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
