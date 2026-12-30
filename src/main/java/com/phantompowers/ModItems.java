package com.phantompowers;

import com.phantompowers.compat.ItemGroupEvents;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.EnumMap;
import java.util.List;

public final class ModItems {
	public static final Item ECTOPLASM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ectoplasm"),
			new Item(new Item.Properties()));

	public static final Item THERMOS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("thermos"),
			new ThermosItem(new Item.Properties().durability(40).rarity(Rarity.UNCOMMON)));

	public static final Item HOSTILE_GHOST_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("hostile_ghost_spawn_egg"),
			new SpawnEggItem(ModEntities.HOSTILE_GHOST, 0x1C2B22, 0x46FF8C, new Item.Properties()));
	public static final Item FRIENDLY_GHOST_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("friendly_ghost_spawn_egg"),
			new SpawnEggItem(ModEntities.FRIENDLY_GHOST, 0xD8F4FF, 0x6FB8FF, new Item.Properties()));
	public static final Item GHOUL_SPAWN_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghoul_spawn_egg"),
			new SpawnEggItem(ModEntities.GHOUL, 0x9AB4A6, 0x1E2024, new Item.Properties()));
	public static final Item SPECTER_KNIGHT_SPAWN_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("specter_knight_spawn_egg"),
			new SpawnEggItem(ModEntities.SPECTER_KNIGHT, 0x96AFCD, 0x78E6FF, new Item.Properties()));
	public static final Item LOST_SOUL_SPAWN_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("lost_soul_spawn_egg"),
			new SpawnEggItem(ModEntities.LOST_SOUL, 0xB0D6EC, 0x465A82, new Item.Properties()));
	public static final Item GHOST_YETI_SPAWN_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_yeti_spawn_egg"),
			new SpawnEggItem(ModEntities.GHOST_YETI, 0xECF2FA, 0x788CAA, new Item.Properties()));
	public static final Item GHOST_JAILER_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_jailer_spawn_egg"),
			new SpawnEggItem(ModEntities.GHOST_JAILER, 0x2A1838, 0x8A9097, new Item.Properties()));

	public static final Item GHOST_NET = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_net"),
			new GhostNetItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

	public static final Item ECTO_LAUNCHER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ecto_launcher"),
			new EctoLauncherItem(new Item.Properties().durability(300).rarity(Rarity.RARE)));
	public static final Item REV_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("rev_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.REV, 0x1C1C22, 0xC8CCD6, new Item.Properties()));
	public static final Item RAGE_AMULET = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("rage_amulet"),
			new RageAmuletItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)));
	public static final Item COLLECTOR_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("collector_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.COLLECTOR, 0xB09660, 0x5AE6FF, new Item.Properties()));
	public static final Item TOWNSPERSON_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("townsperson_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.TOWNSPERSON, 0xE8BE28, 0x3C5A96, new Item.Properties()));
	public static final Item RAGE_WYVERN_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("rage_wyvern_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.RAGE_WYVERN, 0x46AAAA, 0x9650D2, new Item.Properties()));
	public static final Item CHEF_GHOULASH_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("chef_ghoulash_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.CHEF_GHOULASH, 0xEEF4F0, 0x8E3A34, new Item.Properties()));
	public static final Item ROXY_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("roxy_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.ROXY, 0x1C9696, 0xFF50B4, new Item.Properties()));
	public static final Item BIKER_COUPLE_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("biker_couple_spawn_egg"),
			new BikerCoupleItem(new Item.Properties().rarity(Rarity.RARE)));

	public static final Item BIKE_KEYS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("rev_bike_keys"),
			new GhostBikeKeysItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
	public static final Item HEART_CHARM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("heart_charm"),
			new HeartCharmItem(new Item.Properties().durability(250).rarity(Rarity.EPIC)));

	public static final Item SHADE_TENDRIL = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("shade_tendril"),
			new ShadeTendrilItem(new Item.Properties().durability(300).rarity(Rarity.EPIC)));
	public static final Item SHADE_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("shade_spawn_egg"),
			new net.minecraft.world.item.SpawnEggItem(ModEntities.SHADE, 0x221A30, 0xFF8C28, new Item.Properties()));

	public static final Item PROTOTYPE_PORTAL = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("prototype_portal"),
			new net.minecraft.world.item.BlockItem(ModBlocks.PROTOTYPE_PORTAL, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)) {
				@Override
				public void appendHoverText(net.minecraft.world.item.ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, java.util.List<net.minecraft.network.chat.Component> tooltip,
						net.minecraft.world.item.TooltipFlag type) {
					tooltip.add(net.minecraft.network.chat.Component.literal("Place it, then right-click to switch it on").withStyle(net.minecraft.ChatFormatting.RED));
					tooltip.add(net.minecraft.network.chat.Component.literal("Unstable! Blasts whoever's in front of it...").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
				}
			});
	public static final Item ACNE_CREAM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ecto_clear_cream"),
			new AcneCreamItem(new Item.Properties().stacksTo(16)));
	public static final Item SORROW_LOCKET = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("sorrow_locket"),
			new SorrowLocketItem(new Item.Properties().stacksTo(1).durability(120).rarity(Rarity.EPIC)));
	public static final Item DOLORA_SPAWN_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("dolora_spawn_egg"),
			new SpawnEggItem(ModEntities.DOLORA, 0x2E8080, 0x8A50E0, new Item.Properties()));
	public static final Item DNA_SAMPLER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("dna_sampler"),
			new DnaSamplerItem(false, new Item.Properties().durability(48)));
	public static final Item DNA_SAMPLE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("dna_sample"),
			new DnaSamplerItem(true, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final Item SUIT_UPGRADE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("suit_upgrade_module"),
			new UpgradeItem("tier", new Item.Properties().rarity(Rarity.RARE)));
	public static final Item GLIDER_UPGRADE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("glider_upgrade_kit"),
			new UpgradeItem("glider", new Item.Properties().rarity(Rarity.RARE)));
	public static final Item WRIST_MISSILES = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("wrist_missile_module"),
			new UpgradeItem("missiles", new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
	public static final Item BACKPACK_CANNONS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("backpack_cannon_module"),
			new UpgradeItem("cannons", new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

	public static final Item SHIELD_REMOTE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("shield_remote"),
			new ShieldRemoteItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

	public static final Item ECTO_SKIMMER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ecto_skimmer"),
			new EctoSkimmerItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
	public static final Item SKIMMER_CANNONS = skimmerUp("skimmer_plasma_cannons", com.phantompowers.entity.SkimmerEntity.UP_CANNONS,
			"Plasma Wing Cannons", "Two extra beam cannons on the wings, and faster firing.");
	public static final Item SKIMMER_THRUSTERS = skimmerUp("skimmer_ecto_thrusters", com.phantompowers.entity.SkimmerEntity.UP_THRUSTERS,
			"Ecto-Thrusters", "Booster engines: 35% faster.");
	public static final Item SKIMMER_SHIELD = skimmerUp("skimmer_ecto_shield", com.phantompowers.entity.SkimmerEntity.UP_SHIELD,
			"Ecto-Shield", "Halves hull damage, protects the pilot, and lets you ram ghosts at speed.");
	public static final Item SKIMMER_SCANNER = skimmerUp("skimmer_deep_scanner", com.phantompowers.entity.SkimmerEntity.UP_SCANNER,
			"Deep Scanner", "Tracks every kind of ghost lair, plus ghosts nearby.");
	public static final Item SKIMMER_PHASE = skimmerUp("skimmer_phase_drive", com.phantompowers.entity.SkimmerEntity.UP_PHASE,
			"Phase Drive", "Boost to turn the ship intangible and fly straight through walls.");

	public static final Item GHOST_PORTAL_KIT = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_portal_kit"),
			new GhostPortalKitItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

	/** Hunter Workbench upgrade materials. */
	public static final Item GHOST_CORE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_core"), new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
	public static final Item SPECTRAL_SHARD = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("spectral_shard"), new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
	public static final Item PHANTOM_HEART = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("phantom_heart"), new Item(new Item.Properties().rarity(Rarity.EPIC)));

	public static final Item ECTO_SWORD = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ecto_sword"),
			new EctoSwordItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

	public static final Item HOVER_GLIDER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("hover_glider"),
			new HoverGliderItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

	public static final ArmorMaterial HUNTER_MATERIAL = new com.phantompowers.compat.ArmorMat("phantom:ghost_hunter", Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
				m.put(ArmorItem.Type.BOOTS, 3);
				m.put(ArmorItem.Type.LEGGINGS, 6);
				m.put(ArmorItem.Type.CHESTPLATE, 8);
				m.put(ArmorItem.Type.HELMET, 3);
			}), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(ECTOPLASM),
					3.0f, 0.1f);

	public static final Item HUNTER_SUIT = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_hunter_suit"),
			new ArmorItem(HUNTER_MATERIAL, ArmorItem.Type.CHESTPLATE,
					new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.CHESTPLATE, 37)).rarity(Rarity.RARE).fireResistant()));

	/** The white lab jumpsuit from the Ghost Lab: what you're wearing when the portal turns on. */
	public static final ArmorMaterial JUMPSUIT_MATERIAL = new com.phantompowers.compat.ArmorMat("phantom:lab_jumpsuit", Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
				m.put(ArmorItem.Type.BOOTS, 1);
				m.put(ArmorItem.Type.LEGGINGS, 2);
				m.put(ArmorItem.Type.CHESTPLATE, 3);
				m.put(ArmorItem.Type.HELMET, 1);
			}), 12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.WHITE_WOOL),
					0f, 0f);
	public static final Item JUMPSUIT_TOP = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("lab_jumpsuit_top"),
			new ArmorItem(JUMPSUIT_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.CHESTPLATE, 10))));
	public static final Item JUMPSUIT_PANTS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("lab_jumpsuit_pants"),
			new ArmorItem(JUMPSUIT_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.LEGGINGS, 10))));
	public static final Item JUMPSUIT_BOOTS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("lab_jumpsuit_boots"),
			new ArmorItem(JUMPSUIT_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.BOOTS, 10))));

	/** A suit and tie for the school dance. */
	public static final ArmorMaterial DANCE_SUIT_MATERIAL = new com.phantompowers.compat.ArmorMat("phantom:dance_suit", Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
				m.put(ArmorItem.Type.BOOTS, 1);
				m.put(ArmorItem.Type.LEGGINGS, 2);
				m.put(ArmorItem.Type.CHESTPLATE, 2);
				m.put(ArmorItem.Type.HELMET, 1);
			}), 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.BLACK_WOOL),
					0f, 0f);
	public static final Item DANCE_JACKET = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("dance_suit_jacket"),
			new ArmorItem(DANCE_SUIT_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.CHESTPLATE, 8))));
	public static final Item DANCE_PANTS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("dance_suit_pants"),
			new ArmorItem(DANCE_SUIT_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.LEGGINGS, 8))));
	public static final Item DANCE_SHOES = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("dance_suit_shoes"),
			new ArmorItem(DANCE_SUIT_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(com.phantompowers.compat.ArmorMat.durability(ArmorItem.Type.BOOTS, 8))));

	public static final Item PANDORAS_BOX = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("pandoras_box"),
			new PandorasBoxItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
	public static final Item CRATE_KING_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("crate_king_spawn_egg"),
			new SpawnEggItem(ModEntities.CRATE_KING, 0xB98A55, 0x7A2FD0, new Item.Properties()));

	public static final Item GHOST_BLASTER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_blaster"),
			new GhostBlasterItem(new Item.Properties().durability(750).rarity(Rarity.RARE)));

	public static final Item THUNDER_GUITAR = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("thunder_guitar"),
			new ThunderGuitarItem(new Item.Properties().durability(900).rarity(Rarity.EPIC).fireResistant()));
	public static final Item VOLTAGE_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("voltage_spawn_egg"),
			new SpawnEggItem(ModEntities.VOLTAGE, 0x1B1426, 0xD94DFF, new Item.Properties()));

	public static final Item[] ESSENCES = {
			essence("hostile_ghost_essence", GhostPowers.ESS_HOSTILE, Rarity.UNCOMMON),
			essence("friendly_ghost_essence", GhostPowers.ESS_FRIENDLY, Rarity.UNCOMMON),
			essence("jailer_essence", GhostPowers.ESS_JAILER, Rarity.EPIC),
			essence("crate_king_essence", GhostPowers.ESS_CRATE, Rarity.EPIC),
			essence("voltage_essence", GhostPowers.ESS_VOLTAGE, Rarity.EPIC),
			essence("wishkeeper_essence", GhostPowers.ESS_WISH, Rarity.EPIC),
			essence("rev_essence", GhostPowers.ESS_REV, Rarity.EPIC),
			essence("roxy_essence", GhostPowers.ESS_ROXY, Rarity.EPIC),
			essence("shade_essence", GhostPowers.ESS_SHADE, Rarity.EPIC),
			essence("dolora_essence", GhostPowers.ESS_DOLORA, Rarity.EPIC)};

	public static final Item WISHKEEPER_EGG = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("wishkeeper_spawn_egg"),
			new SpawnEggItem(ModEntities.WISHKEEPER, 0x2FC9B8, 0xF2C230, new Item.Properties()));
	public static final Item WISHING_LAMP = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("wishing_lamp"),
			new WishingLampItem(new Item.Properties().durability(30).rarity(Rarity.EPIC).fireResistant()));

	private static Item skimmerUp(String name, int bit, String title, String blurb) {
		return com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id(name), new SkimmerUpgradeItem(bit, title, blurb, new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
	}

	private static Item essence(String name, int power, Rarity rarity) {
		return com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id(name), new EssenceItem(power, new Item.Properties().rarity(rarity)));
	}

	private ModItems() {}

	public static void init() {
		// Our own creative tab with every item and block in the mod
		com.phantompowers.compat.Reg.register(BuiltInRegistries.CREATIVE_MODE_TAB, PhantomMod.id("main"), com.phantompowers.compat.FabricItemGroup.builder()
				.icon(() -> new net.minecraft.world.item.ItemStack(THERMOS))
				.title(net.minecraft.network.chat.Component.translatable("itemGroup.phantom.main"))
				.displayItems((context, entries) -> {
					for (Item item : BuiltInRegistries.ITEM) {
						if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("phantom")) entries.accept(item);
					}
				})
				.build());
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(e -> e.accept(ECTOPLASM));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(e -> {
			for (Item i : ESSENCES) e.accept(i);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(e -> {
			e.accept(THERMOS);
			e.accept(RAGE_AMULET);
			e.accept(HOVER_GLIDER);
			e.accept(SHIELD_REMOTE);
			e.accept(ModBlocks.SHIELD_EMITTER_ITEM);
			e.accept(ECTO_SKIMMER);
			e.accept(GHOST_PORTAL_KIT);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> {
			e.accept(HUNTER_SUIT);
			e.accept(JUMPSUIT_TOP);
			e.accept(JUMPSUIT_PANTS);
			e.accept(JUMPSUIT_BOOTS);
			e.accept(DANCE_JACKET);
			e.accept(DANCE_PANTS);
			e.accept(DANCE_SHOES);
			e.accept(GHOST_BLASTER);
			e.accept(ECTO_SWORD);
			e.accept(GHOST_NET);
			e.accept(THUNDER_GUITAR);
			e.accept(PANDORAS_BOX);
			e.accept(WISHING_LAMP);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> {
			e.accept(HOSTILE_GHOST_EGG);
			e.accept(FRIENDLY_GHOST_EGG);
			e.accept(GHOST_JAILER_EGG);
			e.accept(CRATE_KING_EGG);
			e.accept(VOLTAGE_EGG);
			e.accept(WISHKEEPER_EGG);
			e.accept(CHEF_GHOULASH_EGG);
			e.accept(RAGE_WYVERN_EGG);
			e.accept(TOWNSPERSON_EGG);
			e.accept(COLLECTOR_EGG);
		});
	}
}
