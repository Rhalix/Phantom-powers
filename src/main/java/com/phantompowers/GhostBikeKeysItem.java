package com.phantompowers;

import com.phantompowers.entity.GhostBikeEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Rev's Bike Keys (dropped by Rev): use them on the ground and his black ghost bike appears for you to ride. */
public class GhostBikeKeysItem extends Item {
	public GhostBikeKeysItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		if (!(ctx.getLevel() instanceof ServerLevel w)) return InteractionResult.SUCCESS;
		Vec3 at = ctx.getClickLocation();
		GhostBikeEntity bike = ModEntities.GHOST_BIKE.create(w);
		if (bike == null) return InteractionResult.FAIL;
		float yaw = ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0f;
		bike.moveTo(at.x, at.y + 0.1, at.z, yaw, 0f);
		w.addFreshEntity(bike);
		w.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.5, at.z, 30, 0.8, 0.4, 0.8, 0.03);
		w.playSound(null, at.x, at.y, at.z, SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0f, 1.8f);
		if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
		return InteractionResult.CONSUME;
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Use on the ground to summon Johnny 13's ghost bike").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Steers where you look. Sprint = nitro, jump = hop").withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(Component.literal("Sneak + right-click the bike to pocket it").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
