package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A bolt-on upgrade for the Ecto-Skimmer: right-click the ship with it to install. */
public class SkimmerUpgradeItem extends Item {
	public final int bit;
	public final String title, blurb;

	public SkimmerUpgradeItem(int bit, String title, String blurb, Properties settings) {
		super(settings);
		this.bit = bit;
		this.title = title;
		this.blurb = blurb;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal(blurb).withStyle(ChatFormatting.AQUA));
		tooltip.add(Component.literal("Right-click an Ecto-Skimmer to install").withStyle(ChatFormatting.DARK_GRAY));
	}
}
