package com.phantompowers.compat;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * All of the mod's packets travel through one Forge channel. Each packet type gets a number when it's registered
 * (the same order on both sides), and the receivers registered for it are called on the main thread.
 */
public final class Net {
	private Net() {}

	static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("phantom", "main"),
			() -> VERSION, VERSION::equals, VERSION::equals);

	static final List<Entry<?>> BY_INDEX = new ArrayList<>();
	static final Map<ResourceLocation, Entry<?>> BY_ID = new HashMap<>();

	static final class Entry<T extends CustomPacketPayload> {
		final int index;
		final CustomPacketPayload.Type<T> type;
		final StreamCodec<? super FriendlyByteBuf, T> codec;
		BiConsumer<T, NetworkEvent.Context> serverReceiver, clientReceiver;

		Entry(int index, CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec) {
			this.index = index;
			this.type = type;
			this.codec = codec;
		}
	}

	/** The wire message: which payload, then the payload itself. */
	public record Message(CustomPacketPayload payload) {}

	private static boolean registered;

	static void init() {
		if (registered) return;
		registered = true;
		CHANNEL.messageBuilder(Message.class, 0)
				.encoder(Net::encode)
				.decoder(Net::decode)
				.consumerMainThread(Net::handle)
				.add();
	}

	@SuppressWarnings("unchecked")
	private static void encode(Message m, FriendlyByteBuf buf) {
		Entry<CustomPacketPayload> e = (Entry<CustomPacketPayload>) BY_ID.get(m.payload().type().id());
		buf.writeVarInt(e.index);
		e.codec.encode(buf, m.payload());
	}

	private static Message decode(FriendlyByteBuf buf) {
		Entry<?> e = BY_INDEX.get(buf.readVarInt());
		return new Message(e.codec.decode(buf));
	}

	@SuppressWarnings("unchecked")
	private static void handle(Message m, Supplier<NetworkEvent.Context> ctx) {
		NetworkEvent.Context c = ctx.get();
		Entry<CustomPacketPayload> e = (Entry<CustomPacketPayload>) BY_ID.get(m.payload().type().id());
		if (e == null) return;
		BiConsumer<CustomPacketPayload, NetworkEvent.Context> r = c.getDirection() == NetworkDirection.PLAY_TO_SERVER ? e.serverReceiver : e.clientReceiver;
		if (r != null) r.accept(m.payload(), c);
		c.setPacketHandled(true);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static <T extends CustomPacketPayload> Entry<T> register(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec) {
		init();
		Entry<T> e = (Entry<T>) BY_ID.get(type.id());
		if (e != null) return e;
		e = new Entry<>(BY_INDEX.size(), type, codec);
		BY_INDEX.add(e);
		BY_ID.put(type.id(), e);
		return e;
	}

	@SuppressWarnings("unchecked")
	static <T extends CustomPacketPayload> Entry<T> entry(CustomPacketPayload.Type<T> type) {
		Entry<T> e = (Entry<T>) BY_ID.get(type.id());
		if (e == null) throw new IllegalStateException("Packet type not registered: " + type.id());
		return e;
	}
}
