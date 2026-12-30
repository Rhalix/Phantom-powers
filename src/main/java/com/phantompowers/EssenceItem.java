package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A ghost's essence. Eat it to take that ghost's power for yourself, until you die. */
public class EssenceItem extends Item {
	public static final FoodProperties FOOD = new FoodProperties.Builder().nutrition(2).saturationMod(0.3f).alwaysEat().build();

	private final int power;

	public EssenceItem(int power, Properties settings) {
		super(settings.food(FOOD));
		this.power = power;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
		ItemStack result = super.finishUsingItem(stack, world, user);
		if (!world.isClientSide && user instanceof ServerPlayer p) GhostPowers.eatEssence(p, power);
		return result;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Eat to gain: " + GhostPowers.ESSENCE_POWERS[power]).withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltip.add(Component.literal("Lasts until you die").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
