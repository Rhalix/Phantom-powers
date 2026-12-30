package com.phantompowers.world;

import com.phantompowers.ModBlocks;
import com.phantompowers.ModEntities;
import com.phantompowers.entity.VoltageEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Voltage's floating concert stage: a big stage, speaker towers, a lighting rig and a mosh pit. */
public final class ConcertStage {
	private ConcertStage() {}

	public static VoltageEntity build(ServerLevel w, BlockPos c, RandomSource r) {
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int x = -24; x <= 24; x++)
			for (int z = -24; z <= 24; z++) {
				double d = Math.sqrt(x * x + z * z) + r.nextDouble() * 1.5;
				if (d > 24) continue;
				set(w, c, x, -1, z, ModBlocks.ECTO_GRASS.defaultBlockState());
				int depth = 2 + (int) ((24 - d) * 0.5);
				for (int y = -2; y >= -1 - depth; y--) set(w, c, x, y, z, ModBlocks.ECTO_STONE.defaultBlockState());
				for (int y = 0; y <= 16; y++) set(w, c, x, y, z, air);
			}
		// Mosh pit floor with light-up tiles
		for (int x = -16; x <= 16; x++)
			for (int z = -6; z <= 16; z++)
				set(w, c, x, -1, z, (Math.floorMod(x, 4) == 0 && Math.floorMod(z, 4) == 0)
						? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.POLISHED_BLACKSTONE.defaultBlockState());
		// Stage platform
		for (int x = -12; x <= 12; x++)
			for (int z = -16; z <= -7; z++)
				for (int y = 0; y <= 1; y++)
					set(w, c, x, y, z, y == 1 ? Blocks.BLACK_CONCRETE.defaultBlockState() : Blocks.GRAY_CONCRETE.defaultBlockState());
		for (int x = -12; x <= 12; x++) set(w, c, x, 1, -7, Blocks.PURPLE_CONCRETE.defaultBlockState());
		// Back wall with a lightning bolt in lights
		for (int x = -12; x <= 12; x++)
			for (int y = 2; y <= 9; y++) set(w, c, x, y, -16, Blocks.BLACK_CONCRETE.defaultBlockState());
		int[][] bolt = {{1, 9}, {0, 8}, {0, 7}, {-1, 6}, {1, 6}, {0, 5}, {1, 5}, {0, 4}, {-1, 3}};
		for (int[] p : bolt) set(w, c, p[0], p[1], -16, Blocks.GLOWSTONE.defaultBlockState());
		// Speaker towers
		for (int sx : new int[]{-11, 9}) {
			for (int x = 0; x < 3; x++)
				for (int z = 0; z < 3; z++)
					for (int y = 2; y <= 9; y++) {
						BlockState s = (y % 3 == 0 && x == 1) ? Blocks.NOTE_BLOCK.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
						if (z == 2 && y % 3 == 1 && x == 1) s = Blocks.JUKEBOX.defaultBlockState();
						set(w, c, sx + x, y, -14 + z, s);
					}
		}
		// Lighting rig overhead
		for (int x = -12; x <= 12; x++) set(w, c, x, 12, -9, Blocks.IRON_BARS.defaultBlockState());
		BlockState[] glass = {Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(), Blocks.PURPLE_STAINED_GLASS.defaultBlockState(),
				Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()};
		for (int x = -10; x <= 10; x += 4) {
			set(w, c, x, 11, -9, Blocks.GLOWSTONE.defaultBlockState());
			set(w, c, x, 10, -9, glass[Math.floorMod(x / 4, glass.length)]);
		}
		for (int y = 0; y <= 12; y++) {
			set(w, c, -13, y, -9, Blocks.IRON_BARS.defaultBlockState());
			set(w, c, 13, y, -9, Blocks.IRON_BARS.defaultBlockState());
		}
		// Backstage loot
		String[] loot = {"chests/bastion_treasure", "chests/ancient_city"};
		for (int i = 0; i < 2; i++) {
			int x = i == 0 ? -6 : 6;
			set(w, c, x, 2, -15, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
			BlockEntity be = w.getBlockEntity(c.offset(x, 2, -15));
			if (be instanceof RandomizableContainerBlockEntity lc) {
				lc.setLootTable(new ResourceLocation(loot[i]), r.nextLong());
			}
		}
		set(w, c, 0, 2, -14, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));

		VoltageEntity v = ModEntities.VOLTAGE.create(w);
		if (v != null) {
			v.moveTo(c.getX() + 0.5, c.getY() + 3, c.getZ() - 11.5, 0f, 0f);
			v.setHome(c.offset(0, 3, -4), 16f);
			v.setPersistenceRequired();
			w.addFreshEntity(v);
		}
		return v;
	}

	private static void set(ServerLevel w, BlockPos c, int x, int y, int z, BlockState s) {
		w.setBlock(c.offset(x, y, z), s, Block.UPDATE_CLIENTS);
	}
}
