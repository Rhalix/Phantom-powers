package com.phantompowers;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.ChefGhoulashEntity;
import com.phantompowers.entity.CollectorEntity;
import com.phantompowers.entity.CrateKingEntity;
import com.phantompowers.entity.DoloraEntity;
import com.phantompowers.entity.EctoConstructEntity;
import com.phantompowers.entity.FriendlyGhostEntity;
import com.phantompowers.entity.GhostJailerEntity;
import com.phantompowers.entity.GhostNetProjectile;
import com.phantompowers.entity.GhostYetiEntity;
import com.phantompowers.entity.GhoulEntity;
import com.phantompowers.entity.HostileGhostEntity;
import com.phantompowers.entity.LostSoulEntity;
import com.phantompowers.entity.MissileEntity;
import com.phantompowers.entity.PlayerCloneEntity;
import com.phantompowers.entity.RageWyvernEntity;
import com.phantompowers.entity.RevEntity;
import com.phantompowers.entity.RoxyEntity;
import com.phantompowers.entity.ShadeEntity;
import com.phantompowers.entity.SkimmerEntity;
import com.phantompowers.entity.SpecterKnightEntity;
import com.phantompowers.entity.VoltageEntity;
import com.phantompowers.entity.WishkeeperEntity;
import com.phantompowers.world.GhostPrison;
import com.phantompowers.world.GhostRooms;
import com.phantompowers.world.GhostZoneLife;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

/** /phantom commands for testing (need cheats / operator). */
public final class PhantomCommands {
	private PhantomCommands() {}

	public static final String[] PLACES = {"amity_park", "ghost_lab", "ghost_prison", "crate_keep", "concert_stage", "wish_palace", "ghost_highway", "gloom_manor"};

