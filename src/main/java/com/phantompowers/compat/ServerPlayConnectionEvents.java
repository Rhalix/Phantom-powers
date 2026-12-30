package com.phantompowers.compat;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public final class ServerPlayConnectionEvents {
	private ServerPlayConnectionEvents() {}

	public static final Event<Join> JOIN = new Event<>();
	public static final Event<Disconnect> DISCONNECT = new Event<>();

	public interface Join {
		void onPlayReady(ServerGamePacketListenerImpl handler, Object sender, MinecraftServer server);
	}

	public interface Disconnect {
		void onPlayDisconnect(ServerGamePacketListenerImpl handler, MinecraftServer server);
	}
}
