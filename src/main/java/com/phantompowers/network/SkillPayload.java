package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Client -> server: a power key was pressed. */
public record SkillPayload(int action) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SkillPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("skill"));
	public static final StreamCodec<FriendlyByteBuf, SkillPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, SkillPayload>ofMember(SkillPayload::write, SkillPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(action);
	}

	private static SkillPayload read(FriendlyByteBuf buf) {
		return new SkillPayload(buf.readVarInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
