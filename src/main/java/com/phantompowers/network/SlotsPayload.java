package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: what's in your four Power Slots (ghost powers) and four gadget slots (hunter suit). */
public record SlotsPayload(int[] slots, int[] gadgets) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SlotsPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("slots"));
	public static final StreamCodec<FriendlyByteBuf, SlotsPayload> CODEC = StreamCodec.<FriendlyByteBuf, SlotsPayload>ofMember(
			(p, buf) -> {
				buf.writeVarIntArray(p.slots);
				buf.writeVarIntArray(p.gadgets);
			},
			buf -> new SlotsPayload(buf.readVarIntArray(8), buf.readVarIntArray(8)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
