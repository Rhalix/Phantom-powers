package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: per-player looks and states everyone needs to draw (ghost form, suit colours, dark form...). */
public record InvisiblePayload(List<UUID> players, List<UUID> ghosts, List<UUID> suited, List<UUID> flying, List<UUID> fists, List<UUID> shielded,
		List<UUID> colorIds, List<int[]> colors, List<UUID> dark, List<UUID> acne, List<UUID> cannons, List<UUID> aiming) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<InvisiblePayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("invisible"));
	public static final StreamCodec<FriendlyByteBuf, InvisiblePayload> CODEC =
			StreamCodec.<FriendlyByteBuf, InvisiblePayload>ofMember(InvisiblePayload::write, InvisiblePayload::read);

	private static void ids(FriendlyByteBuf buf, List<UUID> l) {
		buf.writeVarInt(l.size());
		for (UUID id : l) buf.writeUUID(id);
	}

	private static List<UUID> ids(FriendlyByteBuf buf) {
		int n = buf.readVarInt();
		List<UUID> l = new ArrayList<>(n);
		for (int i = 0; i < n; i++) l.add(buf.readUUID());
		return l;
	}

	private void write(FriendlyByteBuf buf) {
		ids(buf, players);
		ids(buf, ghosts);
		ids(buf, suited);
		ids(buf, flying);
		ids(buf, fists);
		ids(buf, shielded);
		ids(buf, colorIds);
		for (int[] c : colors) buf.writeVarIntArray(c);
		ids(buf, dark);
		ids(buf, acne);
		ids(buf, cannons);
		ids(buf, aiming);
	}

	private static InvisiblePayload read(FriendlyByteBuf buf) {
		List<UUID> players = ids(buf), ghosts = ids(buf), suited = ids(buf), flying = ids(buf), fists = ids(buf), shielded = ids(buf), colorIds = ids(buf);
		List<int[]> colors = new ArrayList<>(colorIds.size());
		for (int i = 0; i < colorIds.size(); i++) colors.add(buf.readVarIntArray());
		return new InvisiblePayload(players, ghosts, suited, flying, fists, shielded, colorIds, colors, ids(buf), ids(buf), ids(buf), ids(buf));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
