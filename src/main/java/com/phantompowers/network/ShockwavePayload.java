package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/**
 * Server -> client: draw a shockwave.
 * kind 0 = a cone of sound-wave rings flying forward along (dx,dy,dz);
 * kind 1 = a ring rolling outward along the ground from (x,y,z).
 */
public record ShockwavePayload(float x, float y, float z, float dx, float dy, float dz, float range, int color, int kind)
		implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ShockwavePayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("shockwave"));
	public static final StreamCodec<FriendlyByteBuf, ShockwavePayload> CODEC =
			StreamCodec.<FriendlyByteBuf, ShockwavePayload>ofMember(ShockwavePayload::write, ShockwavePayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeFloat(x);
		buf.writeFloat(y);
		buf.writeFloat(z);
		buf.writeFloat(dx);
		buf.writeFloat(dy);
		buf.writeFloat(dz);
		buf.writeFloat(range);
		buf.writeInt(color);
		buf.writeVarInt(kind);
	}

	private static ShockwavePayload read(FriendlyByteBuf buf) {
		return new ShockwavePayload(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
				buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readVarInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
