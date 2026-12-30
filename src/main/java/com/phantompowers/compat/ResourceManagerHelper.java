package com.phantompowers.compat;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.util.ArrayList;
import java.util.List;

public final class ResourceManagerHelper {
	private static final ResourceManagerHelper CLIENT = new ResourceManagerHelper();

	static final List<PreparableReloadListener> CLIENT_LISTENERS = new ArrayList<>();

	public static ResourceManagerHelper get(PackType type) {
		return CLIENT;
	}

	public void registerReloadListener(PreparableReloadListener listener) {
		CLIENT_LISTENERS.add(listener);
	}
}
