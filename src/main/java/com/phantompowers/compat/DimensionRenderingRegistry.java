package com.phantompowers.compat;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public final class DimensionRenderingRegistry {
	private DimensionRenderingRegistry() {}

	static final Map<ResourceLocation, DimensionSpecialEffects> EFFECTS = new LinkedHashMap<>();

	public static void registerDimensionEffects(ResourceLocation id, DimensionSpecialEffects effects) {
		EFFECTS.put(id, effects);
	}
}
