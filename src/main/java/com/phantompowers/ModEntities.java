package com.phantompowers;

import com.phantompowers.entity.CrateKingEntity;
import com.phantompowers.entity.CrateProjectileEntity;
import com.phantompowers.entity.FriendlyGhostEntity;
import com.phantompowers.entity.GliderEntity;
import com.phantompowers.entity.VoltageEntity;
import com.phantompowers.entity.WishkeeperEntity;
import com.phantompowers.entity.RoomGhostEntity;
import com.phantompowers.entity.GhostJailerEntity;
import com.phantompowers.entity.HostileGhostEntity;
import com.phantompowers.compat.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final EntityType<com.phantompowers.entity.MissileEntity> MISSILE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("wrist_missile"),
			EntityType.Builder.<com.phantompowers.entity.MissileEntity>of(com.phantompowers.entity.MissileEntity::new, MobCategory.MISC)
					.sized(0.3f, 0.3f).clientTrackingRange(8).updateInterval(1).build("wrist_missile"));

	public static final EntityType<com.phantompowers.entity.EctoConstructEntity> ECTO_CONSTRUCT = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ecto_construct"),
			EntityType.Builder.<com.phantompowers.entity.EctoConstructEntity>of(com.phantompowers.entity.EctoConstructEntity::new, MobCategory.MISC)
					.sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(1).fireImmune().build("ecto_construct"));

	public static final EntityType<com.phantompowers.entity.GhostCloneEntity> GHOST_CLONE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ghost_clone"),
			EntityType.Builder.of(com.phantompowers.entity.GhostCloneEntity::new, MobCategory.MISC)
					.sized(0.6f, 1.8f).clientTrackingRange(10).updateInterval(2).build("ghost_clone"));

	public static final EntityType<com.phantompowers.entity.GhostBikeEntity> GHOST_BIKE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ghost_bike"),
			EntityType.Builder.<com.phantompowers.entity.GhostBikeEntity>of(com.phantompowers.entity.GhostBikeEntity::new, MobCategory.MISC)
					.sized(1.1f, 1.2f).clientTrackingRange(10).build("ghost_bike"));

	public static final EntityType<com.phantompowers.entity.RevEntity> REV = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("rev"),
			EntityType.Builder.of(com.phantompowers.entity.RevEntity::new, MobCategory.MONSTER)
					.sized(1.7f, 2.3f).clientTrackingRange(12).updateInterval(1).fireImmune().build("rev"));

	public static final EntityType<com.phantompowers.entity.RoxyEntity> ROXY = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("roxy"),
			EntityType.Builder.of(com.phantompowers.entity.RoxyEntity::new, MobCategory.MONSTER)
					.sized(0.7f, 2.0f).clientTrackingRange(12).fireImmune().build("roxy"));

	public static final EntityType<com.phantompowers.entity.ShadeEntity> SHADE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("shade"),
			EntityType.Builder.of(com.phantompowers.entity.ShadeEntity::new, MobCategory.MONSTER)
					.sized(1.0f, 2.8f).clientTrackingRange(10).fireImmune().build("shade"));

	public static final EntityType<com.phantompowers.entity.KissEntity> KISS = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("kiss"),
			EntityType.Builder.<com.phantompowers.entity.KissEntity>of(com.phantompowers.entity.KissEntity::new, MobCategory.MISC)
					.sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(2).build("kiss"));

	public static final EntityType<com.phantompowers.entity.PinkOrbEntity> PINK_ORB = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("pink_orb"),
			EntityType.Builder.<com.phantompowers.entity.PinkOrbEntity>of(com.phantompowers.entity.PinkOrbEntity::new, MobCategory.MISC)
					.sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(2).build("pink_orb"));

	public static final EntityType<com.phantompowers.entity.GhostNetProjectile> GHOST_NET_PROJECTILE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ghost_net_projectile"),
			EntityType.Builder.<com.phantompowers.entity.GhostNetProjectile>of(com.phantompowers.entity.GhostNetProjectile::new, MobCategory.MISC)
					.sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(2).build("ghost_net_projectile"));

	public static final EntityType<com.phantompowers.entity.GhostNetTrapEntity> GHOST_NET_TRAP = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ghost_net_trap"),
			EntityType.Builder.<com.phantompowers.entity.GhostNetTrapEntity>of(com.phantompowers.entity.GhostNetTrapEntity::new, MobCategory.MISC)
					.sized(0.5f, 0.5f).clientTrackingRange(10).updateInterval(1).fireImmune().build("ghost_net_trap"));

	public static final EntityType<com.phantompowers.entity.GhoulEntity> GHOUL = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE, PhantomMod.id("ghoul"),
			EntityType.Builder.of(com.phantompowers.entity.GhoulEntity::new, MobCategory.MONSTER).sized(0.7f, 2.2f).clientTrackingRange(10).build("ghoul"));
	public static final EntityType<com.phantompowers.entity.SpecterKnightEntity> SPECTER_KNIGHT = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE, PhantomMod.id("specter_knight"),
			EntityType.Builder.of(com.phantompowers.entity.SpecterKnightEntity::new, MobCategory.MONSTER).sized(0.7f, 2.1f).clientTrackingRange(10).build("specter_knight"));
	public static final EntityType<com.phantompowers.entity.LostSoulEntity> LOST_SOUL = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE, PhantomMod.id("lost_soul"),
			EntityType.Builder.of(com.phantompowers.entity.LostSoulEntity::new, MobCategory.CREATURE).sized(0.6f, 2.0f).clientTrackingRange(10).build("lost_soul"));
	public static final EntityType<com.phantompowers.entity.GhostYetiEntity> GHOST_YETI = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE, PhantomMod.id("ghost_yeti"),
			EntityType.Builder.of(com.phantompowers.entity.GhostYetiEntity::new, MobCategory.CREATURE).sized(1.4f, 2.4f).clientTrackingRange(10).build("ghost_yeti"));

	public static final EntityType<com.phantompowers.entity.PlayerCloneEntity> PLAYER_CLONE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE, PhantomMod.id("player_clone"),
			EntityType.Builder.of(com.phantompowers.entity.PlayerCloneEntity::new, MobCategory.MISC).sized(0.5f, 1.45f).clientTrackingRange(10).build("player_clone"));

	public static final EntityType<com.phantompowers.entity.DoloraEntity> DOLORA = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE, PhantomMod.id("dolora"),
			EntityType.Builder.of(com.phantompowers.entity.DoloraEntity::new, MobCategory.MONSTER).sized(0.7f, 2.0f).clientTrackingRange(12).fireImmune().build("dolora"));

	public static final EntityType<HostileGhostEntity> HOSTILE_GHOST = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("hostile_ghost"),
			EntityType.Builder.of(HostileGhostEntity::new, MobCategory.MONSTER)
					.sized(0.7f, 1.9f).clientTrackingRange(10).build("hostile_ghost"));

	public static final EntityType<FriendlyGhostEntity> FRIENDLY_GHOST = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("friendly_ghost"),
			EntityType.Builder.of(FriendlyGhostEntity::new, MobCategory.AMBIENT)
					.sized(0.7f, 1.9f).clientTrackingRange(10).build("friendly_ghost"));

	public static final EntityType<GhostJailerEntity> GHOST_JAILER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ghost_jailer"),
			EntityType.Builder.of(GhostJailerEntity::new, MobCategory.MONSTER)
					.sized(1.45f, 3.8f).clientTrackingRange(12).fireImmune().build("ghost_jailer"));

	public static final EntityType<GliderEntity> GLIDER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("hover_glider"),
			EntityType.Builder.<GliderEntity>of(GliderEntity::new, MobCategory.MISC)
					.sized(1.6f, 0.3f).clientTrackingRange(10).build("hover_glider"));

	public static final EntityType<com.phantompowers.entity.SkimmerEntity> SKIMMER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("ecto_skimmer"),
			EntityType.Builder.<com.phantompowers.entity.SkimmerEntity>of(com.phantompowers.entity.SkimmerEntity::new, MobCategory.MISC)
					.sized(2.6f, 2.2f).clientTrackingRange(12).build("ecto_skimmer"));

	public static final EntityType<com.phantompowers.entity.SeatEntity> SEAT = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("seat"),
			EntityType.Builder.<com.phantompowers.entity.SeatEntity>of(com.phantompowers.entity.SeatEntity::new, MobCategory.MISC)
					.sized(0.1f, 0.1f).clientTrackingRange(8).noSave().build("seat"));

	public static final EntityType<CrateKingEntity> CRATE_KING = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("crate_king"),
			EntityType.Builder.of(CrateKingEntity::new, MobCategory.MONSTER)
					.sized(1.4f, 3.6f).clientTrackingRange(12).fireImmune().build("crate_king"));

	public static final EntityType<com.phantompowers.entity.ChefGhoulashEntity> CHEF_GHOULASH = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("chef_ghoulash"),
			EntityType.Builder.of(com.phantompowers.entity.ChefGhoulashEntity::new, MobCategory.MONSTER)
					.sized(0.9f, 2.2f).clientTrackingRange(12).fireImmune().build("chef_ghoulash"));

	public static final EntityType<com.phantompowers.entity.FoodProjectileEntity> FOOD_PROJECTILE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("food_projectile"),
			EntityType.Builder.<com.phantompowers.entity.FoodProjectileEntity>of(com.phantompowers.entity.FoodProjectileEntity::new, MobCategory.MISC)
					.sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(10).build("food_projectile"));

	public static final EntityType<com.phantompowers.entity.RageWyvernEntity> RAGE_WYVERN = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("rage_wyvern"),
			EntityType.Builder.of(com.phantompowers.entity.RageWyvernEntity::new, MobCategory.MONSTER)
					.sized(3.8f, 3.4f).clientTrackingRange(16).updateInterval(1).fireImmune().build("rage_wyvern"));

	public static final EntityType<com.phantompowers.entity.WyvernFireballEntity> WYVERN_FIREBALL = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("wyvern_fireball"),
			EntityType.Builder.<com.phantompowers.entity.WyvernFireballEntity>of(com.phantompowers.entity.WyvernFireballEntity::new, MobCategory.MISC)
					.sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(2).build("wyvern_fireball"));

	public static final EntityType<com.phantompowers.entity.TownspersonEntity> TOWNSPERSON = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("townsperson"),
			EntityType.Builder.of(com.phantompowers.entity.TownspersonEntity::new, MobCategory.CREATURE)
					.sized(0.6f, 1.8f).clientTrackingRange(10).build("townsperson"));

	public static final EntityType<com.phantompowers.entity.CollectorEntity> COLLECTOR = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("collector"),
			EntityType.Builder.of(com.phantompowers.entity.CollectorEntity::new, MobCategory.MONSTER)
					.sized(0.8f, 2.3f).clientTrackingRange(12).fireImmune().build("collector"));

	public static final EntityType<CrateProjectileEntity> CRATE_PROJECTILE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("crate_projectile"),
			EntityType.Builder.<CrateProjectileEntity>of(CrateProjectileEntity::new, MobCategory.MISC)
					.sized(0.6f, 0.6f).clientTrackingRange(6).updateInterval(10).build("crate_projectile"));

	public static final EntityType<VoltageEntity> VOLTAGE = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("voltage"),
			EntityType.Builder.of(VoltageEntity::new, MobCategory.MONSTER)
					.sized(0.9f, 2.9f).clientTrackingRange(12).fireImmune().build("voltage"));

	public static final EntityType<RoomGhostEntity> ROOM_GHOST = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("room_ghost"),
			EntityType.Builder.of(RoomGhostEntity::new, MobCategory.MONSTER)
					.sized(0.7f, 1.9f).clientTrackingRange(10).build("room_ghost"));

	public static final EntityType<WishkeeperEntity> WISHKEEPER = com.phantompowers.compat.Reg.register(BuiltInRegistries.ENTITY_TYPE,
			PhantomMod.id("wishkeeper"),
			EntityType.Builder.of(WishkeeperEntity::new, MobCategory.MONSTER)
					.sized(1.1f, 3.3f).clientTrackingRange(12).fireImmune().build("wishkeeper"));

	private ModEntities() {}

	public static void init() {
	}

	/** Default attributes for each mob (run by Forge's attribute event, once every attribute exists). */
	public static void registerAttributes() {
		FabricDefaultAttributeRegistry.register(HOSTILE_GHOST, HostileGhostEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PLAYER_CLONE, com.phantompowers.entity.PlayerCloneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DOLORA, com.phantompowers.entity.DoloraEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GHOUL, com.phantompowers.entity.GhoulEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SPECTER_KNIGHT, com.phantompowers.entity.SpecterKnightEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LOST_SOUL, com.phantompowers.entity.LostSoulEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GHOST_YETI, com.phantompowers.entity.GhostYetiEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(FRIENDLY_GHOST, FriendlyGhostEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GHOST_JAILER, GhostJailerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRATE_KING, CrateKingEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(REV, com.phantompowers.entity.RevEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GHOST_CLONE, com.phantompowers.entity.GhostCloneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ROXY, com.phantompowers.entity.RoxyEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CHEF_GHOULASH, com.phantompowers.entity.ChefGhoulashEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(RAGE_WYVERN, com.phantompowers.entity.RageWyvernEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(TOWNSPERSON, com.phantompowers.entity.TownspersonEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(COLLECTOR, com.phantompowers.entity.CollectorEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SHADE, com.phantompowers.entity.ShadeEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VOLTAGE, VoltageEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ROOM_GHOST, RoomGhostEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(WISHKEEPER, WishkeeperEntity.createAttributes());
	}
}
