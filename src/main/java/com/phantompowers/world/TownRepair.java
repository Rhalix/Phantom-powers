package com.phantompowers.world;

import com.phantompowers.ModBlocks;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Amity Park looks after itself: anything broken in the town (by players, explosions or fire) grows back ten seconds
 * later. Blocks players put down themselves are theirs, so those don't come back. Town blocks broken by a player drop
 * nothing (otherwise you could farm the town forever), and chests come back empty.
 */
public final class TownRepair {
	public static final int DELAY = 200;   // ticks (10 seconds)

	private record Entry(BlockState state, CompoundTag nbt, long due) {}

	private static final Long2ObjectOpenHashMap<Entry> PENDING = new Long2ObjectOpenHashMap<>();
	private static long now;

	private TownRepair() {}

	private static boolean watching(Level world, BlockPos pos) {
		if (!(world instanceof ServerLevel w) || w != w.getServer().overworld()) return false;
		if (AmityPark.building()) return false;
		return AmityPark.inTown(AmityPark.state(w.getServer()), pos);
	}

	/** A block that belongs to the town (not one a player put down) and grows back if broken. */
	public static boolean isTownBlock(Level world, BlockPos pos) {
		if (!watching(world, pos)) return false;
		return !AmityPark.state(world.getServer()).placed.contains(pos.asLong());
	}

	/** Remember what's here (and what's leaning on it) so it can grow back. */
	public static void record(Level world, BlockPos pos) {
		if (!watching(world, pos)) return;
		AmityPark.State st = AmityPark.state(world.getServer());
		if (st.placed.contains(pos.asLong())) return;
		remember(world, pos);
		for (Direction d : Direction.values()) {
			BlockPos n = pos.relative(d);
			if (!st.placed.contains(n.asLong()) && AmityPark.inTown(st, n)) remember(world, n);
		}
	}

	private static void remember(Level world, BlockPos pos) {
		long key = pos.asLong();
		if (PENDING.containsKey(key)) return;   // keep what was there originally
		BlockState s = world.getBlockState(pos);
		if (s.isAir() || s.is(ModBlocks.GHOST_PORTAL) || s.is(net.minecraft.tags.BlockTags.FIRE)) return;
		CompoundTag nbt = null;
		BlockEntity be = world.getBlockEntity(pos);
		if (be instanceof SignBlockEntity) nbt = be.saveWithoutMetadata();
		PENDING.put(key, new Entry(s, nbt, now + DELAY));
	}

	/** A player is about to break a block. Returns false if we broke it for them (town blocks drop nothing). */
	public static boolean beforeBreak(Level world, Player player, BlockPos pos, BlockState state) {
		if (!(world instanceof ServerLevel w) || w != w.getServer().overworld()) return true;
		AmityPark.State st = AmityPark.state(w.getServer());
		if (!st.built || !AmityPark.inTown(st, pos)) return true;
		if (st.placed.remove(pos.asLong()) || placedPartner(world, st, pos, state)) {   // their own block: break it normally
			st.setDirty();
			return true;
		}
		if (AmityPark.building() || state.is(ModBlocks.GHOST_PORTAL)) return true;
		record(world, pos);
		w.destroyBlock(pos, false, player);
		return false;
	}

	/** The other half of a door, bed or tall cupboard that the player placed. */
	private static boolean placedPartner(Level world, AmityPark.State st, BlockPos pos, BlockState state) {
		for (Direction d : Direction.values()) {
			BlockPos n = pos.relative(d);
			if (st.placed.contains(n.asLong()) && world.getBlockState(n).is(state.getBlock())) {
				st.placed.remove(n.asLong());
				return true;
			}
		}
		return false;
	}

	/** A player placed a block in town: it's theirs. */
	public static void onPlaced(Level world, BlockPos pos) {
		if (!(world instanceof ServerLevel w) || w != w.getServer().overworld()) return;
		AmityPark.State st = AmityPark.state(w.getServer());
		if (!AmityPark.inTown(st, pos)) return;
		st.placed.add(pos.asLong());
		st.setDirty();
	}

	public static void tick(MinecraftServer server) {
		now++;
		if (PENDING.isEmpty() || now % 10 != 0) return;
		ServerLevel w = server.overworld();
		List<Long> due = new ArrayList<>();
		for (var e : PENDING.long2ObjectEntrySet()) if (e.getValue().due() <= now) due.add(e.getLongKey());
		if (due.isEmpty()) return;
		due.sort(Comparator.comparingInt(l -> BlockPos.getY(l)));
		boolean sound = false;
		for (long key : due) {
			Entry e = PENDING.remove(key);
			BlockPos pos = BlockPos.of(key);
			if (!w.hasChunkAt(pos)) continue;
			BlockState cur = w.getBlockState(pos);
			if (cur.equals(e.state())) continue;
			if (!cur.isAir() && !cur.canBeReplaced()) continue;   // somebody put something there since
			if (!e.state().getCollisionShape(w, pos).isEmpty()
					&& !w.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pos), en -> en instanceof net.minecraft.world.entity.LivingEntity).isEmpty()) {
				PENDING.put(key, new Entry(e.state(), e.nbt(), now + 40));   // someone's standing there: try again in a moment
				continue;
			}
			w.setBlock(pos, e.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			if (e.nbt() != null) {
				BlockEntity be = w.getBlockEntity(pos);
				if (be != null) {
					be.load(e.nbt());
					be.setChanged();
					w.sendBlockUpdated(pos, e.state(), e.state(), Block.UPDATE_CLIENTS);
				}
			}
			w.sendParticles(com.phantompowers.GhostPowers.GREEN, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.01);
			if (!sound) {
				sound = true;
				w.playSound(null, pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 1.4f);
			}
		}
	}

	public static void clear() {
		PENDING.clear();
	}
}
