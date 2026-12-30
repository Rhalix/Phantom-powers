package com.phantompowers.compat;

import net.minecraft.server.MinecraftServer;

public final class ServerLifecycleEvents {
	private ServerLifecycleEvents() {}

	public static final Event<ServerStarted> SERVER_STARTED = new Event<>();
	public static final Event<ServerStopping> SERVER_STOPPING = new Event<>();

	public interface ServerStarted {
		void onServerStarted(MinecraftServer server);
	}

	public interface ServerStopping {
		void onServerStopping(MinecraftServer server);
	}
}
