package com.phantompowers.compat;

import net.minecraft.client.gui.GuiGraphics;

public interface HudRenderCallback {
	Event<HudRenderCallback> EVENT = new Event<>();

	void onHudRender(GuiGraphics drawContext, DeltaTracker tickCounter);
}
