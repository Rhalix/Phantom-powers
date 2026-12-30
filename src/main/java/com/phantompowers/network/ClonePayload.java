package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Client -> server: start growing a clone in the cloning pod at this position (female or male). */
public record ClonePayload(BlockPos pos, boolean female) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ClonePayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("clone"));
	public static final StreamCodec<FriendlyByteBuf, ClonePayload> CODEC =
			StreamCodec.<FriendlyByteBuf, ClonePayload>ofMember((p, buf) -> {
				buf.writeBlockPos(p.pos);
				buf.writeBoolean(p.female);
			}, buf -> new ClonePayload(buf.readBlockPos(), buf.readBoolean()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
