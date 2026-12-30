package com.phantompowers.world;

import com.mojang.serialization.Codec;
import com.phantompowers.ModBlocks;
import com.phantompowers.PhantomMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Decorations for the Ghost Zone biomes: ice spires, dead shadow trees, crystal clusters and haunted ruins. */
public final class GhostZoneFeatures {
	private GhostZoneFeatures() {}

	public static void init() {
		com.phantompowers.compat.Reg.register(BuiltInRegistries.FEATURE, PhantomMod.id("ice_spire"), new IceSpire(NoneFeatureConfiguration.CODEC));
		com.phantompowers.compat.Reg.register(BuiltInRegistries.FEATURE, PhantomMod.id("shadow_tree"), new ShadowTree(NoneFeatureConfiguration.CODEC));
		com.phantompowers.compat.Reg.register(BuiltInRegistries.FEATURE, PhantomMod.id("crystal_cluster"), new CrystalCluster(NoneFeatureConfiguration.CODEC));
		com.phantompowers.compat.Reg.register(BuiltInRegistries.FEATURE, PhantomMod.id("ghost_ruin"), new GhostRuin(NoneFeatureConfiguration.CODEC));
		com.phantompowers.compat.Reg.register(BuiltInRegistries.FEATURE, PhantomMod.id("ecto_bloom"), new EctoBloom(NoneFeatureConfiguration.CODEC));
	}

	private static final int FLAGS = Block.UPDATE_CLIENTS;

	/** Find solid ground at or just below the origin (the heightmap puts us on top of the highest island). */
	static BlockPos ground(WorldGenLevel w, BlockPos origin) {
		BlockPos p = origin;
		for (int i = 0; i < 6 && w.isEmptyBlock(p.below()); i++) p = p.below();
		return w.isEmptyBlock(p.below()) ? null : p;
	}

	static void set(WorldGenLevel w, BlockPos p, BlockState s) {
		if (w.isEmptyBlock(p) || w.getBlockState(p).canBeReplaced()) w.setBlock(p, s, FLAGS);
	}

