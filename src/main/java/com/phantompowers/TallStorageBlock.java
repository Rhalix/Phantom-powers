package com.phantompowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Two-block-tall furniture you can open and store things in (fridge, locker). */
public class TallStorageBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	private final VoxelShape[] shapes = new VoxelShape[4];
	private final SoundEvent openSound;

	/** box = {x0, z0, x1, z1} in pixels for the block facing north. */
	public TallStorageBlock(Properties settings, double[] box, SoundEvent openSound) {
		super(settings);
		double x0 = box[0], z0 = box[1], x1 = box[2], z1 = box[3];
		shapes[Direction.NORTH.get2DDataValue()] = Block.box(x0, 0, z0, x1, 16, z1);
		shapes[Direction.EAST.get2DDataValue()] = Block.box(16 - z1, 0, x0, 16 - z0, 16, x1);
		shapes[Direction.SOUTH.get2DDataValue()] = Block.box(16 - x1, 0, 16 - z1, 16 - x0, 16, 16 - z0);
		shapes[Direction.WEST.get2DDataValue()] = Block.box(z0, 0, 16 - x1, z1, 16, 16 - x0);
		this.openSound = openSound;
		registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
	}


	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return shapes[state.getValue(FACING).get2DDataValue()];
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockPos pos = ctx.getClickedPos();
		Level w = ctx.getLevel();
		if (pos.getY() >= w.getMaxBuildHeight() - 1 || !w.getBlockState(pos.above()).canBeReplaced(ctx)) return null;
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(HALF, DoubleBlockHalf.LOWER);
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		world.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		if (state.getValue(HALF) == DoubleBlockHalf.LOWER) return true;
		BlockState below = world.getBlockState(pos.below());
		return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		DoubleBlockHalf half = state.getValue(HALF);
		if (direction.getAxis() == Direction.Axis.Y && (half == DoubleBlockHalf.LOWER) == (direction == Direction.UP)) {
			// the other half went missing: this half goes too
			if (!neighborState.is(this) || neighborState.getValue(HALF) == half) return Blocks.AIR.defaultBlockState();
		}
		return state;
	}

	@Override
	public void playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
		// breaking the top in creative shouldn't drop the bottom
		if (!world.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			BlockPos below = pos.below();
			BlockState b = world.getBlockState(below);
			if (b.is(this) && b.getValue(HALF) == DoubleBlockHalf.LOWER) {
				world.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				world.levelEvent(player, 2001, below, Block.getId(b));
			}
		}
		super.playerWillDestroy(world, pos, state, player);
	}

	private static BlockPos bottom(BlockState state, BlockPos pos) {
		return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		if (world.isClientSide) return InteractionResult.SUCCESS;
		BlockPos at = bottom(state, pos);
		if (world.getBlockEntity(at) instanceof FurnitureStorageBlockEntity be) {
			player.openMenu(be);
			world.playSound(null, at, openSound, SoundSource.BLOCKS, 0.7f, 1.0f);
		}
		return InteractionResult.CONSUME;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && world.getBlockEntity(pos) instanceof FurnitureStorageBlockEntity be) {
			Containers.dropContents(world, pos, be.inventory);
			world.updateNeighbourForOutputSignal(pos, this);
		}
		super.onRemove(state, world, pos, newState, moved);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new FurnitureStorageBlockEntity(pos, state) : null;
	}
}
