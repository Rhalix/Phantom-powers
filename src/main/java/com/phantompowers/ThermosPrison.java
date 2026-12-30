package com.phantompowers;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A half-ghost sucked into a Thermos ends up in their own little cell inside it: a steel cylinder in its
 * own dimension. Punch the walls over and over to burst out, right back where you were caught.
 */
public final class ThermosPrison {
	public static final ResourceKey<Level> DIM = ResourceKey.create(Registries.DIMENSION, PhantomMod.id("thermos_prison"));
	public static final int BREAK_HITS = 30;
	private static final int R = 6, H = 8, Y = 100;
	/** Ghosts let loose inside a cell (copies of the ones in the Thermos) carry this tag. */
	public static final String COPY_TAG = "phantom_thermos_copy";
	private static final Map<UUID, Integer> PROGRESS = new HashMap<>();

	private ThermosPrison() {}

	/** Every player gets their own cell, far away from everyone else's. */
	public static BlockPos cellFor(UUID id) {
		int slot = Math.floorMod(id.hashCode(), 4096);
		return new BlockPos((slot % 64) * 64, Y, (slot / 64) * 64);
	}

	public static boolean inPrison(ServerPlayer p) {
		return p.level().dimension().equals(DIM);
	}

	/** Builds the cell: a glowing steel cylinder with a floor and a lid. Returns true if the walls are there. */
	public static boolean buildCell(ServerLevel w, BlockPos c) {
		BlockState wall = ModBlocks.THERMOS_WALL.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int x = -R - 1; x <= R + 1; x++)
			for (int z = -R - 1; z <= R + 1; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > R + 0.6) continue;
				for (int y = 0; y <= H; y++) {
					boolean shell = y == 0 || y == H || d > R - 0.4;
					w.setBlock(c.offset(x, y, z), shell ? wall : air, Block.UPDATE_CLIENTS);
				}
			}
		return w.getBlockState(c).is(ModBlocks.THERMOS_WALL);
	}

	/** Called when the Thermos finishes sucking in a half-ghost player. */
	public static void imprison(ServerPlayer victim, ServerPlayer by) {
		imprison(victim, by, null);
	}

	/**
	 * Sucked into a Thermos: you land inside that Thermos, together with every ghost it caught before you
	 * (and anyone else it's holding).
	 */
	public static void imprison(ServerPlayer victim, ServerPlayer by, net.minecraft.world.item.ItemStack thermos) {
		MinecraftServer server = victim.getServer();
		GhostState st = GhostState.of(server);
		GhostData d = st.data(victim.getUUID());
		if (d.transformed) GhostPowers.endForm(victim, d);
		d.exhaust = Math.max(d.exhaust, 120);
		ServerLevel cellWorld = server.getLevel(DIM);
		if (cellWorld == null) {
			victim.displayClientMessage(Component.literal("You got sucked out of ghost form by a Thermos!").withStyle(ChatFormatting.RED), false);
			return;
		}
		if (!inPrison(victim)) {
			d.thermosDim = victim.level().dimension().location().toString();
			d.thermosPos = victim.blockPosition();
		}
		BlockPos c = thermos != null && !thermos.isEmpty() ? cellFor(ThermosItem.thermosId(thermos)) : cellFor(victim.getUUID());
		d.thermosCell = c;
		st.setDirty();
		boolean fresh = cellWorld.getPlayers(pl -> pl != victim && pl.blockPosition().closerThan(c, R + 3)).isEmpty();
		if (fresh) buildCell(cellWorld, c);
		victim.teleportTo(cellWorld, c.getX() + 0.5, c.getY() + 1, c.getZ() + 0.5, victim.getYRot(), 0f);
		victim.fallDistance = 0;
		PROGRESS.put(victim.getUUID(), 0);
		victim.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Trapped in a Thermos!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
		victim.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Punch the walls to break out!").withStyle(ChatFormatting.WHITE)));
		cellWorld.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.5f, 0.6f);
		if (thermos != null) letOutCellmates(cellWorld, c, thermos, victim);
		if (by != null) {
			by.displayClientMessage(Component.literal("You trapped " + victim.getName().getString() + " in the Thermos!").withStyle(ChatFormatting.GREEN), true);
		}
	}

	/** The ghosts already caught in this Thermos are in here with you. */
	private static void letOutCellmates(ServerLevel w, BlockPos c, net.minecraft.world.item.ItemStack thermos, ServerPlayer victim) {
		AABB box = new AABB(c).inflate(R + 1, H + 1, R + 1);
		if (!w.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, box, e -> e.getTags().contains(COPY_TAG)).isEmpty()) return;
		java.util.List<net.minecraft.nbt.CompoundTag> ghosts = ThermosItem.trappedGhosts(thermos);
		int n = 0;
		for (net.minecraft.nbt.CompoundTag saved : ghosts) {
			if (n >= 10) break;
			double a = n * 2.4;
			double gx = c.getX() + 0.5 + Math.cos(a) * (R - 2), gz = c.getZ() + 0.5 + Math.sin(a) * (R - 2);
			net.minecraft.world.entity.Entity e = net.minecraft.world.entity.EntityType.loadEntityRecursive(saved, w, ent -> {
				ent.moveTo(gx, c.getY() + 1, gz, ent.getYRot(), 0);
				return ent;
			});
			if (e == null) continue;
			e.setUUID(UUID.randomUUID());
			e.addTag(COPY_TAG);
			if (e instanceof net.minecraft.world.entity.Mob m) {
				m.setNoAi(false);
				m.setPersistenceRequired();
			}
			if (w.addFreshEntity(e)) n++;
			w.sendParticles(ParticleTypes.SOUL, gx, c.getY() + 1.5, gz, 10, 0.3, 0.5, 0.3, 0.02);
		}
		if (n > 0) {
			victim.displayClientMessage(Component.literal("You're not alone in here... " + n + " trapped ghost" + (n == 1 ? " is" : "s are") + " in the Thermos with you!")
					.withStyle(ChatFormatting.LIGHT_PURPLE), false);
		}
	}

	/** Each punch on the wall counts toward breaking out. */
	public static void onPunch(ServerPlayer p, BlockPos at) {
		if (!inPrison(p)) return;
		int prog = PROGRESS.merge(p.getUUID(), 1, Integer::sum);
		ServerLevel w = p.serverLevel();
		float t = prog / (float) BREAK_HITS;
		w.playSound(null, at, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.35f + t * 0.4f, 0.6f + t * 0.8f);
		w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.THERMOS_WALL.defaultBlockState()),
				at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.1);
		w.sendParticles(GhostPowers.GREEN, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
		int bars = (int) (t * 20);
		p.displayClientMessage(Component.literal("BREAK OUT  ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
				.append(Component.literal("|".repeat(bars)).withStyle(ChatFormatting.GREEN))
				.append(Component.literal("|".repeat(20 - bars)).withStyle(ChatFormatting.DARK_GRAY)), true);
		if (prog >= BREAK_HITS) release(p, true);
	}

	/** Out of the Thermos and back where you were caught. */
	public static void release(ServerPlayer p, boolean brokeOut) {
		MinecraftServer server = p.getServer();
		GhostState st = GhostState.of(server);
		GhostData d = st.data(p.getUUID());
		PROGRESS.remove(p.getUUID());
		ServerLevel dest = null;
		if (d.thermosDim != null) dest = server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(d.thermosDim)));
		BlockPos at = d.thermosPos;
		if (dest == null || at == null) {
			dest = server.overworld();
			at = dest.getSharedSpawnPos();
		}
		d.thermosDim = null;
		d.thermosPos = null;
		d.thermosCell = null;
		st.setDirty();
		p.teleportTo(dest, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), p.getXRot());
		dest.sendParticles(GhostPowers.GREEN, p.getX(), p.getY() + 1, p.getZ(), 80, 0.6, 1.0, 0.6, 0.1);
		dest.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1, p.getZ(), 3, 0.5, 0.5, 0.5, 0);
		dest.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.4f);
		dest.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_BREAK, SoundSource.PLAYERS, 1.2f, 0.8f);
		if (brokeOut) {
			p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("You broke out!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
			p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("")));
		}
	}

	public static void tick(MinecraftServer server) {
		ServerLevel w = server.getLevel(DIM);
		if (w == null) return;
		GhostState st = GhostState.of(server);
		for (ServerPlayer p : w.players()) {
			BlockPos cell = st.data(p.getUUID()).thermosCell;
			BlockPos c = cell != null ? cell : cellFor(p.getUUID());
			PROGRESS.putIfAbsent(p.getUUID(), 0);
			// No phasing or flying out into the void: you have to fight your way out
			Vec3 center = Vec3.atBottomCenterOf(c.above());
			if (p.position().distanceToSqr(center) > (R - 0.5) * (R - 0.5) + 9 || p.getY() < c.getY()) {
				if (!w.getBlockState(c).is(ModBlocks.THERMOS_WALL)) buildCell(w, c);
				p.teleportTo(center.x, center.y, center.z);
				p.fallDistance = 0;
			}
			if (p.tickCount % 4 == 0) {
				double a = p.tickCount * 0.15;
				for (int i = 0; i < 3; i++) {
					double ang = a + i * Math.PI * 2 / 3;
					w.sendParticles(GhostPowers.GREEN, c.getX() + 0.5 + Math.cos(ang) * 3, c.getY() + 1 + (p.tickCount % 60) / 10.0,
							c.getZ() + 0.5 + Math.sin(ang) * 3, 1, 0, 0, 0, 0);
				}
			}
			if (p.tickCount % 100 == 0) {
				p.displayClientMessage(Component.literal("Punch the Thermos walls to break out!").withStyle(ChatFormatting.GREEN), true);
			}
		}
		// Ghost copies vanish back into the Thermos once nobody is left in their cell
		if (server.getTickCount() % 40 == 0) {
			java.util.List<net.minecraft.world.entity.Entity> gone = new java.util.ArrayList<>();
			for (net.minecraft.world.entity.Entity e : w.getAllEntities()) {
				if (!e.getTags().contains(COPY_TAG)) continue;
				if (w.getNearestPlayer(e, R + 4) == null) gone.add(e);
			}
			for (net.minecraft.world.entity.Entity e : gone) e.discard();
		}
	}
}
