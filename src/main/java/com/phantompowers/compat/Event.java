package com.phantompowers.compat;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A list of listeners, called by {@link ForgeBridge} / {@link ClientBridge} from the matching Forge events. */
public final class Event<T> {
	final List<T> listeners = new CopyOnWriteArrayList<>();

	public void register(T listener) {
		listeners.add(listener);
	}

	public List<T> listeners() {
		return listeners;
	}
}
