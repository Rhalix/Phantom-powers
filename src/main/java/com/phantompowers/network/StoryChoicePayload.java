package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Client -> server: the story path the player picked. */
public record StoryChoicePayload(int path) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<StoryChoicePayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("story_choice"));
	public static final StreamCodec<FriendlyByteBuf, StoryChoicePayload> CODEC =
			StreamCodec.<FriendlyByteBuf, StoryChoicePayload>ofMember((p, buf) -> buf.writeVarInt(p.path), buf -> new StoryChoicePayload(buf.readVarInt()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
