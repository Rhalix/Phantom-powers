package com.phantompowers.compat;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class ItemGroupEvents {
	private ItemGroupEvents() {}

	static final Map<ResourceKey<CreativeModeTab>, Event<ModifyEntries>> BY_TAB = new HashMap<>();

	public interface Entries {
		void accept(ItemLike item);

		default void accept(net.minecraft.world.item.ItemStack stack) {
			accept(stack.getItem());
		}
	}

	public interface ModifyEntries {
		void modifyEntries(Entries entries);
	}

	public static Event<ModifyEntries> modifyEntriesEvent(ResourceKey<CreativeModeTab> tab) {
		return BY_TAB.computeIfAbsent(tab, k -> new Event<>());
	}

	static void fire(ResourceKey<CreativeModeTab> tab, Consumer<ItemLike> sink) {
		Event<ModifyEntries> e = BY_TAB.get(tab);
		if (e != null) for (ModifyEntries l : e.listeners) l.modifyEntries(sink::accept);
	}
}
