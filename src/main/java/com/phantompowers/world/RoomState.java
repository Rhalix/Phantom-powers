package com.phantompowers.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Remembers which Ghost Zone door leads to which room. */
public class RoomState extends SavedData {
	public static final com.phantompowers.compat.SavedFactory<RoomState> TYPE =
			new com.phantompowers.compat.SavedFactory<>(RoomState::new, RoomState::fromNbt, null);

	public static final class Room {
		public int index;
		public boolean built;
		public String name = "";
		public String returnDim;
		public BlockPos returnPos;
		public double ex, ey, ez;
		public float yaw;
	}

	private final Map<String, Integer> doors = new HashMap<>();
	private final java.util.Set<Long> prisons = new java.util.HashSet<>();

	public boolean prisonBuilt(long key) {
		return prisons.contains(key);
	}

	public void markPrison(long key) {
		prisons.add(key);
		setDirty();
	}
	private final List<Room> rooms = new ArrayList<>();
	private final Map<Long, Long> bossTimes = new HashMap<>();

	/** Has enough time passed since this lair's boss last appeared? */
	public boolean bossReady(long key, long now, long wait) {
		Long last = bossTimes.get(key);
		return last == null || now - last >= wait;
	}

	public void markBoss(long key, long now) {
		bossTimes.put(key, now);
		setDirty();
	}

	public static RoomState of(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE.load(), TYPE.create(), "phantom_rooms");
	}

	public Room roomFor(String doorKey) {
		Integer i = doors.get(doorKey);
		if (i == null) {
			i = rooms.size();
			doors.put(doorKey, i);
			Room r = new Room();
			r.index = i;
			rooms.add(r);
			setDirty();
		}
		return rooms.get(i);
	}

	public Room byIndex(int i) {
		return i >= 0 && i < rooms.size() ? rooms.get(i) : null;
	}

	@Override
	public CompoundTag save(CompoundTag nbt) {
		CompoundTag d = new CompoundTag();
		doors.forEach(d::putInt);
		nbt.put("doors", d);
		ListTag list = new ListTag();
		for (Room r : rooms) {
			CompoundTag n = new CompoundTag();
			n.putInt("index", r.index);
			n.putBoolean("built", r.built);
			n.putString("name", r.name);
			if (r.returnDim != null && r.returnPos != null) {
				n.putString("returnDim", r.returnDim);
				n.putLong("returnPos", r.returnPos.asLong());
			}
			n.putDouble("ex", r.ex);
			n.putDouble("ey", r.ey);
			n.putDouble("ez", r.ez);
			n.putFloat("yaw", r.yaw);
			list.add(n);
		}
		nbt.put("rooms", list);
		nbt.putLongArray("prisons", prisons.stream().mapToLong(Long::longValue).toArray());
		nbt.putLongArray("bossKeys", bossTimes.keySet().stream().mapToLong(Long::longValue).toArray());
		nbt.putLongArray("bossTimes", bossTimes.values().stream().mapToLong(Long::longValue).toArray());
		return nbt;
	}

	public static RoomState fromNbt(CompoundTag nbt, HolderLookup.Provider lookup) {
		RoomState s = new RoomState();
		CompoundTag d = nbt.getCompound("doors");
		for (String k : d.getAllKeys()) s.doors.put(k, d.getInt(k));
		ListTag list = nbt.getList("rooms", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag n = list.getCompound(i);
			Room r = new Room();
			r.index = n.getInt("index");
			r.built = n.getBoolean("built");
			r.name = n.getString("name");
			if (n.contains("returnDim")) {
				r.returnDim = n.getString("returnDim");
				r.returnPos = BlockPos.of(n.getLong("returnPos"));
			}
			r.ex = n.getDouble("ex");
			r.ey = n.getDouble("ey");
			r.ez = n.getDouble("ez");
			r.yaw = n.getFloat("yaw");
			s.rooms.add(r);
		}
		for (long k : nbt.getLongArray("prisons")) s.prisons.add(k);
		long[] bk = nbt.getLongArray("bossKeys"), bt = nbt.getLongArray("bossTimes");
		for (int i = 0; i < Math.min(bk.length, bt.length); i++) s.bossTimes.put(bk[i], bt[i]);
		return s;
	}
}
