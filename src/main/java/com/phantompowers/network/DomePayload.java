package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: an Ecto-Shield dome is up (or just went down). Sent again every second while it's up. */
public record DomePayload(int id, float x, float y, float z, float radius, boolean up, List<BlockPos> emitters) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<DomePayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("dome"));
	public static final StreamCodec<FriendlyByteBuf, DomePayload> CODEC =
			StreamCodec.<FriendlyByteBuf, DomePayload>ofMember(DomePayload::write, DomePayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(id);
		buf.writeFloat(x);
		buf.writeFloat(y);
		buf.writeFloat(z);
		buf.writeFloat(radius);
		buf.writeBoolean(up);
		buf.writeVarInt(emitters.size());
		for (BlockPos p : emitters) buf.writeLong(p.asLong());
	}

	private static DomePayload read(FriendlyByteBuf buf) {
		int id = buf.readVarInt();
		float x = buf.readFloat(), y = buf.readFloat(), z = buf.readFloat(), r = buf.readFloat();
		boolean up = buf.readBoolean();
		int n = Math.min(64, buf.readVarInt());
		List<BlockPos> list = new ArrayList<>(n);
		for (int i = 0; i < n; i++) list.add(BlockPos.of(buf.readLong()));
		return new DomePayload(id, x, y, z, r, up, list);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
