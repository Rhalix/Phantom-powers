package com.phantompowers.compat;

public final class WorldRenderEvents {
	private WorldRenderEvents() {}

	public static final Event<Start> START = new Event<>();
	public static final Event<AfterEntities> AFTER_ENTITIES = new Event<>();
	public static final Event<Last> LAST = new Event<>();

	public interface Start {
		void onStart(WorldRenderContext context);
	}

	public interface AfterEntities {
		void afterEntities(WorldRenderContext context);
	}

	public interface Last {
		void onLast(WorldRenderContext context);
	}
}
