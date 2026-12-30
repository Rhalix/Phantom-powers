package com.phantompowers;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;

/** Builds the full-size lab Ghost Portal (frame, hazard trim and the switch inside) right where you click. */
public class GhostPortalKitItem extends Item {
	public GhostPortalKitItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		if (!(ctx.getLevel() instanceof ServerLevel w)) return InteractionResult.SUCCESS;
		Player p = ctx.getPlayer();
		Direction facing = ctx.getHorizontalDirection();
		Direction.Axis axis = facing.getAxis() == Direction.Axis.Z ? Direction.Axis.X : Direction.Axis.Z;
		Direction along = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		BlockPos ground = ctx.getClickedPos().relative(ctx.getClickedFace() == Direction.UP ? Direction.UP : ctx.getClickedFace()).below();
		BlockPos base = ground.relative(along, -(PortalLogic.LAB_W + 1) / 2).above();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int i = 0; i <= PortalLogic.LAB_W + 1; i++) {
			for (int j = 0; j <= PortalLogic.LAB_H + 1; j++) {
				m.set(base.relative(along, i).above(j));
				if (!w.getBlockState(m).canBeReplaced()) {
					if (p != null) p.displayClientMessage(Component.literal("Not enough room: the lab portal needs a 6 wide, 7 tall space.").withStyle(ChatFormatting.RED), true);
					return InteractionResult.FAIL;
				}
			}
		}
		Set<BlockPos> inside = PortalLogic.buildLabPortal(w, base, axis, Block.UPDATE_ALL, false);
		BlockPos button = inside.stream().min(Comparator.<BlockPos>comparingInt(b -> b.getY()).thenComparingInt(b -> b.getX() + b.getZ())).orElse(null);
		if (button != null) {
			w.setBlock(button, Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACE, AttachFace.FLOOR)
					.setValue(ButtonBlock.FACING, facing.getOpposite()), Block.UPDATE_ALL);
		}
		w.playSound(null, base, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1f, 0.7f);
		w.playSound(null, base, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1f, 0.8f);
		if (p != null) {
			p.displayClientMessage(Component.literal("Ghost Portal built! Press the switch inside it to turn it on.").withStyle(ChatFormatting.GREEN), true);
			if (!p.getAbilities().instabuild) ctx.getItemInHand().shrink(1);
		}
		return InteractionResult.CONSUME;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Builds the big lab Ghost Portal where you click").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("4x5 opening with clipped corners, hazard trim and a switch").withStyle(ChatFormatting.DARK_GRAY));
	}
}
