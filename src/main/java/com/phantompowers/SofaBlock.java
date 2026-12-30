package com.phantompowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** A sofa that joins up with sofas beside it (facing the same way): arms only on the ends of the row. */
public class SofaBlock extends FurnitureBlock {
	public enum Shape implements StringRepresentable {
		/** On its own: both arms. */
		SINGLE("single"),
		/** End of a row with more sofa to the right: arm on the left only. */
		LEFT("left"),
		/** End of a row with more sofa to the left: arm on the right only. */
		RIGHT("right"),
		/** In the middle of a row: no arms. */
		MIDDLE("middle");

		private final String name;

		Shape(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

	public SofaBlock(Properties settings, double[] box, double seatHeight) {
		super(settings, box, seatHeight);
		registerDefaultState(defaultBlockState().setValue(SHAPE, Shape.SINGLE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SHAPE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState s = super.getStateForPlacement(ctx);
		return s == null ? null : s.setValue(SHAPE, shapeAt(ctx.getLevel(), ctx.getClickedPos(), s.getValue(FACING)));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if (direction.getAxis().isHorizontal()) return state.setValue(SHAPE, shapeAt(world, pos, state.getValue(FACING)));
		return state;
	}

	private boolean sofa(BlockGetter world, BlockPos p, Direction facing) {
		BlockState s = world.getBlockState(p);
		return s.getBlock() instanceof SofaBlock && s.getValue(FACING) == facing;
	}

	/** Which arms this sofa keeps, from the sofas beside it (left and right as you'd see them sitting in it). */
	public Shape shapeAt(BlockGetter world, BlockPos pos, Direction facing) {
		boolean left = sofa(world, pos.relative(facing.getCounterClockWise()), facing);
		boolean right = sofa(world, pos.relative(facing.getClockWise()), facing);
		return left && right ? Shape.MIDDLE : left ? Shape.RIGHT : right ? Shape.LEFT : Shape.SINGLE;
	}
}
