package com.phantompowers;

import com.phantompowers.entity.PinkOrbEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Ecto Launcher: a shoulder-mounted ghost-hunting cannon that fires bursting balls of pink energy. */
public class EctoLauncherItem extends Item {
	public EctoLauncherItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerPlayer p = (ServerPlayer) user;
		boolean suited = GhostState.of(p.getServer()).data(p.getUUID()).suitOn;
		PinkOrbEntity orb = new PinkOrbEntity(world, p);
		Vec3 look = p.getViewVector(1f);
		Vec3 muzzle = p.getEyePosition().add(look.scale(1.0)).add(0, -0.15, 0);
		orb.setPos(muzzle.x, muzzle.y, muzzle.z);
		orb.boost = HunterPaint.weaponBoost(stack);
		orb.shoot(look.x, look.y, look.z, suited ? 2.0f : 1.6f, 0.4f);
		world.addFreshEntity(orb);
		// recoil
		p.push(-look.x * 0.35, 0.05, -look.z * 0.35);
		p.hurtMarked = true;
		world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.4f, 0.6f);
		world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7f, 1.7f);
		p.getCooldowns().addCooldown(this, suited ? 22 : 34);
		stack.hurtAndBreak(1, p, ent -> ent.broadcastBreakEvent(hand));
		return InteractionResultHolder.success(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Fires bursting balls of pink energy").withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltip.add(Component.literal("Extra damage to ghosts and half-ghosts").withStyle(ChatFormatting.DARK_GRAY));
	}
}
