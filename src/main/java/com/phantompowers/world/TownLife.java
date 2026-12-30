package com.phantompowers.world;

import com.phantompowers.FurnitureBlock;
import com.phantompowers.GhostFlags;
import com.phantompowers.ModBlocks;
import com.phantompowers.ModEntities;
import com.phantompowers.entity.SeatEntity;
import com.phantompowers.entity.TownspersonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import java.util.List;

/**
 * Amity Park is a lived-in town: wherever a player is in town, people are around them, eating at the Nasty Burger and
 * the dining tables, browsing the shelves in the shops, and strolling along the pavements and park paths. They come
 * and go as you move around, so the town never feels empty and never fills up.
 */
public final class TownLife {
	public static final String TAG = "phantom_ambient";
	static final int WALKERS = 9, SHOPPERS = 5, DINERS = 6, MOST = 22;
	private static final RandomSource R = RandomSource.create();

	private TownLife() {}

	public static void tick(MinecraftServer server) {
		int t = server.getTickCount();
		if (t % 20 != 7) return;
		AmityPark.State st = AmityPark.state(server);
		if (!st.built || AmityPark.building()) return;
		ServerLevel w = server.overworld();
		if (t % 100 == 7) cleanup(w);
		if (!w.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
		for (ServerPlayer p : w.players()) {
			if (p.isSpectator() || !AmityPark.inTown(st, p.blockPosition())) continue;
			populate(w, st.center, p);
		}
	}

	/** Townsfolk nobody is near any more go home (vanish). */
	private static void cleanup(ServerLevel w) {
		for (TownspersonEntity v : w.getEntities(EntityTypeTest.forClass(TownspersonEntity.class), v -> v.getTags().contains(TAG))) {
			if (GhostFlags.HOSTS.contains(v.getUUID())) continue;
			if (w.getNearestPlayer(v.getX(), v.getY(), v.getZ(), 96, false) == null) {
				v.stopRiding();
				v.discard();
			}
		}
	}

	private static void populate(ServerLevel w, BlockPos c, ServerPlayer p) {
		List<TownspersonEntity> near = w.getEntitiesOfClass(TownspersonEntity.class, p.getBoundingBox().inflate(64, 24, 64),
				v -> v.getTags().contains(TAG));
		if (near.size() >= MOST) return;
		int walk = 0, shop = 0, eat = 0;
		for (TownspersonEntity v : near) {
			switch (v.activity()) {
				case TownspersonEntity.EATING -> eat++;
				case TownspersonEntity.SHOPPING -> shop++;
				default -> walk++;
			}
		}
		int made = 0;
		for (int tries = 0; tries < 30 && made < 2; tries++) {
			int x = p.getBlockX() + R.nextInt(97) - 48, z = p.getBlockZ() + R.nextInt(97) - 48;
			int rx = x - c.getX(), rz = z - c.getZ();
			if (Math.abs(rx) > AmityPark500.HALF - 6 || Math.abs(rz) > AmityPark500.HALF - 6 || reserved(rx, rz)) continue;
			if (!w.areEntitiesLoaded(ChunkPos.asLong(x >> 4, z >> 4))) continue;
			int kind = R.nextInt(3);
			BlockPos at = null;
			int what = TownspersonEntity.WALKING;
			if (kind == 0 && eat < DINERS) {
				at = seat(w, c, x, z);
				what = TownspersonEntity.EATING;
			} else if (kind == 1 && shop < SHOPPERS) {
				at = shelf(w, c, x, z);
				what = TownspersonEntity.SHOPPING;
			} else if (walk < WALKERS) {
				at = pavement(w, c, x, z);
				// people don't pop up out of nowhere right next to you on the street
				if (at != null && at.distToCenterSqr(p.position()) < 18 * 18) at = null;
			}
			if (at == null || !spawn(w, at, what)) continue;
			made++;
			switch (what) {
				case TownspersonEntity.EATING -> eat++;
				case TownspersonEntity.SHOPPING -> shop++;
				default -> walk++;
			}
		}
	}

	/** Places where the story has its own people (Casper High and the Fenton house): no random visitors there. */
	static boolean reserved(int rx, int rz) {
		return (rx >= -102 && rx <= -20 && rz >= -102 && rz <= -56) || (rx >= 10 && rx <= 46 && rz >= -48 && rz <= -18);
	}

	private static boolean loaded(ServerLevel w, int x, int z) {
		return w.areEntitiesLoaded(ChunkPos.asLong(x >> 4, z >> 4));
	}

	private static boolean taken(ServerLevel w, BlockPos pos) {
		return !w.getEntitiesOfClass(SeatEntity.class, new AABB(pos), e -> true).isEmpty()
				|| !w.getEntitiesOfClass(TownspersonEntity.class, new AABB(pos).inflate(0.4), e -> true).isEmpty();
	}

	/** A free chair, stool or sofa pulled up to a table or counter, on the ground or first floor. */
	static BlockPos seat(ServerLevel w, BlockPos c, int x, int z) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int floor : new int[]{0, 5}) {
			int y = c.getY() + floor;
			for (int dx = -5; dx <= 5; dx++)
				for (int dz = -5; dz <= 5; dz++) {
					if (!loaded(w, x + dx, z + dz)) continue;
					m.set(x + dx, y, z + dz);
					BlockState s = w.getBlockState(m);
					if (!(s.getBlock() instanceof FurnitureBlock f) || !f.seat()) continue;
					boolean table = false;
					for (Direction d : Direction.Plane.HORIZONTAL) {
						Block n = w.getBlockState(m.relative(d)).getBlock();
						if (n == ModBlocks.DINING_TABLE || n == ModBlocks.KITCHEN_COUNTER || n == ModBlocks.COFFEE_TABLE) table = true;
					}
					if (table && w.getBlockState(m.above()).isAir() && !taken(w, m)) return m.immutable();
				}
		}
		return null;
	}

	private static boolean shelfBlock(BlockState s) {
		return s.is(Blocks.BARREL) || s.is(Blocks.BOOKSHELF) || s.is(Blocks.COMPOSTER) || s.is(ModBlocks.BOOKCASE) || s.is(ModBlocks.FRIDGE);
	}

	/** Indoors, standing room next to shelves, barrels or bookcases (the shops, the mall and the library). */
	static BlockPos shelf(ServerLevel w, BlockPos c, int x, int z) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int floor : new int[]{0, 5}) {
			int y = c.getY() + floor;
			for (int dx = -4; dx <= 4; dx++)
				for (int dz = -4; dz <= 4; dz++) {
					if (!loaded(w, x + dx, z + dz)) continue;
					m.set(x + dx, y, z + dz);
					if (!w.getBlockState(m).isAir() || !w.getBlockState(m.above()).isAir()) continue;
					BlockState below = w.getBlockState(m.below());
					if (below.getCollisionShape(w, m.below()).isEmpty() || below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.SMOOTH_STONE)) continue;
					if (w.canSeeSky(m)) continue;
					int shelves = 0;
					for (Direction d : Direction.Plane.HORIZONTAL) if (shelfBlock(w.getBlockState(m.relative(d)))) shelves++;
					// a lone fridge in someone's kitchen isn't a shop
					boolean shop = shelves >= 2;
					for (Direction d : Direction.Plane.HORIZONTAL) {
						BlockState n = w.getBlockState(m.relative(d));
						if (shelfBlock(n) && !n.is(ModBlocks.FRIDGE)) shop = true;
					}
					if (shop && !taken(w, m)) return m.immutable();
				}
		}
		return null;
	}

	/** Open-air pavement or path at street level. */
	static BlockPos pavement(ServerLevel w, BlockPos c, int x, int z) {
		int y = c.getY();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int i = 0; i < 10; i++) {
			int px = x + R.nextInt(9) - 4, pz = z + R.nextInt(9) - 4;
			if (!loaded(w, px, pz)) continue;
			m.set(px, y, pz);
			BlockState below = w.getBlockState(m.below());
			if (!(below.is(Blocks.SMOOTH_STONE) || below.is(Blocks.GRAVEL))) continue;
			if (!w.getBlockState(m).getCollisionShape(w, m).isEmpty() || !w.getBlockState(m.above()).isAir()) continue;
			if (!w.canSeeSky(m)) continue;
			return m.immutable();
		}
		return null;
	}

	static boolean spawn(ServerLevel w, BlockPos at, int what) {
		TownspersonEntity v = ModEntities.TOWNSPERSON.create(w);
		if (v == null) return false;
		v.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, R.nextFloat() * 360f, 0f);
		v.finalizeSpawn(w, w.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
		v.addTag(TAG);
		v.startActivity(what, at);
		if (!w.addFreshEntity(v)) return false;
		if (what == TownspersonEntity.EATING && !FurnitureBlock.sit(w, at, v)) v.startActivity(TownspersonEntity.WALKING, at);
		return true;
	}
}
