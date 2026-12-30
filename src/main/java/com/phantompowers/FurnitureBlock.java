package com.phantompowers;

import com.phantompowers.entity.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Furniture: chairs, stools, sofas, tables, lamps, TVs, kitchen counters, fridges, desks, lockers, lab consoles.
 * Faces the way you place it; chairs, stools and sofas can be sat on (right-click with an empty hand).
 */
public class FurnitureBlock extends HorizontalDirectionalBlock {
	private final VoxelShape[] shapes = new VoxelShape[4];
	private final double seatHeight;   // < 0 = can't sit

	/** box = {x0, y0, z0, x1, y1, z1} in pixels, for the model facing north; it's turned to match the other facings. */
	public FurnitureBlock(Properties settings, double[] box, double seatHeight) {
		super(settings);
		double x0 = box[0], y0 = box[1], z0 = box[2], x1 = box[3], y1 = box[4], z1 = box[5];
		shapes[Direction.NORTH.get2DDataValue()] = Block.box(x0, y0, z0, x1, y1, z1);
		shapes[Direction.EAST.get2DDataValue()] = Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
		shapes[Direction.SOUTH.get2DDataValue()] = Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
		shapes[Direction.WEST.get2DDataValue()] = Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
		this.seatHeight = seatHeight;
		registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
	}


	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return shapes[state.getValue(FACING).get2DDataValue()];
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		if (seatHeight < 0 || !player.getMainHandItem().isEmpty() || player.isPassenger()) return InteractionResult.PASS;
		if (!(world instanceof ServerLevel sw)) return InteractionResult.SUCCESS;
		if (!sw.getEntitiesOfClass(SeatEntity.class, new AABB(pos), e -> true).isEmpty()) return InteractionResult.CONSUME;   // taken
		return sit(sw, pos, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}

	/** Sit someone (a player or a townsperson) down on the chair, stool or sofa here. False if it can't be sat on or is taken. */
	public static boolean sit(ServerLevel sw, BlockPos pos, net.minecraft.world.entity.LivingEntity who) {
		BlockState state = sw.getBlockState(pos);
		if (!(state.getBlock() instanceof FurnitureBlock f) || f.seatHeight < 0) return false;
		if (!sw.getEntitiesOfClass(SeatEntity.class, new AABB(pos), e -> true).isEmpty()) return false;
		SeatEntity seat = ModEntities.SEAT.create(sw);
		if (seat == null) return false;
		float yaw = state.getValue(FACING).toYRot();
		seat.moveTo(pos.getX() + 0.5, pos.getY() + f.seatHeight - 0.15, pos.getZ() + 0.5, yaw, 0);
		sw.addFreshEntity(seat);
		who.startRiding(seat, true);
		who.setYRot(yaw);
		who.setYBodyRot(yaw);
		who.setYHeadRot(yaw);
		return true;
	}

	/** Can people sit here? */
	public boolean seat() {
		return seatHeight >= 0;
	}
}
