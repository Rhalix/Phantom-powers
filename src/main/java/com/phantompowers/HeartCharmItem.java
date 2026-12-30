package com.phantompowers;

import com.phantompowers.entity.BossMoves;
import com.phantompowers.entity.KissEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Roxy's Heart Charm (dropped by Roxy): right-click blows a homing kiss, sneak + right-click lets out her sonic shriek. */
public class HeartCharmItem extends Item {
	public HeartCharmItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerPlayer p = (ServerPlayer) user;
		ServerLevel w = p.serverLevel();
		Vec3 look = p.getViewVector(1f);
		if (p.isShiftKeyDown()) {
			Vec3 from = p.getEyePosition();
			BossMoves.soundWave(w, from.add(look.scale(0.6)), look, 14f, 0xFF66CC);
			BossMoves.coneHit(w, p, from, look, 14, 0.8, w.damageSources().sonicBoom(p), 8f, 1.3, e -> e != p);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.PLAYERS, 1.6f, 1.6f);
			p.getCooldowns().addCooldown(this, 70);
			stack.hurtAndBreak(3, p, ent -> ent.broadcastBreakEvent(hand));
			return InteractionResultHolder.success(stack);
		}
		KissEntity kiss = new KissEntity(w, p, false);
		kiss.setFromPlayer();
		Vec3 from = p.getEyePosition().add(look.scale(0.6)).add(0, -0.15, 0);
		kiss.setPos(from.x, from.y, from.z);
		kiss.shoot(look.x, look.y, look.z, 0.9f, 0f);
		Vec3 end = p.getEyePosition().add(look.scale(32));
		EntityHitResult aimed = ProjectileUtil.getEntityHitResult(p, p.getEyePosition(), end, new AABB(p.getEyePosition(), end).inflate(1.5),
				e -> e instanceof LivingEntity && e != p && !e.isSpectator(), 32 * 32);
		if (aimed != null && aimed.getEntity() instanceof LivingEntity le) kiss.setHoming(le);
		w.addFreshEntity(kiss);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.KISS_SMOOCH, SoundSource.PLAYERS, 1.2f, 1.05f);
		p.getCooldowns().addCooldown(this, 14);
		stack.hurtAndBreak(1, p, ent -> ent.broadcastBreakEvent(hand));
		return InteractionResultHolder.success(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click: blow a homing kiss").withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltip.add(Component.literal("Sneak + right-click: sonic shriek").withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltip.add(Component.literal("Kisses leave enemies lovestruck (slow and weak)").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
