package com.phantompowers.mixin;

import com.phantompowers.world.TownRepair;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	/** Blocks players put down in Amity Park are theirs (they don't grow back when broken). */
	@Inject(method = "placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("RETURN"))
	private void phantom$placedInTown(BlockPlaceContext ctx, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && !ctx.getLevel().isClientSide) TownRepair.onPlaced(ctx.getLevel(), ctx.getClickedPos());
	}
}
