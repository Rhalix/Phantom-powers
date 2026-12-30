package com.phantompowers;

import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.RoomGhostEntity;
import com.phantompowers.entity.TownspersonEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

/**
 * /npcs: lines up one of every person model in the mod (the story characters, their dance outfits and the everyday
 * townsfolk) in front of you, each with a name tag, so you can see them all side by side. /npcs clear puts them away.
 */
public final class NpcShowcase {
	public static final String TAG = "phantom_showcase";

	private NpcShowcase() {}

	private record Look(int variant, boolean formal, String name) {}

	private static List<Look> looks() {
		List<Look> l = new ArrayList<>();
		l.add(new Look(TownspersonEntity.LENA, false, "Sam"));
		l.add(new Look(TownspersonEntity.LENA, true, "Sam (dance outfit)"));
		l.add(new Look(TownspersonEntity.TIFFANY, false, "Paulina"));
		l.add(new Look(TownspersonEntity.TIFFANY, true, "Paulina (dance outfit)"));
		l.add(new Look(TownspersonEntity.LEON, false, "Tucker"));
		l.add(new Look(TownspersonEntity.PEMBERTON, false, "Mr. Lancer"));
		l.add(new Look(TownspersonEntity.PAIGE, false, "Princess Dorathea"));
		l.add(new Look(TownspersonEntity.OWEN, false, "Dad"));
		l.add(new Look(TownspersonEntity.MARCUS, false, "Marcus"));
		l.add(new Look(TownspersonEntity.JASMINE, false, "Jasmine"));
		for (int i = 0; i < TownspersonEntity.CITIZENS; i++)
			l.add(new Look(TownspersonEntity.CITIZEN + i, false, "Townsperson " + (i + 1)));
		return l;
	}

	private static String ownTag(ServerPlayer p) {
		return TAG + "_" + p.getStringUUID();
	}

	/** Put away this player's line-up. Returns how many were removed. */
	public static int clear(ServerPlayer p) {
		int n = 0;
		for (ServerLevel w : p.getServer().getAllLevels())
			for (Entity e : w.getEntities(EntityTypeTest.forClass(TownspersonEntity.class), v -> v.getTags().contains(ownTag(p)))) {
				e.discard();
				n++;
			}
		return n;
	}

	public static int show(ServerPlayer p) {
		clear(p);
		ServerLevel w = p.serverLevel();
		List<Look> looks = looks();
		// two rows across in front of you, facing you
		Vec3 fwd = Vec3.directionFromRotation(0, p.getYRot()).normalize();
		Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
		int perRow = (looks.size() + 1) / 2;
		float faceYaw = p.getYRot() + 180f;
		int made = 0;
		for (int i = 0; i < looks.size(); i++) {
			Look look = looks.get(i);
			int row = i / perRow, col = i % perRow;
			Vec3 at = p.position().add(fwd.scale(5 + row * 3)).add(side.scale((col - (perRow - 1) / 2.0) * 1.8));
			BlockPos spot = standingSpot(w, BlockPos.containing(at));
			TownspersonEntity v = ModEntities.TOWNSPERSON.create(w);
			if (v == null) continue;
			v.setVariant(look.variant());
			v.setFormalOutfit(look.formal());
			v.moveTo(at.x, spot.getY(), at.z, faceYaw, 0f);
			v.setYHeadRot(faceYaw);
			v.setYBodyRot(faceYaw);
			v.setCustomName(Component.literal(look.name()).withStyle(look.formal() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.WHITE));
			v.setCustomNameVisible(true);
			v.setNoAi(true);
			v.setInvulnerable(true);
			v.setPersistenceRequired();
			v.addTag(TAG);
			v.addTag(ownTag(p));
			if (w.addFreshEntity(v)) made++;
		}
		final int count = made;
		p.displayClientMessage(Component.literal("Showing all " + count + " people models. ").withStyle(ChatFormatting.GREEN)
				.append(Component.literal("/npcs clear").withStyle(ChatFormatting.YELLOW)).append(Component.literal(" puts them away.").withStyle(ChatFormatting.GREEN)), false);
		return count;
	}

	/** The nearest place to stand (two blocks of room over solid ground), looking a few blocks up and down. */
	private static BlockPos standingSpot(ServerLevel w, BlockPos base) {
		for (int r = 0; r <= 6; r++)
			for (int dy : new int[]{r, -r}) {
				BlockPos q = base.above(dy);
				if (w.getBlockState(q).getCollisionShape(w, q).isEmpty() && w.getBlockState(q.above()).getCollisionShape(w, q.above()).isEmpty()
						&& w.getBlockState(q).getFluidState().isEmpty() && !w.getBlockState(q.below()).getCollisionShape(w, q.below()).isEmpty())
					return q;
			}
		return base;
	}
	// ------------------------------------------------------------------ /ghosts

