package com.phantompowers.network;

import com.phantompowers.PhantomMod;
import net.minecraft.network.FriendlyByteBuf;
import com.phantompowers.compat.StreamCodec;
import com.phantompowers.compat.CustomPacketPayload;

/** Server -> client: the player's ghost status, for the HUD. */
public record SyncPayload(boolean powers, boolean transformed, boolean intangible, boolean possessing, boolean invisible,
						  float energy, int points, int progress, int unlocked, int wailCooldown, int tornadoCooldown, int exhaust,
						  int cutscene, boolean cutsceneToGhost, int level, int cutsceneKind,
						  boolean holding, int frostCooldown, int hostAbility, int hostId, int suitVariant,
						  int loadout, boolean dark, boolean darkMode, int acne)
		implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<SyncPayload> ID = new CustomPacketPayload.Type<>(PhantomMod.id("sync"));
	public static final StreamCodec<FriendlyByteBuf, SyncPayload> CODEC =
			StreamCodec.<FriendlyByteBuf, SyncPayload>ofMember(SyncPayload::write, SyncPayload::read);

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(powers);
		buf.writeBoolean(transformed);
		buf.writeBoolean(intangible);
		buf.writeBoolean(possessing);
		buf.writeBoolean(invisible);
		buf.writeFloat(energy);
		buf.writeVarInt(points);
		buf.writeVarInt(progress);
		buf.writeVarInt(unlocked);
		buf.writeVarInt(wailCooldown);
		buf.writeVarInt(tornadoCooldown);
		buf.writeVarInt(exhaust);
		buf.writeVarInt(cutscene);
		buf.writeBoolean(cutsceneToGhost);
		buf.writeVarInt(level);
		buf.writeVarInt(cutsceneKind);
		buf.writeBoolean(holding);
		buf.writeVarInt(frostCooldown);
		buf.writeVarInt(hostAbility + 1);
		buf.writeVarInt(hostId + 1);
		buf.writeVarInt(suitVariant);
		buf.writeVarInt(loadout);
		buf.writeBoolean(dark);
		buf.writeBoolean(darkMode);
		buf.writeVarInt(acne);
	}

	private static SyncPayload read(FriendlyByteBuf buf) {
		return new SyncPayload(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
				buf.readFloat(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
				buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(),
				buf.readBoolean(), buf.readVarInt(), buf.readVarInt() - 1, buf.readVarInt() - 1, buf.readVarInt(),
				buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
