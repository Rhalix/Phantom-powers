package com.phantompowers;

import com.phantompowers.entity.GliderEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Place the Hover Glider on the ground, then right-click it to hop on. */
public class HoverGliderItem extends Item {
	public HoverGliderItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level world = ctx.getLevel();
		if (world.isClientSide) return InteractionResult.SUCCESS;
		Vec3 at = ctx.getClickLocation();
		GliderEntity glider = ModEntities.GLIDER.create(world);
		if (glider == null) return InteractionResult.FAIL;
		float yaw = ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0f;
		glider.moveTo(at.x, at.y + 0.3, at.z, yaw, 0f);
		var cd = com.phantompowers.compat.CustomData.getOrNull(ctx.getItemInHand());
		if (cd != null) {
			glider.tier = cd.copyTag().getInt("GliderTier");
			if (cd.copyTag().contains("Paint")) glider.setPaint(cd.copyTag().getInt("Paint"));
		}
		((ServerLevel) world).addFreshEntity(glider);
		if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
		return InteractionResult.CONSUME;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Place it, then right-click to ride").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Flies where you look. Right-click fires lasers.").withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(Component.literal("Sneak + right-click it to pick it up").withStyle(ChatFormatting.DARK_GRAY));
	}
}
