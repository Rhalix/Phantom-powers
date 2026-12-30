package com.phantompowers.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Stacks {
	private Stacks() {}

	/** 1.20.5's ItemStack.consume: use up items unless the player is in creative. */
	public static void consume(ItemStack stack, int amount, LivingEntity user) {
		if (!(user instanceof Player p) || !p.getAbilities().instabuild) stack.shrink(amount);
	}
}
