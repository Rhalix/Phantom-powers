package com.phantompowers.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenEvents {
	private ScreenEvents() {}

	public static final Event<AfterInit> AFTER_INIT = new Event<>();

	public interface AfterInit {
		void afterInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight);
	}
}
