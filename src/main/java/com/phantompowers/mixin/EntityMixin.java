package com.phantompowers.mixin;

import com.phantompowers.GhostFlags;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

	/**
	 * Intangible movement:
	 *  - sideways: straight through walls
	 *  - floors and ceilings stay solid, so you walk normally
	 *  - hold sneak to sink down through the floor
	 *  - while flying, you can rise and drop through anything
	 */
	@Inject(method = "move", at = @At("HEAD"), cancellable = true)
	private void phantom$phaseMove(MoverType type, Vec3 movement, CallbackInfo ci) {
		Entity self = (Entity) (Object) this;
		if (GhostFlags.isHost(self)) {
			self.noPhysics = true;
			return;
		}
		if (!GhostFlags.isIntangible(self)) return;
		self.noPhysics = true;
		if (type != MoverType.SELF && type != MoverType.PLAYER) return;
		ci.cancel();

		boolean flying = self instanceof Player p && p.getAbilities().flying;
		// Sneak + G is how you grab things, so holding something never makes you sink
		boolean sinking = !flying && self.isShiftKeyDown() && !GhostFlags.isHolding(self);
		double dy = movement.y;
		if (sinking) {
			dy = Math.max(Math.min(dy, -0.15), -0.35);
			Vec3 v = self.getDeltaMovement();
			self.setDeltaMovement(v.x, Math.max(v.y, -0.35), v.z);
		}

		if (!flying && !sinking && dy != 0) {
			AABB moved = self.getBoundingBox().move(movement.x, 0, movement.z);
			Iterable<VoxelShape> shapes = self.level().getBlockCollisions(self, moved.expandTowards(0, dy, 0));
			double allowed = Shapes.collide(Direction.Axis.Y, moved, shapes, dy);
			boolean hit = Math.abs(allowed - dy) > 1.0E-7;
			self.setOnGround(hit && dy < 0);
			if (hit) {
				Vec3 v = self.getDeltaMovement();
				self.setDeltaMovement(v.x, 0, v.z);
			}
			dy = allowed;
		} else {
			self.setOnGround(false);
		}
		self.setPos(self.getX() + movement.x, self.getY() + dy, self.getZ() + movement.z);
		self.fallDistance = 0;
	}

	/** Possessed hosts float while the ghost steers them. */
	@Inject(method = "isNoGravity", at = @At("HEAD"), cancellable = true)
	private void phantom$float(CallbackInfoReturnable<Boolean> cir) {
		if (GhostFlags.isHost((Entity) (Object) this)) cir.setReturnValue(true);
	}

	/** No suffocating inside walls while intangible. */
	@Inject(method = "isInWall", at = @At("HEAD"), cancellable = true)
	private void phantom$notInWall(CallbackInfoReturnable<Boolean> cir) {
		Entity self = (Entity) (Object) this;
		if (GhostFlags.isIntangible(self) || GhostFlags.isHost(self)) cir.setReturnValue(false);
	}
}
