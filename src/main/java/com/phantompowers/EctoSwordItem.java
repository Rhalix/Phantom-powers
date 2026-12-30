package com.phantompowers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Hunter Ecto Sword: a hilt that projects a humming blade of solid ecto-energy, like a laser sword.
 * Sneak + right-click to ignite or retract it. While it's lit, swings hit hard (extra hard against ghosts), and
 * holding right-click raises a guard that blocks hits and bats projectiles straight back at whoever fired them.
 * Paint it at the Hunter Workbench to change the blade colour; upgrades make it hit harder.
 */
public class EctoSwordItem extends Item {
	/** Drawn by EctoSwordRenderer (the glowing blade), through Forge's custom item renderer. */
	@Override
	public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
		consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
			@Override
			public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
				return com.phantompowers.compat.BuiltinItemRendererRegistry.renderer();
			}
		});
	}

	public static final int IGNITE_TICKS = 6;
	public static final int DEFAULT_COLOR = 0x46FF8C;

	public EctoSwordItem(Properties settings) {
		super(settings);
	}

	private static CompoundTag data(ItemStack s) {
		return com.phantompowers.compat.CustomData.get(s).copyTag();
	}

	public static boolean lit(ItemStack s) {
		return data(s).getBoolean("Lit");
	}

	/** World time when the blade last ignited or retracted (for the animation). */
	public static long litAt(ItemStack s) {
		return data(s).getLong("LitAt");
	}

	public static int bladeColor(ItemStack s) {
		int p = HunterPaint.paint(s);
		return p >= 0 ? p : DEFAULT_COLOR;
	}

	/** How far out the blade is right now, 0..1. */
	public static float extension(ItemStack s, long worldTime, float partial) {
		float t = Math.min(1f, (worldTime - litAt(s) + partial) / IGNITE_TICKS);
		t = Math.max(0f, t);
		return lit(s) ? t : 1f - t;
	}

	public static void setLit(ItemStack s, boolean lit, long time) {
		CompoundTag n = data(s);
		n.putBoolean("Lit", lit);
		n.putLong("LitAt", time);
		com.phantompowers.compat.CustomData.set(s, CustomData.of(n));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (user.isShiftKeyDown() || !lit(stack)) {
			if (!world.isClientSide) {
				boolean on = !lit(stack);
				setLit(stack, on, world.getGameTime());
				world.playSound(null, user.getX(), user.getY(), user.getZ(), on ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
						SoundSource.PLAYERS, 0.9f, on ? 2.0f : 1.8f);
				world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.4f, on ? 1.9f : 1.4f);
			}
			return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
		}
		// lit: hold right-click to guard
		user.startUsingItem(hand);
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return lit(stack) ? UseAnim.BLOCK : UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 72000;
	}

	/** Extra damage a lit blade does to this target (1.21 had an item hook for it; here it's added in hurtEnemy). */
	public static float bonusDamage(ItemStack s, Entity target) {
		if (!lit(s)) return 0f;
		return (8f * HunterPaint.weaponBoost(s)) * HunterSuit.ghostBonus(target) - 1f;
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (lit(stack) && attacker.level() instanceof ServerLevel w) {
			float bonus = bonusDamage(stack, target);
			if (bonus > 0) {
				target.invulnerableTime = 0;
				target.hurt(attacker instanceof net.minecraft.world.entity.player.Player pl ? w.damageSources().playerAttack(pl) : w.damageSources().mobAttack(attacker), bonus);
			}
			w.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 1.6f);
			w.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 0.5f, 2.0f);
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 14, 0.3, 0.4, 0.3, 0.2);
			if (target.isOnFire() || attacker.getRandom().nextInt(4) == 0) target.setSecondsOnFire(2);
		}
		return true;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		if (!lit(stack) || !(entity instanceof LivingEntity holder)) return;
		boolean inHand = selected || holder.getOffhandItem() == stack;
		if (!inHand) {
			// put it away and it switches off
			if (!world.isClientSide) setLit(stack, false, world.getGameTime());
			return;
		}
		if (world.isClientSide) return;
		ServerLevel w = (ServerLevel) world;
		if (world.getGameTime() % 24 == 0) {
			w.playSound(null, holder.getX(), holder.getY(), holder.getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.5f, 1.9f);
		}
		// guarding: bat incoming projectiles straight back
		if (holder.isUsingItem() && holder.getUseItem() == stack) {
			for (Projectile pr : w.getEntitiesOfClass(Projectile.class, holder.getBoundingBox().inflate(2.5), p -> p.getOwner() != holder)) {
				Vec3 v = pr.getDeltaMovement();
				if (v.lengthSqr() < 0.01) continue;
				Vec3 toMe = holder.position().subtract(pr.position());
				if (v.dot(toMe) <= 0) continue;
				Vec3 back = holder.getViewVector(1f).scale(Math.max(1.2, v.length()));
				pr.setDeltaMovement(back);
				pr.hurtMarked = true;
				pr.setOwner(holder);
				w.sendParticles(ParticleTypes.ELECTRIC_SPARK, pr.getX(), pr.getY(), pr.getZ(), 10, 0.1, 0.1, 0.1, 0.2);
				w.playSound(null, pr.getX(), pr.getY(), pr.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8f, 1.8f);
			}
		}
	}

	@Override
	public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState state, Level world, net.minecraft.core.BlockPos pos, Player miner) {
		return !miner.isCreative();
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal(lit(stack) ? "Blade: ON" : "Blade: off").withStyle(lit(stack) ? ChatFormatting.GREEN : ChatFormatting.GRAY));
		tooltip.add(Component.literal("Sneak + right-click: ignite / retract").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Hold right-click (lit): guard and deflect shots").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Extra damage to ghosts. Paint it at the Hunter Workbench").withStyle(ChatFormatting.DARK_GRAY));
	}
}
