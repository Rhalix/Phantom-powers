package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: your story progress (and whether to open the path picker). */
public record StoryPayload(boolean openPicker, int path, String title, String objective, int step, int steps,
		boolean hasTarget, double tx, double ty, double tz, String targetDim) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<StoryPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("story"));
	public static final StreamCodec<FriendlyByteBuf, StoryPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, StoryPayload>ofMember(StoryPayload::write, StoryPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(openPicker);
		buf.writeVarInt(path);
		buf.writeUtf(title, 256);
		buf.writeUtf(objective, 512);
		buf.writeVarInt(step);
		buf.writeVarInt(steps);
		buf.writeBoolean(hasTarget);
		buf.writeDouble(tx);
		buf.writeDouble(ty);
		buf.writeDouble(tz);
		buf.writeUtf(targetDim, 128);
	}

	private static StoryPayload read(FriendlyByteBuf buf) {
		return new StoryPayload(buf.readBoolean(), buf.readVarInt(), buf.readUtf(256), buf.readUtf(512), buf.readVarInt(), buf.readVarInt(),
				buf.readBoolean(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readUtf(128));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
