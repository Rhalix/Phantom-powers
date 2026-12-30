package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: which entities are possessed (glowing ghost eyes) and which are frozen solid (ice). */
public record EntityFxPayload(int[] hosts, int[] frozen) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<EntityFxPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("entity_fx"));
	public static final StreamCodec<FriendlyByteBuf, EntityFxPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, EntityFxPayload>ofMember(EntityFxPayload::write, EntityFxPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarIntArray(hosts);
		buf.writeVarIntArray(frozen);
	}

	private static EntityFxPayload read(FriendlyByteBuf buf) {
		return new EntityFxPayload(buf.readVarIntArray(), buf.readVarIntArray());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
