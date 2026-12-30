package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Ecto-Shield Emitter: a little tripod pylon with an ecto crystal on top. Place a few around your base, link them
 * to a Shield Remote, and press the remote to raise a green dome that ghosts can't get through.
 */
public class ShieldEmitterBlock extends Block {
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(2, 0, 2, 14, 3, 14),
			Block.box(5, 3, 5, 11, 12, 11),
			Block.box(4, 12, 4, 12, 16, 12));

	public ShieldEmitterBlock(Properties settings) {
		super(settings);
		registerDefaultState(getStateDefinition().any().setValue(ACTIVE, false));
	}


	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ACTIVE);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && world instanceof ServerLevel sw) ShieldDomes.onEmitterGone(sw, pos);
		super.onRemove(state, world, pos, newState, moved);
	}

	/** No remote handy? Right-click an emitter with an empty hand to raise / drop a dome over every emitter nearby. */
	@Override
	public net.minecraft.world.InteractionResult use(BlockState state, Level world, BlockPos pos, net.minecraft.world.entity.player.Player player,
			net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
		if (!player.getMainHandItem().isEmpty()) return net.minecraft.world.InteractionResult.PASS;
		if (!(world instanceof ServerLevel sw)) return net.minecraft.world.InteractionResult.SUCCESS;
		ShieldDomes.Dome up = ShieldDomes.containing(sw, pos);
		if (up != null) {
			ShieldDomes.lower(sw.getServer(), up.id, true);
			player.displayClientMessage(Component.literal("Ecto-Shield down.").withStyle(ChatFormatting.YELLOW), true);
			return net.minecraft.world.InteractionResult.CONSUME;
		}
		List<BlockPos> found = new java.util.ArrayList<>();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int r = 20;
		for (int dx = -r; dx <= r && found.size() < ShieldDomes.MAX_EMITTERS; dx++)
			for (int dy = -6; dy <= 6; dy++)
				for (int dz = -r; dz <= r; dz++) {
					m.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
					if (sw.getBlockState(m).is(this) && found.size() < ShieldDomes.MAX_EMITTERS) found.add(m.immutable());
				}
		ShieldDomes.Dome d = ShieldDomes.raise(sw, pos.hashCode() | 1, found);
		if (d != null) player.displayClientMessage(Component.literal("Ecto-Shield up! (" + d.emitters.size() + " emitters nearby, " + Math.round(d.radius)
				+ " block radius). Right-click an emitter again, or use a Shield Remote, to drop it.").withStyle(ChatFormatting.GREEN), true);
		return net.minecraft.world.InteractionResult.CONSUME;
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		if (!state.getValue(ACTIVE)) {
			if (random.nextInt(4) == 0) world.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5, 0, 0.02, 0);
			return;
		}
		for (int i = 0; i < 2; i++) {
			world.addParticle(ParticleTypes.GLOW, pos.getX() + 0.5 + random.nextGaussian() * 0.15, pos.getY() + 1.0, pos.getZ() + 0.5 + random.nextGaussian() * 0.15, 0, 0.06, 0);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.BlockGetter context, List<Component> tooltip, TooltipFlag options) {
		tooltip.add(Component.literal("Place a few around your base (or just around you)").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Right-click one (empty hand) to raise a dome over all emitters nearby").withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(Component.literal("Or link them to a Shield Remote to switch it from anywhere").withStyle(ChatFormatting.DARK_GRAY));
	}
}
