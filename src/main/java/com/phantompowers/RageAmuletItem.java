package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** The Rage Amulet: a ghost artifact that feeds on anger. Right-click to draw on its rage for a burst of strength and speed. */
public class RageAmuletItem extends Item {
	public RageAmuletItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world instanceof ServerLevel w) {
			user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
			user.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0));
			user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
			w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, user.getX(), user.getY() + 1, user.getZ(), 40, 0.5, 0.8, 0.5, 0.06);
			w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.8f, 1.6f);
			user.displayClientMessage(Component.literal("The amulet fills you with rage!").withStyle(ChatFormatting.RED), true);
			user.getCooldowns().addCooldown(this, 20 * 60);
		}
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("A ghost artifact that feeds on anger").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Right-click: rage boost (strength, speed, resistance)").withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(Component.literal("Cooldown: 60s").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
