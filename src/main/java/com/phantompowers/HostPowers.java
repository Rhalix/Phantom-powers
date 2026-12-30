package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.BossMoves;
import com.phantompowers.network.BeamPayload;
import com.phantompowers.compat.PlayerLookup;
import com.phantompowers.compat.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * While you possess a body you get its abilities: a passive bonus while you're inside,
 * and an active power on the Ecto Blast key (R).
 */
public final class HostPowers {
	public static final int CREEPER = 0, ARCHER = 1, BLAZE = 2, GHAST = 3, ENDERMAN = 4, WITCH = 5, SNOW_GOLEM = 6,
			IRON_GOLEM = 7, SPIDER = 8, CHICKEN = 9, HORSE = 10, SWIMMER = 11, HUNTER = 12, ZOMBIE = 13, WARDEN = 14,
			EVOKER = 15, BREEZE = 16, GUARDIAN = 17, RAM = 18, GHOST = 19, SLIME = 20, FLYER = 21, PILLAGER = 22,
			BEE = 23, SHOVE = 24;

	public static final String[] NAMES = {
			"Explode!", "Shoot arrows", "Fireballs", "Big exploding fireball", "Teleport where you look", "Throw harming potions",
			"Snowball barrage", "Ground slam", "Pounce", "Throw eggs", "Gallop dash", "Ink cloud", "Pounce",
			"Rotting roar", "Sonic boom", "Fang line", "Wind charge", "Guardian laser", "Ram", "Ecto burst",
			"Bounce slam", "Dive attack", "Triple crossbow volley", "Poison sting", "Shove"};

	public static final String[] PASSIVES = {
			"", "", "fire resistance", "fire resistance", "", "", "", "strength + resistance", "night vision",
			"slow falling", "speed + high jumps", "water breathing + fast swimming", "speed + night vision",
			"strength", "strength + resistance", "", "", "water breathing", "high jumps", "", "huge jumps",
			"slow falling + speed", "", "slow falling", ""};

	private HostPowers() {}

	public static int kind(Entity e) {
		if (e instanceof Creeper) return CREEPER;
		if (e instanceof AbstractSkeleton) return ARCHER;
		if (e instanceof Blaze) return BLAZE;
		if (e instanceof Ghast) return GHAST;
		if (e instanceof EnderMan || e instanceof Shulker) return ENDERMAN;
		if (e instanceof Witch) return WITCH;
		if (e instanceof SnowGolem) return SNOW_GOLEM;
		if (e instanceof IronGolem || e instanceof Ravager) return IRON_GOLEM;
		if (e instanceof Spider) return SPIDER;
		if (e instanceof Chicken || e instanceof Parrot) return CHICKEN;
		if (e instanceof AbstractHorse || e instanceof Camel) return HORSE;
		if (e instanceof Guardian) return GUARDIAN;
		if (e instanceof WaterAnimal || e instanceof Axolotl || e instanceof Turtle || e instanceof Frog) return SWIMMER;
		if (e instanceof Wolf || e instanceof Fox || e instanceof Cat || e instanceof Ocelot
				|| e instanceof PolarBear || e instanceof Panda) return HUNTER;
		if (e instanceof Zombie || e instanceof Zoglin || e instanceof Hoglin) return ZOMBIE;
		if (e instanceof Warden) return WARDEN;
		if (e instanceof Evoker || e instanceof Illusioner) return EVOKER;
		if (e instanceof Cow || e instanceof Goat || e instanceof Sheep || e instanceof Pig
				|| e instanceof Sniffer || e instanceof Rabbit) return RAM;
		if (e instanceof AbstractGhostEntity) return GHOST;
		if (e instanceof Slime) return SLIME;
		if (e instanceof Phantom || e instanceof Vex || e instanceof Allay || e instanceof Bat) return FLYER;
		if (e instanceof Pillager || e instanceof Piglin) return PILLAGER;
		if (e instanceof Bee) return BEE;
		return SHOVE;
	}

	// ------------------------------------------------------------------ passive

