package com.phantompowers.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Calls the mod's Fabric-style listeners from the matching Forge events. */
public final class ForgeBridge {
	private ForgeBridge() {}

	private static Runnable registerContent;
	private static boolean contentRegistered;

	public static void init(IEventBus modBus, Runnable registerContent) {
		ForgeBridge.registerContent = registerContent;
		Net.init();
		modBus.addListener(ForgeBridge::onRegister);
		modBus.addListener(ForgeBridge::onAttributes);
		modBus.addListener(ForgeBridge::onCreativeTabs);
		IEventBus bus = MinecraftForge.EVENT_BUS;
		bus.addListener(ForgeBridge::onUseBlock);
		bus.addListener(ForgeBridge::onUseItem);
		bus.addListener(ForgeBridge::onAttackBlock);
		bus.addListener(ForgeBridge::onAttackEntity);
		bus.addListener(ForgeBridge::onBreak);
		bus.addListener(ForgeBridge::onServerTick);
		bus.addListener(ForgeBridge::onStarted);
		bus.addListener(ForgeBridge::onStopping);
		bus.addListener(ForgeBridge::onRespawn);
		bus.addListener(ForgeBridge::onLoggedIn);
		bus.addListener(ForgeBridge::onLoggedOut);
		bus.addListener(ForgeBridge::onCommands);
		bus.addListener(EventPriority.HIGHEST, ForgeBridge::onAttack);
		bus.addListener(EventPriority.HIGH, ForgeBridge::onAllowDeath);
		bus.addListener(EventPriority.LOWEST, ForgeBridge::onAfterDeath);
	}

	private static void onRegister(RegisterEvent e) {
		if (!contentRegistered) {
			contentRegistered = true;
			registerContent.run();
		}
		Reg.flush(e);
	}

	private static void onAttributes(EntityAttributeCreationEvent e) {
		com.phantompowers.ModEntities.registerAttributes();
		FabricDefaultAttributeRegistry.ALL.forEach(e::put);
	}

	private static void onCreativeTabs(BuildCreativeModeTabContentsEvent e) {
		ItemGroupEvents.fire(e.getTabKey(), e::accept);
	}

	private static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
		for (UseBlockCallback l : UseBlockCallback.EVENT.listeners) {
			InteractionResult r = l.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());
			if (r != InteractionResult.PASS) {
				e.setCanceled(true);
				e.setCancellationResult(r);
				return;
			}
		}
	}

	private static void onUseItem(PlayerInteractEvent.RightClickItem e) {
		for (UseItemCallback l : UseItemCallback.EVENT.listeners) {
			InteractionResultHolder<ItemStack> r = l.interact(e.getEntity(), e.getLevel(), e.getHand());
			if (r.getResult() != InteractionResult.PASS) {
				e.setCanceled(true);
				e.setCancellationResult(r.getResult());
				return;
			}
		}
	}

	private static void onAttackBlock(PlayerInteractEvent.LeftClickBlock e) {
		if (e.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
		for (AttackBlockCallback l : AttackBlockCallback.EVENT.listeners) {
			InteractionResult r = l.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getPos(), e.getFace());
			if (r != InteractionResult.PASS) {
				e.setCanceled(true);
				return;
			}
		}
	}

	private static void onAttackEntity(AttackEntityEvent e) {
		for (AttackEntityCallback l : AttackEntityCallback.EVENT.listeners) {
			InteractionResult r = l.interact(e.getEntity(), e.getEntity().level(), net.minecraft.world.InteractionHand.MAIN_HAND, e.getTarget(),
					new EntityHitResult(e.getTarget()));
			if (r != InteractionResult.PASS) {
				e.setCanceled(true);
				return;
			}
		}
	}

	private static void onBreak(BlockEvent.BreakEvent e) {
		if (!(e.getLevel() instanceof Level level)) return;
		for (PlayerBlockBreakEvents.Before l : PlayerBlockBreakEvents.BEFORE.listeners) {
			if (!l.beforeBlockBreak(level, e.getPlayer(), e.getPos(), e.getState(), level.getBlockEntity(e.getPos()))) {
				e.setCanceled(true);
				return;
			}
		}
	}

	private static void onServerTick(TickEvent.ServerTickEvent e) {
		var server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) return;
		if (e.phase == TickEvent.Phase.END) for (ServerTickEvents.EndTick l : ServerTickEvents.END_SERVER_TICK.listeners) l.onEndTick(server);
		else for (ServerTickEvents.StartTick l : ServerTickEvents.START_SERVER_TICK.listeners) l.onStartTick(server);
	}

	private static void onStarted(ServerStartedEvent e) {
		for (ServerLifecycleEvents.ServerStarted l : ServerLifecycleEvents.SERVER_STARTED.listeners) l.onServerStarted(e.getServer());
	}

	private static void onStopping(ServerStoppingEvent e) {
		for (ServerLifecycleEvents.ServerStopping l : ServerLifecycleEvents.SERVER_STOPPING.listeners) l.onServerStopping(e.getServer());
	}

	private static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
		if (!(e.getEntity() instanceof ServerPlayer p)) return;
		for (ServerPlayerEvents.AfterRespawn l : ServerPlayerEvents.AFTER_RESPAWN.listeners) l.afterRespawn(p, p, e.isEndConquered());
	}

	private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent e) {
		if (!(e.getEntity() instanceof ServerPlayer p) || p.connection == null) return;
		for (ServerPlayConnectionEvents.Join l : ServerPlayConnectionEvents.JOIN.listeners) l.onPlayReady(p.connection, null, p.getServer());
	}

	private static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent e) {
		if (!(e.getEntity() instanceof ServerPlayer p) || p.connection == null) return;
		for (ServerPlayConnectionEvents.Disconnect l : ServerPlayConnectionEvents.DISCONNECT.listeners) l.onPlayDisconnect(p.connection, p.getServer());
	}

	private static void onCommands(RegisterCommandsEvent e) {
		for (CommandRegistrationCallback l : CommandRegistrationCallback.EVENT.listeners)
			l.register(e.getDispatcher(), e.getBuildContext(), e.getCommandSelection());
	}

	private static void onAttack(LivingAttackEvent e) {
		LivingEntity entity = e.getEntity();
		if (entity.level().isClientSide) return;
		for (ServerLivingEntityEvents.AllowDamage l : ServerLivingEntityEvents.ALLOW_DAMAGE.listeners) {
			if (!l.allowDamage(entity, e.getSource(), e.getAmount())) {
				e.setCanceled(true);
				return;
			}
		}
	}

	private static void onAllowDeath(LivingDeathEvent e) {
		LivingEntity entity = e.getEntity();
		if (entity.level().isClientSide) return;
		for (ServerLivingEntityEvents.AllowDeath l : ServerLivingEntityEvents.ALLOW_DEATH.listeners) {
			if (!l.allowDeath(entity, e.getSource(), 0f)) {
				if (entity.getHealth() <= 0) entity.setHealth(1f);
				e.setCanceled(true);
				return;
			}
		}
	}

	private static void onAfterDeath(LivingDeathEvent e) {
		if (e.isCanceled() || e.getEntity().level().isClientSide) return;
		for (ServerLivingEntityEvents.AfterDeath l : ServerLivingEntityEvents.AFTER_DEATH.listeners) l.afterDeath(e.getEntity(), e.getSource());
	}
}
