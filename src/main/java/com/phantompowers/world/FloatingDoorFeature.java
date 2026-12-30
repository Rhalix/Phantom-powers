package com.phantompowers.world;

import com.mojang.serialization.Codec;
import com.phantompowers.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** The floating doors drifting around the Ghost Zone, each on a little chunk of ecto rock. */
public class FloatingDoorFeature extends Feature<NoneFeatureConfiguration> {
	public FloatingDoorFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel world = context.level();
		BlockPos origin = context.origin();
		RandomSource random = context.random();

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = -3; dy <= 2; dy++) {
					if (!world.isEmptyBlock(origin.offset(dx, dy, dz))) return false;
				}
			}
		}

		Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Block door = random.nextBoolean() ? Blocks.CRIMSON_DOOR : Blocks.WARPED_DOOR;
		BlockState lower = door.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
		BlockState upper = lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);

		// A small floating rock to stand on in front of the door
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				world.setBlock(origin.offset(dx, -1, dz), ModBlocks.ECTO_GRASS.defaultBlockState(), Block.UPDATE_CLIENTS);
				if (random.nextInt(3) != 0) world.setBlock(origin.offset(dx, -2, dz), ModBlocks.ECTO_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
		if (random.nextBoolean()) world.setBlock(origin.below(3), ModBlocks.ECTO_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
		world.setBlock(origin, lower, Block.UPDATE_CLIENTS);
		world.setBlock(origin.above(), upper, Block.UPDATE_CLIENTS);
		return true;
	}
}
