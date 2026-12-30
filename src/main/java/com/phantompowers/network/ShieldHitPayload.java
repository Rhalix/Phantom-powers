package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: something just hit a player's Ecto Shield at this point (for the ripple). */
public record ShieldHitPayload(int entityId, float x, float y, float z) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ShieldHitPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("shield_hit"));
	public static final StreamCodec<FriendlyByteBuf, ShieldHitPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, ShieldHitPayload>ofMember(ShieldHitPayload::write, ShieldHitPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(entityId);
		buf.writeFloat(x);
		buf.writeFloat(y);
		buf.writeFloat(z);
	}

	private static ShieldHitPayload read(FriendlyByteBuf buf) {
		return new ShieldHitPayload(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
