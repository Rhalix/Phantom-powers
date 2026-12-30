package com.phantompowers.compat;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Map;
import java.util.function.Supplier;

/** A 1.20.1 armor material (in 1.21 these became registered records). */
public final class ArmorMat implements ArmorMaterial {
	private static final int[] BASE = {13, 15, 16, 11};   // boots, leggings, chestplate, helmet

	private final String name;
	private final Map<ArmorItem.Type, Integer> defense;
	private final int enchantability;
	private final SoundEvent sound;
	private final Supplier<Ingredient> repair;
	private final float toughness, knockback;

	public ArmorMat(String name, Map<ArmorItem.Type, Integer> defense, int enchantability, SoundEvent sound, Supplier<Ingredient> repair,
			float toughness, float knockback) {
		this.name = name;
		this.defense = defense;
		this.enchantability = enchantability;
		this.sound = sound;
		this.repair = repair;
		this.toughness = toughness;
		this.knockback = knockback;
	}

	/** 1.21's ArmorItem.Type.getDurability(multiplier). */
	public static int durability(ArmorItem.Type type, int multiplier) {
		int i = switch (type) {
			case BOOTS -> 0;
			case LEGGINGS -> 1;
			case CHESTPLATE -> 2;
			case HELMET -> 3;
		};
		return BASE[i] * multiplier;
	}

	@Override
	public int getDurabilityForType(ArmorItem.Type type) {
		return durability(type, 15);
	}

	@Override
	public int getDefenseForType(ArmorItem.Type type) {
		return defense.getOrDefault(type, 0);
	}

	@Override
	public int getEnchantmentValue() {
		return enchantability;
	}

	@Override
	public SoundEvent getEquipSound() {
		return sound;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return repair.get();
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public float getToughness() {
		return toughness;
	}

	@Override
	public float getKnockbackResistance() {
		return knockback;
	}
}
