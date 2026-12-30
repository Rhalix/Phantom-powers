package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> pilot: what the Ecto-Skimmer's scanner picks up (ghost lairs, and with the Deep Scanner, ghosts nearby). */
public record SkimmerRadarPayload(boolean inZone, int ghostsNearby, List<Blip> blips) implements CustomPacketPayload {
	public record Blip(String name, int x, int y, int z) {}

	public static final CustomPacketPayload.Type<SkimmerRadarPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("skimmer_radar"));
	public static final StreamCodec<FriendlyByteBuf, SkimmerRadarPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, SkimmerRadarPayload>ofMember(SkimmerRadarPayload::write, SkimmerRadarPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(inZone);
		buf.writeVarInt(ghostsNearby + 1);
		buf.writeVarInt(blips.size());
		for (Blip b : blips) {
			buf.writeUtf(b.name(), 64);
			buf.writeInt(b.x());
			buf.writeInt(b.y());
			buf.writeInt(b.z());
		}
	}

	private static SkimmerRadarPayload read(FriendlyByteBuf buf) {
		boolean zone = buf.readBoolean();
		int ghosts = buf.readVarInt() - 1;
		int n = Math.min(16, buf.readVarInt());
		List<Blip> list = new ArrayList<>(n);
		for (int i = 0; i < n; i++) list.add(new Blip(buf.readUtf(64), buf.readInt(), buf.readInt(), buf.readInt()));
		return new SkimmerRadarPayload(zone, ghosts, list);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
