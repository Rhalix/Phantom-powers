package com.phantompowers.compat;

import net.minecraft.client.Minecraft;

public final class ClientTickEvents {
	private ClientTickEvents() {}

	public static final Event<EndTick> END_CLIENT_TICK = new Event<>();
	public static final Event<StartTick> START_CLIENT_TICK = new Event<>();

	public interface EndTick {
		void onEndTick(Minecraft client);
	}

	public interface StartTick {
		void onStartTick(Minecraft client);
	}
}
