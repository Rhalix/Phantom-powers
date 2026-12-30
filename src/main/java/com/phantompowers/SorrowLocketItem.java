package com.phantompowers;

import org.joml.Vector3f;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Dolora's Sorrow Locket: open it and it drinks the fear of every hostile creature around you, weakening them
 * and turning their dread into healing for you.
 */
public class SorrowLocketItem extends Item {
	private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.65f, 0.4f, 1f), 1.3f);

	public SorrowLocketItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (!(world instanceof ServerLevel w)) return InteractionResultHolder.sidedSuccess(stack, true);
		List<LivingEntity> near = w.getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(8),
				e -> e != user && e.isAlive() && (e instanceof Enemy || com.phantompowers.FrostLogic.isBoss(e)));
		float healed = 0;
		Vec3 me = user.position().add(0, 1, 0);
		for (LivingEntity e : near) {
			e.hurt(w.damageSources().indirectMagic(user, user), 4f);
			e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 1), user);
			e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0), user);
			Vec3 from = e.position().add(0, e.getBbHeight() * 0.6, 0);
			for (int i = 0; i <= 10; i++) {
				Vec3 p = from.lerp(me, i / 10.0);
				w.sendParticles(VIOLET, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0);
			}
			healed += 2f;
		}
		user.heal(Math.min(10f, healed));
		w.sendParticles(VIOLET, user.getX(), user.getY() + 1, user.getZ(), 40, 1.5, 0.8, 1.5, 0.02);
		w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5f, 1.2f);
		w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5f, 0.7f);
		user.getCooldowns().addCooldown(this, 200);
		stack.hurtAndBreak(1, user, ent -> ent.broadcastBreakEvent(hand));
		if (near.isEmpty()) user.displayClientMessage(Component.literal("The locket finds no fear to drink here...").withStyle(ChatFormatting.LIGHT_PURPLE), true);
		return InteractionResultHolder.success(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click: drink the fear of nearby monsters").withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltip.add(Component.literal("Weakens them and heals you").withStyle(ChatFormatting.DARK_GRAY));
	}
}
