package com.phantompowers;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PortalLogic {
	public static final ResourceKey<Level> GHOST_ZONE = ResourceKey.create(Registries.DIMENSION, PhantomMod.id("ghost_zone"));

	private static final int MAX_INTERIOR = 64;
	private static final int MIN_INTERIOR = 2;
	private static final int TRAVEL_COOLDOWN = 60;

	private static final List<Runnable> NEXT_TICK = new ArrayList<>();
	private static final Map<UUID, BlockPos> TRAVEL = new LinkedHashMap<>();
	private static final Map<UUID, Integer> LAST_TRAVEL = new HashMap<>();
	/** People the portal just threw out: they don't fall through into the Ghost Zone on the way. */
	private static final Map<UUID, Integer> NO_TRAVEL_UNTIL = new HashMap<>();

	public static void blockTravel(ServerPlayer p, int ticks) {
		NO_TRAVEL_UNTIL.put(p.getUUID(), p.getServer().getTickCount() + ticks);
	}

	private PortalLogic() {}

	public static void later(Runnable r) {
		NEXT_TICK.add(r);
	}

	public static void tick(MinecraftServer server) {
		if (!NEXT_TICK.isEmpty()) {
			List<Runnable> run = new ArrayList<>(NEXT_TICK);
			NEXT_TICK.clear();
			run.forEach(Runnable::run);
		}
		if (!TRAVEL.isEmpty()) {
			Map<UUID, BlockPos> todo = new LinkedHashMap<>(TRAVEL);
			TRAVEL.clear();
			todo.forEach((id, pos) -> {
				ServerPlayer p = server.getPlayerList().getPlayer(id);
				if (p != null && p.isAlive()) travel(p, pos);
			});
		}
	}

	// ------------------------------------------------------------ activation

	public static void onButtonPressed(ServerPlayer p, ServerLevel w, BlockPos buttonPos) {
		BlockPos pos = buttonPos.immutable();
		later(() -> tryActivate(p, w, pos));
	}

	public record Frame(Direction.Axis axis, Set<BlockPos> interior) {}

	private record Scan(Frame frame, String problem, int quality) {}

	/** Looks for a closed frame of iron blocks + black concrete around the button, in either direction. */
	private static Scan findFrame(ServerLevel w, BlockPos start) {
		Scan best = null;
		for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
			Scan s = scan(w, start, axis);
			if (s.frame() != null) return s;
			if (best == null || s.quality() > best.quality()) best = s;
		}
		return best;
	}

	private static Scan scan(ServerLevel w, BlockPos start, Direction.Axis axis) {
		Direction side = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction[] dirs = {side, side.getOpposite(), Direction.UP, Direction.DOWN};
		Set<BlockPos> interior = new HashSet<>();
		Set<BlockPos> frame = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		interior.add(start);
		queue.add(start);
		while (!queue.isEmpty()) {
			BlockPos cur = queue.poll();
			for (Direction d : dirs) {
				BlockPos n = cur.relative(d);
				if (interior.contains(n) || frame.contains(n)) continue;
				BlockState s = w.getBlockState(n);
				if (isFrame(s)) {
					frame.add(n);
				} else if (isOpening(s)) {
					interior.add(n);
					if (interior.size() > MAX_INTERIOR) {
						return new Scan(null, "The opening is too big or not closed in (max " + MAX_INTERIOR + " empty blocks inside).", 1);
					}
					queue.add(n);
				} else {
					String name = s.getBlock().getName().getString();
					return new Scan(null, "The frame has a gap: found " + name + " at "
							+ n.getX() + " " + n.getY() + " " + n.getZ() + ". Use only Ghost Portal Frame and Hazard Plating.", 2);
				}
			}
		}
		// Corners only touch the opening diagonally, so count them too.
		for (BlockPos ip : interior) {
			for (Direction a : new Direction[]{side, side.getOpposite()}) {
				for (Direction b : new Direction[]{Direction.UP, Direction.DOWN}) {
					BlockPos c = ip.relative(a).relative(b);
					if (!interior.contains(c) && isFrame(w.getBlockState(c))) frame.add(c);
				}
			}
		}
		int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
		for (BlockPos ip : interior) {
			minY = Math.min(minY, ip.getY());
			maxY = Math.max(maxY, ip.getY());
		}
		if (interior.size() < MIN_INTERIOR || maxY - minY < 1) {
			return new Scan(null, "The opening is too small: make it at least 1 wide and 2 tall so a person fits inside.", 3);
		}
		return new Scan(new Frame(axis, interior), null, 4);
	}

	private static boolean isFrame(BlockState s) {
		return s.is(ModBlocks.PORTAL_FRAME) || s.is(ModBlocks.HAZARD_PLATING);
	}

	/** The old iron + black concrete build: point people to the new frame blocks. */
	private static boolean isOldFrame(BlockState s) {
		return s.is(Blocks.IRON_BLOCK) || s.is(Blocks.BLACK_CONCRETE);
	}

	private static boolean isOpening(BlockState s) {
		return s.isAir() || s.getBlock() instanceof ButtonBlock;
	}

	/** Only explain frame problems for buttons that are clearly part of a portal build. */
	private static boolean nearFrameBlocks(ServerLevel w, BlockPos pos) {
		for (Direction d : Direction.values()) {
			if (isFrame(w.getBlockState(pos.relative(d)))) return true;
		}
		return false;
	}

	private static boolean nearOldFrame(ServerLevel w, BlockPos pos) {
		for (Direction d : Direction.values()) {
			if (isOldFrame(w.getBlockState(pos.relative(d)))) return true;
		}
		return false;
	}

	/** Lights the portal if the button sits inside a valid frame. Returns the frame, or null. */
	public static Frame lightPortal(ServerLevel w, BlockPos buttonPos, ServerPlayer explainTo) {
		if (!(w.getBlockState(buttonPos).getBlock() instanceof ButtonBlock)) return null;
		Scan scan = findFrame(w, buttonPos);
		if (scan.frame() == null) {
			if (explainTo != null && !nearFrameBlocks(w, buttonPos) && nearOldFrame(w, buttonPos)) {
				explainTo.displayClientMessage(Component.literal("Ghost Portal: the lab portal is now built from Ghost Portal Frame blocks (8 from iron, redstone and copper) "
						+ "with optional Hazard Plating trim. Make a ring around an opening (the classic lab shape is 4 wide and 5 tall with the corners filled in; 1x2 is the smallest), then press a button inside it.")
						.withStyle(ChatFormatting.YELLOW), false);
				return null;
			}
			if (explainTo != null && scan.problem() != null && nearFrameBlocks(w, buttonPos)) {
				explainTo.displayClientMessage(Component.literal("Ghost Portal: " + scan.problem()).withStyle(ChatFormatting.YELLOW), false);
			}
			return null;
		}
		Frame f = scan.frame();
		BlockState portal = ModBlocks.GHOST_PORTAL.defaultBlockState().setValue(GhostPortalBlock.AXIS, f.axis());
		for (BlockPos ip : f.interior()) w.setBlock(ip, portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);

		Vec3 center = centerOf(f);
		LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(w);
		if (bolt != null) {
			bolt.setVisualOnly(true);
			bolt.moveTo(center);
			w.addFreshEntity(bolt);
		}
		w.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0f, 0.6f);
		w.playSound(null, center.x, center.y, center.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.4f);
		w.sendParticles(GhostPowers.GREEN, center.x, center.y, center.z, 120, 0.8, 1.2, 0.8, 0);
		return f;
	}

	private static void tryActivate(ServerPlayer p, ServerLevel w, BlockPos buttonPos) {
		if (p.isRemoved()) return;
		Frame f = lightPortal(w, buttonPos, p);
		if (f == null) return;
		Vec3 front = frontOf(w, f), center = centerOf(f);
		GhostState st = GhostState.of(w.getServer());

		// Everyone standing in (or right at) the opening when it surges on gets thrown back out. Anyone who isn't
		// half ghost yet becomes one on the way.
		boolean presserInside = false, presserChanged = false;
		for (ServerPlayer q : w.getPlayers(q -> q.isAlive() && q.distanceToSqr(center) < 8 * 8)) {
			boolean inside = false;
			for (BlockPos ip : f.interior()) {
				if (q.blockPosition().distSqr(ip) <= 6.0) {
					inside = true;
					break;
				}
			}
			if (!inside) continue;
			if (q == p) presserInside = true;
			GhostData qd = st.data(q.getUUID());
			if (!qd.powers && qd.cutscene <= 0) {
				if (q == p) presserChanged = true;
				blockTravel(q, Cutscenes.ORIGIN_TICKS + 60);
				q.displayClientMessage(Component.literal("The Ghost Portal surges to life... with you inside it!").withStyle(ChatFormatting.GREEN), false);
				Cutscenes.startOrigin(q, center, front);
			} else if (qd.cutscene <= 0) {
				fling(q, center, front, f.axis());
				q.displayClientMessage(Component.literal("The portal surges to life and blasts you back out!").withStyle(ChatFormatting.GREEN), true);
			}
		}
		GhostData d = st.data(p.getUUID());
		if (presserChanged) return;
		if (!d.powers) {
			p.displayClientMessage(Component.literal("The Ghost Portal is open! (You have to be standing inside it when it turns on to get ghost powers.)").withStyle(ChatFormatting.GREEN), false);
		} else if (!presserInside) {
			p.displayClientMessage(Component.literal("The Ghost Portal is open! Step inside to enter the Ghost Zone.").withStyle(ChatFormatting.GREEN), false);
		}
	}

	/** Throw someone out of the portal (away from it, on whichever side they're on). */
	public static void fling(ServerPlayer q, Vec3 center, Vec3 front, Direction.Axis axis) {
		Vec3 normal = axis == Direction.Axis.X ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
		double side = q.position().subtract(center).dot(normal);
		if (Math.abs(side) < 0.15) side = front.subtract(center).dot(normal);
		Vec3 push = normal.scale(side < 0 ? -1.9 : 1.9).add(0, 0.75, 0);
		blockTravel(q, 60);
		q.setDeltaMovement(push);
		q.hurtMarked = true;
		q.fallDistance = 0;
		ServerLevel w = q.serverLevel();
		w.sendParticles(GhostPowers.GREEN, q.getX(), q.getY() + 1, q.getZ(), 40, 0.4, 0.8, 0.4, 0.2);
		w.playSound(null, q.getX(), q.getY(), q.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.7f, 1.6f);
	}

	/**
	 * Part of a lit portal's frame got broken: the portal shuts off, and the switch pops back in so it can be turned
	 * on again once the frame is fixed. (The way home from the Ghost Zone never shuts.)
	 */
	public static void shutDown(ServerLevel w, BlockPos start) {
		if (w.dimension().equals(GHOST_ZONE)) return;
		BlockState s0 = w.getBlockState(start);
		if (!s0.is(ModBlocks.GHOST_PORTAL)) return;
		Direction.Axis axis = s0.getValue(GhostPortalBlock.AXIS);
		Direction along = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Set<BlockPos> portal = new HashSet<>();
		java.util.ArrayDeque<BlockPos> todo = new java.util.ArrayDeque<>();
		todo.add(start.immutable());
		while (!todo.isEmpty() && portal.size() < MAX_INTERIOR * 2) {
			BlockPos q = todo.poll();
			if (portal.contains(q) || !w.getBlockState(q).is(ModBlocks.GHOST_PORTAL)) continue;
			portal.add(q);
			for (Direction d : new Direction[]{along, along.getOpposite(), Direction.UP, Direction.DOWN}) todo.add(q.relative(d));
		}
		BlockPos low = null;
		for (BlockPos q : portal) {
			w.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			if (low == null || q.getY() < low.getY() || q.getY() == low.getY()
					&& (axis == Direction.Axis.X ? q.getX() < low.getX() : q.getZ() < low.getZ())) low = q;
		}
		if (low == null) return;
		if (w.getBlockState(low.below()).isFaceSturdy(w, low.below(), Direction.UP)) {
			w.setBlock(low, Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACE, AttachFace.FLOOR)
					.setValue(ButtonBlock.FACING, axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST), Block.UPDATE_ALL);
		}
		Vec3 c = Vec3.atCenterOf(low);
		w.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0f, 0.6f);
		w.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, c.x, c.y + 1.5, c.z, 40, 0.8, 1.5, 0.8, 0.02);
		for (ServerPlayer v : w.getPlayers(v -> v.distanceToSqr(c) < 24 * 24)) {
			v.displayClientMessage(Component.literal("The Ghost Portal's frame broke and it shut down! Fix the frame and press the switch to turn it back on.")
					.withStyle(ChatFormatting.YELLOW), false);
		}
	}

	/** Builds a test portal frame with a button and tries to light it. Used by /phantom testportal. */
	public static int testPortal(ServerLevel w, BlockPos base) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int x = base.getX() - 1; x <= base.getX() + 8; x++)
			for (int y = base.getY(); y <= base.getY() + 9; y++)
				for (int z = base.getZ() - 2; z <= base.getZ() + 2; z++) w.setBlock(m.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		Set<BlockPos> interior = buildLabPortal(w, base, Direction.Axis.X, Block.UPDATE_CLIENTS, false);
		BlockPos button = interior.stream().min((a, b) -> a.getY() != b.getY() ? a.getY() - b.getY() : a.getX() - b.getX()).orElseThrow();
		w.setBlock(button, Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACE, AttachFace.FLOOR), Block.UPDATE_CLIENTS);
		Frame f = lightPortal(w, button, null);
		return f == null ? -1 : f.interior().size();
	}

	/** Opening of the lab portal: 4 wide, 5 tall, with the corners clipped off (the classic octagon-ish lab portal). */
	public static final int LAB_W = 4, LAB_H = 5;

	public static boolean labOpening(int i, int j) {
		if (i < 1 || i > LAB_W || j < 1 || j > LAB_H) return false;
		boolean edgeI = i == 1 || i == LAB_W, edgeJ = j == 1 || j == LAB_H;
		return !(edgeI && edgeJ);
	}

	/**
	 * The lab portal: a thick ring of Ghost Portal Frame with chamfered corners and Hazard Plating along the bottom
	 * and top, around a 4 wide, 5 tall opening with clipped corners. {@code base} is the bottom-left corner of the
	 * frame's bounding box. Returns the opening (filled with portal if {@code lit}).
	 */
	public static Set<BlockPos> buildLabPortal(ServerLevel w, BlockPos base, Direction.Axis axis, int flags, boolean lit) {
		Set<BlockPos> interior = new HashSet<>();
		Direction along = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		for (int j = 1; j <= LAB_H; j++)
			for (int i = 1; i <= LAB_W; i++) if (labOpening(i, j)) interior.add(base.relative(along, i).above(j).immutable());
		BlockState frame = ModBlocks.PORTAL_FRAME.defaultBlockState();
		BlockState hazard = ModBlocks.HAZARD_PLATING.defaultBlockState();
		for (BlockPos ip : interior) {
			for (int di = -1; di <= 1; di++) {
				for (int dj = -1; dj <= 1; dj++) {
					BlockPos n = ip.relative(along, di).above(dj);
					if (interior.contains(n) || !w.getBlockState(n).isAir() && isFrame(w.getBlockState(n))) continue;
					int j = n.getY() - base.getY();
					w.setBlock(n, (j == 0 || j == LAB_H + 1) ? hazard : frame, flags);
				}
			}
		}
		BlockState inside = lit ? ModBlocks.GHOST_PORTAL.defaultBlockState().setValue(GhostPortalBlock.AXIS, axis) : Blocks.AIR.defaultBlockState();
		for (BlockPos ip : interior) w.setBlock(ip, inside, flags);
		return interior;
	}

	/** Called after the player respawns: put them in front of the portal and give them their powers. */
	public static void finishGhostRebirth(ServerPlayer p) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (!d.pendingPowers) return;
		if (d.respawnDim != null && d.respawnPos != null) {
			ServerLevel dest = p.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(d.respawnDim)));
			if (dest != null) {
				p.teleportTo(dest, d.respawnPos.getX() + 0.5, d.respawnPos.getY(), d.respawnPos.getZ() + 0.5, p.getYRot(), p.getXRot());
			}
		}
		GhostPowers.grantPowers(p);
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("You're half ghost!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Press V to go ghost").withStyle(ChatFormatting.WHITE)));
		p.displayClientMessage(Component.literal("You came back... different. You have ghost powers!").withStyle(ChatFormatting.GREEN), false);
		p.displayClientMessage(Component.literal("V = go ghost / go human.  R = Ecto Blast.  C / X / Z = new powers you unlock with stat points.  G = lock on.").withStyle(ChatFormatting.GRAY), false);
		p.displayClientMessage(Component.literal("Stay in ghost form to earn stat points (1 every 30 seconds).").withStyle(ChatFormatting.GRAY), false);
		ServerLevel w = p.serverLevel();
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.PLAYERS, 1.0f, 0.6f);
		w.sendParticles(GhostPowers.GREEN, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 1.0, 0.5, 0);
	}

	private static Vec3 centerOf(Frame f) {
		double x = 0, y = 0, z = 0;
		for (BlockPos p : f.interior()) {
			x += p.getX();
			y += p.getY();
			z += p.getZ();
		}
		int n = f.interior().size();
		return new Vec3(x / n + 0.5, y / n + 0.5, z / n + 0.5);
	}

	/** A safe spot 2 blocks in front of the bottom of the portal. */
	private static Vec3 frontOf(ServerLevel w, Frame f) {
		int minY = Integer.MAX_VALUE;
		for (BlockPos p : f.interior()) minY = Math.min(minY, p.getY());
		double sum = 0;
		int count = 0;
		BlockPos any = null;
		for (BlockPos p : f.interior()) {
			if (p.getY() == minY) {
				sum += f.axis() == Direction.Axis.X ? p.getX() : p.getZ();
				count++;
				any = p;
			}
		}
		double along = sum / count + 0.5;
		Direction normal = f.axis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
		for (Direction side : new Direction[]{normal, normal.getOpposite()}) {
			BlockPos spot = any.relative(side, 2);
			if (isStandable(w, spot)) return toVec(f.axis(), along, spot);
		}
		return toVec(f.axis(), along, any.relative(normal, 2));
	}

	private static Vec3 toVec(Direction.Axis axis, double along, BlockPos spot) {
		return axis == Direction.Axis.X
				? new Vec3(along, spot.getY(), spot.getZ() + 0.5)
				: new Vec3(spot.getX() + 0.5, spot.getY(), along);
	}

	private static boolean isStandable(ServerLevel w, BlockPos pos) {
		return w.getBlockState(pos).getCollisionShape(w, pos).isEmpty()
				&& w.getBlockState(pos.above()).getCollisionShape(w, pos.above()).isEmpty();
	}

	// ---------------------------------------------------------------- travel

	public static void requestTravel(ServerPlayer p, BlockPos portalPos) {
		TRAVEL.putIfAbsent(p.getUUID(), portalPos.immutable());
	}

	private static void travel(ServerPlayer p, BlockPos portalPos) {
		MinecraftServer server = p.getServer();
		int now = server.getTickCount();
		Integer last = LAST_TRAVEL.get(p.getUUID());
		if (last != null && now - last < TRAVEL_COOLDOWN) return;
		Integer blocked = NO_TRAVEL_UNTIL.get(p.getUUID());
		if (blocked != null) {
			if (now < blocked) return;
			NO_TRAVEL_UNTIL.remove(p.getUUID());
		}
		if (GhostState.of(server).data(p.getUUID()).cutscene > 0) return;
		ServerLevel from = p.serverLevel();
		BlockState ps = from.getBlockState(portalPos);
		if (!ps.is(ModBlocks.GHOST_PORTAL)) return;
		LAST_TRAVEL.put(p.getUUID(), now);

		GhostState st = GhostState.of(server);
		GhostData d = st.data(p.getUUID());

		if (from.dimension().equals(GHOST_ZONE)) {
			ServerLevel dest = null;
			BlockPos spot = d.portalPos;
			if (d.portalDim != null) {
				dest = server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(d.portalDim)));
			}
			if (dest == null || spot == null) {
				dest = server.overworld();
				spot = dest.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, dest.getSharedSpawnPos());
			}
			p.teleportTo(dest, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, p.getYRot(), p.getXRot());
			GhostPowers.bar(p, "You escaped the Ghost Zone!", ChatFormatting.GREEN);
		} else {
			ServerLevel zone = server.getLevel(GHOST_ZONE);
			if (zone == null) {
				GhostPowers.bar(p, "The Ghost Zone couldn't be found in this world.", ChatFormatting.RED);
				return;
			}
			// Remember where to come back to: 2 blocks out of the portal, on the side you walked in from
			Direction.Axis axis = ps.getValue(GhostPortalBlock.AXIS);
			BlockPos bottom = portalPos;
			while (from.getBlockState(bottom.below()).is(ModBlocks.GHOST_PORTAL)) bottom = bottom.below();
			Direction normal = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
			Vec3 look = p.getViewVector(1f);
			double facing = axis == Direction.Axis.X ? look.z : look.x;
			Direction cameFrom = facing > 0 ? normal.getOpposite() : normal;
			d.portalDim = from.dimension().location().toString();
			d.portalPos = bottom.relative(cameFrom, 2);
			st.setDirty();

			sendToGhostZone(p, zone);
		}
		ServerLevel now2 = p.serverLevel();
		now2.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4f, 1.6f);
	}

	public static void sendToGhostZone(ServerPlayer p, ServerLevel zone) {
		Vec3 arrival = ghostZoneArrival(zone, p.blockPosition());
		p.teleportTo(zone, arrival.x, arrival.y, arrival.z, 180f, 0f);
		LAST_TRAVEL.put(p.getUUID(), p.getServer().getTickCount());
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("The Ghost Zone").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Walk back through the portal to go home").withStyle(ChatFormatting.GRAY)));
	}

	/** Finds the return portal near these coordinates in the Ghost Zone, or builds one on a floating platform. */
	private static Vec3 ghostZoneArrival(ServerLevel zone, BlockPos near) {
		int bx = near.getX();
		int bz = near.getZ();
		int y0 = 100;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int dx = -16; dx <= 16; dx++) {
			for (int dz = -16; dz <= 16; dz++) {
				m.set(bx + dx, y0 + 1, bz + dz);
				if (zone.getBlockState(m).is(ModBlocks.GHOST_PORTAL)
						&& !zone.getBlockState(m.west()).is(ModBlocks.GHOST_PORTAL)) {
					int w2 = 0;
					while (w2 < 6 && zone.getBlockState(m.east(w2)).is(ModBlocks.GHOST_PORTAL)) w2++;
					return new Vec3(m.getX() + w2 / 2.0, y0, m.getZ() + 2.5);
				}
			}
		}

		int x0 = bx - 2;
		int z0 = bz;
		int flags = Block.UPDATE_CLIENTS;
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int x = x0 - 3; x <= x0 + 8; x++) {
			for (int z = z0 - 3; z <= z0 + 5; z++) {
				for (int y = y0; y <= y0 + 8; y++) zone.setBlock(m.set(x, y, z), air, flags);
				zone.setBlock(m.set(x, y0 - 1, z), ModBlocks.ECTO_GRASS.defaultBlockState(), flags);
				zone.setBlock(m.set(x, y0 - 2, z), ModBlocks.ECTO_STONE.defaultBlockState(), flags);
			}
		}
		buildLabPortal(zone, new BlockPos(x0 - 1, y0, z0), Direction.Axis.X, flags, true);
		return new Vec3(x0 + 2.0, y0, z0 + 2.5);
	}
}
