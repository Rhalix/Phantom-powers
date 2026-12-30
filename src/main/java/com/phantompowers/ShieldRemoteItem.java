package com.phantompowers;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Shield Remote: right-click Ecto-Shield Emitters to link them, then right-click anywhere to raise or drop the
 * dome. Sneak + right-click in the air to forget every link.
 */
public class ShieldRemoteItem extends Item {
	public static final int RANGE = 160;

	public ShieldRemoteItem(Properties settings) {
		super(settings);
	}

	private static CompoundTag data(ItemStack stack) {
		CustomData c = com.phantompowers.compat.CustomData.getOrNull(stack);
		return c == null ? new CompoundTag() : c.copyTag();
	}

	private static void save(ItemStack stack, CompoundTag n) {
		com.phantompowers.compat.CustomData.set(stack, CustomData.of(n));
	}

	public static List<BlockPos> links(ItemStack stack) {
		List<BlockPos> out = new ArrayList<>();
		for (long l : data(stack).getLongArray("Links")) out.add(BlockPos.of(l));
		return out;
	}

	/** Each remote gets its own network id the first time it links something. */
	public static int net(ItemStack stack) {
		CompoundTag n = data(stack);
		if (!n.contains("Net")) {
			n.putInt("Net", (int) (Math.random() * Integer.MAX_VALUE) | 1);
			save(stack, n);
		}
		return n.getInt("Net");
	}

	public static boolean link(ItemStack stack, Level world, BlockPos pos) {
		CompoundTag n = data(stack);
		String dim = world.dimension().location().toString();
		List<BlockPos> list = links(stack);
		if (!dim.equals(n.getString("Dim"))) list.clear();
		boolean added;
		if (list.contains(pos)) {
			list.remove(pos);
			added = false;
		} else {
			if (list.size() >= ShieldDomes.MAX_EMITTERS) return false;
			list.add(pos.immutable());
			added = true;
		}
		n.putString("Dim", dim);
		n.putLongArray("Links", list.stream().mapToLong(BlockPos::asLong).toArray());
		save(stack, n);
		net(stack);
		return added;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level w = ctx.getLevel();
		if (!w.getBlockState(ctx.getClickedPos()).is(ModBlocks.SHIELD_EMITTER)) return InteractionResult.PASS;
		Player p = ctx.getPlayer();
		if (!w.isClientSide && p != null) {
			ItemStack stack = ctx.getItemInHand();
			int before = links(stack).size();
			boolean added = link(stack, w, ctx.getClickedPos());
			int now = links(stack).size();
			if (added) {
				p.displayClientMessage(Component.literal("Emitter linked (" + now + "/" + ShieldDomes.MAX_EMITTERS + "). Right-click the air to raise the dome.").withStyle(ChatFormatting.GREEN), true);
				w.playSound(null, ctx.getClickedPos(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.8f, 1.6f);
			} else if (now < before) {
				p.displayClientMessage(Component.literal("Emitter unlinked (" + now + " left).").withStyle(ChatFormatting.YELLOW), true);
				w.playSound(null, ctx.getClickedPos(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.8f, 0.8f);
			} else {
				p.displayClientMessage(Component.literal("This remote is already linked to " + ShieldDomes.MAX_EMITTERS + " emitters.").withStyle(ChatFormatting.RED), true);
			}
			// Re-shape a dome that's already up
			int id = net(stack);
			if (ShieldDomes.isUp(id)) ShieldDomes.raise((ServerLevel) w, id, links(stack));
		}
		return InteractionResult.sidedSuccess(w.isClientSide);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.success(stack);
		if (user.isShiftKeyDown()) {
			CompoundTag n = data(stack);
			n.remove("Links");
			save(stack, n);
			ShieldDomes.lower(world.getServer(), net(stack), true);
			user.displayClientMessage(Component.literal("All emitter links cleared.").withStyle(ChatFormatting.YELLOW), true);
			return InteractionResultHolder.success(stack);
		}
		toggle((ServerLevel) world, user, stack);
		user.getCooldowns().addCooldown(this, 10);
		return InteractionResultHolder.success(stack);
	}

	/** Press the big green button. */
	public static void toggle(ServerLevel world, Player user, ItemStack stack) {
		world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.8f, 1.5f);
		int id = net(stack);
		if (ShieldDomes.isUp(id)) {
			ShieldDomes.lower(world.getServer(), id, true);
			user.displayClientMessage(Component.literal("Ecto-Shield down.").withStyle(ChatFormatting.YELLOW), true);
			return;
		}
		List<BlockPos> links = links(stack);
		if (links.isEmpty()) {
			user.displayClientMessage(Component.literal("No emitters linked! Right-click Ecto-Shield Emitters with this remote first.").withStyle(ChatFormatting.RED), true);
			return;
		}
		if (!world.dimension().location().toString().equals(data(stack).getString("Dim"))) {
			user.displayClientMessage(Component.literal("Your emitters are in another dimension.").withStyle(ChatFormatting.RED), true);
			return;
		}
		BlockPos first = links.get(0);
		if (first.distToCenterSqr(user.position()) > (double) RANGE * RANGE) {
			user.displayClientMessage(Component.literal("Too far away from your emitters (" + RANGE + " block range).").withStyle(ChatFormatting.RED), true);
			return;
		}
		ShieldDomes.Dome d = ShieldDomes.raise(world, id, links);
		if (d == null) {
			user.displayClientMessage(Component.literal("None of the linked emitters are there any more.").withStyle(ChatFormatting.RED), true);
		} else {
			user.displayClientMessage(Component.literal("Ecto-Shield up! (" + d.emitters.size() + " emitters, " + Math.round(d.radius) + " block radius)").withStyle(ChatFormatting.GREEN), true);
		}
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return false;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		int n = links(stack).size();
		tooltip.add(Component.literal("Linked emitters: " + n).withStyle(n > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY));
		tooltip.add(Component.literal("Right-click an emitter: link / unlink").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Right-click the air: raise / drop the dome").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Sneak + right-click the air: clear links").withStyle(ChatFormatting.DARK_GRAY));
	}
}
