package com.phantompowers.compat;

import net.minecraft.server.MinecraftServer;

public final class ServerTickEvents {
	private ServerTickEvents() {}

	public static final Event<EndTick> END_SERVER_TICK = new Event<>();
	public static final Event<StartTick> START_SERVER_TICK = new Event<>();

	public interface EndTick {
		void onEndTick(MinecraftServer server);
	}

	public interface StartTick {
		void onStartTick(MinecraftServer server);
	}
}
