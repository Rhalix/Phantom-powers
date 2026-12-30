package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Shade's Tendril (dropped by the Shade boss): a living strip of shadow.
 * Right-click a creature to yank it to you and blind it; sneak + right-click a block to whip yourself over to it.
 */
public class ShadeTendrilItem extends Item {
	public ShadeTendrilItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerPlayer p = (ServerPlayer) user;
		ServerLevel w = p.serverLevel();
		Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f), end = eye.add(look.scale(24));
		BlockHitResult bh = w.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		if (bh.getType() != HitResult.Type.MISS) end = bh.getLocation();
		Vec3 target;
		if (p.isShiftKeyDown()) {
			if (bh.getType() == HitResult.Type.MISS) return InteractionResultHolder.fail(stack);
			// grapple: fling yourself toward the spot
			target = end;
			Vec3 pull = end.subtract(p.position()).normalize();
			double dist = end.distanceTo(p.position());
			p.push(pull.x * Math.min(2.2, 0.5 + dist * 0.12), Math.max(0.4, pull.y * 1.2 + 0.35), pull.z * Math.min(2.2, 0.5 + dist * 0.12));
			p.hurtMarked = true;
			p.fallDistance = 0;
		} else {
			EntityHitResult eh = ProjectileUtil.getEntityHitResult(p, eye, end, new AABB(eye, end).inflate(1.5),
					e -> e instanceof LivingEntity && e != p && !e.isSpectator(), eye.distanceToSqr(end));
			if (eh == null || !(eh.getEntity() instanceof LivingEntity le)) return InteractionResultHolder.fail(stack);
			target = le.position().add(0, le.getBbHeight() / 2, 0);
			Vec3 pull = p.position().subtract(le.position()).normalize();
			le.push(pull.x * 1.5, 0.5, pull.z * 1.5);
			le.hurtMarked = true;
			le.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), p);
			le.hurt(w.damageSources().indirectMagic(p, p), 3f * HunterSuit.ghostBonus(le));
		}
		for (int i = 0; i <= 20; i++) {
			Vec3 at = eye.add(0, -0.3, 0).lerp(target, i / 20.0);
			w.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 2, 0.04, 0.04, 0.04, 0.01);
		}
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_TENDRIL_CLICKS, SoundSource.PLAYERS, 1.5f, 1.2f);
		p.getCooldowns().addCooldown(this, 30);
		stack.hurtAndBreak(1, p, ent -> ent.broadcastBreakEvent(hand));
		return InteractionResultHolder.success(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click a creature: yank it to you and blind it").withStyle(ChatFormatting.DARK_PURPLE));
		tooltip.add(Component.literal("Sneak + right-click a block: whip yourself over to it").withStyle(ChatFormatting.DARK_PURPLE));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
