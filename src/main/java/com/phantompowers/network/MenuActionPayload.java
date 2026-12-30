package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/**
 * Client -> server: a click in the Phantom Menu. kind 0 = party action (value = action, text = player name),
 * 1 = story (value: 0 open, 1 restart, 2 fast travel to Amity Park), 2 = power slot (value = slot * 64 + skill, text "ghost"/"hunter").
 */
public record MenuActionPayload(int kind, int value, String text) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<MenuActionPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("menu_action"));
	public static final StreamCodec<FriendlyByteBuf, MenuActionPayload> CODEC = StreamCodec.<FriendlyByteBuf, MenuActionPayload>ofMember(
			(p, buf) -> {
				buf.writeVarInt(p.kind);
				buf.writeVarInt(p.value);
				buf.writeUtf(p.text, 64);
			},
			buf -> new MenuActionPayload(buf.readVarInt(), buf.readVarInt(), buf.readUtf(64)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
