package com.phantompowers.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Stand-in for 1.20.5+'s custom_data component: in 1.20.1 it's just the stack's NBT tag. */
public final class CustomData {
	public static final CustomData EMPTY = new CustomData(new CompoundTag());

	private final CompoundTag tag;

	private CustomData(CompoundTag tag) {
		this.tag = tag;
	}

	public static CustomData of(CompoundTag tag) {
		return new CustomData(tag.copy());
	}

	public CompoundTag copyTag() {
		return tag.copy();
	}

	public boolean isEmpty() {
		return tag.isEmpty();
	}

	public boolean contains(String key) {
		return tag.contains(key);
	}

	/** The stack's data, or EMPTY. */
	public static CustomData get(ItemStack stack) {
		CompoundTag t = stack.getTag();
		return t == null ? EMPTY : new CustomData(t.copy());
	}

	/** The stack's data, or null when it has none. */
	public static CustomData getOrNull(ItemStack stack) {
		CompoundTag t = stack.getTag();
		return t == null || t.isEmpty() ? null : new CustomData(t.copy());
	}

	public static void set(ItemStack stack, CustomData data) {
		stack.setTag(data.isEmpty() ? null : data.copyTag());
	}
}
