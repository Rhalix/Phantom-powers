package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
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
import java.util.List;

/**
 * The ghost hunter's weapon: fires a bolt of anti-ghost energy. Extra damage to ghosts,
 * and stronger and faster while the Ghost Hunter Suit is deployed.
 */
public class GhostBlasterItem extends Item {
	public GhostBlasterItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerPlayer p = (ServerPlayer) user;
		ServerLevel w = p.serverLevel();
		boolean suited = GhostState.of(p.getServer()).data(p.getUUID()).suitOn;
		// Hold sneak to aim down the scope: longer range, harder hits, beam fires from the eye line
		boolean scoped = p.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND;
		double range = scoped ? 96 : 48;

		Vec3 look = p.getViewVector(1f);
		Vec3 right = look.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1.0E-4) right = new Vec3(1, 0, 0);
		Vec3 muzzle = scoped ? p.getEyePosition().add(look.scale(0.9)).add(0, -0.12, 0)
				: p.getEyePosition().add(look.scale(0.8)).add(right.normalize().scale(hand == InteractionHand.MAIN_HAND ? 0.3 : -0.3)).add(0, -0.2, 0);
		Vec3 end = p.getEyePosition().add(look.scale(range));
		BlockHitResult bh = w.clip(new ClipContext(p.getEyePosition(), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		if (bh.getType() != HitResult.Type.MISS) end = bh.getLocation();
		AABB box = p.getBoundingBox().expandTowards(end.subtract(p.getEyePosition())).inflate(1.0);
		EntityHitResult eh = ProjectileUtil.getEntityHitResult(p, p.getEyePosition(), end, box,
				e -> e != p && !e.isSpectator() && e.isPickable(), p.getEyePosition().distanceToSqr(end));
		if (eh != null) {
			end = eh.getLocation();
			Entity t = eh.getEntity();
			float dmg = 5f * HunterSuit.ghostBonus(t);
			if (suited) dmg *= 1.5f;
			if (scoped) dmg *= 1.35f;
			dmg *= HunterPaint.weaponBoost(stack);
			t.hurt(w.damageSources().indirectMagic(p, p), dmg);
			if (t instanceof LivingEntity le) le.knockback(0.4, -look.x, -look.z);
		}
		BeamPayload beam = new BeamPayload((float) muzzle.x, (float) muzzle.y, (float) muzzle.z,
				(float) end.x, (float) end.y, (float) end.z, suited ? 0x55E8FF : 0x77FFAA);
		for (ServerPlayer viewer : PlayerLookup.around(w, muzzle, 128)) {
			if (ServerPlayNetworking.canSend(viewer, BeamPayload.ID)) ServerPlayNetworking.send(viewer, beam);
		}
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 1.9f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.35f, 2.0f);
		p.getCooldowns().addCooldown(this, suited ? 5 : 9);
		stack.hurtAndBreak(1, p, ent -> ent.broadcastBreakEvent(hand));
		return InteractionResultHolder.success(stack);
	}

	@Override
	public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
		return ingredient.is(ModItems.ECTOPLASM);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click to fire. Extra damage to ghosts.").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Hold sneak to aim down the scope (zoom, longer range, more damage).").withStyle(ChatFormatting.GREEN));
		tooltip.add(Component.literal("Stronger and faster with the Ghost Hunter Suit on.").withStyle(ChatFormatting.DARK_AQUA));
		tooltip.add(Component.literal("Repair with ectoplasm in an anvil.").withStyle(ChatFormatting.DARK_GRAY));
	}
}
