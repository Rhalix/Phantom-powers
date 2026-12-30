package com.phantompowers.world;

import com.phantompowers.GhostSense;
import com.phantompowers.GhostState;
import com.phantompowers.ModEntities;
import com.phantompowers.PortalLogic;
import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.CrateKingEntity;
import com.phantompowers.entity.GhostJailerEntity;
import com.phantompowers.entity.VoltageEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Keeps the Ghost Zone alive: wandering ghosts, a Ghost Prison, a Crate King warehouse and a Voltage
 * concert stage in every region, bosses that come back to their lairs a day after being beaten,
 * and the occasional boss breaking out into the Overworld at night.
 */
public final class GhostZoneLife {
	public static final int REGION = 512;
	private static final int MAX_GHOSTS_NEAR = 7;
	/** A beaten boss returns after one Minecraft day. */
	private static final long RESPAWN_TIME = 24000;
	private static final Set<UUID> BREAKOUTS = new HashSet<>();

	private GhostZoneLife() {}

	private enum Lair { PRISON, CRATE_KEEP, STAGE, PALACE, ROAD, MANOR }

	public static void tick(MinecraftServer server) {
		int t = server.getTickCount();
		if (t % 40 == 0) tickZone(server);
		if (t % 1200 == 600) tickOverworld(server);
	}

	private static void tickZone(MinecraftServer server) {
		ServerLevel zone = server.getLevel(PortalLogic.GHOST_ZONE);
		if (zone == null) return;
		for (ServerPlayer p : zone.players()) {
			if (!p.isAlive() || p.isSpectator()) continue;
			spawnAround(zone, p);
			for (Lair lair : Lair.values()) {
				BlockPos c = lairPos(zone, p.blockPosition(), lair);
				double dx = c.getX() - p.getX(), dz = c.getZ() - p.getZ();
				double d2 = dx * dx + dz * dz;
				if (d2 < 150 * 150) ensureLair(zone, c, lair);
				if (d2 < 110 * 110) maybeReturnBoss(zone, c, lair);
			}
		}
	}

	/** Who lives where: {entity, weight} per biome. Plain floating ghosts are now the rarer sight. */
	private static net.minecraft.world.entity.EntityType<?>[] TYPES;
	private static int[][] WEIGHTS;

	private static void initTables() {
		if (TYPES != null) return;
		TYPES = new net.minecraft.world.entity.EntityType<?>[]{ModEntities.HOSTILE_GHOST, ModEntities.FRIENDLY_GHOST, ModEntities.GHOUL,
				ModEntities.SPECTER_KNIGHT, ModEntities.LOST_SOUL, ModEntities.GHOST_YETI};
		WEIGHTS = new int[][]{
				// hostile ghost, friendly ghost, ghoul, knight, lost soul, yeti
				{12, 12, 25, 6, 30, 0},   // ecto wilds
				{4, 4, 8, 0, 10, 70},     // frostbite tundra
				{12, 4, 50, 15, 10, 0},   // shadow thicket
				{4, 12, 14, 40, 25, 0},   // crystal spires
				{12, 2, 36, 30, 14, 0}};  // wailing wastes
	}

	private static int biomeIndex(ServerLevel zone, BlockPos pos) {
		var key = zone.getBiome(pos).unwrapKey();
		if (key.isEmpty()) return 0;
		return switch (key.get().location().getPath()) {
			case "frostbite_tundra" -> 1;
			case "shadow_thicket" -> 2;
			case "crystal_spires" -> 3;
			case "wailing_wastes" -> 4;
			default -> 0;
		};
	}

