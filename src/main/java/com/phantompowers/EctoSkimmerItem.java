package com.phantompowers;

import com.phantompowers.entity.SkimmerEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The Ecto-Skimmer, folded up. Place it on the ground (it's built for the Ghost Zone), then right-click to board. */
public class EctoSkimmerItem extends Item {
	public EctoSkimmerItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level world = ctx.getLevel();
		if (world.isClientSide) return InteractionResult.SUCCESS;
		Vec3 at = ctx.getClickLocation();
		SkimmerEntity ship = ModEntities.SKIMMER.create(world);
		if (ship == null) return InteractionResult.FAIL;
		float yaw = ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0f;
		ship.moveTo(at.x, at.y + 0.05, at.z, yaw, 0f);
		AABB box = ship.getBoundingBox();
		if (!world.noCollision(ship, box.deflate(0.05))) {
			if (ctx.getPlayer() != null) ctx.getPlayer().displayClientMessage(Component.literal("Not enough room to unfold the Skimmer here.").withStyle(ChatFormatting.RED), true);
			return InteractionResult.FAIL;
		}
		var cd = com.phantompowers.compat.CustomData.getOrNull(ctx.getItemInHand());
		if (cd != null) {
			CompoundTag n = cd.copyTag();
			ship.setUpgrades(n.getInt("Upgrades"));
			if (n.contains("Hull")) ship.setHealth(n.getFloat("Hull"));
		}
		((ServerLevel) world).addFreshEntity(ship);
		world.playSound(null, at.x, at.y, at.z, SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 1f, 0.7f);
		world.playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.NEUTRAL, 1f, 0.6f);
		if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
		return InteractionResult.CONSUME;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Place it, then right-click to climb in").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Scans for ghost lairs in the Ghost Zone").withStyle(ChatFormatting.DARK_GRAY));
		var cd = com.phantompowers.compat.CustomData.getOrNull(stack);
		int ups = cd == null ? 0 : cd.copyTag().getInt("Upgrades");
		for (int i = 0; i < SkimmerEntity.UP_NAMES.length; i++) {
			if ((ups & (1 << i)) != 0) tooltip.add(Component.literal("+ " + SkimmerEntity.UP_NAMES[i]).withStyle(ChatFormatting.AQUA));
		}
		if (cd != null && cd.copyTag().contains("Hull")) {
			tooltip.add(Component.literal("Hull: " + Math.round(cd.copyTag().getFloat("Hull") / SkimmerEntity.MAX_HEALTH * 100) + "%").withStyle(ChatFormatting.GRAY));
		}
		tooltip.add(Component.literal("Sneak + right-click it to fold it back up").withStyle(ChatFormatting.DARK_GRAY));
	}
}
