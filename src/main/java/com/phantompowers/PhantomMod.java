package com.phantompowers;

import com.phantompowers.network.BeamPayload;
import com.phantompowers.network.InvisiblePayload;
import com.phantompowers.network.GhostSensePayload;
import com.phantompowers.network.RingPayload;
import com.phantompowers.network.SkillPayload;
import com.phantompowers.network.SyncPayload;
import com.phantompowers.world.FloatingDoorFeature;
import com.phantompowers.world.GhostRooms;
import com.phantompowers.world.GhostZoneLife;
import com.phantompowers.compat.ModInitializer;
import com.phantompowers.compat.CommandRegistrationCallback;
import com.phantompowers.compat.ServerLivingEntityEvents;
import com.phantompowers.compat.ServerPlayerEvents;
import com.phantompowers.compat.ServerLifecycleEvents;
import com.phantompowers.compat.ServerTickEvents;
import com.phantompowers.compat.UseBlockCallback;
import com.phantompowers.compat.PlayerBlockBreakEvents;
import com.phantompowers.compat.PayloadTypeRegistry;
import com.phantompowers.compat.ServerPlayConnectionEvents;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class PhantomMod implements ModInitializer {
	public static final String MOD_ID = "phantom";

	public static final ResourceKey<DamageType> GHOST_PORTAL_DAMAGE =
			ResourceKey.create(Registries.DAMAGE_TYPE, id("ghost_portal"));

	public static final Feature<NoneFeatureConfiguration> FLOATING_DOOR =
			new FloatingDoorFeature(NoneFeatureConfiguration.CODEC);

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	/** Blocks, items, entities, sounds and features: run by Forge during registration. */
	public static void registerContent() {
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		com.phantompowers.compat.Reg.register(BuiltInRegistries.FEATURE, id("floating_door"), FLOATING_DOOR);
		com.phantompowers.world.GhostZoneFeatures.init();
	}

	@Override
	public void onInitialize() {

		// Networking
		PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BeamPayload.ID, BeamPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(InvisiblePayload.ID, InvisiblePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(RingPayload.ID, RingPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(GhostSensePayload.ID, GhostSensePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.EntityFxPayload.ID, com.phantompowers.network.EntityFxPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.ShockwavePayload.ID, com.phantompowers.network.ShockwavePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.TornadoPayload.ID, com.phantompowers.network.TornadoPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.ShieldHitPayload.ID, com.phantompowers.network.ShieldHitPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.DomePayload.ID, com.phantompowers.network.DomePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.DomeHitPayload.ID, com.phantompowers.network.DomeHitPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.SkimmerRadarPayload.ID, com.phantompowers.network.SkimmerRadarPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.SparkPayload.ID, com.phantompowers.network.SparkPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.StoryPayload.ID, com.phantompowers.network.StoryPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(com.phantompowers.network.StoryChoicePayload.ID, com.phantompowers.network.StoryChoicePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(com.phantompowers.network.StoryChoicePayload.ID,
				(payload, context) -> context.server().execute(() -> Story.choose(context.player(), payload.path())));
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.SlotsPayload.ID, com.phantompowers.network.SlotsPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(com.phantompowers.network.PartyPayload.ID, com.phantompowers.network.PartyPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(com.phantompowers.network.MenuActionPayload.ID, com.phantompowers.network.MenuActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(com.phantompowers.network.MenuActionPayload.ID,
				(payload, context) -> context.server().execute(() -> menuAction(context.player(), payload)));
		PayloadTypeRegistry.playC2S().register(SkillPayload.ID, SkillPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(com.phantompowers.network.SuitColorsPayload.ID, com.phantompowers.network.SuitColorsPayload.CODEC);
		com.phantompowers.compat.ServerPlayNetworking.registerGlobalReceiver(com.phantompowers.network.SuitColorsPayload.ID,
				(payload, context) -> context.server().execute(() -> GhostPowers.setSuitColors(context.player(), payload.colors())));
		PayloadTypeRegistry.playC2S().register(com.phantompowers.network.WorkbenchPayload.ID, com.phantompowers.network.WorkbenchPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(com.phantompowers.network.WorkbenchPayload.ID,
				(payload, context) -> context.server().execute(() -> HunterPaint.handle(context.player(), payload.pos(), payload.action(), payload.value())));
		PayloadTypeRegistry.playC2S().register(com.phantompowers.network.ClonePayload.ID, com.phantompowers.network.ClonePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(com.phantompowers.network.ClonePayload.ID,
				(payload, context) -> context.server().execute(() -> CloningPodBlock.start(context.player(), payload.pos(), payload.female())));
		ServerPlayNetworking.registerGlobalReceiver(SkillPayload.ID,
				(payload, context) -> GhostPowers.handleAction(context.player(), payload.action()));

		// Pressing a button inside a Ghost Portal frame
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			BlockState clicked = world.getBlockState(hit.getBlockPos());
			// Doors in the Ghost Zone lead to their own rooms
			if (clicked.getBlock() instanceof DoorBlock && !player.isShiftKeyDown() && GhostRooms.isDoorWorld(world)) {
				if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) {
					GhostRooms.queueUse(sp, (ServerLevel) world, hit.getBlockPos(), clicked);
				}
				return InteractionResult.SUCCESS;
			}
			if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) {
				BlockState state = clicked;
				if (state.getBlock() instanceof ButtonBlock && !state.getValue(ButtonBlock.POWERED)) {
					PortalLogic.onButtonPressed(sp, (ServerLevel) world, hit.getBlockPos());
				}
			}
			return InteractionResult.PASS;
		});

		// Punching the inside of a Thermos: fight your way out
		com.phantompowers.compat.AttackBlockCallback.EVENT.register((player, world, hand, pos, dir) -> {
			if (!world.isClientSide && player instanceof ServerPlayer sp && world.getBlockState(pos).is(ModBlocks.THERMOS_WALL)) {
				ThermosPrison.onPunch(sp, pos);
			}
			return InteractionResult.PASS;
		});

		// A possessed player is just a puppet: they can't use items (so no Thermos on the ghost inside them)
		com.phantompowers.compat.UseItemCallback.EVENT.register((player, world, hand) -> {
			if (!world.isClientSide && !GhostFlags.HOSTS.isEmpty() && GhostFlags.HOSTS.contains(player.getUUID())) {
				player.displayClientMessage(net.minecraft.network.chat.Component.literal("You're possessed! You can't control your hands!").withStyle(net.minecraft.ChatFormatting.GREEN), true);
				return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
			}
			return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));
		});

		// a half-built town doesn't carry over into a different world
		com.phantompowers.compat.ServerLifecycleEvents.SERVER_STOPPING.register(server -> com.phantompowers.world.AmityPark.reset());
		// Amity Park starts going up as soon as the world loads, so it's ready by the time you want it
		ServerLifecycleEvents.SERVER_STARTED.register(server -> com.phantompowers.world.AmityPark.request(server));

		// Ticking
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			PortalLogic.tick(server);
			GhostPowers.tick(server);
			ThermosItem.tick();
			GhostSense.tick(server);
			GhostZoneLife.tick(server);
			DarkPowers.tickTwisters();
			com.phantompowers.entity.BossMoves.tick(server);
			ThermosPrison.tick(server);
			CloningPodBlock.tick(server);
			ShieldDomes.tick(server);
			Story.tick(server);
			com.phantompowers.world.AmityPark.tick(server);
			com.phantompowers.world.TownRepair.tick(server);
			com.phantompowers.world.TownLife.tick(server);
		});

		// Amity Park grows back ten seconds after it gets damaged
		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> com.phantompowers.world.TownRepair.beforeBreak(world, player, pos, state));

		// Intangible ghosts can't be hurt; possessed hosts can't be hit by their possessor
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
			if (com.phantompowers.entity.SkimmerEntity.pilotProtected(entity, source)) return false;
			if (!Party.allowDamage(entity, source)) return false;
			return GhostPowers.allowDamage(entity, source);
		});

		// story ghosts can't be finished off until they're worn out (then you trap them)
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> Story.allowDeath(entity));
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer p) GhostPowers.onDeath(p);
			GhostPowers.onAnyDeath(entity);
			Story.onDeath(entity, source);
			HunterPaint.dropMaterials(entity, source);
		});

		// Hits by players who ate ghost essences
		com.phantompowers.compat.AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (!world.isClientSide && player instanceof ServerPlayer sp && entity instanceof net.minecraft.world.entity.LivingEntity le) {
				// Punch a frozen, badly hurt enemy and it shatters
				if (FrostLogic.tryShatter(sp, le)) return InteractionResult.SUCCESS;
				GhostPowers.onPlayerHit(sp, le);
				GhostPowers.onFistPunch(sp, le);
			}
			return InteractionResult.PASS;
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
				GhostPowers.onRespawn(newPlayer));

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			GhostPowers.onJoin(handler.player);
			server.execute(() -> {
				GhostData sd = GhostState.of(server).data(handler.player.getUUID());
				if (sd.storyPath != Story.NONE) Story.fix(handler.player, false);   // tidy up anything a crash left behind
				else handler.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Type /story to start Story Mode!").withStyle(net.minecraft.ChatFormatting.GREEN), false);
			});
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			GhostPowers.onLeave(handler.player);
			Party.onLeaveGame(handler.player);
		});

		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			GhostPowers.onServerStopping();
			ShieldDomes.clearAll(server);
			com.phantompowers.entity.BossMoves.restoreAll();
			FrostLogic.clearAll();
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				PhantomCommands.register(dispatcher));
	}

	private static void menuAction(ServerPlayer p, com.phantompowers.network.MenuActionPayload a) {
		switch (a.kind()) {
			case 0 -> Party.handle(p, a.value(), a.text());
			case 1 -> {
				if (a.value() == 0) Story.open(p);
				else if (a.value() == 1) Story.restart(p);
				else if (a.value() == 2) Story.fastTravel(p);
				else if (a.value() == 3) Story.skip(p);
				else if (a.value() == 9) Story.quitSpecial(p);
				else if (a.value() >= 10) Story.startSpecial(p, a.value() - 10);
			}
			case 2 -> {
				GhostData d = GhostState.of(p.getServer()).data(p.getUUID());
				int slot = a.value() / 64, what = a.value() % 64;
				if ("hunter".equals(a.text())) Slots.assignGadget(p, d, slot, what);
				else Slots.assign(p, d, slot, what == 63 ? -1 : what);
			}
			default -> {}
		}
	}
}
