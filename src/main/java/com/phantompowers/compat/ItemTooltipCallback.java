package com.phantompowers.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public interface ItemTooltipCallback {
	Event<ItemTooltipCallback> EVENT = new Event<>();

	void getTooltip(ItemStack stack, Object tooltipContext, TooltipFlag tooltipType, List<Component> lines);
}