	public static void passive(ServerPlayer p, Entity host) {
		switch (kind(host)) {
			case BLAZE, GHAST -> eff(p, MobEffects.FIRE_RESISTANCE, 0);
			case IRON_GOLEM, WARDEN -> {
				eff(p, MobEffects.DAMAGE_BOOST, 1);
				eff(p, MobEffects.DAMAGE_RESISTANCE, 1);
			}
			case SPIDER -> eff(p, MobEffects.NIGHT_VISION, 0);
			case CHICKEN, BEE -> eff(p, MobEffects.SLOW_FALLING, 0);
			case HORSE -> {
				eff(p, MobEffects.MOVEMENT_SPEED, 2);
				eff(p, MobEffects.JUMP, 2);
			}
			case SWIMMER, GUARDIAN -> {
				eff(p, MobEffects.WATER_BREATHING, 0);
				eff(p, MobEffects.DOLPHINS_GRACE, 0);
				eff(p, MobEffects.NIGHT_VISION, 0);
			}
			case HUNTER -> {
				eff(p, MobEffects.MOVEMENT_SPEED, 1);
				eff(p, MobEffects.NIGHT_VISION, 0);
			}
			case ZOMBIE -> eff(p, MobEffects.DAMAGE_BOOST, 0);
			case RAM -> eff(p, MobEffects.JUMP, 1);
			case SLIME -> eff(p, MobEffects.JUMP, 3);
			case FLYER -> {
				eff(p, MobEffects.SLOW_FALLING, 0);
				eff(p, MobEffects.MOVEMENT_SPEED, 1);
			}
			default -> { }
		}
	}

	private static void eff(ServerPlayer p, net.minecraft.world.effect.MobEffect e, int amp) {
		p.addEffect(new MobEffectInstance(e, 50, amp, true, false, true));
	}

	// ------------------------------------------------------------------ active

