package com.phantompowers.world;

import com.phantompowers.ModBlocks;
import com.phantompowers.ModEntities;
import com.phantompowers.entity.DoloraEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dolora's Gloom Manor: a lonely floating island with a dark, purple-glassed manor. Inside is her "counseling office",
 * a big gloomy hall with a fainting couch, a desk, bookshelves and soul-lantern chandeliers... and her, waiting.
 */
public final class GloomManor {
	private GloomManor() {}

	private static void set(ServerLevel w, BlockPos c, int x, int y, int z, BlockState s) {
		w.setBlock(c.offset(x, y, z), s, Block.UPDATE_CLIENTS);
	}

	public static DoloraEntity build(ServerLevel w, BlockPos c, RandomSource r) {
		BlockState air = Blocks.AIR.defaultBlockState();
		final int ISL = 20, H = 11, HALF = 9;
		// island
		for (int x = -ISL; x <= ISL; x++)
			for (int z = -ISL; z <= ISL; z++) {
				double d = Math.sqrt(x * x + z * z) + r.nextDouble() * 1.5;
				if (d > ISL) continue;
				set(w, c, x, -1, z, ModBlocks.SHADOW_GRASS.defaultBlockState());
				int depth = 2 + (int) ((ISL - d) * 0.5);
				for (int y = -2; y >= -1 - depth; y--) set(w, c, x, y, z, y > -4 ? Blocks.SOUL_SOIL.defaultBlockState() : ModBlocks.ECTO_STONE.defaultBlockState());
				for (int y = 0; y <= H + 6; y++) set(w, c, x, y, z, air);
			}
		// floor: checkered dark oak and purple carpet aisle
		for (int x = -HALF; x <= HALF; x++)
			for (int z = -HALF; z <= HALF; z++) {
				set(w, c, x, -1, z, ((x + z) & 1) == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
				if (Math.abs(x) <= 1 && z > -HALF) set(w, c, x, 0, z, Blocks.PURPLE_CARPET.defaultBlockState());
			}
		// walls: deepslate brick pillars, purple and black stained glass windows
		for (int y = 0; y < H; y++)
			for (int i = -HALF; i <= HALF; i++) {
				boolean pillar = Math.abs(i) == HALF || i % 3 == 0;
				BlockState wall = pillar || y == 0 || y == H - 1 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState()
						: (y + i) % 4 == 0 ? Blocks.BLACK_STAINED_GLASS.defaultBlockState() : Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
				set(w, c, i, y, -HALF, wall);
				set(w, c, i, y, HALF, wall);
				set(w, c, -HALF, y, i, wall);
				set(w, c, HALF, y, i, wall);
			}
		// doorway at the front
		for (int y = 0; y < 4; y++) for (int x = -1; x <= 1; x++) set(w, c, x, y, HALF, air);
		// stepped roof
		for (int k = 0; k <= HALF; k++) {
			int y = H + k / 2;
			for (int i = -HALF + k; i <= HALF - k; i++) {
				set(w, c, i, y, -HALF + k, Blocks.DEEPSLATE_TILES.defaultBlockState());
				set(w, c, i, y, HALF - k, Blocks.DEEPSLATE_TILES.defaultBlockState());
				set(w, c, -HALF + k, y, i, Blocks.DEEPSLATE_TILES.defaultBlockState());
				set(w, c, HALF - k, y, i, Blocks.DEEPSLATE_TILES.defaultBlockState());
			}
		}
		// a little spire with a glowing crystal
		for (int y = H + 5; y < H + 9; y++) set(w, c, 0, y, 0, Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
		set(w, c, 0, H + 9, 0, ModBlocks.SPECTRAL_CRYSTAL.defaultBlockState());
		// chandeliers
		for (int[] p : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}, {0, 0}}) {
			set(w, c, p[0], H - 2, p[1], Blocks.CHAIN.defaultBlockState());
			set(w, c, p[0], H - 3, p[1], Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
		}
		// the "office" at the back: desk, couch, bookshelves
		for (int x = -3; x <= 3; x++) set(w, c, x, 0, -HALF + 1, Blocks.BOOKSHELF.defaultBlockState());
		for (int x = -3; x <= 3; x++) set(w, c, x, 1, -HALF + 1, Blocks.BOOKSHELF.defaultBlockState());
		for (int x = -2; x <= 2; x++) set(w, c, x, 0, -HALF + 3, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
		set(w, c, -1, 1, -HALF + 3, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
		set(w, c, 1, 1, -HALF + 3, Blocks.BREWING_STAND.defaultBlockState());
		for (int z = -2; z <= 2; z++) {
			set(w, c, -HALF + 1, 0, z, Blocks.PURPLE_WOOL.defaultBlockState());
			set(w, c, -HALF + 2, 0, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
		}
		for (int z = -6; z <= 6; z += 3) {
			set(w, c, HALF - 1, 0, z, Blocks.BOOKSHELF.defaultBlockState());
			set(w, c, HALF - 1, 1, z, Blocks.FLOWER_POT.defaultBlockState());
		}
		return spawnBoss(w, c);
	}

	public static DoloraEntity spawnBoss(ServerLevel w, BlockPos c) {
		DoloraEntity d = ModEntities.DOLORA.create(w);
		if (d == null) return null;
		d.moveTo(c.getX() + 0.5, c.getY(), c.getZ() - 4.5, 0, 0);
		d.setHome(c.offset(0, 1, 0), 9f);
		d.setPersistenceRequired();
		w.addFreshEntity(d);
		return d;
	}
}
