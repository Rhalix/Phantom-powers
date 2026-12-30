package com.phantompowers.compat;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.ScreenEvent;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;

public final class Screens {
	private Screens() {}

	static ScreenEvent.Init.Post current;

	/** Widgets added to this list during a screen's after-init callback are added to the screen. */
	public static List<AbstractWidget> getButtons(Screen screen) {
		List<AbstractWidget> existing = new ArrayList<>();
		ScreenEvent.Init.Post e = current;
		if (e != null)
			for (var l : e.getListenersList()) if (l instanceof AbstractWidget w) existing.add(w);
		return new AbstractList<>() {
			@Override
			public AbstractWidget get(int index) {
				return existing.get(index);
			}

			@Override
			public int size() {
				return existing.size();
			}

			@Override
			public boolean add(AbstractWidget w) {
				existing.add(w);
				if (e != null) e.addListener(w);
				return true;
			}
		};
	}
}
