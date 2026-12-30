package com.phantompowers.compat;

import net.minecraft.client.KeyMapping;

import java.util.ArrayList;
import java.util.List;

public final class KeyBindingHelper {
	private KeyBindingHelper() {}

	static final List<KeyMapping> KEYS = new ArrayList<>();

	public static KeyMapping registerKeyBinding(KeyMapping key) {
		KEYS.add(key);
		return key;
	}
}
