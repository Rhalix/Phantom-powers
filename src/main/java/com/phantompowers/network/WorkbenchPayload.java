package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Client -> server: a Hunter Workbench action (0 = paint with value as the colour, -1 = strip paint; 1 = upgrade). */
public record WorkbenchPayload(BlockPos pos, int action, int value) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<WorkbenchPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("workbench"));
	public static final StreamCodec<FriendlyByteBuf, WorkbenchPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, WorkbenchPayload>ofMember((p, buf) -> {
				buf.writeBlockPos(p.pos);
				buf.writeVarInt(p.action);
				buf.writeInt(p.value);
			}, buf -> new WorkbenchPayload(buf.readBlockPos(), buf.readVarInt(), buf.readInt()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