	private static void spawnAround(ServerLevel zone, ServerPlayer p) {
		RandomSource r = zone.getRandom();
		if (r.nextInt(2) != 0) return;
		initTables();
		int count = zone.getEntitiesOfClass(AbstractGhostEntity.class, p.getBoundingBox().inflate(48), g -> !g.hasHome()).size();
		if (count >= MAX_GHOSTS_NEAR) return;
		double angle = r.nextDouble() * Math.PI * 2;
		double dist = 18 + r.nextDouble() * 18;
		Vec3 at = p.position().add(Math.cos(angle) * dist, r.nextInt(16) - 6, Math.sin(angle) * dist);
		BlockPos bp = BlockPos.containing(at);
		if (!zone.areEntitiesLoaded(ChunkPos.asLong(bp.getX() >> 4, bp.getZ() >> 4))) return;
		if (bp.getY() < 5 || bp.getY() > 250) return;
		int[] w = WEIGHTS[biomeIndex(zone, bp)];
		int total = 0;
		for (int x : w) total += x;
		int pick = r.nextInt(total), i = 0;
		while (pick >= w[i]) pick -= w[i++];
		var type = TYPES[i];
		boolean floats = type == ModEntities.HOSTILE_GHOST || type == ModEntities.FRIENDLY_GHOST;
		if (type == ModEntities.GHOST_YETI && zone.getEntitiesOfClass(com.phantompowers.entity.GhostYetiEntity.class, p.getBoundingBox().inflate(48), y -> true).size() >= 4) return;
		if (!floats) {
			// walkers need real ground: look down (then up) for a floor with two blocks of air above it
			BlockPos found = null;
			for (int dy = 0; dy < 24 && found == null; dy++) {
				for (int s = -1; s <= 1; s += 2) {
					BlockPos c = bp.above(dy * s);
					if (zone.getBlockState(c.below()).isRedstoneConductor(zone, c.below()) && zone.isEmptyBlock(c) && zone.isEmptyBlock(c.above())) {
						found = c;
						break;
					}
				}
			}
			if (found == null) return;
			at = Vec3.atBottomCenterOf(found);
		}
		var e = type.create(zone);
		if (!(e instanceof Mob mob)) return;
		mob.moveTo(at.x, at.y, at.z, r.nextFloat() * 360f, 0f);
		zone.addFreshEntity(mob);
	}

	// ----------------------------------------------------------------- lairs

	/** A ghost lair the Ecto-Skimmer's scanner can pick up. */
	public record LairSignal(String name, BlockPos pos) {}

	/** Every kind of lair nearest to this spot (doesn't build anything). */
	public static java.util.List<LairSignal> lairSignals(ServerLevel zone, BlockPos near) {
		java.util.List<LairSignal> out = new java.util.ArrayList<>();
		out.add(new LairSignal("Ghost Prison", nearestPrison(zone, near)));
		out.add(new LairSignal("Crate Keep", nearestCrateKeep(zone, near)));
		out.add(new LairSignal("Concert Stage", nearestStage(zone, near)));
		out.add(new LairSignal("Wish Palace", nearestPalace(zone, near)));
		out.add(new LairSignal("Ghost Highway", nearestRoad(zone, near)));
		out.add(new LairSignal("Gloom Manor", nearestManor(zone, near)));
		return out;
	}

	/** The prison for the region this position is in (a random spot inside that region). */
	public static BlockPos nearestPrison(ServerLevel zone, BlockPos pos) {
		BlockPos best = null;
		double bestD = Double.MAX_VALUE;
		int rx0 = Math.floorDiv(pos.getX(), REGION), rz0 = Math.floorDiv(pos.getZ(), REGION);
		for (int rx = rx0 - 1; rx <= rx0 + 1; rx++) {
			for (int rz = rz0 - 1; rz <= rz0 + 1; rz++) {
				BlockPos c = prisonIn(zone.getSeed(), rx, rz);
				double d = c.distSqr(pos);
				if (d < bestD) {
					bestD = d;
					best = c;
				}
			}
		}
		return best;
	}

	private static BlockPos prisonIn(long seed, int rx, int rz) {
		RandomSource r = RandomSource.create(seed ^ (rx * 341873128712L) ^ (rz * 132897987541L) ^ 0x6A7E11L);
		int x = rx * REGION + 150 + r.nextInt(REGION - 300);
		int z = rz * REGION + 150 + r.nextInt(REGION - 300);
		return new BlockPos(x, 108 + r.nextInt(16), z);
	}

