package com.phantompowers.compat;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Forge only lets each registry take new entries during its own RegisterEvent, so registrations are queued here
 * (the object is made straight away, as before) and handed to Forge when that registry's turn comes.
 */
public final class Reg {
	private Reg() {}

	private record Entry(ResourceKey<? extends Registry<?>> registry, ResourceLocation id, Object value) {}

	private static final List<Entry> QUEUE = new ArrayList<>();

	public static <V, T extends V> T register(Registry<V> registry, ResourceLocation id, T value) {
		QUEUE.add(new Entry(registry.key(), id, value));
		return value;
	}

	public static <V, T extends V> T register(Registry<V> registry, ResourceKey<V> key, T value) {
		return register(registry, key.location(), value);
	}

	public static <V, T extends V> T register(Registry<V> registry, String id, T value) {
		return register(registry, new ResourceLocation(id), value);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static void flush(RegisterEvent event) {
		for (Entry e : QUEUE) {
			if (!e.registry().equals(event.getRegistryKey())) continue;
			event.register((ResourceKey) e.registry(), e.id(), () -> e.value());
		}
	}
}
