package com.phantompowers.entity;

import com.phantompowers.GhostPowers;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Ecto Constructs: a giant weapon of solid ghost energy conjured above the target. It rises, hangs there
 * crackling, then smashes down: a sword that cleaves, a hammer that quakes the ground, or a fist that pounds.
 */
public class EctoConstructEntity extends Entity {
	public static final int KINDS = 3, LIFE = 46, SLAM = 26;
	private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(EctoConstructEntity.class, EntityDataSerializers.INT);
	private UUID owner;
	private LivingEntity target;
	private Vec3 spot;

	public EctoConstructEntity(EntityType<?> type, Level world) {
		super(type, world);
		this.noPhysics = true;
	}

	public void setup(ServerPlayer p, int kind, Vec3 at, LivingEntity target) {
		this.owner = p.getUUID();
		this.target = target;
		this.spot = at;
		entityData.set(KIND, kind);
		moveTo(at.x, at.y, at.z, p.getYRot(), 0);
	}

	public int kind() {
		return entityData.get(KIND);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(KIND, 0);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			if (tickCount < SLAM && tickCount % 2 == 0) level().addParticle(ParticleTypes.END_ROD, getX() + (random.nextDouble() - 0.5) * 2, getY() + 4 + random.nextDouble() * 3,
					getZ() + (random.nextDouble() - 0.5) * 2, 0, -0.05, 0);
			return;
		}
		ServerLevel w = (ServerLevel) level();
		// track the target until the strike begins
		if (target != null && target.isAlive() && tickCount < SLAM - 6) {
			spot = BossMoves.ground(w, target.position());
			moveTo(spot.x, spot.y, spot.z, getYRot(), 0);
		}
		if (tickCount == SLAM - 6) BossMoves.warn(w, position(), kind() == 1 ? 5.0 : 3.5, 6, com.phantompowers.DarkPowers.PINK);
		if (tickCount == SLAM) strike(w);
		if (tickCount > LIFE) discard();
	}

	private void strike(ServerLevel w) {
		ServerPlayer p = owner == null ? null : w.getServer().getPlayerList().getPlayer(owner);
		DamageSource src = p != null ? w.damageSources().indirectMagic(this, p) : w.damageSources().magic();
		Vec3 c = position();
		double r = kind() == 1 ? 5.0 : kind() == 0 ? 3.5 : 3.0;
		float dmg = kind() == 2 ? 15f : kind() == 0 ? 13f : 11f;
		for (Entity e : w.getEntities(this, new AABB(c, c).inflate(r, 3, r), e -> e instanceof LivingEntity && e.isAlive()
				&& (p == null || e != p) && !(e instanceof GhostCloneEntity))) {
			if (e.distanceToSqr(c) > r * r + 4) continue;
			e.hurt(src, dmg);
			Vec3 push = e.position().subtract(c).normalize();
			e.push(push.x * 0.9, kind() == 1 ? 0.9 : 0.4, push.z * 0.9);
			e.hurtMarked = true;
		}
		if (kind() == 1) BossMoves.groundWave(w, this, c, 7, 6f, com.phantompowers.DarkPowers.PINK);
		w.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1f, 0.31f, 0.78f), 1.5f), c.x, c.y + 0.5, c.z, 60, r * 0.5, 0.4, r * 0.5, 0.15);
		w.sendParticles(ParticleTypes.FLASH, c.x, c.y + 1, c.z, 1, 0, 0, 0, 0);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.4f, kind() == 1 ? 0.6f : 1.1f);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 1.6f, 0.6f);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}
}
