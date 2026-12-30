package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.GhostJailerEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Point it at a ghost and right-click: the ghost gets sucked inside. It holds as many ghosts as you like,
 * but each catch wears it down. Sneak + right-click to let them all out. If it breaks, they all escape!
 */
public class ThermosItem extends Item {
	private static final String KEY = "TrappedGhosts";
	private static final List<Capture> CAPTURES = new ArrayList<>();

	public ThermosItem(Properties settings) {
		super(settings);
	}

	private static final class Capture {
		final ServerPlayer player;
		final InteractionHand hand;
		final Entity target;
		final boolean prevAi;
		int ticks;
		/** Half-ghost players can struggle free by spamming jump. */
		int struggle;

		Capture(ServerPlayer player, InteractionHand hand, Entity target) {
			this.player = player;
			this.hand = hand;
			this.target = target;
			this.prevAi = target instanceof Mob m && m.isNoAi();
		}
	}

	public static boolean canTrap(Entity e) {
		if (e.getTags().contains("phantom_ep_boss")) return e.getTags().contains("phantom_ep_dazed");
		// A boss tangled in a Ghost Net can be sucked up no matter how healthy it is
		if (FrostLogic.isBoss(e) && com.phantompowers.entity.GhostNetTrapEntity.isNetted(e)) return true;
		if (e instanceof GhostJailerEntity j) return j.getHealth() < j.getMaxHealth() * 0.3f;
		if (e instanceof com.phantompowers.entity.CrateKingEntity k) return k.getHealth() < k.getMaxHealth() * 0.2f;
		if (e instanceof com.phantompowers.entity.VoltageEntity v) return v.getHealth() < v.getMaxHealth() * 0.2f;
		if (e instanceof com.phantompowers.entity.WishkeeperEntity k) return k.getHealth() < k.getMaxHealth() * 0.2f;
		if (e instanceof com.phantompowers.entity.RevEntity k) return k.getHealth() < k.getMaxHealth() * 0.2f;
		if (e instanceof com.phantompowers.entity.RoxyEntity k) return k.getHealth() < k.getMaxHealth() * 0.2f;
		if (e instanceof com.phantompowers.entity.ChefGhoulashEntity k) return k.dazed() || k.getHealth() < k.getMaxHealth() * 0.25f;
		if (e instanceof com.phantompowers.entity.CollectorEntity k) return !k.chasing() && (k.dazed() || k.getHealth() < k.getMaxHealth() * 0.2f);
		if (e instanceof com.phantompowers.entity.RageWyvernEntity k) return !k.storyMode() && k.getHealth() < k.getMaxHealth() * 0.2f;
		if (e instanceof com.phantompowers.entity.ShadeEntity s) return !s.isBoss() || s.getHealth() < s.getMaxHealth() * 0.25f;
		return e instanceof AbstractGhostEntity || e instanceof Vex || e instanceof Phantom;
	}

	// ------------------------------------------------------------------- use

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
		ServerPlayer p = (ServerPlayer) user;

