package com.phantompowers.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** 1.21 names attribute modifiers by id; 1.20.1 by UUID. Each id always maps to the same UUID. */
public final class Mods {
	private Mods() {}

	public static UUID uuid(ResourceLocation id) {
		return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
	}

	public static AttributeModifier make(ResourceLocation id, double amount, AttributeModifier.Operation op) {
		return new AttributeModifier(uuid(id), id.toString(), amount, op);
	}

	public static AttributeModifier get(AttributeInstance inst, ResourceLocation id) {
		return inst.getModifier(uuid(id));
	}

	public static void remove(AttributeInstance inst, ResourceLocation id) {
		inst.removeModifier(uuid(id));
	}
}
