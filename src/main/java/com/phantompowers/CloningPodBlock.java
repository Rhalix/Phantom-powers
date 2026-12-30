package com.phantompowers;

import com.phantompowers.entity.PlayerCloneEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The Cloning Pod: a tall glass tube on a lab base. Use a DNA sample on it, pick whether you want a female or male
 * clone, and the tube fills with glowing ecto-fluid while your clone grows inside. It steps out as your ally.
 */
public class CloningPodBlock extends HorizontalDirectionalBlock {
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 31, 15);
	public static final int GROW_TICKS = 140, MAX_CLONES = 3;
	/** Set by the client: opens the "female or male?" screen for a pod. */
	public static Consumer<BlockPos> openChoice = pos -> {};

	private record Job(ServerLevel world, UUID owner, String name, boolean female, boolean dark, int[] ticks) {}

	private static final Map<BlockPos, Job> JOBS = new HashMap<>();

	public CloningPodBlock(Properties settings) {
		super(settings);
		registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
	}


	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ACTIVE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		// it's two blocks tall
		if (!ctx.getLevel().getBlockState(ctx.getClickedPos().above()).canBeReplaced()) return null;
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		ItemStack held = sampleIn(player);
		if (world.isClientSide) {
			if (held.is(ModItems.DNA_SAMPLE) && !state.getValue(ACTIVE)) openChoice.accept(pos);
			return InteractionResult.SUCCESS;
		}
		if (state.getValue(ACTIVE)) {
			player.displayClientMessage(Component.literal("A clone is already growing in this pod...").withStyle(ChatFormatting.GREEN), true);
		} else if (!held.is(ModItems.DNA_SAMPLE)) {
			player.displayClientMessage(Component.literal("Use a DNA Sample on the pod (take one with a DNA Sampler).").withStyle(ChatFormatting.YELLOW), true);
		}
		return InteractionResult.CONSUME;
	}

	/** A DNA sample in either hand (main hand first). */
	private static ItemStack sampleIn(Player p) {
		ItemStack main = p.getMainHandItem();
		return main.is(ModItems.DNA_SAMPLE) ? main : p.getOffhandItem();
	}

	/** Called when the player picks female or male on the screen. */
	public static void start(ServerPlayer p, BlockPos pos, boolean female) {
		ServerLevel w = p.serverLevel();
		BlockState state = w.getBlockState(pos);
		if (!(state.getBlock() instanceof CloningPodBlock) || state.getValue(ACTIVE) || p.distanceToSqr(Vec3.atCenterOf(pos)) > 64) return;
		ItemStack held = sampleIn(p);
		if (!held.is(ModItems.DNA_SAMPLE)) return;
		boolean dark = DnaSamplerItem.darkDna(held);
		UUID owner = DnaSamplerItem.owner(held);
		if (owner == null) owner = p.getUUID();
		String name = DnaSamplerItem.ownerName(held);
		if (name.isEmpty()) name = p.getName().getString();
		final UUID o = owner;
		int have = w.getEntitiesOfClass(PlayerCloneEntity.class, p.getBoundingBox().inflate(128), c -> o.equals(c.ownerId())).size();
		if (have >= MAX_CLONES) {
			p.displayClientMessage(Component.literal("You already have " + MAX_CLONES + " clones nearby. That's plenty!").withStyle(ChatFormatting.YELLOW), false);
			return;
		}
		com.phantompowers.compat.Stacks.consume(held, 1, p);
		w.setBlockAndUpdate(pos, state.setValue(ACTIVE, true));
		JOBS.put(pos.immutable(), new Job(w, owner, name, female, dark, new int[]{0}));
		w.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.2f, 0.6f);
		w.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.2f);
		p.displayClientMessage(Component.literal("The pod fills with ecto-fluid... your " + (dark ? "evil " : "") + (female ? "female" : "male") + " ghost clone is growing!").withStyle(ChatFormatting.GREEN), false);
	}

	public static void tick(MinecraftServer server) {
		Iterator<Map.Entry<BlockPos, Job>> it = JOBS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, Job> en = it.next();
			BlockPos pos = en.getKey();
			Job job = en.getValue();
			ServerLevel w = job.world();
			BlockState state = w.getBlockState(pos);
			if (!(state.getBlock() instanceof CloningPodBlock)) {
				it.remove();
				continue;
			}
			int t = ++job.ticks()[0];
			Vec3 c = Vec3.atBottomCenterOf(pos);
			if (t % 3 == 0) w.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, c.x, c.y + 0.3, c.z, 3, 0.2, 0.1, 0.2, 0.05);
			if (t % 2 == 0) w.sendParticles(GhostPowers.GREEN, c.x, c.y + 0.2 + (t % 40) / 22.0, c.z, 2, 0.2, 0.1, 0.2, 0);
			if (t % 20 == 0) w.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f);
			if (t % 30 == 15) w.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 1.9, c.z, 8, 0.3, 0.05, 0.3, 0.1);
			if (t == GROW_TICKS - 20) w.playSound(null, pos, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 1.2f, 1.2f);
			if (t >= GROW_TICKS) {
				it.remove();
				w.setBlockAndUpdate(pos, state.setValue(ACTIVE, false));
				Direction f = state.getValue(FACING);
				Vec3 out = c.add(f.getStepX() * 1.1, 0, f.getStepZ() * 1.1);
				PlayerCloneEntity clone = com.phantompowers.ModEntities.PLAYER_CLONE.create(w);
				if (clone == null) continue;
				clone.setup(job.owner(), job.name(), job.female(), job.dark());
				clone.moveTo(out.x, out.y, out.z, f.toYRot(), 0);
				w.addFreshEntity(clone);
				w.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 1, c.z, 30, 0.4, 0.8, 0.4, 0.05);
				w.sendParticles(GhostPowers.GREEN, out.x, out.y + 1, out.z, 40, 0.4, 0.8, 0.4, 0.05);
				w.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0f, 0.6f);
				w.playSound(null, pos, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS, 1.0f, 1.0f);
				ServerPlayer owner = w.getServer().getPlayerList().getPlayer(job.owner());
				if (owner != null) owner.displayClientMessage(Component.literal("Your clone has stepped out of the pod! It will follow you and fight with you. "
						+ "(Sneak + right-click it: stay / follow)").withStyle(ChatFormatting.GREEN), false);
			}
		}
	}
}
