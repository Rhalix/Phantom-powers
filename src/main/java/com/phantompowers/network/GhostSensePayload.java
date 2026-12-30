package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: this player's ghost sense just went off. */
public record GhostSensePayload(int entityId) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<GhostSensePayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("ghost_sense"));
	public static final StreamCodec<FriendlyByteBuf, GhostSensePayload> CODEC =
			StreamCodec.<FriendlyByteBuf, GhostSensePayload>ofMember(GhostSensePayload::write, GhostSensePayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(entityId);
	}

	private static GhostSensePayload read(FriendlyByteBuf buf) {
		return new GhostSensePayload(buf.readVarInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
