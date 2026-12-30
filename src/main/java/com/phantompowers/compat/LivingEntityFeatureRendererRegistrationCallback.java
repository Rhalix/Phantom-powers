package com.phantompowers.compat;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public interface LivingEntityFeatureRendererRegistrationCallback {
	Event<LivingEntityFeatureRendererRegistrationCallback> EVENT = new Event<>();

	void registerRenderers(EntityType<? extends LivingEntity> entityType, LivingEntityRenderer<?, ?> entityRenderer,
			RegistrationHelper registrationHelper, EntityRendererProvider.Context context);

	interface RegistrationHelper {
		<T extends LivingEntity> void register(RenderLayer<T, ? extends net.minecraft.client.model.EntityModel<T>> featureRenderer);
	}
}
