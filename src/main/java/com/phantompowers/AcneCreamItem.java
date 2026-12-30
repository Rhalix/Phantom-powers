package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Ecto-Clear Cream: rub it on (hold right-click) to clear up ecto acne and stop the change into the dark half-ghost.
 * Sneak + right-click someone with it to treat them instead.
 */
public class AcneCreamItem extends Item {
	public AcneCreamItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		user.startUsingItem(hand);
		return InteractionResultHolder.consume(user.getItemInHand(hand));
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BRUSH;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 32;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
		if (!world.isClientSide && user instanceof ServerPlayer p) treat(p, p, stack);
		return stack;
	}

	@Override
	public net.minecraft.world.InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
		if (entity instanceof ServerPlayer target && user instanceof ServerPlayer sp) {
			treat(sp, target, stack);
			return net.minecraft.world.InteractionResult.SUCCESS;
		}
		return net.minecraft.world.InteractionResult.PASS;
	}

	private static void treat(ServerPlayer user, ServerPlayer target, ItemStack stack) {
		GhostData d = GhostState.of(target.getServer()).data(target.getUUID());
		if (d.acneTicks <= 0) {
			user.displayClientMessage(Component.literal(target == user ? "You don't have ecto acne." : target.getName().getString() + " doesn't have ecto acne.")
					.withStyle(ChatFormatting.GRAY), true);
			return;
		}
		DarkPowers.endAcne(target, false);
		if (target != user) user.displayClientMessage(Component.literal("You cleared up " + target.getName().getString() + "'s ecto acne.").withStyle(ChatFormatting.GREEN), true);
		com.phantompowers.compat.Stacks.consume(stack, 1, user);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Hold right-click: clear your ecto acne").withStyle(ChatFormatting.GREEN));
		tooltip.add(Component.literal("Right-click a player: treat them").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Stops the change into the dark half-ghost").withStyle(ChatFormatting.DARK_GRAY));
	}
}
