package com.phantompowers.compat;

import java.util.function.BiConsumer;
import java.util.function.Function;

/** Stand-in for 1.20.5+'s StreamCodec: how to write and read one packet. */
public interface StreamCodec<B, V> {
	void encode(B buf, V value);

	V decode(B buf);

	static <B, V> StreamCodec<B, V> ofMember(BiConsumer<V, B> writer, Function<B, V> reader) {
		return new StreamCodec<>() {
			@Override
			public void encode(B buf, V value) {
				writer.accept(value, buf);
			}

			@Override
			public V decode(B buf) {
				return reader.apply(buf);
			}
		};
	}

	static <B, V> StreamCodec<B, V> of(BiConsumer<B, V> writer, Function<B, V> reader) {
		return new StreamCodec<>() {
			@Override
			public void encode(B buf, V value) {
				writer.accept(buf, value);
			}

			@Override
			public V decode(B buf) {
				return reader.apply(buf);
			}
		};
	}
}
