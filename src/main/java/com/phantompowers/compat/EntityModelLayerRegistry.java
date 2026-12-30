package com.phantompowers.compat;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

import java.util.LinkedHashMap;
import java.util.Map;

public final class EntityModelLayerRegistry {
	private EntityModelLayerRegistry() {}

	public interface TexturedModelDataProvider {
		LayerDefinition createModelData();
	}

	static final Map<ModelLayerLocation, TexturedModelDataProvider> LAYERS = new LinkedHashMap<>();

	public static void registerModelLayer(ModelLayerLocation layer, TexturedModelDataProvider provider) {
		LAYERS.put(layer, provider);
	}
}
