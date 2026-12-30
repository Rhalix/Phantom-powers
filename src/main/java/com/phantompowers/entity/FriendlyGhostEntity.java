package com.phantompowers.entity;

import com.phantompowers.ModItems;
import com.phantompowers.ModSounds;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A gentle ghost that floats along beside players and gives a small gift once if you talk to it. */
public class FriendlyGhostEntity extends AbstractGhostEntity {
	private static final String[] LINES = {
			"Oooh, a visitor! Here, take this.",
			"It gets lonely out here... a present for you!",
			"Watch out for the mean ones. Take this, it might help.",
			"I found this floating around. You can have it!",
			"Have you seen my door? Never mind, here's a gift."};

	private boolean gifted;

	public FriendlyGhostEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.FLYING_SPEED, 0.5)
				.add(Attributes.FOLLOW_RANGE, 16.0);
	}

	@Override
	protected boolean alwaysPhases() {
		return false;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(3, new FollowPlayerGoal(this));
		this.goalSelector.addGoal(6, new DriftGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		if (level().isClientSide) return InteractionResult.SUCCESS;
		if (gifted) {
			player.displayClientMessage(Component.literal("Ghost: I already gave you my gift! Be careful out there.").withStyle(ChatFormatting.AQUA), false);
			return InteractionResult.SUCCESS;
		}
		gifted = true;
		player.displayClientMessage(Component.literal("Ghost: " + LINES[getRandom().nextInt(LINES.length)]).withStyle(ChatFormatting.AQUA), false);
		ItemStack[] gifts = {
				new ItemStack(ModItems.ECTOPLASM, 2 + getRandom().nextInt(3)),
				new ItemStack(Items.GOLDEN_APPLE),
				new ItemStack(Items.EMERALD, 2 + getRandom().nextInt(4)),
				new ItemStack(Items.ENDER_PEARL, 1 + getRandom().nextInt(2)),
				new ItemStack(Items.GLOW_BERRIES, 6),
				new ItemStack(Items.EXPERIENCE_BOTTLE, 3)};
		ItemStack gift = gifts[getRandom().nextInt(gifts.length)];
		if (!player.addItem(gift)) player.drop(gift, false);
		if (level() instanceof ServerLevel sw) {
			sw.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(), 5, 0.4, 0.3, 0.4, 0);
		}
		playSound(ModSounds.GHOST_FRIENDLY, 1.0f, 1.3f);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Gifted", gifted);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		gifted = nbt.getBoolean("Gifted");
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.GHOST_FRIENDLY;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHOST_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHOST_DEATH;
	}

	/** Float along a few blocks away from the nearest player. */
	public static class FollowPlayerGoal extends Goal {
		private final AbstractGhostEntity ghost;
		private Player player;

		public FollowPlayerGoal(AbstractGhostEntity ghost) {
			this.ghost = ghost;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			player = ghost.level().getNearestPlayer(ghost, 14);
			return player != null && !player.isSpectator() && ghost.distanceToSqr(player) > 16;
		}

		@Override
		public boolean canContinueToUse() {
			return player != null && player.isAlive() && ghost.distanceToSqr(player) > 9 && ghost.distanceToSqr(player) < 400;
		}

		@Override
		public void tick() {
			Vec3 side = player.getViewVector(1f).cross(new Vec3(0, 1, 0)).normalize().scale(2.0);
			ghost.flyTo(player.position().add(side).add(0, 1.2, 0), 0.6);
		}
	}
}
