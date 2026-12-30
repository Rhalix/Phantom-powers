package com.phantompowers.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Calls the mod's Fabric-style client listeners from the matching Forge events. */
public final class ClientBridge {
	private ClientBridge() {}

	private static Runnable clientInit;
	private static boolean initialized;

	/**
	 * The client set-up (renderers, keys, HUD...) touches the mod's blocks, items and entities, so it can only run
	 * once they exist: the first client registration event after the registries are filled.
	 */
	private static void ensureInit() {
		if (initialized) return;
		initialized = true;
		clientInit.run();
	}

	public static void init(IEventBus modBus, Runnable clientInit) {
		ClientBridge.clientInit = clientInit;
		modBus.addListener(ClientBridge::onReloadListeners);
		modBus.addListener(ClientBridge::onLayerDefinitions);
		modBus.addListener(ClientBridge::onRenderers);
		modBus.addListener(ClientBridge::onAddLayers);
		modBus.addListener(ClientBridge::onKeys);
		modBus.addListener(ClientBridge::onDimensionEffects);
		modBus.addListener(ClientBridge::onItemColors);
		modBus.addListener(ClientBridge::onClientSetup);
		IEventBus bus = MinecraftForge.EVENT_BUS;
		bus.addListener(ClientBridge::onHud);
		bus.addListener(ClientBridge::onLevelStage);
		bus.addListener(ClientBridge::onRenderTick);
		bus.addListener(ClientBridge::onClientTick);
		bus.addListener(ClientBridge::onScreenInit);
		bus.addListener(ClientBridge::onTooltip);
		bus.addListener(ClientBridge::onLoggingIn);
		bus.addListener(ClientBridge::onLoggingOut);
	}

	private static void onReloadListeners(RegisterClientReloadListenersEvent e) {
		ensureInit();
		ResourceManagerHelper.CLIENT_LISTENERS.forEach(e::registerReloadListener);
	}

	private static void onLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions e) {
		ensureInit();
		EntityModelLayerRegistry.LAYERS.forEach((layer, provider) -> e.registerLayerDefinition(layer, provider::createModelData));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
		ensureInit();
		for (EntityRendererRegistry.Entry<?> entry : EntityRendererRegistry.ENTRIES)
			e.registerEntityRenderer((EntityType) entry.type(), (net.minecraft.client.renderer.entity.EntityRendererProvider) entry.provider());
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void onAddLayers(EntityRenderersEvent.AddLayers e) {
		ensureInit();
		var listeners = LivingEntityFeatureRendererRegistrationCallback.EVENT.listeners;
		if (listeners.isEmpty()) return;
		for (String skin : e.getSkins()) {
			LivingEntityRenderer renderer = e.getSkin(skin);
			if (renderer == null) continue;
			for (var l : listeners)
				l.registerRenderers(EntityType.PLAYER, renderer, new LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper() {
					@Override
					public <T extends LivingEntity> void register(RenderLayer<T, ? extends net.minecraft.client.model.EntityModel<T>> layer) {
						renderer.addLayer(layer);
					}
				}, e.getContext());
		}
		for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
			if (type == EntityType.PLAYER) continue;
			EntityRenderer<?> r;
			try {
				r = e.getRenderer((EntityType) type);
			} catch (ClassCastException ex) {
				continue;
			}
			if (!(r instanceof LivingEntityRenderer renderer)) continue;
			for (var l : listeners)
				l.registerRenderers((EntityType) type, renderer, new LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper() {
					@Override
					public <T extends LivingEntity> void register(RenderLayer<T, ? extends net.minecraft.client.model.EntityModel<T>> layer) {
						renderer.addLayer(layer);
					}
				}, e.getContext());
		}
	}

	private static void onKeys(RegisterKeyMappingsEvent e) {
		ensureInit();
		KeyBindingHelper.KEYS.forEach(e::register);
	}

	private static void onDimensionEffects(RegisterDimensionSpecialEffectsEvent e) {
		ensureInit();
		DimensionRenderingRegistry.EFFECTS.forEach(e::register);
	}

	private static void onItemColors(RegisterColorHandlersEvent.Item e) {
		ensureInit();
		for (ColorProviderRegistry.Entry entry : ColorProviderRegistry.ENTRIES) e.register(entry.color(), entry.items());
	}

	@SuppressWarnings("deprecation")
	private static void onClientSetup(FMLClientSetupEvent e) {
		ensureInit();
		e.enqueueWork(() -> BlockRenderLayerMap.LAYERS.forEach(ItemBlockRenderTypes::setRenderLayer));
	}

	private static void onHud(RenderGuiEvent.Post e) {
		DeltaTracker dt = new DeltaTracker(e.getPartialTick());
		for (HudRenderCallback l : HudRenderCallback.EVENT.listeners) l.onHudRender(e.getGuiGraphics(), dt);
	}

	private record Ctx(PoseStack matrixStack, Camera camera, MultiBufferSource consumers, DeltaTracker tickCounter, ClientLevel world)
			implements WorldRenderContext {}

	private static void onLevelStage(RenderLevelStageEvent e) {
		if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
		if (WorldRenderEvents.AFTER_ENTITIES.listeners.isEmpty()) return;
		Minecraft mc = Minecraft.getInstance();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
		Ctx ctx = new Ctx(e.getPoseStack(), e.getCamera(), buffers, new DeltaTracker(e.getPartialTick()), mc.level);
		for (WorldRenderEvents.AfterEntities l : WorldRenderEvents.AFTER_ENTITIES.listeners) l.afterEntities(ctx);
		buffers.endBatch();
	}

	private static void onRenderTick(TickEvent.RenderTickEvent e) {
		if (e.phase != TickEvent.Phase.START || WorldRenderEvents.START.listeners.isEmpty()) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		Ctx ctx = new Ctx(new PoseStack(), mc.gameRenderer.getMainCamera(), mc.renderBuffers().bufferSource(), new DeltaTracker(e.renderTickTime), mc.level);
		for (WorldRenderEvents.Start l : WorldRenderEvents.START.listeners) l.onStart(ctx);
	}

	private static void onClientTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase == TickEvent.Phase.END) for (ClientTickEvents.EndTick l : ClientTickEvents.END_CLIENT_TICK.listeners) l.onEndTick(mc);
		else for (ClientTickEvents.StartTick l : ClientTickEvents.START_CLIENT_TICK.listeners) l.onStartTick(mc);
	}

	private static void onScreenInit(ScreenEvent.Init.Post e) {
		Screens.current = e;
		try {
			var s = e.getScreen();
			for (ScreenEvents.AfterInit l : ScreenEvents.AFTER_INIT.listeners) l.afterInit(Minecraft.getInstance(), s, s.width, s.height);
		} finally {
			Screens.current = null;
		}
	}

	private static void onTooltip(ItemTooltipEvent e) {
		for (ItemTooltipCallback l : ItemTooltipCallback.EVENT.listeners) l.getTooltip(e.getItemStack(), null, e.getFlags(), e.getToolTip());
	}

	private static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn e) {
		Minecraft mc = Minecraft.getInstance();
		for (ClientPlayConnectionEvents.Join l : ClientPlayConnectionEvents.JOIN.listeners) l.onPlayReady(mc.getConnection(), null, mc);
	}

	private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut e) {
		Minecraft mc = Minecraft.getInstance();
		for (ClientPlayConnectionEvents.Disconnect l : ClientPlayConnectionEvents.DISCONNECT.listeners) l.onPlayDisconnect(mc.getConnection(), mc);
	}
}
