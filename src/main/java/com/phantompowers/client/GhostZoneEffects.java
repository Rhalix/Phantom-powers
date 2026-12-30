package com.phantompowers.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * The Ghost Zone sky: no sun, moon, stars or clouds. The whole sky is the biome's
 * glowing green fog color, like the swirling green void in the show.
 */
public class GhostZoneEffects extends DimensionSpecialEffects {
	public GhostZoneEffects() {
		super(Float.NaN, false, DimensionSpecialEffects.SkyType.NONE, false, false);
	}

	@Override
	public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
		return color;
	}

	@Override
	public boolean isFoggyAt(int camX, int camY) {
		return false;
	}
}
