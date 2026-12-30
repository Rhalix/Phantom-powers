package com.phantompowers.entity;

import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A ghost. Floating ghosts fly; walking ghosts (see {@link #makeWalker()}) have legs and use normal pathfinding.
 * Bosses always drift through walls, but ordinary ghosts only phase through when they're stuck chasing you.
 * Can be tied to a "home" (a prison cell or a room).
 */
public abstract class AbstractGhostEntity extends PathfinderMob {
	private BlockPos home;
	private float homeRadius;
	private boolean walker;
	private int phaseTicks, stuckTicks;

	protected AbstractGhostEntity(EntityType<? extends PathfinderMob> type, Level world) {
		super(type, world);
		this.noPhysics = true;
		this.setNoGravity(true);
		this.moveControl = new GhostMoveControl(this);
		this.xpReward = 5;
	}

	/** Walking ghosts: legs, gravity and pathfinding instead of flight. Call from the constructor. */
	protected void makeWalker() {
		this.walker = true;
		this.noPhysics = false;
		this.setNoGravity(false);
		this.moveControl = new MoveControl(this);
	}

	/** Switch a walking ghost back to floating flight (e.g. a boss dropping its human disguise). */
	protected void setFlying() {
		this.walker = false;
		this.setNoGravity(true);
		this.moveControl = new GhostMoveControl(this);
		this.getNavigation().stop();
	}

	public boolean isWalker() {
		return walker;
	}

	/** Bosses and special ghosts drift through anything; ordinary ghosts mostly don't. */
	protected boolean alwaysPhases() {
		return true;
	}

	/** Phase through walls for a moment (a ghostly dash). */
	public void startPhase(int ticks) {
		this.phaseTicks = Math.max(phaseTicks, ticks);
	}

	/** Is this ghost passing through walls right now? */
	public boolean isPhasing() {
		return noPhysics;
	}

	/** Standing in a /ghosts line-up: no boss bar, no fighting. */
	public boolean showcase() {
		return getTags().contains(com.phantompowers.NpcShowcase.TAG);
	}

	@Override
	public void tick() {
		if (walker) {
			// a walking ghost can still slip through a wall now and then to reach you
			this.noPhysics = phaseTicks > 0;
			this.setNoGravity(phaseTicks > 0);
			super.tick();
			if (phaseTicks > 0 && --phaseTicks == 0) this.noPhysics = false;
			if (!level().isClientSide && getTarget() != null && horizontalCollision && getNavigation().isDone()) {
				if (++stuckTicks > 40 && random.nextInt(3) == 0) {
					phaseTicks = 25;
					stuckTicks = 0;
				}
			} else stuckTicks = 0;
			return;
		}
		boolean phase = alwaysPhases() || phaseTicks > 0;
		this.noPhysics = phase;
		super.tick();
		this.noPhysics = phase;
		this.setNoGravity(true);
		if (phaseTicks > 0) phaseTicks--;
		// stuck against a wall while chasing something: phase through for a moment
		if (!phase && !level().isClientSide && getTarget() != null && horizontalCollision) {
			if (++stuckTicks > 30) {
				phaseTicks = 30;
				stuckTicks = 0;
			}
		} else if (!horizontalCollision) stuckTicks = 0;
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return walker && super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
	}

	@Override
	public boolean isPushable() {
		return walker;
	}

	// ------------------------------------------------------------- home / cage

	public void setHome(BlockPos pos, float radius) {
		this.home = pos;
		this.homeRadius = radius;
	}

	public void clearHome() {
		this.home = null;
	}

	public boolean hasHome() {
		return home != null;
	}

	/** Keeps a target point inside the ghost's home area, if it has one. */
	public Vec3 clampToHome(Vec3 target) {
		if (home == null) return target;
		Vec3 c = Vec3.atCenterOf(home);
		Vec3 d = target.subtract(c);
		double flat = Math.sqrt(d.x * d.x + d.z * d.z);
		double x = d.x, z = d.z;
		if (flat > homeRadius) {
			x = d.x / flat * homeRadius;
			z = d.z / flat * homeRadius;
		}
		double y = Mth.clamp(d.y, -1.0, 1.5);
		return c.add(x, y, z);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		if (home != null) {
			nbt.put("GhostHome", NbtUtils.writeBlockPos(home));
			nbt.putFloat("GhostHomeRadius", homeRadius);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		Optional<BlockPos> h = nbt.contains("GhostHome") ? Optional.of(NbtUtils.readBlockPos(nbt.getCompound("GhostHome"))) : Optional.empty();
		if (h.isPresent()) {
			home = h.get();
			homeRadius = nbt.getFloat("GhostHomeRadius");
		}
	}

	/** Fly toward a point (kept inside the home area). */
	public void flyTo(Vec3 target, double speed) {
		Vec3 t = clampToHome(target);
		getMoveControl().setWantedPosition(t.x, t.y, t.z, speed);
	}

	// ------------------------------------------------------------------ flight

	/** Straight-line flight through anything, like a Vex. */
	static class GhostMoveControl extends MoveControl {
		GhostMoveControl(Mob entity) {
			super(entity);
		}

		@Override
		public void tick() {
			if (this.operation != MoveControl.Operation.MOVE_TO) return;
			Vec3 d = new Vec3(wantedX - mob.getX(), wantedY - mob.getY(), wantedZ - mob.getZ());
			double len = d.length();
			if (len < mob.getBoundingBox().getSize() * 0.5) {
				this.operation = MoveControl.Operation.WAIT;
				mob.setDeltaMovement(mob.getDeltaMovement().scale(0.5));
				return;
			}
			mob.setDeltaMovement(mob.getDeltaMovement().add(d.scale(speedModifier * 0.04 / len)));
			Vec3 v = mob.getDeltaMovement();
			if (v.lengthSqr() > 0.6 * 0.6 * speedModifier * speedModifier + 0.01) mob.setDeltaMovement(v.normalize().scale(0.6 * Math.max(0.3, speedModifier)));
			if (mob.getTarget() == null) {
				mob.setYRot(-((float) Mth.atan2(v.x, v.z)) * Mth.RAD_TO_DEG);
			} else {
				double dx = mob.getTarget().getX() - mob.getX();
				double dz = mob.getTarget().getZ() - mob.getZ();
				mob.setYRot(-((float) Mth.atan2(dx, dz)) * Mth.RAD_TO_DEG);
			}
			mob.yBodyRot = mob.getYRot();
		}
	}

	/** Drift to a random nearby spot now and then. */
	static class DriftGoal extends Goal {
		private final AbstractGhostEntity ghost;

		DriftGoal(AbstractGhostEntity ghost) {
			this.ghost = ghost;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return !ghost.getMoveControl().hasWanted() && ghost.getRandom().nextInt(6) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}

		@Override
		public void start() {
			var r = ghost.getRandom();
			Vec3 p = ghost.position().add(r.nextInt(15) - 7, r.nextInt(7) - 3, r.nextInt(15) - 7);
			ghost.flyTo(p, 0.35);
		}
	}
}
