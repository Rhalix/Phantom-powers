package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.MissileEntity;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;

/** Ghost hunter upgrades: suit tiers, wrist missiles and backpack cannons (stored on the suit pack). */
public final class HunterGear {
	public static final int MAX_TIER = 3;

	private HunterGear() {}

	private static CompoundTag data(ItemStack s) {
		return com.phantompowers.compat.CustomData.get(s).copyTag();
	}

	private static void put(ItemStack s, CompoundTag n) {
		com.phantompowers.compat.CustomData.set(s, CustomData.of(n));
	}

	public static int tier(ItemStack suit) {
		return suit.is(ModItems.HUNTER_SUIT) ? Math.min(MAX_TIER, data(suit).getInt("SuitTier")) : 0;
	}

	public static boolean hasMissiles(ItemStack suit) {
		return suit.is(ModItems.HUNTER_SUIT) && data(suit).getBoolean("WristMissiles");
	}

	public static boolean hasCannons(ItemStack suit) {
		return suit.is(ModItems.HUNTER_SUIT) && data(suit).getBoolean("BackpackCannons");
	}

	/** Use an upgrade item: applies it to the suit pack you're wearing. Returns true if it was used up. */
	public static boolean install(ServerPlayer p, String what) {
		ItemStack suit = p.getItemBySlot(EquipmentSlot.CHEST);
		if (!suit.is(ModItems.HUNTER_SUIT)) {
			GhostPowers.bar(p, "Wear the Ghost Hunter Suit pack in your chest slot to install this.", ChatFormatting.YELLOW);
			return false;
		}
		CompoundTag n = data(suit);
		switch (what) {
			case "tier" -> {
				int t = n.getInt("SuitTier");
				if (t >= MAX_TIER) {
					GhostPowers.bar(p, "Your suit is already fully upgraded (Mk " + (MAX_TIER + 1) + ").", ChatFormatting.YELLOW);
					return false;
				}
				n.putInt("SuitTier", t + 1);
				GhostPowers.bar(p, "Suit upgraded to Mk " + (t + 2) + "! Tougher plating, more power.", ChatFormatting.AQUA);
			}
			case "missiles" -> {
				if (n.getBoolean("WristMissiles")) return false;
				n.putBoolean("WristMissiles", true);
				GhostPowers.bar(p, "Wrist missiles installed! With the suit on, press your Ecto Blast key (R) to fire.", ChatFormatting.AQUA);
			}
			case "cannons" -> {
				if (n.getBoolean("BackpackCannons")) return false;
				n.putBoolean("BackpackCannons", true);
				GhostPowers.bar(p, "Backpack cannons installed! With the suit on, press their Power Slot key to deploy them (gadget slots are in the Phantom Menu).", ChatFormatting.AQUA);
			}
			default -> {
				return false;
			}
		}
		put(suit, n);
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 1.0f, 1.2f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.0f, 1.4f);
		HunterSuit.reapply(p, GhostState.of(p.getServer()).data(p.getUUID()));
		return true;
	}

	// ----------------------------------------------------------- wrist missiles

	/** Hold R: the wrist launcher flips out and you raise your arm to aim. */
	public static void startAim(ServerPlayer p, GhostData d) {
		ItemStack suit = p.getItemBySlot(EquipmentSlot.CHEST);
		if (!hasMissiles(suit)) {
			GhostPowers.bar(p, "No wrist missiles installed on your suit.", ChatFormatting.GRAY);
			return;
		}
		if (d.missileAim) return;
		d.missileAim = true;
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.7f, 1.8f);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.6f, 1.6f);
		GhostPowers.broadcastStates(p.getServer());
	}

	/** Let go of R: fire. */
	public static void releaseAim(ServerPlayer p, GhostData d) {
		d.missileAim = false;
		fireMissiles(p, d);
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.5f, 1.9f);
		GhostPowers.broadcastStates(p.getServer());
	}

	/** Where the launcher sits: on the back of your right wrist, with your arm held out where you're looking. */
	private static Vec3 wrist(ServerPlayer p, Vec3 look) {
		Vec3 right = look.cross(new Vec3(0, 1, 0));
		right = right.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : right.normalize();
		return p.getEyePosition().add(look.scale(0.75)).add(right.scale(0.36)).add(0, -0.32, 0);
	}

	public static void fireMissiles(ServerPlayer p, GhostData d) {
		ItemStack suit = p.getItemBySlot(EquipmentSlot.CHEST);
		if (!hasMissiles(suit)) {
			GhostPowers.bar(p, "No wrist missiles installed on your suit.", ChatFormatting.GRAY);
			return;
		}
		if (d.missileCooldown > 0) {
			GhostPowers.bar(p, "Reloading... (" + (d.missileCooldown / 20 + 1) + "s)", ChatFormatting.GRAY);
			return;
		}
		int t = tier(suit);
		d.missileCooldown = 36 - t * 6;
		ServerLevel w = p.serverLevel();
		var target = GhostPowers.aimEntity(p, d, 48);
		Vec3 look = p.getViewVector(1f);
		Vec3 aim = target != null ? target.getBoundingBox().getCenter() : GhostPowers.aimPoint(p, 48);
		Vec3 from = wrist(p, look);
		Vec3 right = look.cross(new Vec3(0, 1, 0));
		right = right.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : right.normalize();
		Vec3 up = right.cross(look).normalize();
		int count = 2 + (t >= 2 ? 1 : 0) + (t >= 3 ? 1 : 0);
		for (int i = 0; i < count; i++) {
			// the pod's tubes are in a little 2x2 block
			Vec3 off = right.scale((i % 2 == 0 ? -0.07 : 0.07)).add(up.scale(i < 2 ? 0.05 : -0.05));
			Vec3 start = from.add(off);
			Vec3 dir = aim.subtract(start).normalize();
			MissileEntity m = new MissileEntity(w, p);
			m.setPos(start.x, start.y, start.z);
			// a little spread so the salvo fans out and then curls back in on the target
			m.shoot(dir.x + off.x * 1.4, dir.y + off.y * 1.4, dir.z + off.z * 1.4, 1.35f, 0f);
			if (target instanceof LivingEntity le) m.setTarget(le);
			m.setPower(7f + t * 2f);
			w.addFreshEntity(m);
		}
		w.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 8, 0.05, 0.05, 0.05, 0.03);
		w.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 4, 0.03, 0.03, 0.03, 0.02);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.2f, 1.4f);
	}

	// --------------------------------------------------------- backpack cannons

	public static void toggleCannons(ServerPlayer p, GhostData d) {
		if (!hasCannons(p.getItemBySlot(EquipmentSlot.CHEST))) {
			GhostPowers.bar(p, "No backpack cannons installed on your suit.", ChatFormatting.GRAY);
			return;
		}
		d.cannons = !d.cannons;
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), d.cannons ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 1.0f, 1.3f);
		GhostPowers.bar(p, d.cannons ? "Backpack cannons deployed! They lock onto ghosts and monsters." : "Cannons stowed.", ChatFormatting.AQUA);
		GhostPowers.broadcastStates(p.getServer());
	}

	/** The cannon key: deploy the cannons; in manual mode, fire where you look; in auto mode, stow them again. */
	public static void cannonKey(ServerPlayer p, GhostData d) {
		if (!d.suitOn) {
			GhostPowers.bar(p, "Put your Ghost Hunter Suit on first (U).", ChatFormatting.GRAY);
			return;
		}
		if (!d.cannons) {
			toggleCannons(p, d);
			if (d.cannons) GhostPowers.bar(p, d.cannonManual ? "Cannons out (MANUAL): press your Cannon key (,) to fire where you look. Sneak + , stows them."
					: "Cannons out (AUTO): they lock onto ghosts and monsters. Press the key again to stow them.", ChatFormatting.AQUA);
			return;
		}
		if (d.cannonManual) manualFire(p, d);
		else toggleCannons(p, d);
	}

	public static void toggleCannonMode(ServerPlayer p, GhostData d) {
		d.cannonManual = !d.cannonManual;
		GhostPowers.bar(p, "Backpack cannons: " + (d.cannonManual ? "MANUAL (press the cannon key to fire)" : "AUTO (they aim and fire themselves)"), ChatFormatting.AQUA);
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, 1.6f);
	}

	private static void manualFire(ServerPlayer p, GhostData d) {
		if (d.cannonCooldown > 0) return;
		int t = tier(p.getItemBySlot(EquipmentSlot.CHEST));
		d.cannonCooldown = 8 - t;
		ServerLevel w = p.serverLevel();
		Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f), end = eye.add(look.scale(48));
		net.minecraft.world.phys.BlockHitResult bh = w.clip(new net.minecraft.world.level.ClipContext(eye, end,
				net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
		if (bh.getType() != net.minecraft.world.phys.HitResult.Type.MISS) end = bh.getLocation();
		net.minecraft.world.phys.EntityHitResult eh = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p, eye, end,
				new net.minecraft.world.phys.AABB(eye, end).inflate(1.0), e -> e != p && !e.isSpectator() && e.isPickable(), eye.distanceToSqr(end));
		if (eh != null) {
			end = eh.getLocation();
			eh.getEntity().hurt(w.damageSources().indirectMagic(p, p), (6f + t * 1.5f) * HunterSuit.ghostBonus(eh.getEntity()));
		}
		float yaw = (float) Math.toRadians(p.yBodyRot);
		for (int s = -1; s <= 1; s += 2) {
			Vec3 from = p.position().add(Math.cos(yaw) * 0.45 * s, 2.05, Math.sin(yaw) * 0.45 * s);
			BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) end.x, (float) end.y, (float) end.z, 0xFF55CC);
			for (ServerPlayer v : PlayerLookup.around(w, from, 96)) if (ServerPlayNetworking.canSend(v, BeamPayload.ID)) ServerPlayNetworking.send(v, beam);
		}
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8f, 1.5f);
	}

	public static void tick(ServerPlayer p, GhostData d) {
		if (d.missileCooldown > 0) d.missileCooldown--;
		if (d.missileAim && (!d.suitOn || d.transformed || !hasMissiles(p.getItemBySlot(EquipmentSlot.CHEST)))) {
			d.missileAim = false;
			GhostPowers.broadcastStates(p.getServer());
		}
		if (d.cannons && (!d.suitOn || !hasCannons(p.getItemBySlot(EquipmentSlot.CHEST)))) {
			d.cannons = false;
			GhostPowers.broadcastStates(p.getServer());
		}
		if (d.cannonCooldown > 0 && d.cannonManual) d.cannonCooldown--;
		if (!d.cannons || d.cannonManual || --d.cannonCooldown > 0) return;
		int t = tier(p.getItemBySlot(EquipmentSlot.CHEST));
		d.cannonCooldown = 26 - t * 4;
		ServerLevel w = p.serverLevel();
		LivingEntity target = w.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(24),
						e -> e != p && e.isAlive() && (e instanceof AbstractGhostEntity && !(e instanceof com.phantompowers.entity.FriendlyGhostEntity)
								&& !(e instanceof com.phantompowers.entity.GhostCloneEntity) || e instanceof Enemy) && p.hasLineOfSight(e))
				.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(p))).orElse(null);
		if (target == null) return;
		float yaw = (float) Math.toRadians(p.yBodyRot);
		Vec3 aim = target.position().add(0, target.getBbHeight() * 0.6, 0);
		for (int s = -1; s <= 1; s += 2) {
			Vec3 from = p.position().add(Math.cos(yaw) * 0.45 * s, 2.05, Math.sin(yaw) * 0.45 * s);
			BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) aim.x, (float) aim.y, (float) aim.z, 0xFF55CC);
			for (ServerPlayer v : PlayerLookup.around(w, from, 96)) if (ServerPlayNetworking.canSend(v, BeamPayload.ID)) ServerPlayNetworking.send(v, beam);
		}
		target.hurt(w.damageSources().indirectMagic(p, p), (5f + t * 1.5f) * HunterSuit.ghostBonus(target));
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6f, 1.8f);
	}
}
