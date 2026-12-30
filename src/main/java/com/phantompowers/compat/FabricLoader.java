package com.phantompowers.compat;

import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

public final class FabricLoader {
	private static final FabricLoader INSTANCE = new FabricLoader();

	public static FabricLoader getInstance() {
		return INSTANCE;
	}

	public Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	public Path getGameDir() {
		return FMLPaths.GAMEDIR.get();
	}

	public boolean isDevelopmentEnvironment() {
		return !net.minecraftforge.fml.loading.FMLLoader.isProduction();
	}
}
