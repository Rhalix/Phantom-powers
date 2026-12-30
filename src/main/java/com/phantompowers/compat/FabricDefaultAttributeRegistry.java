package com.phantompowers.compat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FabricDefaultAttributeRegistry {
	private FabricDefaultAttributeRegistry() {}

	static final Map<EntityType<? extends LivingEntity>, AttributeSupplier> ALL = new LinkedHashMap<>();

	public static void register(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder builder) {
		ALL.put(type, builder.build());
	}

	public static void register(EntityType<? extends LivingEntity> type, AttributeSupplier attributes) {
		ALL.put(type, attributes);
	}
}
