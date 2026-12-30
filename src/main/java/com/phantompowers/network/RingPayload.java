package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: draw transformation rings around an entity for a number of ticks. */
public record RingPayload(int entityId, int duration, int style) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RingPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("rings"));
	public static final StreamCodec<FriendlyByteBuf, RingPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, RingPayload>ofMember(RingPayload::write, RingPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(entityId);
		buf.writeVarInt(duration);
		buf.writeVarInt(style);
	}

	private static RingPayload read(FriendlyByteBuf buf) {
		return new RingPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
