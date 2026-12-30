package com.phantompowers.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class ClientPlayNetworking {
	private ClientPlayNetworking() {}

	public record Context(Minecraft client) {
		public LocalPlayer player() {
			return client.player;
		}
	}

	public interface PlayPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
		Net.entry(type).clientReceiver = (payload, ctx) -> handler.receive(payload, new Context(Minecraft.getInstance()));
		return true;
	}

	public static void send(CustomPacketPayload payload) {
		if (Minecraft.getInstance().getConnection() == null) return;
		Net.CHANNEL.sendToServer(new Net.Message(payload));
	}

	public static boolean canSend(CustomPacketPayload.Type<?> type) {
		var c = Minecraft.getInstance().getConnection();
		return c != null && Net.CHANNEL.isRemotePresent(c.getConnection());
	}
}
