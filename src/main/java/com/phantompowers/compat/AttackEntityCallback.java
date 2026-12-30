package com.phantompowers.compat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public interface AttackEntityCallback {
	Event<AttackEntityCallback> EVENT = new Event<>();

	InteractionResult interact(Player player, Level world, InteractionHand hand, Entity entity, EntityHitResult hit);
}