	private static String ghostTag(ServerPlayer p) {
		return TAG + "_ghosts_" + p.getStringUUID();
	}

	private static List<net.minecraft.world.entity.EntityType<? extends com.phantompowers.entity.AbstractGhostEntity>> ghostTypes() {
		return List.of(ModEntities.HOSTILE_GHOST, ModEntities.FRIENDLY_GHOST, ModEntities.GHOUL, ModEntities.SPECTER_KNIGHT,
				ModEntities.LOST_SOUL, ModEntities.GHOST_YETI, ModEntities.SHADE, ModEntities.GHOST_JAILER, ModEntities.CRATE_KING,
				ModEntities.VOLTAGE, ModEntities.WISHKEEPER, ModEntities.REV, ModEntities.ROXY, ModEntities.CHEF_GHOULASH,
				ModEntities.COLLECTOR, ModEntities.DOLORA, ModEntities.RAGE_WYVERN);
	}

	/** Put away this player's ghost line-up. */
	public static int clearGhosts(ServerPlayer p) {
		int n = 0;
		String tag = ghostTag(p);
		for (ServerLevel w : p.getServer().getAllLevels())
			for (Entity e : w.getEntities(EntityTypeTest.forClass(com.phantompowers.entity.AbstractGhostEntity.class), v -> v.getTags().contains(tag))) {
				e.discard();
				n++;
			}
		return n;
	}

	/** One of every ghost (and every room ghost) in rows in front of you, frozen in place with name tags. */
	public static int showGhosts(ServerPlayer p) {
		clearGhosts(p);
		ServerLevel w = p.serverLevel();
		List<com.phantompowers.entity.AbstractGhostEntity> ghosts = new ArrayList<>();
		for (var type : ghostTypes()) {
			var g = type.create(w);
			if (g != null) ghosts.add(g);
		}
		for (int i = 0; i < com.phantompowers.entity.RoomGhostEntity.NAMES.length; i++) {
			var g = ModEntities.ROOM_GHOST.create(w);
			if (g == null) continue;
			g.setVariant(i);
			g.setCustomName(Component.literal(com.phantompowers.entity.RoomGhostEntity.NAMES[i]).withStyle(ChatFormatting.AQUA));
			ghosts.add(g);
		}
		Vec3 fwd = Vec3.directionFromRotation(0, p.getYRot()).normalize();
		Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
		float faceYaw = p.getYRot() + 180f;
		double rowWidth = 26, across = 0, depth = 0, rowStart = 5;
		List<Object[]> row = new ArrayList<>();
		List<Object[]> placed = new ArrayList<>();
		// lay them out in rows, giving the big ones (the dragon, Lunch Lady's meat monster) more room
		for (var g : ghosts) {
			double wdt = Math.max(1.2, g.getBbWidth()) + 1.2;
			if (across + wdt > rowWidth && !row.isEmpty()) {
				placed.addAll(centre(row, across, rowStart + depth / 2));
				rowStart += depth + 1.5;
				row.clear();
				across = 0;
				depth = 0;
			}
			row.add(new Object[]{g, across + wdt / 2});
			across += wdt;
			depth = Math.max(depth, wdt);
		}
		if (!row.isEmpty()) placed.addAll(centre(row, across, rowStart + depth / 2));
		int made = 0;
		for (Object[] o : placed) {
			var g = (com.phantompowers.entity.AbstractGhostEntity) o[0];
			double sideOff = (double) o[1], fwdOff = (double) o[2];
			Vec3 at = p.position().add(fwd.scale(fwdOff)).add(side.scale(sideOff));
			BlockPos spot = standingSpot(w, BlockPos.containing(at));
			g.moveTo(at.x, spot.getY(), at.z, faceYaw, 0f);
			g.setYHeadRot(faceYaw);
			g.setYBodyRot(faceYaw);
			if (!g.hasCustomName()) g.setCustomName(g.getType().getDescription().copy().withStyle(ChatFormatting.GREEN));
			g.setCustomNameVisible(true);
			g.setNoAi(true);
			g.setInvulnerable(true);
			g.setPersistenceRequired();
			g.setSilent(true);
			g.addTag(TAG);
			g.addTag(ghostTag(p));
			if (w.addFreshEntity(g)) made++;
		}
		final int count = made;
		p.displayClientMessage(Component.literal("Showing all " + count + " ghost models. ").withStyle(ChatFormatting.GREEN)
				.append(Component.literal("/ghosts clear").withStyle(ChatFormatting.YELLOW)).append(Component.literal(" puts them away.").withStyle(ChatFormatting.GREEN)), false);
		return count;
	}

	/** Centre a row across your view: returns {ghost, sideways offset, forward offset}. */
	private static List<Object[]> centre(List<Object[]> row, double width, double forward) {
		List<Object[]> out = new ArrayList<>();
		for (Object[] o : row) out.add(new Object[]{o[0], (double) o[1] - width / 2, forward});
		return out;
	}
}