	private static BlockPos lairPos(ServerLevel zone, BlockPos near, Lair lair) {
		return switch (lair) {
			case PRISON -> nearestPrison(zone, near);
			case CRATE_KEEP -> nearestCrateKeep(zone, near);
			case STAGE -> nearestStage(zone, near);
			case PALACE -> nearestPalace(zone, near);
			case ROAD -> nearestRoad(zone, near);
			case MANOR -> nearestManor(zone, near);
		};
	}

	/** Dolora's Gloom Manor floats out past the prison, away from the region's centre. */
	public static BlockPos nearestManor(ServerLevel zone, BlockPos pos) {
		BlockPos prison = nearestPrison(zone, pos);
		int cx = Math.floorDiv(prison.getX(), REGION) * REGION + REGION / 2;
		int cz = Math.floorDiv(prison.getZ(), REGION) * REGION + REGION / 2;
		return new BlockPos(prison.getX() < cx ? prison.getX() - 120 : prison.getX() + 120, prison.getY() + 2,
				prison.getZ() < cz ? prison.getZ() + 120 : prison.getZ() - 120);
	}

	public static boolean ensureManor(ServerLevel zone, BlockPos c) {
		return ensureLair(zone, c, Lair.MANOR);
	}

	/** The Crate King's warehouse sits across the region from its prison (east-west). */
	public static BlockPos nearestCrateKeep(ServerLevel zone, BlockPos pos) {
		BlockPos prison = nearestPrison(zone, pos);
		int cx = Math.floorDiv(prison.getX(), REGION) * REGION + REGION / 2;
		return new BlockPos(prison.getX() < cx ? prison.getX() + 220 : prison.getX() - 220, prison.getY() - 6, prison.getZ());
	}

	/** Voltage's stage sits across the region from its prison (north-south). */
	public static BlockPos nearestStage(ServerLevel zone, BlockPos pos) {
		BlockPos prison = nearestPrison(zone, pos);
		int cz = Math.floorDiv(prison.getZ(), REGION) * REGION + REGION / 2;
		return new BlockPos(prison.getX(), prison.getY() - 3, prison.getZ() < cz ? prison.getZ() + 220 : prison.getZ() - 220);
	}

	/** The Wishkeeper's palace floats in the far corner of the region from its prison (diagonal). */
	public static BlockPos nearestPalace(ServerLevel zone, BlockPos pos) {
		BlockPos prison = nearestPrison(zone, pos);
		int cx = Math.floorDiv(prison.getX(), REGION) * REGION + REGION / 2;
		int cz = Math.floorDiv(prison.getZ(), REGION) * REGION + REGION / 2;
		return new BlockPos(prison.getX() < cx ? prison.getX() + 200 : prison.getX() - 200, prison.getY() + 4,
				prison.getZ() < cz ? prison.getZ() + 200 : prison.getZ() - 200);
	}

	/** The Biker Couple's ghost highway loops halfway out on the other diagonal from the prison. */
	public static BlockPos nearestRoad(ServerLevel zone, BlockPos pos) {
		BlockPos prison = nearestPrison(zone, pos);
		int cx = Math.floorDiv(prison.getX(), REGION) * REGION + REGION / 2;
		int cz = Math.floorDiv(prison.getZ(), REGION) * REGION + REGION / 2;
		return new BlockPos(prison.getX() < cx ? prison.getX() + 110 : prison.getX() - 110, prison.getY() - 8,
				prison.getZ() < cz ? prison.getZ() - 110 : prison.getZ() + 110);
	}

	public static boolean ensureRoad(ServerLevel zone, BlockPos c) {
		return ensureLair(zone, c, Lair.ROAD);
	}

