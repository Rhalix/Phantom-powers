package com.phantompowers;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Prototype Ghost Portal, placed on the ground. It faces you when you put it down; right-click it to switch it on. */
public class PrototypePortalBlock extends HorizontalDirectionalBlock {
	private static final VoxelShape NS = Block.box(1, 0, 4, 15, 16, 12);
	private static final VoxelShape EW = Block.box(4, 0, 1, 12, 16, 15);

	public PrototypePortalBlock(Properties settings) {
		super(settings);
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
		return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW;
	}

	/** Keeps the little vortex in its frame swirling, with the odd spark. */
	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, net.minecraft.util.RandomSource random) {
		Direction f = state.getValue(FACING);
		net.minecraft.world.phys.Vec3 along = f.getAxis() == Direction.Axis.Z ? new net.minecraft.world.phys.Vec3(1, 0, 0) : new net.minecraft.world.phys.Vec3(0, 0, 1);
		PortalSwirls.report(net.minecraft.world.phys.Vec3.atCenterOf(pos), along, 0.25, 0.375, true, world.getGameTime());
		if (random.nextInt(3) == 0) world.addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
				pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6, pos.getY() + 0.9, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0, 0.02, 0);
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		if (world.isClientSide) return InteractionResult.SUCCESS;
		if (player instanceof ServerPlayer sp) {
			Direction facing = state.getValue(FACING);
			// it needs a little room in front to blast you across
			if (!world.getBlockState(pos.relative(facing)).getCollisionShape(world, pos.relative(facing)).isEmpty()
					|| !world.getBlockState(pos.relative(facing, 2)).getCollisionShape(world, pos.relative(facing, 2)).isEmpty()) {
				GhostPowers.bar(sp, "Clear some space in front of the portal first.", ChatFormatting.YELLOW);
				return InteractionResult.CONSUME;
			}
			DarkPowers.startPortalCutscene(sp, pos, facing);
		}
		return InteractionResult.CONSUME;
	}
}
