package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Ghost hunter upgrade parts: right-click while wearing the suit pack to install (the glider kit goes on the glider). */
public class UpgradeItem extends Item {
	private final String kind;

	public UpgradeItem(String kind, Properties settings) {
		super(settings);
		this.kind = kind;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (kind.equals("glider")) return InteractionResultHolder.pass(stack);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		if (HunterGear.install((ServerPlayer) user, kind)) {
			com.phantompowers.compat.Stacks.consume(stack, 1, user);
			return InteractionResultHolder.success(stack);
		}
		return InteractionResultHolder.fail(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		String line = switch (kind) {
			case "tier" -> "Right-click while wearing the suit pack: +1 suit tier (max Mk 4)";
			case "missiles" -> "Installs wrist missiles. Suit on: press R to fire homing missiles";
			case "cannons" -> "Installs backpack cannons. Suit on: press B to deploy auto-turrets";
			default -> "Right-click your Hover Glider to upgrade it (max 3)";
		};
		tooltip.add(Component.literal(line).withStyle(ChatFormatting.AQUA));
	}
}