	private static long key(BlockPos c, Lair lair) {
		return switch (lair) {
			case PRISON -> c.asLong();
			case CRATE_KEEP -> c.asLong() ^ 0x5C0FFEE5L;
			case STAGE -> c.asLong() ^ 0x5717A9E5L;
			case PALACE -> c.asLong() ^ 0x31511E5L;
			case ROAD -> c.asLong() ^ 0xB1CE5L;
			case MANOR -> c.asLong() ^ 0x6100A1L;
		};
	}

	private static boolean ensureLair(ServerLevel zone, BlockPos c, Lair lair) {
		RoomState rs = RoomState.of(zone.getServer());
		long key = key(c, lair);
		if (rs.prisonBuilt(key)) return false;
		rs.markPrison(key);
		rs.markBoss(key, zone.getGameTime());
		switch (lair) {
			case PRISON -> GhostPrison.build(zone, c, RandomSource.create(key));
			case CRATE_KEEP -> CrateKeep.build(zone, c, RandomSource.create(key));
			case STAGE -> ConcertStage.build(zone, c, RandomSource.create(key));
			case PALACE -> WishPalace.build(zone, c, RandomSource.create(key));
			case ROAD -> GhostHighway.build(zone, c, RandomSource.create(key));
			case MANOR -> GloomManor.build(zone, c, RandomSource.create(key));
		}
		return true;
	}

	public static boolean ensurePrison(ServerLevel zone, BlockPos c) {
		return ensureLair(zone, c, Lair.PRISON);
	}

	public static boolean ensureCrateKeep(ServerLevel zone, BlockPos c) {
		return ensureLair(zone, c, Lair.CRATE_KEEP);
	}

	public static boolean ensurePalace(ServerLevel zone, BlockPos c) {
		return ensureLair(zone, c, Lair.PALACE);
	}

	public static boolean ensureStage(ServerLevel zone, BlockPos c) {
		return ensureLair(zone, c, Lair.STAGE);
	}

