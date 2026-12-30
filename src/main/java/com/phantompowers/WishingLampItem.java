package com.phantompowers;

import org.joml.Vector3f;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** The Wishkeeper's lamp. Rub it (right-click) for a wish: usually a blessing... but genies are tricky. */
public class WishingLampItem extends Item {
	private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1f, 0.82f, 0.25f), 1.2f);

	public WishingLampItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		grantWish((ServerPlayer) user, world.random.nextInt(100) < 20);
		stack.hurtAndBreak(1, user, ent -> ent.broadcastBreakEvent(hand));
		user.getCooldowns().addCooldown(this, 600);
		return InteractionResultHolder.success(stack);
	}

	/** Grants a random wish. {@code twisted} wishes go wrong in a funny way. */
	public static void grantWish(ServerPlayer p, boolean twisted) {
		ServerLevel w = p.serverLevel();
		var r = w.random;
		String msg;
		if (twisted) {
			switch (r.nextInt(3)) {
				case 0 -> {
					msg = "You wished to fly... a little TOO high!";
					p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 1));
					p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
				}
				case 1 -> {
					msg = "You wished for a feast... now you're starving!";
					p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
				}
				default -> {
					msg = "You wished for peace and quiet... and can't see a thing!";
					p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
				}
			}
		} else {
			switch (r.nextInt(6)) {
				case 0 -> {
					msg = "You wished to be strong!";
					p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 1));
				}
				case 1 -> {
					msg = "You wished to be fast!";
					p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
					p.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 1));
				}
				case 2 -> {
					msg = "You wished to be healed!";
					p.setHealth(p.getMaxHealth());
					p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
				}
				case 3 -> {
					msg = "You wished to be protected!";
					p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1));
					p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 2));
				}
				case 4 -> {
					msg = "You wished to work faster!";
					p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 1));
				}
				default -> {
					msg = "You wished for gold!";
					p.addItem(new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT, 3 + r.nextInt(5)));
				}
			}
		}
		p.displayClientMessage(Component.literal("✨ " + msg).withStyle(twisted ? ChatFormatting.RED : ChatFormatting.GOLD), true);
		w.sendParticles(GOLD, p.getX(), p.getY() + 1, p.getZ(), 50, 0.5, 0.9, 0.5, 0.05);
		w.sendParticles(ParticleTypes.WAX_OFF, p.getX(), p.getY() + 1, p.getZ(), 20, 0.5, 0.9, 0.5, 0.5);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5f, twisted ? 0.6f : 1.4f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.7f, 1.5f);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click to make a wish (30s recharge)").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.literal("Usually a blessing... genies can be tricky").withStyle(ChatFormatting.DARK_GRAY));
	}
}
