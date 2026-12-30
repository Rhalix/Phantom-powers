package com.phantompowers.compat;

import net.minecraft.resources.ResourceLocation;

/** Stand-in for 1.20.5+'s CustomPacketPayload: a packet with a type id. */
public interface CustomPacketPayload {
	Type<? extends CustomPacketPayload> type();

	record Type<T extends CustomPacketPayload>(ResourceLocation id) {}
}
