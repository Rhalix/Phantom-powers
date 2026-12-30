package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: a ghost just slammed into an Ecto-Shield dome here (for the ripple). */
public record DomeHitPayload(int domeId, float x, float y, float z) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<DomeHitPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("dome_hit"));
	public static final StreamCodec<FriendlyByteBuf, DomeHitPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, DomeHitPayload>ofMember(DomeHitPayload::write, DomeHitPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(domeId);
		buf.writeFloat(x);
		buf.writeFloat(y);
		buf.writeFloat(z);
	}

	private static DomeHitPayload read(FriendlyByteBuf buf) {
		return new DomeHitPayload(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
