package com.phantompowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class GhostPortalBlock extends Block {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

	private static final VoxelShape X_SHAPE = Block.box(0, 0, 6, 16, 16, 10);
	private static final VoxelShape Z_SHAPE = Block.box(6, 0, 0, 10, 16, 16);
	private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(0.2f, 1.0f, 0.35f), 1.0f);

	public GhostPortalBlock(Properties settings) {
		super(settings);
		registerDefaultState(getStateDefinition().any().setValue(AXIS, Direction.Axis.X));
	}


	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return state.getValue(AXIS) == Direction.Axis.Z ? Z_SHAPE : X_SHAPE;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	/** A frame block (or a bit of the portal) next to it went missing: check again next tick, then shut down. */
	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if (!world.isClientSide() && inPlane(state, direction) && !holds(neighborState)) world.scheduleTick(pos, this, 2);
		return state;
	}

	@Override
	public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		for (Direction d : Direction.values()) {
			if (inPlane(state, d) && !holds(world.getBlockState(pos.relative(d)))) {
				PortalLogic.shutDown(world, pos);
				return;
			}
		}
	}

	private static boolean inPlane(BlockState state, Direction d) {
		if (d.getAxis() == Direction.Axis.Y) return true;
		return d.getAxis() == state.getValue(AXIS);
	}

	private static boolean holds(BlockState s) {
		return s.getBlock() instanceof GhostPortalBlock || s.is(ModBlocks.PORTAL_FRAME) || s.is(ModBlocks.HAZARD_PLATING);
	}

	@Override
	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
		if (!world.isClientSide && entity instanceof ServerPlayer player) {
			PortalLogic.requestTravel(player, pos);
		}
	}

	private static final DustParticleOptions GREEN_BIG = new DustParticleOptions(new Vector3f(0.35f, 1.0f, 0.5f), 1.6f);
	private static final DustParticleOptions GREEN_SMALL = new DustParticleOptions(new Vector3f(0.6f, 1.0f, 0.7f), 0.6f);
	private static final DustParticleOptions DARK = new DustParticleOptions(new Vector3f(0.05f, 0.45f, 0.15f), 1.2f);

	/**
	 * A churning vortex of ecto energy: swirling motes that spiral across the surface, wisps drifting out of
	 * the portal, crackling sparks, rising soul flames and the low hum of the Ghost Zone.
	 */
	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		boolean xAxis = state.getValue(AXIS) == Direction.Axis.X;
		double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;
		long t = world.getGameTime();
		PortalSwirls.reportGhostPortal(world, pos, state, xAxis);
		// Swirl: motes circling in the portal plane
		for (int i = 0; i < 3; i++) {
			double a = random.nextDouble() * Math.PI * 2;
			double r = 0.15 + random.nextDouble() * 0.45;
			double ox = Math.cos(a) * r, oy = Math.sin(a) * r;
			double spin = 0.06;
			double vx = -Math.sin(a) * spin, vy = Math.cos(a) * spin;
			double x = xAxis ? cx + ox : cx + (random.nextDouble() - 0.5) * 0.2;
			double z = xAxis ? cz + (random.nextDouble() - 0.5) * 0.2 : cz + ox;
			world.addParticle(i == 0 ? GREEN_BIG : i == 1 ? GREEN : DARK, x, cy + oy, z,
					xAxis ? vx : 0, vy, xAxis ? 0 : vx);
		}
		// Wisps drifting out of both faces
		if (random.nextInt(3) == 0) {
			double out = (random.nextBoolean() ? 1 : -1) * (0.02 + random.nextDouble() * 0.04);
			world.addParticle(GREEN_SMALL, cx + (random.nextDouble() - 0.5), cy + (random.nextDouble() - 0.5), cz + (random.nextDouble() - 0.5),
					xAxis ? 0 : out, 0.01, xAxis ? out : 0);
		}
		if (random.nextInt(6) == 0) {
			double out = (random.nextBoolean() ? 1 : -1) * 0.03;
			world.addParticle(ParticleTypes.END_ROD, cx + (random.nextDouble() - 0.5) * 0.8, cy + (random.nextDouble() - 0.5) * 0.8,
					cz + (random.nextDouble() - 0.5) * 0.8, xAxis ? 0 : out, 0.005, xAxis ? out : 0);
		}
		// Crackling sparks at the edges, now and then a jolt
		if (random.nextInt(5) == 0) {
			world.addParticle(ParticleTypes.ELECTRIC_SPARK, cx + (random.nextDouble() - 0.5), cy + (random.nextDouble() - 0.5),
					cz + (random.nextDouble() - 0.5), (random.nextDouble() - 0.5) * 0.3, (random.nextDouble() - 0.5) * 0.3, (random.nextDouble() - 0.5) * 0.3);
		}
		if (random.nextInt(10) == 0) {
			world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, cx + (random.nextDouble() - 0.5) * 0.6, cy - 0.4,
					cz + (random.nextDouble() - 0.5) * 0.6, 0, 0.02, 0);
		}
		if (random.nextInt(14) == 0) {
			world.addParticle(ParticleTypes.GLOW, cx + (random.nextDouble() - 0.5), cy + (random.nextDouble() - 0.5), cz + (random.nextDouble() - 0.5), 0, 0.02, 0);
		}
		if ((t + pos.hashCode()) % 80 == 0 && random.nextInt(4) == 0) {
			world.playLocalSound(cx, cy, cz, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.25f, 0.5f + random.nextFloat() * 0.2f, false);
		}
	}
}