	/** Teleport to one of the mod's structures (building it first if it isn't there yet). */
	static int teleport(CommandSourceStack src, String place) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer p = src.getPlayerOrException();
		var server = src.getServer();
		if (place.equals("amity_park") || place.equals("ghost_lab")) {
			if (!com.phantompowers.world.AmityPark.request(server)) {
				src.sendSuccess(() -> Component.literal("Amity Park is being built (" + com.phantompowers.world.AmityPark.progress(server) + "%). Try again in a moment!"), false);
				return 0;
			}
			BlockPos c = com.phantompowers.world.AmityPark.state(server).center;
			net.minecraft.world.phys.Vec3 at = place.equals("amity_park") ? com.phantompowers.world.AmityPark.entrance(c)
					: net.minecraft.world.phys.Vec3.atBottomCenterOf(com.phantompowers.world.AmityPark.lab(c)).add(0, 0, 2);
			p.teleportTo(server.overworld(), at.x, at.y, at.z, place.equals("amity_park") ? -90f : 180f, 0f);
			src.sendSuccess(() -> Component.literal("Teleported to " + (place.equals("amity_park") ? "Amity Park" : "the Ghost Lab")), false);
			return 1;
		}
		ServerLevel zone = server.getLevel(PortalLogic.GHOST_ZONE);
		if (zone == null) return 0;
		BlockPos near = p.level() == zone ? p.blockPosition() : BlockPos.ZERO;
		BlockPos at;
		switch (place) {
			case "ghost_prison" -> { at = GhostZoneLife.nearestPrison(zone, near); GhostZoneLife.ensurePrison(zone, at); }
			case "crate_keep" -> { at = GhostZoneLife.nearestCrateKeep(zone, near); GhostZoneLife.ensureCrateKeep(zone, at); }
			case "concert_stage" -> { at = GhostZoneLife.nearestStage(zone, near); GhostZoneLife.ensureStage(zone, at); }
			case "wish_palace" -> { at = GhostZoneLife.nearestPalace(zone, near); GhostZoneLife.ensurePalace(zone, at); }
			case "ghost_highway" -> { at = GhostZoneLife.nearestRoad(zone, near); GhostZoneLife.ensureRoad(zone, at); }
			case "gloom_manor" -> { at = GhostZoneLife.nearestManor(zone, near); GhostZoneLife.ensureManor(zone, at); }
			default -> {
				src.sendFailure(Component.literal("Unknown place. Try: " + String.join(", ", PLACES)));
				return 0;
			}
		}
		// land on top of whatever is there
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(at.getX(), Math.min(zone.getMaxBuildHeight() - 2, at.getY() + 40), at.getZ());
		while (m.getY() > at.getY() - 20 && zone.getBlockState(m).isAir()) m.move(0, -1, 0);
		double y = zone.getBlockState(m).isAir() ? at.getY() + 2 : m.getY() + 1;
		p.teleportTo(zone, at.getX() + 0.5, y, at.getZ() + 0.5, p.getYRot(), 0f);
		p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 100, 0, false, false));
		String nice = place.replace('_', ' ');
		src.sendSuccess(() -> Component.literal("Teleported to the " + nice + " (" + at.getX() + ", " + at.getZ() + ")"), false);
		return 1;
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("party")
				.then(Commands.literal("invite").then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player())
						.executes(ctx -> {
							Party.handle(ctx.getSource().getPlayerOrException(), Party.INVITE,
									net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "player").getName().getString());
							return 1;
						})))
				.then(Commands.literal("accept").executes(ctx -> { Party.handle(ctx.getSource().getPlayerOrException(), Party.ACCEPT, ""); return 1; }))
				.then(Commands.literal("decline").executes(ctx -> { Party.handle(ctx.getSource().getPlayerOrException(), Party.DECLINE, ""); return 1; }))
				.then(Commands.literal("leave").executes(ctx -> { Party.handle(ctx.getSource().getPlayerOrException(), Party.LEAVE, ""); return 1; })));
		dispatcher.register(Commands.literal("npcs")
				.executes(ctx -> NpcShowcase.show(ctx.getSource().getPlayerOrException()))
				.then(Commands.literal("clear").executes(ctx -> {
					int n = NpcShowcase.clear(ctx.getSource().getPlayerOrException());
					ctx.getSource().sendSuccess(() -> Component.literal(n == 0 ? "No line-up to put away." : "Put away " + n + " people."), false);
					return n;
				})));
		dispatcher.register(Commands.literal("ghosts")
				.executes(ctx -> NpcShowcase.showGhosts(ctx.getSource().getPlayerOrException()))
				.then(Commands.literal("clear").executes(ctx -> {
					int n = NpcShowcase.clearGhosts(ctx.getSource().getPlayerOrException());
					ctx.getSource().sendSuccess(() -> Component.literal(n == 0 ? "No ghost line-up to put away." : "Put away " + n + " ghosts."), false);
					return n;
				})));
		dispatcher.register(Commands.literal("skip")
				.executes(ctx -> {
					Story.skip(ctx.getSource().getPlayerOrException());
					return 1;
				})
				.then(Commands.literal("part").executes(ctx -> {
					Story.skip(ctx.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("mission").executes(ctx -> {
					Story.skipMission(ctx.getSource().getPlayerOrException());
					return 1;
				})));
		dispatcher.register(Commands.literal("story")
				.executes(ctx -> {
					Story.open(ctx.getSource().getPlayerOrException());
					return 1;
				})
				.then(Commands.literal("restart").executes(ctx -> {
					Story.restart(ctx.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("travel").executes(ctx -> {
					Story.fastTravel(ctx.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("fix").executes(ctx -> {
					Story.fix(ctx.getSource().getPlayerOrException(), true);
					return 1;
				}))
				.then(Commands.literal("info").executes(ctx -> {
					Story.debug(ctx.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("skip").executes(ctx -> {
					Story.skip(ctx.getSource().getPlayerOrException());
					return 1;
				}).then(Commands.literal("mission").executes(ctx -> {
					Story.skipMission(ctx.getSource().getPlayerOrException());
					return 1;
				}))));
		dispatcher.register(Commands.literal("phantom")
				.requires(src -> src.hasPermission(2))
				.then(Commands.literal("tp")
						.then(Commands.argument("place", com.mojang.brigadier.arguments.StringArgumentType.word())
								.suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(PLACES, b))
								.executes(ctx -> teleport(ctx.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "place")))))
				.then(Commands.literal("rebuildtown").executes(ctx -> {
					boolean ok = com.phantompowers.world.AmityPark.rebuild(ctx.getSource().getServer());
					ctx.getSource().sendSuccess(() -> Component.literal(ok ? "Rebuilding Amity Park's buildings with the latest designs (in the background)..."
							: "There's no Amity Park to rebuild yet (or it's already being built)."), false);
					return ok ? 1 : 0;
				}))
				.then(Commands.literal("acne")
						.then(Commands.literal("cure").executes(ctx -> {
							DarkPowers.endAcne(ctx.getSource().getPlayerOrException(), false);
							ctx.getSource().sendSuccess(() -> Component.literal("Ecto acne cured."), false);
							return 1;
						}))
						.then(Commands.literal("finish").executes(ctx -> {
							DarkPowers.endAcne(ctx.getSource().getPlayerOrException(), true);
							ctx.getSource().sendSuccess(() -> Component.literal("Ecto acne finished: you're the dark half-ghost now."), false);
							return 1;
						})))
				.then(Commands.literal("grant").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					GhostPowers.grantPowers(p);
					ctx.getSource().sendSuccess(() -> Component.literal("You now have ghost powers. Press V!"), false);
					return 1;
				}))
				.then(Commands.literal("points")
						.then(Commands.argument("amount", IntegerArgumentType.integer(1, 999)).executes(ctx -> {
							ServerPlayer p = ctx.getSource().getPlayerOrException();
							int amount = IntegerArgumentType.getInteger(ctx, "amount");
							GhostState st = GhostState.of(p.getServer());
							st.data(p.getUUID()).points += amount;
							st.data(p.getUUID()).totalPoints += amount;
							st.setDirty();
							GhostPowers.syncNow(p);
							ctx.getSource().sendSuccess(() -> Component.literal("Added " + amount + " stat points."), false);
							return 1;
						})))
				.then(Commands.literal("unlockall").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					GhostPowers.grantPowers(p);
					GhostState st = GhostState.of(p.getServer());
					st.data(p.getUUID()).unlocked = 0b111111;
					st.setDirty();
					GhostPowers.syncNow(p);
					ctx.getSource().sendSuccess(() -> Component.literal("All ghost powers unlocked."), false);
					return 1;
				}))
				.then(Commands.literal("reset").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					GhostState st = GhostState.of(p.getServer());
					GhostPowers.endForm(p, st.data(p.getUUID()));
					st.reset(p.getUUID());
					GhostPowers.syncNow(p);
					ctx.getSource().sendSuccess(() -> Component.literal("Ghost powers removed."), false);
					return 1;
				}))
				.then(Commands.literal("testportal").executes(ctx -> {
					ServerLevel w = ctx.getSource().getLevel();
					BlockPos base = BlockPos.containing(ctx.getSource().getPosition()).offset(3, 0, 3);
					int n = PortalLogic.testPortal(w, base);
					if (n > 0) {
						ctx.getSource().sendSuccess(() -> Component.literal("Portal test: OK (" + n + " portal blocks lit)"), false);
						return 1;
					}
					ctx.getSource().sendFailure(Component.literal("Portal test: FAILED"));
					return 0;
				}))
				.then(Commands.literal("testrooms").executes(ctx -> {
					ServerLevel rooms = ctx.getSource().getServer().getLevel(GhostRooms.ROOMS);
					if (rooms == null) {
						ctx.getSource().sendFailure(Component.literal("Room test: FAILED (no rooms dimension)"));
						return 0;
					}
					int n = GhostRooms.testBuildAll(rooms);
					ctx.getSource().sendSuccess(() -> Component.literal("Room test: OK (" + n + " rooms built)"), false);
					return 1;
				}))
				.then(Commands.literal("testprison").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) {
						ctx.getSource().sendFailure(Component.literal("Prison test: FAILED (no Ghost Zone)"));
						return 0;
					}
					GhostJailerEntity j = GhostPrison.buildDesign(zone, new BlockPos(40000, 112, 40000), net.minecraft.util.RandomSource.create(1), false);
					int ghosts = zone.getEntitiesOfClass(AbstractGhostEntity.class,
							new net.minecraft.world.phys.AABB(new BlockPos(40000, 112, 40000)).inflate(40), g -> true).size();
					if (j == null) {
						ctx.getSource().sendFailure(Component.literal("Prison test: FAILED (no jailer)"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Prison test: OK (" + ghosts + " ghosts incl. jailer)"), false);
					return 1;
				}))
				.then(Commands.literal("prison").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel zone = p.getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					BlockPos at = p.serverLevel() == zone ? p.blockPosition() : BlockPos.ZERO;
					BlockPos prison = GhostZoneLife.nearestPrison(zone, at);
					GhostZoneLife.ensurePrison(zone, prison);
					p.teleportTo(zone, prison.getX() + 0.5, prison.getY(), prison.getZ() + 24.5, 180f, 0f);
					ctx.getSource().sendSuccess(() -> Component.literal("Welcome to the Ghost Prison..."), false);
					return 1;
				}))
				.then(Commands.literal("crateking").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel zone = p.getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					BlockPos at = p.serverLevel() == zone ? p.blockPosition() : BlockPos.ZERO;
					BlockPos keep = GhostZoneLife.nearestCrateKeep(zone, at);
					GhostZoneLife.ensureCrateKeep(zone, keep);
					p.teleportTo(zone, keep.getX() + 0.5, keep.getY(), keep.getZ() + 22.5, 180f, 0f);
					ctx.getSource().sendSuccess(() -> Component.literal("The Box Ghost's warehouse..."), false);
					return 1;
				}))
				.then(Commands.literal("testcrate").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var king = com.phantompowers.world.CrateKeep.build(zone, new BlockPos(-40000, 110, 40000), net.minecraft.util.RandomSource.create(2));
					if (king == null) {
						ctx.getSource().sendFailure(Component.literal("Crate test: FAILED"));
						return 0;
					}
					// Force stage two to make sure the transformation works
					king.setHealth(king.getMaxHealth() * 0.4f);
					ctx.getSource().sendSuccess(() -> Component.literal("Crate test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("wishkeeper").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel zone = p.getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					BlockPos at = p.serverLevel() == zone ? p.blockPosition() : BlockPos.ZERO;
					BlockPos palace = GhostZoneLife.nearestPalace(zone, at);
					GhostZoneLife.ensurePalace(zone, palace);
					p.teleportTo(zone, palace.getX() + 0.5, palace.getY(), palace.getZ() + 15.5, 180f, 0f);
					ctx.getSource().sendSuccess(() -> Component.literal("Desiree's palace... be careful what you wish for."), false);
					return 1;
				}))
				.then(Commands.literal("testthermos").executes(ctx -> {
					ServerLevel cell = ctx.getSource().getServer().getLevel(ThermosPrison.DIM);
					if (cell == null || !ThermosPrison.buildCell(cell, ThermosPrison.cellFor(java.util.UUID.randomUUID()))) {
						ctx.getSource().sendFailure(Component.literal("Thermos test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Thermos test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testbikers").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					com.phantompowers.world.GhostHighway.build(zone, new BlockPos(40000, 110, -40000), net.minecraft.util.RandomSource.create(9));
					var rev = BikerCoupleItem.spawnCouple(zone, new net.minecraft.world.phys.Vec3(40.5, 190, 60.5), 0f);
					var dummy = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(zone);
					if (rev == null || dummy == null) return 0;
					dummy.moveTo(40.5, 190, 66.5, 0, 0);
					dummy.setNoGravity(true);
					zone.addFreshEntity(dummy);
					var roxy = rev.getFirstPassenger() instanceof com.phantompowers.entity.RoxyEntity r ? r : null;
					boolean riding = roxy != null;
					rev.testMoves(zone, dummy);
					if (roxy != null) roxy.testMoves(zone, dummy);
					// the couple's special stage: put them both below half and make sure they team up
					if (roxy != null) {
						rev.setHealth(rev.getMaxHealth() * 0.3f);
						roxy.setHealth(roxy.getMaxHealth() * 0.3f);
						rev.startRideOrDie(zone, roxy);
					}
					var shadeBoss = ModEntities.SHADE.create(zone);
					boolean shadeOk = false;
					if (shadeBoss != null) {
						shadeBoss.moveTo(36.5, 190, 60.5, 0, 0);
						zone.addFreshEntity(shadeBoss);
						shadeBoss.testMoves(zone, dummy);
						shadeOk = shadeBoss.isBoss() && com.phantompowers.FrostLogic.isBoss(shadeBoss);
						shadeBoss.discard();
					}
					boolean ok = shadeOk && riding && rev.hasShade(zone) && rev.shadowPhase() && rev.rideOrDie() && roxy != null && roxy.getVehicle() == rev;
					rev.discard();
					if (roxy != null) roxy.discard();
					dummy.discard();
					if (!ok) {
						ctx.getSource().sendFailure(Component.literal("Biker test: FAILED (riding=" + riding + ", shadeBoss=" + shadeOk + ")"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Biker test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testnet").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var ghost = ModEntities.HOSTILE_GHOST.create(zone);
					if (ghost == null) return 0;
					ghost.moveTo(-30.5, 190, -30.5, 0, 0);
					ghost.setNoGravity(true);
					zone.addFreshEntity(ghost);
					zone.getChunk(-2, -2);
					boolean netted = com.phantompowers.entity.GhostNetTrapEntity.trap(zone, ghost, null);
					var thrown = new com.phantompowers.entity.GhostNetProjectile(ModEntities.GHOST_NET_PROJECTILE, zone);
					boolean ok = netted && thrown.getItem().is(ModItems.GHOST_NET);
					ghost.discard();
					if (!ok) {
						ctx.getSource().sendFailure(Component.literal("Net test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Net test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testzone").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var biomes = zone.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
					boolean ok = true;
					for (String b : new String[]{"ghost_zone", "frostbite_tundra", "shadow_thicket", "crystal_spires", "wailing_wastes"})
						ok &= biomes.containsKey(PhantomMod.id(b));
					var ghoul = ModEntities.GHOUL.create(zone);
					var knight = ModEntities.SPECTER_KNIGHT.create(zone);
					var soul = ModEntities.LOST_SOUL.create(zone);
					var yeti = ModEntities.GHOST_YETI.create(zone);
					ok &= ghoul != null && ghoul.isWalker() && knight != null && soul != null && yeti != null && !yeti.isTamed();
					// sample the biome map over a wide area: more than one biome should show up
					java.util.Set<String> seen = new java.util.HashSet<>();
					for (int x = -3000; x <= 3000; x += 250) for (int z = -3000; z <= 3000; z += 250) {
						zone.getChunkSource().getGenerator().getBiomeSource();
						var key = zone.getChunkSource().randomState() == null ? null
								: zone.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(x >> 2, 100 >> 2, z >> 2,
										zone.getChunkSource().randomState().sampler()).unwrapKey();
						if (key != null && key.isPresent()) seen.add(key.get().location().getPath());
					}
					ok &= seen.size() >= 3;
					final String found = String.join(",", seen);
					if (!ok) {
						ctx.getSource().sendFailure(Component.literal("Zone test: FAILED (" + found + ")"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Zone test: OK (" + found + ")"), false);
					return 1;
				}))
				.then(Commands.literal("testdolora").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					BlockPos c = new BlockPos(60000, 120, -60000);
					zone.getChunk(c.getX() >> 4, c.getZ() >> 4);
					var dolora = com.phantompowers.world.GloomManor.build(zone, c, net.minecraft.util.RandomSource.create(3));
					var dummy = ModEntities.FRIENDLY_GHOST.create(zone);
					boolean ok = dolora != null && dummy != null;
					if (ok) {
						dummy.moveTo(c.getX() + 2.5, c.getY() + 1, c.getZ() + 2.5, 0, 0);
						zone.addFreshEntity(dummy);
						dolora.testMoves(zone, dummy);
						ok = dolora.phase() == com.phantompowers.entity.DoloraEntity.QUEEN && FrostLogic.isBoss(dolora);
						dolora.discard();
						dummy.discard();
					}
					// cloning: a clone can be created and set up
					var clone = ModEntities.PLAYER_CLONE.create(zone);
					ok &= clone != null;
					if (clone != null) {
						clone.setup(java.util.UUID.randomUUID(), "Tester", true);
						ok &= clone.isFemale() && clone.getCustomName() != null;
					}
					ok &= ModBlocks.CLONING_POD.defaultBlockState().hasProperty(CloningPodBlock.ACTIVE);
					if (!ok) {
						ctx.getSource().sendFailure(Component.literal("Penelope Spectra test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Penelope Spectra test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testdark").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var c = ModEntities.ECTO_CONSTRUCT.create(zone);
					var m = new com.phantompowers.entity.MissileEntity(ModEntities.MISSILE, zone);
					int[] col = SuitColors.sanitize(new int[]{0x123456, 0xFFFFFFFF, 1, 2, 3, 7});
					boolean ok = c != null && col[1] == 0xFFFFFF && col[SuitColors.FLAGS] == 1
							&& GhostPowers.darkOnly(GhostPowers.STINGER) && !GhostPowers.darkOnly(GhostPowers.BLAST)
							&& GhostPowers.NAMES.length == GhostPowers.SKILL_COUNT && GhostPowers.DESCRIPTIONS.length == GhostPowers.SKILL_COUNT
							&& GhostPowers.COSTS.length == GhostPowers.SKILL_COUNT
							&& HunterGear.tier(new net.minecraft.world.item.ItemStack(ModItems.HUNTER_SUIT)) == 0 && m.getItem() != null
							&& ModItems.PROTOTYPE_PORTAL instanceof net.minecraft.world.item.BlockItem
							&& ModBlocks.PROTOTYPE_PORTAL.defaultBlockState().hasProperty(PrototypePortalBlock.FACING)
							&& DarkPowers.portalKnock(DarkPowers.PORTAL_TICKS) > 2.0 && DarkPowers.portalKnock(10) < 0
							&& DarkPowers.spinPos(net.minecraft.world.phys.Vec3.ZERO, 20).length() > 1
							&& Cutscenes.originForward(Cutscenes.ORIGIN_TICKS) > 2 && Cutscenes.darkLift(40) > 0
							&& HunterPaint.paint(new net.minecraft.world.item.ItemStack(ModItems.GHOST_BLASTER)) == -1
							&& HunterPaint.weaponBoost(new net.minecraft.world.item.ItemStack(ModItems.GHOST_BLASTER)) == 1f
							&& !HunterPaint.costText(3).isEmpty() && ModBlocks.HUNTER_WORKBENCH.defaultBlockState().hasProperty(HunterWorkbenchBlock.FACING)
							&& ModItems.ACNE_CREAM != null && Cutscenes.heroLift(30) > 0 && Cutscenes.SUIT_DONE < Cutscenes.SUIT_TICKS
							&& Cutscenes.heroOffLift(0) > 0 && Cutscenes.darkOffLift(30) > 0 && Cutscenes.SUIT_OFF_DONE < Cutscenes.SUIT_OFF_TICKS;
					if (!ok) {
						ctx.getSource().sendFailure(Component.literal("Dark test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Dark test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testgear").executes(ctx -> {
					try {
					var server = ctx.getSource().getServer();
					ServerLevel zone = server.getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					BlockPos o = new BlockPos(7000, 150, 7000);
					zone.getChunk(o);
					zone.getChunk(o.offset(12, 0, 12));
					java.util.List<BlockPos> ems = java.util.List.of(o, o.east(10), o.south(10));
					for (BlockPos e : ems) zone.setBlock(e, ModBlocks.SHIELD_EMITTER.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
					ShieldDomes.Dome d = ShieldDomes.raise(zone, 424242, ems);
					boolean domeOk = d != null && d.radius > 6 && zone.getBlockState(o).getValue(ShieldEmitterBlock.ACTIVE) && ShieldDomes.isUp(424242);
					boolean pushed = false;
					if (d != null) {
						var ghost = ModEntities.HOSTILE_GHOST.create(zone);
						if (ghost != null) {
							ghost.moveTo(d.center.x, d.center.y + 2, d.center.z, 0, 0);
							zone.addFreshEntity(ghost);
							ShieldDomes.tick(server);
							pushed = ghost.getBoundingBox().getCenter().distanceTo(d.center) > d.radius;
							ghost.discard();
						}
					}
					ShieldDomes.lower(server, 424242, false);
					boolean off = !zone.getBlockState(o).getValue(ShieldEmitterBlock.ACTIVE) && !ShieldDomes.isUp(424242);
					for (BlockPos e : ems) zone.setBlock(e, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
					var sk = ModEntities.SKIMMER.create(zone);
					boolean skOk = false;
					if (sk != null) {
						sk.setUpgrades(com.phantompowers.entity.SkimmerEntity.UP_CANNONS | com.phantompowers.entity.SkimmerEntity.UP_SCANNER);
						var item = sk.asItem();
						skOk = item.is(ModItems.ECTO_SKIMMER) && sk.has(com.phantompowers.entity.SkimmerEntity.UP_SCANNER)
								&& !sk.has(com.phantompowers.entity.SkimmerEntity.UP_PHASE) && sk.canopyOpen(0) == 0f && sk.seatProgress(0) == 1f;
					}
					int lairs = com.phantompowers.world.GhostZoneLife.lairSignals(zone, o).size();
					int lab = 0;
					for (int i = 1; i <= PortalLogic.LAB_W; i++) for (int j = 1; j <= PortalLogic.LAB_H; j++) if (PortalLogic.labOpening(i, j)) lab++;
					BlockPos town = com.phantompowers.world.AmityPark.ensure(server);
					ServerLevel ow = server.overworld();
					BlockPos labFloor = com.phantompowers.world.AmityPark.lab(town);
					boolean amity = ow.getBlockState(labFloor.below()).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE)
							|| ow.getBlockState(labFloor.below()).is(net.minecraft.world.level.block.Blocks.LIME_CONCRETE);
					boolean frame = false;
					for (BlockPos q : BlockPos.betweenClosed(labFloor.offset(-12, 0, -12), labFloor.offset(12, 7, 12))) {
						if (ow.getBlockState(q).is(ModBlocks.PORTAL_FRAME)) { frame = true; break; }
					}
					boolean story = Story.missionTitle(Story.HUNTER, 1).contains("Ghost Must Die") && Story.missionTitle(Story.HERO, 1).contains("Molecules")
							&& Story.missionTitle(Story.EVIL, 2).contains("Lunch Rush");
					// Chef Ghoulash (mission 2's ghost): every move, the Meat Monster form, and the story daze
					boolean chef = false;
					{
						var ch = ModEntities.CHEF_GHOULASH.create(ow);
						var stand = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(ow);
						if (ch != null && stand != null) {
							net.minecraft.world.phys.Vec3 cafe = com.phantompowers.world.AmityPark.cafeteria(town);
							ch.moveTo(cafe.x, cafe.y + 1, cafe.z, 0, 0);
							stand.moveTo(cafe.x + 3, cafe.y, cafe.z, 0, 0);
							ch.addTag(com.phantompowers.entity.ChefGhoulashEntity.STORY_TAG);
							ow.addFreshEntity(ch);
							ow.addFreshEntity(stand);
							ch.testMoves(ow, stand);
							boolean big = ch.meat() && ch.getBbWidth() > 1.2f;
							ch.hurt(ow.damageSources().magic(), 9999f);
							boolean dazedAlive = ch.isAlive() && ch.dazed() && ThermosItem.canTrap(ch);
							chef = big && dazedAlive;
							for (var e : ow.getEntities((net.minecraft.world.entity.Entity) null, ch.getBoundingBox().inflate(30), e -> e instanceof com.phantompowers.entity.FoodProjectileEntity
									|| e.getTags().contains("phantom_kitchen"))) e.discard();
							ch.discard();
							stand.discard();
						}
					}
					// the Rage Wyvern (mission 3): every move, Berserk, the story daze and pulling the amulet off
					boolean wyvernOk = false;
					{
						var wy = ModEntities.RAGE_WYVERN.create(ow);
						var stand = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(ow);
						if (wy != null && stand != null) {
							net.minecraft.world.phys.Vec3 f = com.phantompowers.world.AmityPark.parkFountain(town);
							wy.moveTo(f.x, f.y + 4, f.z, 0, 0);
							stand.moveTo(f.x + 3, f.y, f.z, 0, 0);
							wy.addTag(com.phantompowers.entity.RageWyvernEntity.STORY_TAG);
							ow.addFreshEntity(wy);
							ow.addFreshEntity(stand);
							wy.testMoves(ow, stand);
							wy.hurt(ow.damageSources().magic(), 9999f);
							wyvernOk = wy.berserk() && wy.isAlive() && wy.dazed() && !ThermosItem.canTrap(wy)
									&& Story.missionTitle(Story.HERO, 3).contains("Dance Disaster");
							for (var e : ow.getEntities((net.minecraft.world.entity.Entity) null, wy.getBoundingBox().inflate(30), e -> e instanceof com.phantompowers.entity.WyvernFireballEntity)) e.discard();
							wy.discard();
							stand.discard();
						}
					}
					// the Collector (mission 4): every move, Upgraded, untouchable while chasing, and the story daze
					boolean collectorOk = false;
					{
						var col = ModEntities.COLLECTOR.create(ow);
						var chaser = ModEntities.COLLECTOR.create(ow);
						var stand = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(ow);
						if (col != null && chaser != null && stand != null) {
							net.minecraft.world.phys.Vec3 m = com.phantompowers.world.AmityPark.parkMeadow(town);
							col.moveTo(m.x, m.y + 2, m.z, 0, 0);
							chaser.moveTo(m.x + 4, m.y + 2, m.z, 0, 0);
							stand.moveTo(m.x + 2, m.y, m.z, 0, 0);
							col.addTag(com.phantompowers.entity.CollectorEntity.STORY_TAG);
							chaser.addTag(com.phantompowers.entity.CollectorEntity.STORY_TAG);
							chaser.addTag(com.phantompowers.entity.CollectorEntity.CHASE_TAG);
							ow.addFreshEntity(col);
							ow.addFreshEntity(chaser);
							ow.addFreshEntity(stand);
							col.testMoves(ow, stand);
							boolean untouchable = !chaser.hurt(ow.damageSources().magic(), 50f) && chaser.getHealth() == chaser.getMaxHealth();
							col.hurt(ow.damageSources().magic(), 9999f);
							collectorOk = untouchable && col.upgraded() && col.isAlive() && col.dazed() && ThermosItem.canTrap(col) && !ThermosItem.canTrap(chaser)
									&& Story.missionTitle(Story.HUNTER, 4).contains("Rare Catch");
							for (var e : ow.getEntities((net.minecraft.world.entity.Entity) null, col.getBoundingBox().inflate(30), e -> e instanceof com.phantompowers.entity.WyvernFireballEntity
									|| e instanceof com.phantompowers.entity.FoodProjectileEntity)) e.discard();
							col.discard();
							chaser.discard();
							stand.discard();
						}
					}
					story = story && chef && wyvernOk && collectorOk;
					boolean sword = ModItems.ECTO_SWORD != null && !EctoSwordItem.lit(new net.minecraft.world.item.ItemStack(ModItems.ECTO_SWORD))
							&& HunterPaint.cost(3)[0][0] == ModItems.PHANTOM_HEART && HunterPaint.gadgetCost(1).length == 4
							&& !Party.allies(java.util.UUID.randomUUID(), java.util.UUID.randomUUID()) && Slots.GADGETS.length == 4;
					GhostData td = new GhostData();
					td.unlocked = 0b111;
					td.loadout = 0b11;
					Slots.ensure(td);
					sword = sword && td.slots[0] == 0 && td.slots[1] == 1 && td.slots[2] == -1 && td.equipped(1);
					String detail = "dome=" + domeOk + " pushed=" + pushed + " off=" + off + " skimmer=" + skOk + " lairs=" + lairs + " lab=" + lab
							+ " amity=" + amity + " frame=" + frame + " story=" + story + " sword=" + sword;
					if (!(domeOk && pushed && off && skOk && lairs == 6 && lab == 16 && amity && frame && story && sword)) {
						ctx.getSource().sendFailure(Component.literal("Gear test: FAILED " + detail));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Gear test: OK (" + detail + ")"), false);
					return 1;
									} catch (RuntimeException ex) {
						org.slf4j.LoggerFactory.getLogger("phantom").error("Gear test failed", ex);
						throw ex;
					}
				}))
				.then(Commands.literal("testpalace").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var k = com.phantompowers.world.WishPalace.build(zone, new BlockPos(-40000, 110, 40000), net.minecraft.util.RandomSource.create(5));
					if (k == null) {
						ctx.getSource().sendFailure(Component.literal("Palace test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Palace test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testfrost").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var victim = net.minecraft.world.entity.EntityType.ZOMBIE.create(zone);
					var by = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(zone);
					if (victim == null || by == null) return 0;
					victim.moveTo(30.5, 190, 30.5, 0, 0);
					victim.setNoGravity(true);
					by.moveTo(30.5, 190, 26.5, 0, 0);
					by.setNoGravity(true);
					zone.addFreshEntity(victim);
					zone.addFreshEntity(by);
					// Breathe at it for a while, then shatter it
					for (int t = 1; t <= 60; t++) FrostLogic.breathe(zone, by, by.getEyePosition(), new net.minecraft.world.phys.Vec3(0, 0, 1), t);
					boolean frozen = FrostLogic.isFrozen(victim);
					boolean ok = FrostLogic.testFreezeAndShatter(zone, victim, by);
					if (!ok) {
						ctx.getSource().sendFailure(Component.literal("Frost test: FAILED (frozen by breath: " + frozen + ")"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Frost test: OK (frozen by breath: " + frozen + ", shattered)"), false);
					return 1;
				}))
				.then(Commands.literal("testhost").executes(ctx -> {
					// Every mob type maps to a host power with a name
					int n = 0;
					for (var type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
						ServerLevel zone = ctx.getSource().getServer().overworld();
						if (!(type.create(zone) instanceof net.minecraft.world.entity.LivingEntity le)) continue;
						int k = HostPowers.kind(le);
						if (k < 0 || k >= HostPowers.NAMES.length || k >= HostPowers.PASSIVES.length) {
							ctx.getSource().sendFailure(Component.literal("Host test: FAILED for " + type));
							return 0;
						}
						n++;
					}
					final int count = n;
					ctx.getSource().sendSuccess(() -> Component.literal("Host test: OK (" + count + " mob types)"), false);
					return 1;
				}))
				.then(Commands.literal("voltage").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel zone = p.getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					BlockPos at = p.serverLevel() == zone ? p.blockPosition() : BlockPos.ZERO;
					BlockPos stage = GhostZoneLife.nearestStage(zone, at);
					GhostZoneLife.ensureStage(zone, stage);
					p.teleportTo(zone, stage.getX() + 0.5, stage.getY(), stage.getZ() + 18.5, 180f, 0f);
					ctx.getSource().sendSuccess(() -> Component.literal("Voltage's concert stage... get ready to rock."), false);
					return 1;
				}))
				.then(Commands.literal("teststage").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var v = com.phantompowers.world.ConcertStage.build(zone, new BlockPos(40000, 110, -40000), net.minecraft.util.RandomSource.create(3));
					var spire = GhostPrison.buildDesign(zone, new BlockPos(-40000, 110, -40000), net.minecraft.util.RandomSource.create(4), true);
					if (v == null || spire == null) {
						ctx.getSource().sendFailure(Component.literal("Stage test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Stage test: OK"), false);
					return 1;
				}))
				.then(Commands.literal("testbosses").executes(ctx -> {
					ServerLevel zone = ctx.getSource().getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) return 0;
					var log = org.slf4j.LoggerFactory.getLogger("phantom");
					BlockPos[] spots = {new BlockPos(16, 190, 40), new BlockPos(32, 190, 40), new BlockPos(48, 190, 40), new BlockPos(56, 190, 40)};
					java.util.List<net.minecraft.world.entity.decoration.ArmorStand> stands = new java.util.ArrayList<>();
					for (BlockPos sp : spots) {
						var stand = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(zone);
						if (stand == null) return 0;
						stand.setNoGravity(true);
						stand.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, 0, 0);
						zone.addFreshEntity(stand);
						stands.add(stand);
					}
					var jailer = com.phantompowers.ModEntities.GHOST_JAILER.create(zone);
					var king = com.phantompowers.ModEntities.CRATE_KING.create(zone);
					var volt = com.phantompowers.ModEntities.VOLTAGE.create(zone);
					var wish = com.phantompowers.ModEntities.WISHKEEPER.create(zone);
					if (jailer == null || king == null || volt == null || wish == null) return 0;
					jailer.moveTo(16.5, 190, 46.5, 0, 0);
					king.moveTo(32.5, 190, 46.5, 0, 0);
					volt.moveTo(48.5, 190, 46.5, 0, 0);
					wish.moveTo(56.5, 190, 46.5, 0, 0);
					zone.addFreshEntity(jailer);
					zone.addFreshEntity(king);
					zone.addFreshEntity(volt);
					zone.addFreshEntity(wish);
					jailer.testMoves(zone, stands.get(0));
					king.testMoves(zone, stands.get(1));
					volt.testMoves(zone, stands.get(2));
					wish.testMoves(zone, stands.get(3));
					ThermosItem.scream(zone, jailer);
					int placed = 0;
					for (BlockPos sp : spots) placed += countCage(zone, sp);
					final int n = placed;
					ctx.getSource().sendSuccess(() -> Component.literal("Boss test: OK (" + n + " cage blocks)"), false);
					com.phantompowers.entity.BossMoves.later(170, () -> {
						int left = 0;
						for (BlockPos sp : spots) left += countCage(zone, sp);
						log.info(left == 0 ? "Boss cleanup: OK" : "Boss cleanup: FAILED (" + left + " cage blocks left)");
					});
					return 1;
				}))
				.then(Commands.literal("breakout").executes(ctx -> {
					ServerLevel ow = ctx.getSource().getServer().overworld();
					var boss = GhostZoneLife.breakout(ow, BlockPos.containing(ctx.getSource().getPosition()));
					if (boss == null) {
						ctx.getSource().sendFailure(Component.literal("Breakout test: FAILED"));
						return 0;
					}
					ctx.getSource().sendSuccess(() -> Component.literal("Breakout test: OK (" + boss.getName().getString() + ")"), false);
					return 1;
				}))
				.then(Commands.literal("sense").executes(ctx -> {
					GhostSense.trigger(ctx.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("ghostzone").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel zone = p.getServer().getLevel(PortalLogic.GHOST_ZONE);
					if (zone == null) {
						ctx.getSource().sendFailure(Component.literal("The Ghost Zone isn't loaded."));
						return 0;
					}
					GhostState st = GhostState.of(p.getServer());
					GhostData d = st.data(p.getUUID());
					if (p.serverLevel() != zone) {
						d.portalDim = p.serverLevel().dimension().location().toString();
						d.portalPos = p.blockPosition();
						st.setDirty();
					}
					PortalLogic.sendToGhostZone(p, zone);
					return 1;
				})));
	}

	private static int countCage(ServerLevel w, BlockPos center) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -3, -3), center.offset(3, 5, 3))) {
			var st = w.getBlockState(p);
			if (st.is(net.minecraft.world.level.block.Blocks.IRON_BARS) || st.is(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS) || st.is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK)) n++;
		}
		return n;
	}
}
