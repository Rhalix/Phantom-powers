package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: your party (members, leader, any invite waiting for you, and who else is online to invite). */
public record PartyPayload(List<String> members, String leader, String inviteFrom, List<String> others) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<PartyPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("party"));
	public static final StreamCodec<FriendlyByteBuf, PartyPayload> CODEC = StreamCodec.<FriendlyByteBuf, PartyPayload>ofMember(PartyPayload::write, PartyPayload::read);

	private static void list(FriendlyByteBuf buf, List<String> l) {
		buf.writeVarInt(l.size());
		for (String s : l) buf.writeUtf(s, 64);
	}

	private static List<String> list(FriendlyByteBuf buf) {
		int n = Math.min(64, buf.readVarInt());
		List<String> l = new ArrayList<>(n);
		for (int i = 0; i < n; i++) l.add(buf.readUtf(64));
		return l;
	}

	private void write(FriendlyByteBuf buf) {
		list(buf, members);
		buf.writeUtf(leader, 64);
		buf.writeUtf(inviteFrom, 64);
		list(buf, others);
	}

	private static PartyPayload read(FriendlyByteBuf buf) {
		return new PartyPayload(list(buf), buf.readUtf(64), buf.readUtf(64), list(buf));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
