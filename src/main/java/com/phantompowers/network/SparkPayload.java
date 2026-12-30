package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: 3D transformation sparks. mode 0 = burst at x/y/z, mode 1 = swirl round an entity at height fraction band. */
public record SparkPayload(int mode, int entityId, float x, float y, float z, int color, int count, float band) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SparkPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("sparks"));
	public static final StreamCodec<FriendlyByteBuf, SparkPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, SparkPayload>ofMember(SparkPayload::write, SparkPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeByte(mode);
		buf.writeVarInt(entityId);
		buf.writeFloat(x);
		buf.writeFloat(y);
		buf.writeFloat(z);
		buf.writeInt(color);
		buf.writeVarInt(count);
		buf.writeFloat(band);
	}

	private static SparkPayload read(FriendlyByteBuf buf) {
		return new SparkPayload(buf.readByte(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt(), Math.min(200, buf.readVarInt()), buf.readFloat());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
