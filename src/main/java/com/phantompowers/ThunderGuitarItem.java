package com.phantompowers;

import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Voltage's lightning guitar. Swing it like a weapon, or play it:
 * right-click for a Power Chord (a giant cone of sound waves),
 * sneak + right-click for a Lightning Riff (lightning strikes the nearest hostile mobs).
 */
public class ThunderGuitarItem extends Item {
	/** Hits like a diamond sword with a bit more punch (8 extra damage, slower swing). */
	private static final com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> MODS =
			com.google.common.collect.ImmutableMultimap.of(
					net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 8.0,
							net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION),
					net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED, new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.5,
							net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));

	@Override
	public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
		return slot == EquipmentSlot.MAINHAND ? MODS : super.getDefaultAttributeModifiers(slot);
	}

	public ThunderGuitarItem(Properties settings) {
		super(settings);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		stack.hurtAndBreak(1, attacker, ent -> ent.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		if (attacker.level() instanceof ServerLevel w) {
			w.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 10, 0.3, 0.4, 0.3, 0.2);
			w.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), ModSounds.GUITAR_HIT, SoundSource.PLAYERS, 1.2f, 1.0f);
		}
		return true;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerLevel w = (ServerLevel) world;
		if (user.isShiftKeyDown()) {
			List<LivingEntity> foes = w.getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(18),
					e -> e instanceof Enemy && e.isAlive());
			foes.sort(Comparator.comparingDouble(e -> e.distanceToSqr(user)));
			int n = 0;
			for (LivingEntity e : foes) {
				if (n >= 3) break;
				LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(w);
				if (bolt != null) {
					bolt.setVisualOnly(true);
					bolt.moveTo(e.position());
					w.addFreshEntity(bolt);
				}
				e.hurt(w.damageSources().indirectMagic(user, user), 10f);
				e.setSecondsOnFire(3);
				n++;
			}
			w.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.GUITAR_SOLO, SoundSource.PLAYERS, 1.6f, 1.0f);
			user.displayClientMessage(Component.literal(n > 0 ? "Lightning Riff!" : "No foes to strike.").withStyle(ChatFormatting.YELLOW), true);
			user.getCooldowns().addCooldown(this, 100);
		} else {
			Vec3 look = user.getViewVector(1f);
			Vec3 from = user.getEyePosition().add(0, -0.3, 0);
			// A huge cone of sound: 16 blocks long and wide at the end
			com.phantompowers.entity.BossMoves.coneHit(w, user, from, look, 16, 0.55,
					w.damageSources().indirectMagic(user, user), 10f, 1.8, e -> e != user);
			com.phantompowers.entity.BossMoves.soundWave(w, from.add(look.scale(0.6)), look, 16f, 0xFF55FF);
			w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.4f, 1.6f);
			w.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.GUITAR_RIFF, SoundSource.PLAYERS, 1.6f, 1.0f);
			user.getCooldowns().addCooldown(this, 30);
		}
		stack.hurtAndBreak(1, user, ent -> ent.broadcastBreakEvent(hand));
		return InteractionResultHolder.success(stack);
	}

	/** A three-note power chord. */
	private static void strum(ServerLevel w, LivingEntity at, float pitch) {
		SoundEvent guitar = SoundEvents.NOTE_BLOCK_GUITAR.value();
		w.playSound(null, at.getX(), at.getY(), at.getZ(), guitar, SoundSource.PLAYERS, 1.5f, pitch);
		w.playSound(null, at.getX(), at.getY(), at.getZ(), guitar, SoundSource.PLAYERS, 1.5f, pitch * 1.26f);
		w.playSound(null, at.getX(), at.getY(), at.getZ(), guitar, SoundSource.PLAYERS, 1.5f, pitch * 1.5f);
	}

	@Override
	public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
		return ingredient.is(ModItems.ECTOPLASM);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		tooltip.add(Component.literal("Right-click: Power Chord (giant sound wave)").withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltip.add(Component.literal("Sneak + right-click: Lightning Riff").withStyle(ChatFormatting.YELLOW));
		tooltip.add(Component.literal("Hits hard as a melee weapon too").withStyle(ChatFormatting.DARK_GRAY));
	}
}
