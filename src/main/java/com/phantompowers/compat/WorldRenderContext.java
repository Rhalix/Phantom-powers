package com.phantompowers.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;

public interface WorldRenderContext {
	PoseStack matrixStack();

	Camera camera();

	MultiBufferSource consumers();

	DeltaTracker tickCounter();

	ClientLevel world();
}
