package com.phantompowers.world;

import com.phantompowers.ModBlocks;
import com.phantompowers.PhantomMod;
import com.phantompowers.PortalLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Every door in the Ghost Zone opens into its own room. */
public final class GhostRooms {
	public static final ResourceKey<Level> ROOMS = ResourceKey.create(Registries.DIMENSION, PhantomMod.id("ghost_rooms"));
	public static final int SPACING = 64;
	public static final int BASE_Y = 64;
	private static final Map<UUID, Integer> LAST_USE = new HashMap<>();

	private GhostRooms() {}

	public static boolean isDoorWorld(Level w) {
		ResourceKey<Level> k = w.dimension();
		return k.equals(PortalLogic.GHOST_ZONE) || k.equals(ROOMS);
	}

	public static BlockPos origin(int index) {
		return new BlockPos(index * SPACING, BASE_Y, 0);
	}

	public static void queueUse(ServerPlayer p, ServerLevel w, BlockPos pos, BlockState state) {
		BlockPos lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos.immutable();
		PortalLogic.later(() -> useDoor(p, w, lower));
	}

	private static void useDoor(ServerPlayer p, ServerLevel w, BlockPos lower) {
		if (p.isRemoved() || !p.isAlive() || p.level() != w) return;
		MinecraftServer server = p.getServer();
		int now = server.getTickCount();
		Integer last = LAST_USE.get(p.getUUID());
		if (last != null && now - last < 20) return;
		LAST_USE.put(p.getUUID(), now);

		ServerLevel rooms = server.getLevel(ROOMS);
		if (rooms == null) {
			p.displayClientMessage(Component.literal("The door won't budge... (rooms dimension missing)").withStyle(ChatFormatting.RED), true);
			return;
		}
		RoomState rs = RoomState.of(server);

		if (w.dimension().equals(ROOMS)) {
			leave(p, rs, lower);
			return;
		}

		RoomState.Room room = rs.roomFor(w.dimension().location() + "|" + lower.asLong());
		room.returnDim = w.dimension().location().toString();
		room.returnPos = p.blockPosition();
		if (!room.built) {
			RoomBuilder.Result r = RoomBuilder.build(rooms, room.index, origin(room.index));
			room.built = true;
			room.name = r.name();
			room.ex = r.entry().x;
			room.ey = r.entry().y;
			room.ez = r.entry().z;
			room.yaw = r.yaw();
		}
		rs.setDirty();
		p.teleportTo(rooms, room.ex, room.ey, room.ez, room.yaw, 0f);
		rooms.playSound(null, room.ex, room.ey, room.ez, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.0f, 0.6f);
		rooms.playSound(null, room.ex, room.ey, room.ez, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.AMBIENT, 1.0f, 0.5f);
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(room.name).withStyle(ChatFormatting.GREEN)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Use the door behind you to leave").withStyle(ChatFormatting.GRAY)));
	}

	private static void leave(ServerPlayer p, RoomState rs, BlockPos door) {
		int index = Math.floorDiv(door.getX() + SPACING / 2, SPACING);
		RoomState.Room room = rs.byIndex(index);
		MinecraftServer server = p.getServer();
		ServerLevel dest = null;
		if (room != null && room.returnDim != null) {
			dest = server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(room.returnDim)));
		}
		if (dest == null || room.returnPos == null) {
			ServerLevel zone = server.getLevel(PortalLogic.GHOST_ZONE);
			if (zone != null) PortalLogic.sendToGhostZone(p, zone);
			return;
		}
		BlockPos back = room.returnPos;
		ensurePlatform(dest, back);
		p.teleportTo(dest, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, p.getYRot() + 180f, 0f);
		dest.playSound(null, back.getX(), back.getY(), back.getZ(), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.0f, 0.6f);
	}

	/** Make sure there's something to stand on when you come back out (doors float over the void). */
	private static void ensurePlatform(ServerLevel w, BlockPos feet) {
		if (!w.getBlockState(feet.below()).getCollisionShape(w, feet.below()).isEmpty()) return;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos b = feet.offset(dx, -1, dz);
				if (w.getBlockState(b).isAir()) w.setBlockAndUpdate(b, ModBlocks.ECTO_STONE.defaultBlockState());
			}
		}
	}

	/** Builds one room of every theme far away, for testing. Returns how many were built. */
	public static int testBuildAll(ServerLevel rooms) {
		int built = 0;
		for (int i = 0; i < RoomBuilder.THEME_COUNT; i++) {
			RoomBuilder.Result r = RoomBuilder.build(rooms, 100000 + i, origin(100000 + i));
			if (r != null) built++;
		}
		return built;
	}
}
