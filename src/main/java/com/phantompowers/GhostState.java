package com.phantompowers;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Saves ghost data for every player inside the world save. */
public class GhostState extends SavedData {
	public static final com.phantompowers.compat.SavedFactory<GhostState> TYPE =
			new com.phantompowers.compat.SavedFactory<>(GhostState::new, GhostState::fromNbt, null);

	private final Map<UUID, GhostData> players = new HashMap<>();

	public static GhostState of(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE.load(), TYPE.create(), "phantom_ghosts");
	}

	public GhostData data(UUID id) {
		return players.computeIfAbsent(id, k -> new GhostData());
	}

	public void reset(UUID id) {
		players.remove(id);
		setDirty();
	}

	@Override
	public CompoundTag save(CompoundTag nbt) {
		ListTag list = new ListTag();
		players.forEach((id, data) -> {
			CompoundTag entry = data.toNbt();
			entry.putUUID("id", id);
			list.add(entry);
		});
		nbt.put("players", list);
		return nbt;
	}

	public static GhostState fromNbt(CompoundTag nbt, HolderLookup.Provider registryLookup) {
		GhostState state = new GhostState();
		ListTag list = nbt.getList("players", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			if (entry.hasUUID("id")) {
				state.players.put(entry.getUUID("id"), GhostData.fromNbt(entry));
			}
		}
		return state;
	}
}