		if (user.isShiftKeyDown()) {
			int n = releaseAll((ServerLevel) world, stack, p.position().add(p.getViewVector(1f).scale(2.5)));
			if (n > 0) {
				world.playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.THERMOS_SUCK, SoundSource.PLAYERS, 1.0f, 0.6f);
				p.displayClientMessage(Component.literal("Released " + n + " ghost" + (n == 1 ? "" : "s") + "!").withStyle(ChatFormatting.AQUA), true);
			} else {
				p.displayClientMessage(Component.literal("The Thermos is empty.").withStyle(ChatFormatting.GRAY), true);
			}
			return InteractionResultHolder.success(stack);
		}

		for (Capture c : CAPTURES) if (c.player == p) return InteractionResultHolder.pass(stack);

		Entity target = aim(p, 18);
		if (target == null) {
			p.displayClientMessage(Component.literal("Point the Thermos at a ghost!").withStyle(ChatFormatting.GRAY), true);
			return InteractionResultHolder.fail(stack);
		}
		if (FrostLogic.isBoss(target) && !canTrap(target)) {
			p.displayClientMessage(Component.literal("It's too strong! Weaken it below a quarter of its health first.").withStyle(ChatFormatting.RED), true);
			return InteractionResultHolder.fail(stack);
		}
		if (target instanceof Mob m) m.setNoAi(true);
		CAPTURES.add(new Capture(p, hand, target));
		world.playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.THERMOS_SUCK, SoundSource.PLAYERS, 1.2f, 1.0f);
		scream((ServerLevel) world, target);
		p.getCooldowns().addCooldown(this, 25);
		return InteractionResultHolder.success(stack);
	}

	private static final int PLAYER_CAPTURE_TICKS = 70;
	private static final int STRUGGLE_FREE = 14;

	/** A captured half-ghost pressed jump: fight the pull. */
	public static void struggle(ServerPlayer target) {
		for (Capture c : CAPTURES) {
			if (c.target != target) continue;
			c.struggle++;
			ServerLevel w = target.serverLevel();
			w.sendParticles(GhostPowers.GREEN, target.getX(), target.getY() + 1, target.getZ(), 6, 0.4, 0.5, 0.4, 0.05);
			w.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.PLAYERS, 0.6f, 1.2f + c.struggle * 0.05f);
			return;
		}
	}

	private static void breakFree(ServerLevel w, ServerPlayer holder, ServerPlayer tp) {
		Vec3 away = tp.position().subtract(holder.position()).normalize();
		tp.push(away.x * 1.2, 0.6, away.z * 1.2);
		tp.hurtMarked = true;
		holder.push(-away.x * 0.8, 0.3, -away.z * 0.8);
		holder.hurtMarked = true;
		holder.getCooldowns().addCooldown(ModItems.THERMOS, 100);
		w.sendParticles(GhostPowers.GREEN, tp.getX(), tp.getY() + 1, tp.getZ(), 60, 0.6, 0.8, 0.6, 0.15);
		w.sendParticles(ParticleTypes.EXPLOSION, tp.getX(), tp.getY() + 1, tp.getZ(), 1, 0, 0, 0, 0);
		w.playSound(null, tp.getX(), tp.getY(), tp.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8f, 1.6f);
		tp.displayClientMessage(Component.literal("You broke free of the Thermos!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), true);
		holder.displayClientMessage(Component.literal(tp.getName().getString() + " broke free of the Thermos!").withStyle(ChatFormatting.RED), true);
	}

	/** The ghost begs as it gets pulled in: "No, no, NOOOO!" */
	public static void scream(ServerLevel w, Entity t) {
		boolean boss = FrostLogic.isBoss(t);
		float pitch = boss ? 0.72f : 0.9f + w.random.nextFloat() * 0.3f;
		w.playSound(null, t.getX(), t.getY(), t.getZ(), ModSounds.GHOST_NONONO, SoundSource.HOSTILE, 1.6f, pitch);
		Component line = Component.literal("<").append(t.getDisplayName()).append("> ")
				.append(Component.literal("No... no... NOOOOO!").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC));
		for (ServerPlayer sp : w.players()) {
			if (sp != t && sp.distanceToSqr(t) < 32 * 32) sp.displayClientMessage(line, false);
		}
	}

	/** Ghosts, plus players who are in ghost form. */
	private static Entity aim(ServerPlayer p, double range) {
		Vec3 start = p.getEyePosition();
		Vec3 end = start.add(p.getViewVector(1f).scale(range));
		BlockHitResult bh = p.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		if (bh.getType() != HitResult.Type.MISS) end = bh.getLocation();
		AABB box = p.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.5);
		EntityHitResult eh = ProjectileUtil.getEntityHitResult(p, start, end, box,
				e -> e != p && (canTrap(e) || FrostLogic.isBoss(e) || isGhostPlayer(e)), start.distanceToSqr(end));
		return eh == null ? null : eh.getEntity();
	}

	private static boolean isGhostPlayer(Entity e) {
		if (!(e instanceof ServerPlayer sp)) return false;
		GhostData d = GhostState.of(sp.getServer()).data(sp.getUUID());
		return d.transformed && d.possessing == null && !GhostFlags.HOSTS.contains(sp.getUUID());
	}

	// ------------------------------------------------------------------ tick

	public static void tick() {
		Iterator<Capture> it = CAPTURES.iterator();
		while (it.hasNext()) {
			Capture c = it.next();
			ServerPlayer p = c.player;
			Entity t = c.target;
			ItemStack stack = p.getItemInHand(c.hand);
			boolean holding = stack.getItem() instanceof ThermosItem;
			if (p.isRemoved() || !p.isAlive() || !holding || t.isRemoved() || !t.isAlive() || t.level() != p.level()
					|| t.distanceToSqr(p) > 30 * 30) {
				if (t instanceof Mob m) m.setNoAi(c.prevAi);
				it.remove();
				continue;
			}
			ServerLevel w = p.serverLevel();
			c.ticks++;
			Vec3 mouth = p.getEyePosition().add(p.getViewVector(1f).scale(0.9)).add(0, -0.35, 0);
			Vec3 center = t.position().add(0, t.getBbHeight() / 2, 0);
			Vec3 toMouth = mouth.subtract(center);

			// Pull the ghost in, spinning (players fight it, so they come in slower)
			boolean isPlayer = t instanceof ServerPlayer;
			double pull = isPlayer ? Math.min(1.0, 0.02 + c.ticks * 0.0045) : Math.min(1.0, 0.06 + c.ticks * 0.012);
			Vec3 next = center.add(toMouth.scale(pull)).subtract(0, t.getBbHeight() / 2, 0);
			if (t instanceof ServerPlayer tp) tp.teleportTo(next.x, next.y, next.z);
			else {
				t.moveTo(next.x, next.y, next.z, t.getYRot() + 25f, t.getXRot());
				t.setDeltaMovement(Vec3.ZERO);
			}

			// Swirling suction stream
			double len = toMouth.length();
			Vec3 dir = len > 0 ? toMouth.scale(1 / len) : Vec3.ZERO;
			Vec3 u = dir.cross(new Vec3(0, 1, 0));
			if (u.lengthSqr() < 1.0E-4) u = new Vec3(1, 0, 0);
			u = u.normalize();
			Vec3 v = dir.cross(u).normalize();
			for (double s = 0; s < len; s += 0.25) {
				double a = s * 4 + c.ticks * 0.8;
				double rad = 0.08 + 0.3 * (s / Math.max(1, len));
				Vec3 pt = mouth.subtract(dir.scale(s)).add(u.scale(Math.cos(a) * rad)).add(v.scale(Math.sin(a) * rad));
				w.sendParticles(c.ticks % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME, pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
			}
			w.sendParticles(GhostPowers.GREEN, center.x, center.y, center.z, 4, 0.3, 0.4, 0.3, 0);

			if (t instanceof ServerPlayer tp) {
				// Spam jump to break free!
				int bars = Math.min(20, c.struggle * 20 / STRUGGLE_FREE);
				tp.displayClientMessage(Component.literal("SPAM JUMP TO BREAK FREE!  ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
						.append(Component.literal("|".repeat(bars)).withStyle(ChatFormatting.GREEN))
						.append(Component.literal("|".repeat(20 - bars)).withStyle(ChatFormatting.DARK_GRAY)), true);
				if (c.struggle >= STRUGGLE_FREE) {
					it.remove();
					breakFree(w, p, tp);
					continue;
				}
			}
			if ((isPlayer ? c.ticks >= PLAYER_CAPTURE_TICKS : (c.ticks >= 22 || len < 0.9))) {
				it.remove();
				if (t instanceof ServerPlayer tp) {
					w.playSound(null, tp.getX(), tp.getY(), tp.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0f, 0.6f);
					scream(w, tp);
					ThermosPrison.imprison(tp, p, stack);
					continue;
				}
				trap(w, p, c, stack, t);
			}
		}
	}

	private static void trap(ServerLevel w, ServerPlayer p, Capture c, ItemStack stack, Entity t) {
		if (t instanceof Mob m) m.setNoAi(c.prevAi);
		CompoundTag saved = new CompoundTag();
		if (!t.save(saved)) return;
		Story.onTrapped(w, p, t);
		CompoundTag data = com.phantompowers.compat.CustomData.get(stack).copyTag();
		ListTag list = data.getList(KEY, Tag.TAG_COMPOUND);
		list.add(saved);
		data.put(KEY, list);
		com.phantompowers.compat.CustomData.set(stack, CustomData.of(data));
		t.discard();
		w.sendParticles(ParticleTypes.FLASH, p.getX(), p.getEyeY() - 0.3, p.getZ(), 1, 0, 0, 0, 0);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.0f, 1.4f);
		p.displayClientMessage(Component.literal("Trapped! (" + list.size() + " ghost" + (list.size() == 1 ? "" : "s") + " inside)").withStyle(ChatFormatting.GREEN), true);

		CompoundTag backup = data.copy();
		stack.hurtAndBreak(1, p, ent -> ent.broadcastBreakEvent(c.hand));
		if (stack.isEmpty()) {
			ItemStack ghostsOnly = new ItemStack(ModItems.THERMOS);
			com.phantompowers.compat.CustomData.set(ghostsOnly, CustomData.of(backup));
			int n = releaseAll(w, ghostsOnly, p.position().add(0, 1, 0));
			p.displayClientMessage(Component.literal("The Thermos cracked! " + n + " ghosts escaped!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0f, 0.8f);
		}
	}

	private static int releaseAll(ServerLevel w, ItemStack stack, Vec3 at) {
		CompoundTag data = com.phantompowers.compat.CustomData.get(stack).copyTag();
		ListTag list = data.getList(KEY, Tag.TAG_COMPOUND);
		int n = 0;
		for (int i = 0; i < list.size(); i++) {
			CompoundTag saved = list.getCompound(i);
			final double ox = at.x + (w.random.nextDouble() - 0.5) * 2;
			final double oz = at.z + (w.random.nextDouble() - 0.5) * 2;
			Entity e = EntityType.loadEntityRecursive(saved, w, ent -> {
				ent.moveTo(ox, at.y, oz, ent.getYRot(), ent.getXRot());
				return ent;
			});
			if (e != null) {
				e.setUUID(UUID.randomUUID());
				if (w.addFreshEntity(e)) n++;
				w.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 12, 0.3, 0.5, 0.3, 0.03);
			}
		}
		data.remove(KEY);
		com.phantompowers.compat.CustomData.set(stack, CustomData.of(data));
		return n;
	}

	/** Every Thermos has its own id, so everyone it catches ends up inside the same Thermos. */
	public static UUID thermosId(ItemStack stack) {
		CompoundTag data = com.phantompowers.compat.CustomData.get(stack).copyTag();
		if (data.hasUUID("ThermosId")) return data.getUUID("ThermosId");
		UUID id = UUID.randomUUID();
		data.putUUID("ThermosId", id);
		com.phantompowers.compat.CustomData.set(stack, CustomData.of(data));
		return id;
	}

	/** The ghosts saved inside a Thermos (copies; the Thermos keeps the originals). */
	public static List<CompoundTag> trappedGhosts(ItemStack stack) {
		List<CompoundTag> out = new ArrayList<>();
		CustomData c = com.phantompowers.compat.CustomData.getOrNull(stack);
		if (c == null) return out;
		ListTag list = c.copyTag().getList(KEY, Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) out.add(list.getCompound(i).copy());
		return out;
	}

	public static int trappedCount(ItemStack stack) {
		CustomData c = com.phantompowers.compat.CustomData.getOrNull(stack);
		return c == null ? 0 : c.copyTag().getList(KEY, Tag.TAG_COMPOUND).size();
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		int n = trappedCount(stack);
		tooltip.add(Component.literal("Ghosts trapped: " + n).withStyle(n > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY));
		tooltip.add(Component.literal("Right-click a ghost to trap it").withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(Component.literal("Sneak + right-click to release all").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return trappedCount(stack) > 0;
	}
}