	public static void active(ServerPlayer p, GhostData d) {
		Entity host = d.possessing;
		if (!(host instanceof LivingEntity body)) return;
		if (d.hostAbilityCooldown > 0) return;
		ServerLevel w = p.serverLevel();
		Vec3 dir = p.getViewVector(1f);
		Vec3 eye = new Vec3(host.getX(), host.getEyeY(), host.getZ());
		Vec3 muzzle = eye.add(dir.scale(host.getBbWidth() / 2 + 0.7));
		int k = kind(host);
		int cd = 20;
		switch (k) {
			case CREEPER -> {
				boolean charged = host instanceof Creeper c && c.isPowered();
				w.playSound(null, host.getX(), host.getY(), host.getZ(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.0f, 0.5f);
				GhostPowers.stopPossess(p, d, false);
				w.explode(host, host.getX(), host.getY(), host.getZ(), charged ? 6f : 3f, Level.ExplosionInteraction.MOB);
				host.discard();
				GhostPowers.bar(p, "BOOM! You blew up your host and floated out.", ChatFormatting.GREEN);
				d.hostAbilityCooldown = 20;
				return;
			}
			case ARCHER -> {
				arrow(w, p, muzzle, dir, 0f, 3.0f);
				sound(w, host, SoundEvents.SKELETON_SHOOT, 1.0f);
				cd = 12;
			}
			case PILLAGER -> {
				for (int i = -1; i <= 1; i++) arrow(w, p, muzzle, dir, i * 10f, 3.2f);
				sound(w, host, SoundEvents.CROSSBOW_SHOOT, 1.0f);
				cd = 25;
			}
			case BLAZE -> {
				for (int i = 0; i < 3; i++) {
					final int n = i;
					BossMoves.later(1 + i * 4, () -> {
						if (!p.isAlive()) return;
						Vec3 dd = p.getViewVector(1f);
						Vec3 fv = dd.scale(1.0).add(w.random.nextGaussian() * 0.04, 0, w.random.nextGaussian() * 0.04);
						SmallFireball fb = new SmallFireball(w, p, fv.x, fv.y, fv.z);
						Vec3 at = new Vec3(host.getX(), host.getEyeY(), host.getZ()).add(dd.scale(1.2));
						fb.setPos(at.x, at.y, at.z);
						w.addFreshEntity(fb);
						sound(w, host, SoundEvents.BLAZE_SHOOT, 1.0f + n * 0.1f);
					});
				}
				cd = 30;
			}
			case GHAST -> {
				Vec3 lv = dir.scale(1.2);
				LargeFireball fb = new LargeFireball(w, p, lv.x, lv.y, lv.z, 2);
				fb.setPos(muzzle.x, muzzle.y, muzzle.z);
				w.addFreshEntity(fb);
				sound(w, host, SoundEvents.GHAST_SHOOT, 1.0f);
				cd = 40;
			}
			case ENDERMAN -> {
				BlockHitResult hit = w.clip(new ClipContext(eye, eye.add(dir.scale(32)), ClipContext.Block.COLLIDER,
						ClipContext.Fluid.NONE, p));
				Vec3 to = hit.getType() == HitResult.Type.MISS ? eye.add(dir.scale(32)) : hit.getLocation().subtract(dir.scale(0.8));
				to = BossMoves.ground(w, to);
				w.sendParticles(ParticleTypes.PORTAL, host.getX(), host.getY() + 1, host.getZ(), 60, 0.4, 1, 0.4, 0.5);
				sound(w, host, SoundEvents.ENDERMAN_TELEPORT, 1.0f);
				p.teleportTo(to.x, to.y, to.z);
				host.moveTo(to.x, to.y, to.z, host.getYRot(), host.getXRot());
				w.sendParticles(ParticleTypes.PORTAL, to.x, to.y + 1, to.z, 60, 0.4, 1, 0.4, 0.5);
				cd = 30;
			}
			case WITCH -> {
				ThrownPotion pot = new ThrownPotion(w, p);
				pot.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), w.random.nextBoolean() ? Potions.HARMING : Potions.POISON));
				pot.setPos(muzzle.x, muzzle.y, muzzle.z);
				pot.shootFromRotation(p, p.getXRot(), p.getYRot(), -15f, 0.8f, 1f);
				w.addFreshEntity(pot);
				sound(w, host, SoundEvents.WITCH_THROW, 1.0f);
				cd = 30;
			}
			case SNOW_GOLEM -> {
				for (int i = 0; i < 5; i++) {
					Snowball s = new Snowball(w, p);
					s.setPos(muzzle.x, muzzle.y, muzzle.z);
					s.shootFromRotation(p, p.getXRot() + (i - 2) * 3f, p.getYRot() + (i - 2) * 4f, 0f, 1.8f, 2f);
					w.addFreshEntity(s);
				}
				sound(w, host, SoundEvents.SNOW_GOLEM_SHOOT, 1.0f);
				cd = 15;
			}
			case CHICKEN -> {
				for (int i = 0; i < 3; i++) {
					ThrownEgg egg = new ThrownEgg(w, p);
					egg.setPos(muzzle.x, muzzle.y, muzzle.z);
					egg.shootFromRotation(p, p.getXRot(), p.getYRot() + (i - 1) * 6f, 0f, 1.5f, 1f);
					w.addFreshEntity(egg);
				}
				sound(w, host, SoundEvents.CHICKEN_EGG, 1.0f);
				cd = 15;
			}
			case IRON_GOLEM -> {
				p.push(0, 0.6, 0);
				p.hurtMarked = true;
				BossMoves.later(10, () -> {
					if (!p.isAlive()) return;
					BossMoves.groundWave(w, p, BossMoves.ground(w, p.position()), 7, 9f, 0xDDDDDD);
				});
				sound(w, host, SoundEvents.IRON_GOLEM_ATTACK, 0.7f);
				cd = 50;
			}
			case WARDEN -> {
				Vec3 end = eye.add(dir.scale(20));
				for (double t = 1; t < 20; t += 1) {
					Vec3 at = eye.add(dir.scale(t));
					w.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0, 0, 0, 0);
				}
				BossMoves.coneHit(w, p, eye, dir, 20, 0.95, w.damageSources().sonicBoom(p), 10f, 2.5, e -> e != host);
				sound(w, host, SoundEvents.WARDEN_SONIC_BOOM, 1.0f);
				cd = 60;
			}
			case EVOKER -> {
				Vec3 flat = new Vec3(dir.x, 0, dir.z).normalize();
				for (int i = 1; i <= 12; i++) {
					Vec3 at = BossMoves.ground(w, host.position().add(flat.scale(i * 1.2)));
					EvokerFangs fang = new EvokerFangs(w, at.x, at.y, at.z, p.getYRot() * Mth.DEG_TO_RAD, i, p);
					w.addFreshEntity(fang);
				}
				sound(w, host, SoundEvents.EVOKER_CAST_SPELL, 1.0f);
				cd = 40;
			}
			case BREEZE -> {
				// no Breeze in 1.20.1: a gust of wind instead
				sound(w, host, SoundEvents.ENDER_DRAGON_FLAP, 1.0f);
				cd = 15;
			}
			case GUARDIAN -> {
				Vec3 end = eye.add(dir.scale(24));
				BlockHitResult hit = w.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
				if (hit.getType() != HitResult.Type.MISS) end = hit.getLocation();
				BossMoves.coneHit(w, p, eye, dir, eye.distanceTo(end), 0.97, w.damageSources().indirectMagic(p, p), 8f, 0.3, e -> e != host);
				beam(w, muzzle, end, 0x66FFEE);
				sound(w, host, SoundEvents.GUARDIAN_ATTACK, 1.0f);
				cd = 30;
			}
			case GHOST -> {
				Vec3 c = host.position().add(0, host.getBbHeight() / 2, 0);
				w.sendParticles(GhostPowers.GREEN, c.x, c.y, c.z, 120, 2, 1, 2, 0.1);
				w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y, c.z, 40, 1.5, 1, 1.5, 0.1);
				BossMoves.groundWave(w, p, BossMoves.ground(w, host.position()), 6, 8f, 0x33FF77);
				sound(w, host, ModSounds.GHOSTLY_WAIL, 1.4f);
				cd = 50;
			}
			case SLIME -> {
				p.push(0, 1.1, 0);
				p.hurtMarked = true;
				BossMoves.later(18, () -> {
					if (!p.isAlive()) return;
					BossMoves.groundWave(w, p, BossMoves.ground(w, p.position()), 5, 6f, 0x77DD66);
				});
				sound(w, host, SoundEvents.SLIME_JUMP, 0.6f);
				cd = 40;
			}
			case SWIMMER -> {
				Vec3 c = muzzle.add(dir.scale(2));
				w.sendParticles(ParticleTypes.SQUID_INK, c.x, c.y, c.z, 80, 1.5, 1, 1.5, 0.05);
				for (Entity e : w.getEntities(p, host.getBoundingBox().inflate(6), e -> e instanceof LivingEntity && e != host)) {
					((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0), p);
				}
				sound(w, host, SoundEvents.SQUID_SQUIRT, 1.0f);
				cd = 40;
			}
			case ZOMBIE -> {
				for (Entity e : w.getEntities(p, host.getBoundingBox().inflate(8), e -> e instanceof LivingEntity && e != host)) {
					((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 2), p);
					((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), p);
				}
				w.sendParticles(ParticleTypes.SNEEZE, host.getX(), host.getEyeY(), host.getZ(), 60, 2, 0.5, 2, 0.05);
				sound(w, host, SoundEvents.ZOMBIE_AMBIENT, 0.6f);
				cd = 50;
			}
			case BEE -> {
				BossMoves.coneHit(w, p, eye, dir, 4, 0.6, w.damageSources().sting(body), 4f, 0.3, e -> e != host);
				for (Entity e : w.getEntities(p, host.getBoundingBox().inflate(4), e -> e instanceof LivingEntity && e != host)) {
					((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), p);
				}
				sound(w, host, SoundEvents.BEE_STING, 1.0f);
				cd = 30;
			}
			default -> {
				// Pounce / gallop / ram / dive / shove: lunge forward and bowl things over
				double power = switch (k) {
					case HORSE -> 2.2;
					case FLYER -> 1.8;
					case SPIDER, HUNTER -> 1.4;
					case RAM -> 1.3;
					default -> 1.0;
				};
				Vec3 push = (k == FLYER || k == SPIDER || k == HUNTER) ? dir.scale(power) : new Vec3(dir.x, 0.25, dir.z).normalize().scale(power);
				p.setDeltaMovement(push);
				p.hurtMarked = true;
				float dmg = k == RAM ? 6f : k == HORSE ? 5f : 4f;
				BossMoves.later(6, () -> {
					if (!p.isAlive()) return;
					BossMoves.coneHit(w, p, p.position().add(0, 0.8, 0), p.getViewVector(1f), 3.5, 0.2,
							w.damageSources().playerAttack(p), dmg, 1.4, e -> e != host);
				});
				SoundEvent s = switch (k) {
					case HORSE -> SoundEvents.HORSE_GALLOP;
					case SPIDER -> SoundEvents.SPIDER_AMBIENT;
					case HUNTER -> SoundEvents.WOLF_GROWL;
					case RAM -> SoundEvents.GOAT_RAM_IMPACT;
					case FLYER -> SoundEvents.PHANTOM_SWOOP;
					default -> SoundEvents.PLAYER_ATTACK_KNOCKBACK;
				};
				sound(w, host, s, 1.0f);
				cd = 25;
			}
		}
		d.hostAbilityCooldown = cd;
	}

	private static void arrow(ServerLevel w, ServerPlayer p, Vec3 at, Vec3 dir, float yawOff, float speed) {
		Arrow a = new Arrow(w, p);
		a.setPos(at.x, at.y, at.z);
		a.shootFromRotation(p, p.getXRot(), p.getYRot() + yawOff, 0f, speed, 1f);
		a.pickup = AbstractArrow.Pickup.DISALLOWED;
		w.addFreshEntity(a);
	}

	private static void beam(ServerLevel w, Vec3 from, Vec3 to, int color) {
		BeamPayload beam = new BeamPayload((float) from.x, (float) from.y, (float) from.z, (float) to.x, (float) to.y, (float) to.z, color);
		for (ServerPlayer viewer : PlayerLookup.around(w, from, 96)) {
			if (ServerPlayNetworking.canSend(viewer, BeamPayload.ID)) ServerPlayNetworking.send(viewer, beam);
		}
	}

	private static void sound(ServerLevel w, Entity at, SoundEvent s, float pitch) {
		w.playSound(null, at.getX(), at.getY(), at.getZ(), s, SoundSource.PLAYERS, 1.2f, pitch);
	}

	/** Players can't have a host power that targets their own body. */
	public static boolean isPlayer(Entity e) {
		return e instanceof Player;
	}
}
