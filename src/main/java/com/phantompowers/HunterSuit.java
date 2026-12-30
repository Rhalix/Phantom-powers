package com.phantompowers;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * The Ghost Hunter Suit: wear the suit pack in your chest slot, then press U to deploy it.
 * Black armored bodysuit, white gloves and boots, and a helmet with a glowing visor.
 */
public final class HunterSuit {
	private static final ResourceLocation ARMOR = PhantomMod.id("suit_armor");
	private static final ResourceLocation TOUGH = PhantomMod.id("suit_toughness");
	private static final ResourceLocation DAMAGE = PhantomMod.id("suit_damage");
	private static final ResourceLocation SPEED = PhantomMod.id("suit_speed");
	private static final ResourceLocation KNOCK = PhantomMod.id("suit_knockback");
	private static final ResourceLocation HEALTH = PhantomMod.id("suit_health");

	private HunterSuit() {}

	/** Ghost-hunting gear is built to hurt ghosts: extra damage against ghosts, ghost bosses and half-ghosts in ghost form. */
	public static float ghostBonus(net.minecraft.world.entity.Entity target) {
		if (target instanceof com.phantompowers.entity.AbstractGhostEntity || FrostLogic.isBoss(target)
				|| target instanceof net.minecraft.world.entity.monster.Vex || target instanceof net.minecraft.world.entity.monster.Phantom) return 1.8f;
		if (target instanceof ServerPlayer sp && GhostState.of(sp.getServer()).data(sp.getUUID()).transformed) return 1.7f;
		return 1f;
	}

	public static boolean wearing(ServerPlayer p) {
		return p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.HUNTER_SUIT);
	}

	public static boolean canDeploy(ServerPlayer p, GhostData d) {
		if (!wearing(p)) {
			GhostPowers.bar(p, "Put the Ghost Hunter Suit in your chest armor slot first.", ChatFormatting.YELLOW);
			return false;
		}
		if (d.transformed) {
			GhostPowers.bar(p, "You can't suit up while you're in ghost form!", ChatFormatting.RED);
			return false;
		}
		return true;
	}

	public static void toggle(ServerPlayer p, GhostData d, boolean wrapEffect) {
		ServerLevel w = p.serverLevel();
		if (d.suitOn) {
			d.suitOn = false;
			apply(p, false);
			if (wrapEffect) GhostPowers.sendRings(p, 18, 5);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8f, 1.4f);
			GhostPowers.bar(p, "Suit stowed.", ChatFormatting.GRAY);
		} else {
			if (!canDeploy(p, d)) return;
			d.suitOn = true;
			apply(p, true);
			if (wrapEffect) GhostPowers.sendRings(p, 24, 1);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.0f, 1.0f);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8f, 1.6f);
			GhostPowers.bar(p, "Ghost Hunter Suit online.", ChatFormatting.AQUA);
		}
		GhostPowers.broadcastStates(p.getServer());
		d.syncTimer = 0;
	}

	/** Suit upgrade tier (0-3) and installed modules live on the suit pack itself. */
	public static int tier(ServerPlayer p) {
		return HunterGear.tier(p.getItemBySlot(EquipmentSlot.CHEST));
	}

	public static void reapply(ServerPlayer p, GhostData d) {
		if (d.suitOn) apply(p, true);
	}

	private static void apply(ServerPlayer p, boolean on) {
		int t = on ? tier(p) : 0;
		// The pack counts as a netherite chestplate; deployed, the whole suit adds up to
		// a full set of netherite armor (20 armor, 12 toughness, 0.4 knockback resistance).
		GhostPowers.setMod(p, Attributes.ARMOR, ARMOR, on ? 12.0 + t * 3 : 0);
		GhostPowers.setMod(p, Attributes.ARMOR_TOUGHNESS, TOUGH, on ? 9.0 + t * 2 : 0);
		GhostPowers.setMod(p, Attributes.KNOCKBACK_RESISTANCE, KNOCK, on ? 0.6 : 0);
		// Reinforced plating: 5 extra hearts
		GhostPowers.setMod(p, Attributes.MAX_HEALTH, HEALTH, on ? 10.0 + t * 4 : 0);
		if (!on && p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
		GhostPowers.setMod(p, Attributes.ATTACK_DAMAGE, DAMAGE, on ? 2.0 + t : 0);
		GhostPowers.setMod(p, Attributes.MOVEMENT_SPEED, SPEED, on ? 0.015 + t * 0.005 : 0);
		if (!on) {
			p.removeEffect(MobEffects.NIGHT_VISION);
			MobEffectInstance res = p.getEffect(MobEffects.DAMAGE_RESISTANCE);
			if (res != null && res.isAmbient() && res.getDuration() <= 60) p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
		}
	}

	/**
	 * The suit's real protection: ghost attacks are cut by more than half, everything else by a third,
	 * and no single hit can take more than a third of your health (so nothing one-shots you).
	 */
	public static float reduceDamage(ServerPlayer p, net.minecraft.world.damagesource.DamageSource source, float amount) {
		if (amount <= 0 || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
		GhostData d = GhostState.of(p.getServer()).data(p.getUUID());
		if (!d.suitOn) return amount;
		net.minecraft.world.entity.Entity attacker = source.getEntity();
		boolean ghost = attacker instanceof com.phantompowers.entity.AbstractGhostEntity
				|| (attacker instanceof ServerPlayer ap && GhostState.of(p.getServer()).data(ap.getUUID()).transformed);
		int t = tier(p);
		float out = amount * ((ghost ? 0.45f : 0.65f) - t * 0.07f);
		return Math.min(out, p.getMaxHealth() * 0.34f);
	}

	public static void tick(ServerPlayer p, GhostData d) {
		if (!d.suitOn) return;
		if (!wearing(p) || d.transformed) {
			toggle(p, d, false);
			return;
		}
		if (p.tickCount % 40 == 0) {
			// The visor lets you see in the dark
			p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
			// Shock-absorbing armor
			p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, true));
		}
	}
}
