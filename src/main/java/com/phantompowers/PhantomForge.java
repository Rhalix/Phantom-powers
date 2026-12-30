package com.phantompowers;

import com.phantompowers.compat.ClientBridge;
import com.phantompowers.compat.ForgeBridge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Forge entry point: wires the mod's set-up into Forge's loading events. */
@Mod(PhantomMod.MOD_ID)
public class PhantomForge {
	public PhantomForge() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		PhantomMod mod = new PhantomMod();
		ForgeBridge.init(modBus, PhantomMod::registerContent);
		mod.onInitialize();
		if (FMLEnvironment.dist == Dist.CLIENT) ClientEntry.init(modBus);
	}

	/** Kept in its own class so a dedicated server never loads any client code. */
	private static final class ClientEntry {
		static void init(IEventBus modBus) {
			ClientBridge.init(modBus, () -> new com.phantompowers.client.PhantomClient().onInitializeClient());
			// During cutscenes, hide the hotbar, hearts, XP bar, crosshair and item name so the movie bars and captions are clear
			net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre e) -> {
				if (!com.phantompowers.client.ClientCutscene.active()) return;
				var id = e.getOverlay().id();
				if (id.equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.CHAT_PANEL.id())
						|| id.equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.TITLE_TEXT.id())
						|| id.equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.SUBTITLES.id())) return;
				e.setCanceled(true);
			});
		}
	}
}
