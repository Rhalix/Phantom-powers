package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Client -> server: the colours picked in the ghost suit customizer. */
public record SuitColorsPayload(int[] colors) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SuitColorsPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("suit_colors"));
	public static final StreamCodec<FriendlyByteBuf, SuitColorsPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, SuitColorsPayload>ofMember((p, buf) -> buf.writeVarIntArray(p.colors), buf -> new SuitColorsPayload(buf.readVarIntArray(16)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
