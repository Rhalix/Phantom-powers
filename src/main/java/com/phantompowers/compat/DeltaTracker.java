package com.phantompowers.compat;

/** Stand-in for 1.21's DeltaTracker: just the partial tick for this frame. */
public final class DeltaTracker {
	private final float partialTick;

	public DeltaTracker(float partialTick) {
		this.partialTick = partialTick;
	}

	public float getGameTimeDeltaPartialTick(boolean ignoreFrozen) {
		return partialTick;
	}

	public float getRealtimeDeltaTicks() {
		return net.minecraft.client.Minecraft.getInstance().getDeltaFrameTime();
	}

	public float getGameTimeDeltaTicks() {
		return net.minecraft.client.Minecraft.getInstance().getDeltaFrameTime();
	}
}
