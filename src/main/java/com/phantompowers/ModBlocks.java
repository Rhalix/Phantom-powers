package com.phantompowers;

import com.phantompowers.compat.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static final Block GHOST_PORTAL = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("ghost_portal"),
			new GhostPortalBlock(BlockBehaviour.Properties.of()
					.noCollission()
					.strength(1.0f)
					.lightLevel(state -> 12)
					.sound(SoundType.GLASS)
					.noOcclusion()
					.noLootTable()
					.pushReaction(PushReaction.BLOCK)
					.mapColor(MapColor.COLOR_LIGHT_GREEN)));

	public static final Block ECTO_STONE = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("ecto_stone"),
			new Block(BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_PURPLE)
					.strength(1.5f, 6.0f)
					.requiresCorrectToolForDrops()
					.sound(SoundType.STONE)));

	public static final Block ECTO_GRASS = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("ecto_grass"),
			new Block(BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_LIGHT_GREEN)
					.strength(1.5f, 6.0f)
					.requiresCorrectToolForDrops()
					.lightLevel(state -> 6)
					.sound(SoundType.NYLIUM)));

	public static final Block GHOST_CRATE = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("ghost_crate"),
			new Block(BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(1.5f)
					.sound(SoundType.WOOD)));
	public static final Item GHOST_CRATE_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_crate"),
			new BlockItem(GHOST_CRATE, new Item.Properties()));

	/** Ghost Zone biome blocks. */
	public static final Block SHADOW_GRASS = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("shadow_grass"),
			new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5f, 6.0f).requiresCorrectToolForDrops()
					.lightLevel(state -> 3).sound(SoundType.NYLIUM)));
	public static final Block FROST_ECTO = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("frost_ecto"),
			new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.8f).friction(0.98f)
					.lightLevel(state -> 7).sound(SoundType.SNOW)));
	public static final Block SPECTRAL_CRYSTAL = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("spectral_crystal"),
			new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.5f).requiresCorrectToolForDrops()
					.lightLevel(state -> 12).sound(SoundType.AMETHYST)));
	public static final Item SHADOW_GRASS_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("shadow_grass"), new BlockItem(SHADOW_GRASS, new Item.Properties()));
	public static final Item FROST_ECTO_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("frost_ecto"), new BlockItem(FROST_ECTO, new Item.Properties()));
	public static final Item SPECTRAL_CRYSTAL_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("spectral_crystal"), new BlockItem(SPECTRAL_CRYSTAL, new Item.Properties()));

	public static final Block HUNTER_WORKBENCH = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("hunter_workbench"),
			new HunterWorkbenchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 6.0f).noOcclusion()
					.lightLevel(state -> 6).sound(SoundType.METAL)));
	public static final Item HUNTER_WORKBENCH_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("hunter_workbench"),
			new BlockItem(HUNTER_WORKBENCH, new Item.Properties()));

	public static final Block CLONING_POD = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("cloning_pod"),
			new CloningPodBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).noOcclusion()
					.lightLevel(state -> state.getValue(CloningPodBlock.ACTIVE) ? 13 : 4).sound(SoundType.METAL)));
	public static final Item CLONING_POD_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("cloning_pod"),
			new BlockItem(CLONING_POD, new Item.Properties().stacksTo(1)));

	public static final Block SHIELD_EMITTER = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("shield_emitter"),
			new ShieldEmitterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f, 6.0f).noOcclusion()
					.lightLevel(state -> state.getValue(ShieldEmitterBlock.ACTIVE) ? 11 : 3).sound(SoundType.METAL)));
	public static final Item SHIELD_EMITTER_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("shield_emitter"),
			new BlockItem(SHIELD_EMITTER, new Item.Properties().stacksTo(16)));

	public static final Item ECTO_STONE_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ecto_stone"),
			new BlockItem(ECTO_STONE, new Item.Properties()));
	public static final Item ECTO_GRASS_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ecto_grass"),
			new BlockItem(ECTO_GRASS, new Item.Properties()));

	/** Lab-built Ghost Portal: a ring of these (plus Hazard Plating trim) around the opening. */
	public static final Block PORTAL_FRAME = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("ghost_portal_frame"),
			new Block(BlockBehaviour.Properties.of()
					.mapColor(MapColor.METAL)
					.strength(5.0f, 6.0f)
					.requiresCorrectToolForDrops()
					.lightLevel(state -> 3)
					.sound(SoundType.METAL)));
	public static final Item PORTAL_FRAME_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("ghost_portal_frame"),
			new BlockItem(PORTAL_FRAME, new Item.Properties()));

	/** A small, unstable, home-made ghost portal. Switch it on and it blasts you in the face. */
	public static final Block PROTOTYPE_PORTAL = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("prototype_portal"),
			new PrototypePortalBlock(BlockBehaviour.Properties.of()
					.mapColor(MapColor.METAL)
					.strength(2.5f, 6.0f)
					.noOcclusion()
					.lightLevel(state -> 7)
					.sound(SoundType.METAL)));

	public static final Block HAZARD_PLATING = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("hazard_plating"),
			new Block(BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_YELLOW)
					.strength(5.0f, 6.0f)
					.requiresCorrectToolForDrops()
					.sound(SoundType.METAL)));
	public static final Item HAZARD_PLATING_ITEM = com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id("hazard_plating"),
			new BlockItem(HAZARD_PLATING, new Item.Properties()));

	/** The inside of a Thermos: unbreakable, but a trapped half-ghost can punch their way out. */
	public static final Block THERMOS_WALL = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id("thermos_wall"),
			new Block(BlockBehaviour.Properties.of()
					.mapColor(MapColor.METAL)
					.strength(-1.0f, 3600000.0f)
					.noLootTable()
					.lightLevel(state -> 9)
					.sound(SoundType.METAL)));

	// ------------------------------------------------------------- furniture
	public static final Block OAK_CHAIR = furniture("oak_chair", new double[]{2, 0, 2, 14, 10, 14}, 0.55, SoundType.WOOD);
	public static final Block BAR_STOOL = furniture("bar_stool", new double[]{4, 0, 4, 12, 12, 12}, 0.78, SoundType.METAL);
	public static final Block SOFA = register("sofa", new SofaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5f).noOcclusion()
			.sound(SoundType.WOOL), new double[]{0, 0, 0, 16, 12, 16}, 0.50));
	public static final Block DINING_TABLE = furniture("dining_table", new double[]{0, 0, 0, 16, 16, 16}, -1, SoundType.WOOD);
	public static final Block COFFEE_TABLE = furniture("coffee_table", new double[]{0, 0, 0, 16, 8, 16}, -1, SoundType.WOOD);
	public static final Block FLOOR_LAMP = furniture("floor_lamp", new double[]{2, 0, 2, 14, 16, 14}, -1, SoundType.WOOD, true);
	public static final Block TELEVISION = furniture("television", new double[]{0, 0, 4, 16, 15, 12}, -1, SoundType.METAL, false);
	public static final Block KITCHEN_COUNTER = furniture("kitchen_counter", new double[]{0, 0, 0, 16, 16, 16}, -1, SoundType.WOOD);
	public static final Block FRIDGE = register("fridge", new TallStorageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2f).noOcclusion()
			.sound(SoundType.METAL), new double[]{1, 1, 15, 15}, net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN));
	public static final Block SCHOOL_DESK = furniture("school_desk", new double[]{1, 0, 2, 15, 13, 14}, -1, SoundType.WOOD);
	public static final Block LOCKER = register("locker", new TallStorageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2f).noOcclusion()
			.sound(SoundType.METAL), new double[]{1, 2, 15, 16}, net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN));
	public static final Block LAB_CONSOLE = furniture("lab_console", new double[]{0, 0, 4, 16, 16, 16}, -1, SoundType.METAL, false);
	public static final Block BOOKCASE = furniture("bookcase", new double[]{0, 0, 8, 16, 16, 16}, -1, SoundType.WOOD);
	public static final Block POTTED_PLANT = furniture("potted_plant", new double[]{3, 0, 3, 13, 16, 13}, -1, SoundType.AZALEA_LEAVES);

	public static final Block[] FURNITURE = {OAK_CHAIR, BAR_STOOL, SOFA, DINING_TABLE, COFFEE_TABLE, FLOOR_LAMP, TELEVISION, KITCHEN_COUNTER, FRIDGE,
			SCHOOL_DESK, LOCKER, LAB_CONSOLE, BOOKCASE, POTTED_PLANT};

	public static final net.minecraft.world.level.block.entity.BlockEntityType<FurnitureStorageBlockEntity> STORAGE_FURNITURE = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			PhantomMod.id("storage_furniture"), net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(FurnitureStorageBlockEntity::new, FRIDGE, LOCKER).build(null));

	private static Block register(String name, Block b) {
		com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id(name), b);
		com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id(name), new BlockItem(b, new Item.Properties()));
		return b;
	}

	private static Block furniture(String name, double[] box, double seat, SoundType sound) {
		return furniture(name, box, seat, sound, 0);
	}

	private static Block furniture(String name, double[] box, double seat, SoundType sound, boolean lamp) {
		return furniture(name, box, seat, sound, lamp ? 14 : 6);
	}

	private static Block furniture(String name, double[] box, double seat, SoundType sound, int light) {
		Block b = com.phantompowers.compat.Reg.register(BuiltInRegistries.BLOCK, PhantomMod.id(name), new FurnitureBlock(BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).strength(1.5f).noOcclusion().sound(sound).lightLevel(state -> light), box, seat));
		com.phantompowers.compat.Reg.register(BuiltInRegistries.ITEM, PhantomMod.id(name), new BlockItem(b, new Item.Properties()));
		return b;
	}

	private ModBlocks() {}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
			entries.accept(ECTO_STONE_ITEM);
			entries.accept(ECTO_GRASS_ITEM);
			entries.accept(GHOST_CRATE_ITEM);
			entries.accept(PORTAL_FRAME_ITEM);
			entries.accept(HAZARD_PLATING_ITEM);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
			entries.accept(PORTAL_FRAME_ITEM);
			entries.accept(HAZARD_PLATING_ITEM);
		});
	}
}
