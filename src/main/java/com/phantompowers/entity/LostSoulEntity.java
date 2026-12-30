package com.phantompowers.entity;

import com.phantompowers.ModItems;
import com.phantompowers.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A harmless wandering ghost in old-fashioned clothes, carrying a little ghost lantern. Talk to it! */
public class LostSoulEntity extends WalkerGhostEntity {
	private static final String[] LINES = {
			"Have you seen my house? It was right here... a hundred years ago.",
			"The yetis in the frozen lands are gentle, mostly. Bring them fish.",
			"Mind the Ghouls in the shadow woods. They don't like the living.",
			"The knights in the crystal spires still think the war is on.",
			"Don't stare into the floating doors too long, friend.",
			"I keep my lantern lit so I don't forget my way home.",
			"Somewhere out there, a ghost feeds on sadness. Stay cheerful!",
			"Ectoplasm? Here, I won't be needing it."};
	private boolean gave;

	public LostSoulEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.xpReward = 2;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.MOVEMENT_SPEED, 0.22);
	}

	@Override
	protected void registerGoals() {
		addIdleGoals();
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (level().isClientSide) return InteractionResult.SUCCESS;
		int i = random.nextInt(LINES.length);
		player.displayClientMessage(Component.literal("Lost Soul: \"" + LINES[i] + "\"").withStyle(ChatFormatting.AQUA), false);
		if (i == LINES.length - 1 && !gave) {
			gave = true;
			player.addItem(new ItemStack(ModItems.ECTOPLASM, 2 + random.nextInt(3)));
		}
		getNavigation().stop();
		getLookControl().setLookAt(player);
		return InteractionResult.CONSUME;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Gave", gave);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		gave = nbt.getBoolean("Gave");
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.GHOST_FRIENDLY;
	}
}
