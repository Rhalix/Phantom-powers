package com.phantompowers.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** Stand-in for 1.20.2+'s SavedData.Factory: how to make and load a piece of saved world data. */
public record SavedFactory<T extends SavedData>(Supplier<T> create, BiFunction<CompoundTag, net.minecraft.core.HolderLookup.Provider, T> loader, Object type) {
	public Function<CompoundTag, T> load() {
		return tag -> loader.apply(tag, null);
	}
}
