package com.phantompowers.compat;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

public final class ColorProviderRegistry {
	public static final ColorProviderRegistry ITEM = new ColorProviderRegistry();

	record Entry(ItemColor color, ItemLike[] items) {}

	static final List<Entry> ENTRIES = new ArrayList<>();

	public void register(ItemColor color, ItemLike... items) {
		ENTRIES.add(new Entry(color, items));
	}
}
