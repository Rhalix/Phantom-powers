package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: where a Wail Tornado is right now (drawn as a swirling funnel on the client). */
public record TornadoPayload(int id, double x, double y, double z, int age, boolean done, float scale) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<TornadoPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("tornado"));
	public static final StreamCodec<FriendlyByteBuf, TornadoPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, TornadoPayload>ofMember(TornadoPayload::write, TornadoPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(id);
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeVarInt(age);
		buf.writeBoolean(done);
		buf.writeFloat(scale);
	}

	private static TornadoPayload read(FriendlyByteBuf buf) {
		return new TornadoPayload(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt(), buf.readBoolean(), buf.readFloat());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
