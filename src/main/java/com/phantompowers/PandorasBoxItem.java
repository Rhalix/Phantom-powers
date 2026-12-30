package com.phantompowers;

import org.joml.Vector3f;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Crate King's prize. Crack the lid to unleash a dark shockwave on every hostile mob and other player around you. */
public class PandorasBoxItem extends Item {
	private static final DustParticleOptions DARK = new DustParticleOptions(new Vector3f(0.6f, 0.15f, 0.9f), 1.5f);

	public PandorasBoxItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerLevel w = (ServerLevel) world;
		int hit = 0;
		for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(10), e -> e != user && e.isAlive() && (e instanceof Enemy || (e instanceof net.minecraft.world.entity.player.Player pl && !pl.isCreative() && !pl.isSpectator())))) {
			e.hurt(w.damageSources().indirectMagic(user, user), 10f);
			Vec3 out = e.position().subtract(user.position()).normalize();
			e.push(out.x * 1.4, 0.5, out.z * 1.4);
			e.hurtMarked = true;
			hit++;
		}
		for (int i = 0; i < 3; i++) {
			double r = 2 + i * 3;
			for (int k = 0; k < 40; k++) {
				double a = k * Math.PI * 2 / 40;
				w.sendParticles(DARK, user.getX() + Math.cos(a) * r, user.getY() + 0.5, user.getZ() + Math.sin(a) * r, 1, 0, 0.1, 0, 0);
			}
		}
		w.sendParticles(ParticleTypes.WITCH, user.getX(), user.getY() + 1.5, user.getZ(), 40, 0.4, 0.6, 0.4, 0.1);
		w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.2f, 0.5f);
		w.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.PLAYERS, 0.6f, 0.5f);
		user.displayClientMessage(Component.literal("The box creaks open... " + hit + " foe" + (hit == 1 ? "" : "s") + " blasted!").withStyle(ChatFormatting.DARK_PURPLE), true);
		user.getCooldowns().addCooldown(this, 400);
		return InteractionResultHolder.success(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click: dark shockwave hits all hostile mobs and other players nearby").withStyle(ChatFormatting.DARK_PURPLE));
		tooltip.add(Component.literal("20 second recharge").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
