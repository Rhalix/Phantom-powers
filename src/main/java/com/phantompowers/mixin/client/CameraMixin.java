package com.phantompowers.mixin.client;

import com.phantompowers.client.ClientCutscene;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cutscene camera: a smooth, slowly orbiting shot of you instead of the default front view. */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void setPosition(double x, double y, double z);

	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Inject(method = "setup", at = @At("TAIL"))
	private void phantom$cutsceneCamera(BlockGetter area, Entity focusedEntity, boolean thirdPerson, boolean inverseView,
			float tickDelta, CallbackInfo ci) {
		if (!thirdPerson) {
			// Possessing something: see the world from its eyes
			if (com.phantompowers.client.ClientGhost.possessing && com.phantompowers.client.ClientGhost.hostId >= 0 && focusedEntity != null) {
				Entity host = focusedEntity.level().getEntity(com.phantompowers.client.ClientGhost.hostId);
				if (host != null && host != focusedEntity) {
					Vec3 at = focusedEntity.getPosition(tickDelta);
					setPosition(at.x, at.y + host.getEyeHeight(), at.z);
				}
			}
			return;
		}
		float[] shot = ClientCutscene.cameraShot(focusedEntity, tickDelta);
		if (shot == null) return;
		setPosition(shot[0], shot[1], shot[2]);
		setRotation(shot[3], shot[4]);
	}
}
