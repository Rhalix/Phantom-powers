package com.phantompowers;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side list of portal openings that should show a big swirling vortex. Portal blocks report themselves
 * from their display ticks (which only run on the client); the renderer draws one vortex per opening.
 */
public final class PortalSwirls {
	public static final class Swirl {
		public Vec3 center, along, normal;
		public double halfW, halfH;
		public long seen, born;
		public boolean small;
	}

	public static final Map<Long, Swirl> ACTIVE = new ConcurrentHashMap<>();

	private PortalSwirls() {}

	public static void report(Vec3 center, Vec3 along, double halfW, double halfH, boolean small, long time) {
		long key = BlockPos.containing(center.scale(2)).asLong();
		Swirl s = ACTIVE.get(key);
		if (s == null) {
			s = new Swirl();
			s.born = time;
			ACTIVE.put(key, s);
		}
		s.center = center;
		s.along = along;
		s.normal = new Vec3(-along.z, 0, along.x);
		// clipped-corner openings measure differently from each block: keep the widest recent reading
		boolean sameTick = s.halfW > 0 && time - s.seen < 60;
		s.halfW = sameTick ? Math.max(s.halfW, halfW) : halfW;
		s.halfH = sameTick ? Math.max(s.halfH, halfH) : halfH;
		s.small = small;
		s.seen = time;
	}

	/** Measure a Ghost Portal opening from one of its blocks and report it. */
	public static void reportGhostPortal(Level world, BlockPos pos, BlockState state, boolean xAxis) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int dx = xAxis ? 1 : 0, dz = xAxis ? 0 : 1;
		int lo = 0, hi = 0, down = 0, up = 0;
		while (lo < 24 && world.getBlockState(m.set(pos.getX() - dx * (lo + 1), pos.getY(), pos.getZ() - dz * (lo + 1))).is(state.getBlock())) lo++;
		while (hi < 24 && world.getBlockState(m.set(pos.getX() + dx * (hi + 1), pos.getY(), pos.getZ() + dz * (hi + 1))).is(state.getBlock())) hi++;
		while (down < 24 && world.getBlockState(m.set(pos.getX(), pos.getY() - down - 1, pos.getZ())).is(state.getBlock())) down++;
		while (up < 24 && world.getBlockState(m.set(pos.getX(), pos.getY() + up + 1, pos.getZ())).is(state.getBlock())) up++;
		double minA = -lo, maxA = hi + 1, minY = -down, maxY = up + 1;
		Vec3 along = new Vec3(dx, 0, dz);
		Vec3 corner = new Vec3(pos.getX() + (xAxis ? 0 : 0.5), pos.getY(), pos.getZ() + (xAxis ? 0.5 : 0));
		Vec3 center = corner.add(along.scale((minA + maxA) / 2)).add(0, (minY + maxY) / 2, 0);
		report(center, along, (maxA - minA) / 2, (maxY - minY) / 2, false, world.getGameTime());
	}
}
