package com.phantompowers.compat;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

public final class EntityRendererRegistry {
	private EntityRendererRegistry() {}

	record Entry<E extends Entity>(EntityType<? extends E> type, EntityRendererProvider<E> provider) {}

	static final List<Entry<?>> ENTRIES = new ArrayList<>();

	public static <E extends Entity> void register(EntityType<? extends E> type, EntityRendererProvider<E> provider) {
		ENTRIES.add(new Entry<>(type, provider));
	}
}
