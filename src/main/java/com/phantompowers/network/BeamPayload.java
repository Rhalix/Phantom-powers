package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: draw an Ecto Blast beam between two points. */
public record BeamPayload(float x1, float y1, float z1, float x2, float y2, float z2, int color) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<BeamPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("beam"));
	public static final StreamCodec<FriendlyByteBuf, BeamPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, BeamPayload>ofMember(BeamPayload::write, BeamPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeFloat(x1);
		buf.writeFloat(y1);
		buf.writeFloat(z1);
		buf.writeFloat(x2);
		buf.writeFloat(y2);
		buf.writeFloat(z2);
		buf.writeInt(color);
	}

	private static BeamPayload read(FriendlyByteBuf buf) {
		return new BeamPayload(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
