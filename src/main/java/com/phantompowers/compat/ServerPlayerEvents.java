package com.phantompowers.compat;

import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayerEvents {
	private ServerPlayerEvents() {}

	public static final Event<AfterRespawn> AFTER_RESPAWN = new Event<>();

	public interface AfterRespawn {
		void afterRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive);
	}
}
