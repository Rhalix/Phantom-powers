package com.phantompowers.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * An Amity Park local: the story's characters (your friend Lena, Mr. Pemberton the teacher, Paige and the kids at the
 * dance) and anyone else around town. Each has their own look. They run away from big ghosts and can dance.
 */
public class TownspersonEntity extends PathfinderMob {
	public static final int LENA = 0, PEMBERTON = 1, PAIGE = 2, MARCUS = 3, TIFFANY = 4, LEON = 5, JASMINE = 6, OWEN = 7;
	/** Everyday townsfolk (variants 8 to 15): the people out shopping, eating and walking around Amity Park. */
	public static final int CITIZEN = 8, CITIZENS = 8;
	public static final String[] SKINS = {"lena", "pemberton", "paige", "marcus", "tiffany", "leon", "jasmine", "owen",
			"citizen_0", "citizen_1", "citizen_2", "citizen_3", "citizen_4", "citizen_5", "citizen_6", "citizen_7"};
	public static final String[] NAMES = {"Sam", "Mr. Lancer", "Princess Dorathea", "Marcus", "Tiffany", "Leon", "Jasmine", "Owen",
			"Townsperson", "Townsperson", "Townsperson", "Townsperson", "Townsperson", "Townsperson", "Townsperson", "Townsperson"};
	/** What a townsperson out in town is up to (story characters do nothing on their own). */
	public static final int IDLE = 0, WALKING = 1, SHOPPING = 2, EATING = 3;
	private int activity = IDLE, timer, nextBite = 40, stuck;
	private net.minecraft.core.BlockPos spot;
	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(TownspersonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DANCING = SynchedEntityData.defineId(TownspersonEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> FORMAL_OUTFIT = SynchedEntityData.defineId(TownspersonEntity.class, EntityDataSerializers.BOOLEAN);

	public TownspersonEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.5);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(VARIANT, 0);
		this.entityData.define(DANCING, false);
		this.entityData.define(FORMAL_OUTFIT, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, RageWyvernEntity.class, 14f, 0.6, 0.8));
		this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, ChefGhoulashEntity.class, 10f, 0.6, 0.8));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.45) {
			@Override
			public boolean canUse() {
				return activity == IDLE && super.canUse();
			}
		});
		// shoppers browse the shelves near where they are
		this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.RandomStrollGoal(this, 0.35, 50) {
			@Override
			public boolean canUse() {
				return activity == SHOPPING && !isPassenger() && super.canUse();
			}
		});
		this.goalSelector.addGoal(5, new Stroll());
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	public int variant() {
		return Math.floorMod(entityData.get(VARIANT), SKINS.length);
	}

	public void setVariant(int v) {
		entityData.set(VARIANT, Math.floorMod(v, SKINS.length));
	}

	public boolean isFemale() {
		int v = variant();
		return v == LENA || v == PAIGE || v == TIFFANY || v == JASMINE || (v >= CITIZEN && v % 2 == 1);
	}

	public boolean dancing() {
		return entityData.get(DANCING);
	}

	public void setDancing(boolean d) {
		entityData.set(DANCING, d);
		com.phantompowers.DanceWardrobeState.mark(this, d);
	}

	/** Dressed up for the dance (Sam and Paulina get their dance outfits). */
	public boolean isFormalOutfit() {
		return entityData.get(FORMAL_OUTFIT);
	}

	public void setFormalOutfit(boolean formal) {
		entityData.set(FORMAL_OUTFIT, formal);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @javax.annotation.Nullable SpawnGroupData data, @javax.annotation.Nullable net.minecraft.nbt.CompoundTag tag) {
		int pick = random.nextInt(CITIZENS + 2);
		setVariant(pick == CITIZENS ? MARCUS : pick == CITIZENS + 1 ? JASMINE : CITIZEN + pick);
		return super.finalizeSpawn(world, difficulty, reason, data, null);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putInt("Variant", variant());
		nbt.putBoolean("Dancing", dancing());
		nbt.putBoolean("FormalDanceOutfit", isFormalOutfit());
		if (activity != IDLE) {
			nbt.putInt("Activity", activity);
			nbt.putInt("ActivityTimer", timer);
			if (spot != null) nbt.putLong("ActivitySpot", spot.asLong());
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		setVariant(nbt.getInt("Variant"));
		setDancing(nbt.getBoolean("Dancing"));
		setFormalOutfit(nbt.getBoolean("FormalDanceOutfit") | dancing());
		if (nbt.contains("Activity")) {
			activity = nbt.getInt("Activity");
			timer = nbt.getInt("ActivityTimer");
			spot = nbt.contains("ActivitySpot") ? net.minecraft.core.BlockPos.of(nbt.getLong("ActivitySpot")) : blockPosition();
			if (activity == SHOPPING) restrictTo(spot, 5);
		}
	}

	public int activity() {
		return activity;
	}

	private static final String[] FOOD = {"cooked_beef", "bread", "baked_potato", "cooked_chicken", "cookie", "apple", "pumpkin_pie", "melon_slice", "cooked_salmon", "mushroom_stew"};
	private static final String[] GOODS = {"bread", "apple", "carrot", "potato", "cookie", "book", "sugar", "milk_bucket", "melon_slice", "paper", "glow_berries", "honey_bottle"};

	private static net.minecraft.world.item.ItemStack item(String name) {
		return new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(name)));
	}

	/** Send this townsperson off to do something: walk around town, shop near {@code at}, or eat at the seat at {@code at}. */
	public void startActivity(int what, net.minecraft.core.BlockPos at) {
		activity = what;
		spot = at;
		stuck = 0;
		timer = switch (what) {
			case EATING -> 1200 + random.nextInt(2400);
			case SHOPPING -> 900 + random.nextInt(1800);
			default -> 0;
		};
		if (what == SHOPPING) restrictTo(at, 5);
		else clearRestriction();
		setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, switch (what) {
			case EATING -> item(FOOD[random.nextInt(FOOD.length)]);
			case SHOPPING -> item(GOODS[random.nextInt(GOODS.length)]);
			default -> net.minecraft.world.item.ItemStack.EMPTY;
		});
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide || activity == IDLE || !(level() instanceof net.minecraft.server.level.ServerLevel sw)) return;
		if (com.phantompowers.GhostFlags.HOSTS.contains(getUUID())) return;   // someone is overshadowing them
		if (timer > 0 && --timer == 0) {
			// done here: back out onto the street
			stopRiding();
			startActivity(WALKING, blockPosition());
			return;
		}
		if (activity == EATING) {
			if (!isPassenger()) {
				if (spot == null) { startActivity(WALKING, blockPosition()); return; }
				if (distanceToSqr(spot.getCenter()) < 2.6) {
					if (!com.phantompowers.FurnitureBlock.sit(sw, spot, this)) startActivity(WALKING, blockPosition());
				} else if (getNavigation().isDone()) {
					getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.4);
					if (++stuck > 12) startActivity(WALKING, blockPosition());
				}
				return;
			}
			if (--nextBite <= 0) {
				nextBite = 50 + random.nextInt(90);
				net.minecraft.world.item.ItemStack food = getMainHandItem();
				if (food.isEmpty()) return;
				swing(net.minecraft.world.InteractionHand.MAIN_HAND);
				playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT, 0.4f, 0.9f + random.nextFloat() * 0.2f);
				net.minecraft.world.phys.Vec3 mouth = getEyePosition().add(getLookAngle().scale(0.3)).add(0, -0.15, 0);
				sw.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, food),
						mouth.x, mouth.y, mouth.z, 5, 0.08, 0.05, 0.08, 0.04);
			}
		} else if (activity == SHOPPING) {
			if (random.nextInt(160) == 0) swing(net.minecraft.world.InteractionHand.MAIN_HAND);   // taking something off the shelf
		}
	}

	/** Walkers stroll along the pavements and paths from one spot to another, stopping now and then. */
	private final class Stroll extends net.minecraft.world.entity.ai.goal.Goal {
		Stroll() {
			setFlags(java.util.EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (activity != WALKING || isPassenger() || random.nextInt(30) != 0) return false;
			net.minecraft.core.BlockPos to = pickPath();
			if (to == null) return false;
			return getNavigation().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.4);
		}

		@Override
		public boolean canContinueToUse() {
			return activity == WALKING && !isPassenger() && !getNavigation().isDone();
		}

		@Override
		public void stop() {
			getNavigation().stop();
		}

		private net.minecraft.core.BlockPos pickPath() {
			Level w = level();
			for (int i = 0; i < 16; i++) {
				int dx = random.nextInt(41) - 20, dz = random.nextInt(41) - 20;
				if (dx * dx + dz * dz < 36) continue;
				for (int dy : new int[]{0, 1, -1}) {
					net.minecraft.core.BlockPos q = blockPosition().offset(dx, dy, dz);
					if (!w.hasChunkAt(q)) break;
					net.minecraft.world.level.block.state.BlockState floor = w.getBlockState(q.below());
					if ((floor.is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) || floor.is(net.minecraft.world.level.block.Blocks.GRAVEL))
							&& w.getBlockState(q).getCollisionShape(w, q).isEmpty() && w.getBlockState(q.above()).isAir()) return q;
				}
			}
			return null;
		}
	}
}