	/** Frostbite Tundra: a jagged cone of packed and blue ice with glowing frost veins. */
	static class IceSpire extends Feature<NoneFeatureConfiguration> {
		IceSpire(Codec<NoneFeatureConfiguration> c) {
			super(c);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			WorldGenLevel w = ctx.level();
			RandomSource r = ctx.random();
			BlockPos base = ground(w, ctx.origin());
			if (base == null) return false;
			int h = 6 + r.nextInt(10);
			double rad = 1.6 + r.nextDouble() * 1.6;
			double lx = (r.nextDouble() - 0.5) * 0.4, lz = (r.nextDouble() - 0.5) * 0.4;
			for (int y = -1; y < h; y++) {
				double k = 1.0 - Math.max(0, y) / (double) h;
				double rr = rad * k + 0.3;
				int cx = (int) Math.round(lx * y), cz = (int) Math.round(lz * y);
				int ri = (int) Math.ceil(rr);
				for (int dx = -ri; dx <= ri; dx++) for (int dz = -ri; dz <= ri; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d > rr + (r.nextDouble() - 0.5) * 0.5) continue;
					BlockState s = d < rr * 0.35 ? Blocks.BLUE_ICE.defaultBlockState()
							: r.nextInt(9) == 0 ? ModBlocks.FROST_ECTO.defaultBlockState() : Blocks.PACKED_ICE.defaultBlockState();
					set(w, base.offset(cx + dx, y, cz + dz), s);
				}
			}
			// snow drifting around the foot
			for (int i = 0; i < 10; i++) {
				BlockPos p = base.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
				if (w.isEmptyBlock(p) && !w.isEmptyBlock(p.below())) w.setBlock(p, Blocks.SNOW.defaultBlockState(), FLAGS);
			}
			return true;
		}
	}

	/** Shadow Thicket: a crooked dead tree with clawing branches, cobwebs and a hanging soul lantern. */
	static class ShadowTree extends Feature<NoneFeatureConfiguration> {
		ShadowTree(Codec<NoneFeatureConfiguration> c) {
			super(c);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			WorldGenLevel w = ctx.level();
			RandomSource r = ctx.random();
			BlockPos base = ground(w, ctx.origin());
			if (base == null) return false;
			BlockState log = (r.nextBoolean() ? Blocks.DARK_OAK_LOG : Blocks.STRIPPED_DARK_OAK_LOG).defaultBlockState();
			BlockState wood = Blocks.DARK_OAK_WOOD.defaultBlockState();
			int h = 5 + r.nextInt(5);
			BlockPos p = base;
			for (int y = 0; y < h; y++) {
				set(w, p, log);
				if (y > 1 && r.nextInt(3) == 0) {
					Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
					p = p.relative(d);
					set(w, p, wood);
				}
				p = p.above();
			}
			// branches clawing outward and up
			int branches = 2 + r.nextInt(3);
			for (int b = 0; b < branches; b++) {
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
				BlockPos q = p.below(r.nextInt(3) + 1);
				int len = 2 + r.nextInt(3);
				for (int i = 0; i < len; i++) {
					q = q.relative(d);
					if (r.nextInt(2) == 0) q = q.above();
					set(w, q, wood);
				}
				if (r.nextInt(2) == 0) set(w, q.relative(d), Blocks.COBWEB.defaultBlockState());
				else if (w.isEmptyBlock(q.below())) w.setBlock(q.below(), Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), FLAGS);
			}
			for (int i = 0; i < 6; i++) {
				BlockPos g = base.offset(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
				if (w.isEmptyBlock(g) && !w.isEmptyBlock(g.below()) && r.nextInt(3) == 0) w.setBlock(g, Blocks.DEAD_BUSH.defaultBlockState(), FLAGS);
			}
			return true;
		}
	}

	/** Crystal Spires: tall leaning shards of glowing spectral crystal and amethyst. */
	static class CrystalCluster extends Feature<NoneFeatureConfiguration> {
		CrystalCluster(Codec<NoneFeatureConfiguration> c) {
			super(c);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			WorldGenLevel w = ctx.level();
			RandomSource r = ctx.random();
			BlockPos base = ground(w, ctx.origin());
			if (base == null) return false;
			int shards = 3 + r.nextInt(4);
			for (int s = 0; s < shards; s++) {
				double ax = (r.nextDouble() - 0.5) * 0.9, az = (r.nextDouble() - 0.5) * 0.9;
				int len = 4 + r.nextInt(s == 0 ? 12 : 7);
				double thick = s == 0 ? 1.6 : 0.9;
				BlockPos start = base.offset(r.nextInt(3) - 1, -1, r.nextInt(3) - 1);
				for (int i = 0; i < len; i++) {
					double k = 1 - i / (double) len;
					double rr = thick * k + 0.2;
					int ri = (int) Math.ceil(rr);
					for (int dx = -ri; dx <= ri; dx++) for (int dz = -ri; dz <= ri; dz++) {
						if (dx * dx + dz * dz > rr * rr + 0.3) continue;
						BlockPos q = start.offset((int) Math.round(ax * i) + dx, i, (int) Math.round(az * i) + dz);
						set(w, q, (i + dx + dz) % 3 == 0 ? Blocks.AMETHYST_BLOCK.defaultBlockState() : ModBlocks.SPECTRAL_CRYSTAL.defaultBlockState());
					}
				}
			}
			for (int i = 0; i < 5; i++) {
				BlockPos g = base.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
				if (w.isEmptyBlock(g) && !w.isEmptyBlock(g.below())) w.setBlock(g, Blocks.AMETHYST_CLUSTER.defaultBlockState(), FLAGS);
			}
			return true;
		}
	}

	/** Wailing Wastes: broken haunted pillars, crooked gravestones and soul fire. */
	static class GhostRuin extends Feature<NoneFeatureConfiguration> {
		GhostRuin(Codec<NoneFeatureConfiguration> c) {
			super(c);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			WorldGenLevel w = ctx.level();
			RandomSource r = ctx.random();
			BlockPos base = ground(w, ctx.origin());
			if (base == null) return false;
			BlockState[] bricks = {Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
					Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState()};
			if (r.nextBoolean()) {
				int pillars = 1 + r.nextInt(3);
				for (int i = 0; i < pillars; i++) {
					BlockPos p = base.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
					p = ground(w, p.above(2));
					if (p == null) continue;
					int h = 2 + r.nextInt(5);
					for (int y = 0; y < h; y++) set(w, p.above(y), bricks[r.nextInt(bricks.length)]);
					if (r.nextInt(2) == 0) set(w, p.above(h), Blocks.SOUL_LANTERN.defaultBlockState());
				}
			} else {
				int graves = 2 + r.nextInt(4);
				for (int i = 0; i < graves; i++) {
					BlockPos p = ground(w, base.offset(r.nextInt(9) - 4, 2, r.nextInt(9) - 4));
					if (p == null) continue;
					set(w, p, Blocks.COBBLESTONE_WALL.defaultBlockState());
					set(w, p.above(), Blocks.STONE_BRICK_SLAB.defaultBlockState());
					if (r.nextInt(3) == 0 && w.getBlockState(p.below()).is(Blocks.SOUL_SOIL)) {
						BlockPos f = p.offset(1, 0, 0);
						if (w.isEmptyBlock(f)) w.setBlock(f, Blocks.SOUL_FIRE.defaultBlockState(), FLAGS);
					}
				}
			}
			for (int i = 0; i < 4; i++) {
				BlockPos g = ground(w, base.offset(r.nextInt(9) - 4, 2, r.nextInt(9) - 4));
				if (g != null && r.nextInt(2) == 0) set(w, g, Blocks.BONE_BLOCK.defaultBlockState());
			}
			return true;
		}
	}

	/** Ecto Wilds: little glowing mounds of ecto crystal and warped growth. */
	static class EctoBloom extends Feature<NoneFeatureConfiguration> {
		EctoBloom(Codec<NoneFeatureConfiguration> c) {
			super(c);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			WorldGenLevel w = ctx.level();
			RandomSource r = ctx.random();
			BlockPos base = ground(w, ctx.origin());
			if (base == null) return false;
			for (int i = 0; i < 8; i++) {
				BlockPos g = ground(w, base.offset(r.nextInt(7) - 3, 2, r.nextInt(7) - 3));
				if (g == null) continue;
				int k = r.nextInt(4);
				if (k == 0) set(w, g, Blocks.SHROOMLIGHT.defaultBlockState());
				else if (k == 1) {
					set(w, g, Blocks.WARPED_STEM.defaultBlockState());
					set(w, g.above(), Blocks.WARPED_WART_BLOCK.defaultBlockState());
				} else set(w, g, Blocks.SEA_LANTERN.defaultBlockState());
			}
			return true;
		}
	}
}
