package com.phantompowers.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

public final class ClientPlayConnectionEvents {
	private ClientPlayConnectionEvents() {}

	public static final Event<Join> JOIN = new Event<>();
	public static final Event<Disconnect> DISCONNECT = new Event<>();

	public interface Join {
		void onPlayReady(ClientPacketListener handler, Object sender, Minecraft client);
	}

	public interface Disconnect {
		void onPlayDisconnect(ClientPacketListener handler, Minecraft client);
	}
}