	/** A beaten boss comes home again a day later, so you can fight it again. */
	private static void maybeReturnBoss(ServerLevel zone, BlockPos c, Lair lair) {
		RoomState rs = RoomState.of(zone.getServer());
		long key = key(c, lair);
		if (!rs.prisonBuilt(key) || !rs.bossReady(key, zone.getGameTime(), RESPAWN_TIME)) return;
		AABB area = new AABB(c).inflate(96);
		Class<? extends Entity> boss = switch (lair) {
			case PRISON -> GhostJailerEntity.class;
			case CRATE_KEEP -> CrateKingEntity.class;
			case STAGE -> VoltageEntity.class;
			case PALACE -> com.phantompowers.entity.WishkeeperEntity.class;
			case ROAD -> com.phantompowers.entity.RevEntity.class;
			case MANOR -> com.phantompowers.entity.DoloraEntity.class;
		};
		if (!zone.getEntitiesOfClass(boss, area, e -> e.isAlive()).isEmpty()) {
			rs.markBoss(key, zone.getGameTime()); // still alive: check again later
			return;
		}
		String name;
		switch (lair) {
			case PRISON -> {
				GhostPrison.spawnJailer(zone, GhostPrison.bossSpot(c, GhostPrison.isSpire(key)), 20f, true);
				name = "The Ghost Walker has returned to his prison!";
			}
			case CRATE_KEEP -> {
				CrateKingEntity k = ModEntities.CRATE_KING.create(zone);
				if (k != null) {
					k.moveTo(c.getX() + 0.5, c.getY() + 2, c.getZ() + 0.5, 0, 0);
					k.setHome(c.offset(0, 2, 0), 16f);
					k.setPersistenceRequired();
					zone.addFreshEntity(k);
				}
				name = "The Box Ghost is back in his warehouse!";
			}
			case ROAD -> {
				GhostHighway.spawnBosses(zone, c);
				name = "Engines roar on the ghost highway... the Biker Couple is back!";
			}
			case MANOR -> {
				GloomManor.spawnBoss(zone, c);
				name = "The lights flicker in the Gloom Manor... Counselor Penelope Spectra is \"in session\" again.";
			}
			case PALACE -> {
				WishPalace.spawnBoss(zone, c);
				name = "Desiree has returned to her palace... careful what you wish for!";
			}
			default -> {
				VoltageEntity v = ModEntities.VOLTAGE.create(zone);
				if (v != null) {
					v.moveTo(c.getX() + 0.5, c.getY() + 3, c.getZ() - 11.5, 0, 0);
					v.setHome(c.offset(0, 3, -4), 16f);
					v.setPersistenceRequired();
					zone.addFreshEntity(v);
				}
				name = "Voltage is back on stage for another show!";
			}
		}
		rs.markBoss(key, zone.getGameTime());
		for (ServerPlayer p : zone.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(c)) < 128 * 128)) {
			p.displayClientMessage(Component.literal(name).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
		}
	}

	// ------------------------------------------------------------- breakouts

	/** Now and then at night, a boss breaks out of the Ghost Zone near a player in the Overworld. */
	private static void tickOverworld(MinecraftServer server) {
		ServerLevel ow = server.overworld();
		// Breakout bosses fade away when the sun comes up and nobody is around
		Iterator<UUID> it = BREAKOUTS.iterator();
		while (it.hasNext()) {
			Entity e = ow.getEntity(it.next());
			if (e == null || !e.isAlive()) {
				it.remove();
				continue;
			}
			if (ow.isDay() && ow.getNearestPlayer(e, 64) == null) {
				e.discard();
				it.remove();
			}
		}
		if (!ow.isNight() || ow.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
		for (ServerPlayer p : ow.players()) {
			if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
			if (ow.getRandom().nextInt(25) != 0) continue;
			if (!ow.getEntitiesOfClass(AbstractGhostEntity.class, p.getBoundingBox().inflate(128),
					e -> com.phantompowers.FrostLogic.isBoss(e)).isEmpty()) continue;
			breakout(ow, p.blockPosition());
		}
	}

	/** Spawns a random boss near a spot in the Overworld and warns everyone nearby. */
	public static Entity breakout(ServerLevel ow, BlockPos near) {
		RandomSource r = ow.getRandom();
		double a = r.nextDouble() * Math.PI * 2;
		int x = near.getX() + (int) (Math.cos(a) * (30 + r.nextInt(15)));
		int z = near.getZ() + (int) (Math.sin(a) * (30 + r.nextInt(15)));
		int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 3;
		AbstractGhostEntity boss = switch (r.nextInt(6)) {
			case 0 -> ModEntities.GHOST_JAILER.create(ow);
			case 1 -> ModEntities.CRATE_KING.create(ow);
			case 2 -> ModEntities.WISHKEEPER.create(ow);
			case 3 -> ModEntities.REV.create(ow);
			case 4 -> r.nextBoolean() ? ModEntities.ROXY.create(ow) : ModEntities.SHADE.create(ow);
			default -> ModEntities.VOLTAGE.create(ow);
		};
		if (boss == null) return null;
		boss.moveTo(x + 0.5, y, z + 0.5, r.nextFloat() * 360f, 0f);
		ow.addFreshEntity(boss);
		BREAKOUTS.add(boss.getUUID());
		ow.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, x + 0.5, y + 1, z + 0.5, 80, 1.5, 2, 1.5, 0.05);
		org.slf4j.LoggerFactory.getLogger("phantom").info("A ghost boss broke out into the Overworld: {}", boss.getName().getString());
		for (ServerPlayer p : ow.getPlayers(p -> p.distanceToSqr(x, y, z) < 120 * 120)) {
			p.displayClientMessage(Component.literal(boss.getName().getString() + " has broken out of the Ghost Zone nearby!")
					.withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
			if (GhostState.of(ow.getServer()).data(p.getUUID()).powers) GhostSense.trigger(p);
		}
		return boss;
	}
}
