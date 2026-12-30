package com.phantompowers.compat;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public final class ServerPlayNetworking {
	private ServerPlayNetworking() {}

	public record Context(ServerPlayer player) {
		public MinecraftServer server() {
			return player.getServer();
		}
	}

	public interface PlayPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
		Net.entry(type).serverReceiver = (payload, ctx) -> {
			ServerPlayer p = ctx.getSender();
			if (p != null) handler.receive(payload, new Context(p));
		};
		return true;
	}

	public static void send(ServerPlayer player, CustomPacketPayload payload) {
		if (player.connection == null) return;
		Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Net.Message(payload));
	}

	public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
		return player.connection != null && Net.CHANNEL.isRemotePresent(player.connection.connection);
	}
}
