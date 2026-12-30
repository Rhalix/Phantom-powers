package com.phantompowers;

import com.phantompowers.entity.GhostNetProjectile;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** The Ghost Net: a folded cube of ecto-mesh. Throw it at a ghost and it bursts open into a glowing cage. */
public class GhostNetItem extends Item {
	public GhostNetItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.8f, 0.6f);
		world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.4f, 2.0f);
		if (!world.isClientSide) {
			GhostNetProjectile net = new GhostNetProjectile(world, user);
			net.setItem(stack.copyWithCount(1));
			net.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.7f, 0.6f);
			world.addFreshEntity(net);
		}
		user.getCooldowns().addCooldown(this, 20);
		com.phantompowers.compat.Stacks.consume(stack, 1, user);
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Throw at a ghost or a half-ghost to trap them").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Trapped half-ghosts can spam jump to break free").withStyle(ChatFormatting.DARK_GRAY));
	}
}
