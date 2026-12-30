package com.phantompowers.client;

import com.phantompowers.network.StoryPayload;
import java.util.List;
import com.phantompowers.compat.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The story objective tracker in the top-left corner. */
public final class StoryHud {
	private static StoryPayload current;
	private static int changedAt, ticks;

	private StoryHud() {}

	public static void update(StoryPayload p) {
		if (current == null || !current.objective().equals(p.objective())) changedAt = ticks;
		current = p;
		if (p.openPicker()) Minecraft.getInstance().setScreen(new StoryScreen());
	}

	public static int path() {
		return current == null ? 0 : current.path();
	}

	public static String title() {
		return current == null ? "" : current.title();
	}

	public static String objective() {
		return current == null ? "" : current.objective();
	}

	public static boolean hasTarget() {
		return current != null && current.hasTarget();
	}

	public static net.minecraft.world.phys.Vec3 target() {
		return current == null ? net.minecraft.world.phys.Vec3.ZERO : new net.minecraft.world.phys.Vec3(current.tx(), current.ty(), current.tz());
	}

	public static String targetDim() {
		return current == null ? "" : current.targetDim();
	}

	/** The colour of your story path (green, pink or blue). */
	public static int color() {
		return current == null ? 0xFF55FF99 : current.path() == 2 ? 0xFFFF4FC8 : current.path() == 3 ? 0xFF5AE1FF : 0xFF55FF99;
	}

	public static void clear() {
		current = null;
	}

	public static void tick() {
		ticks++;
	}

	public static void render(GuiGraphics ctx, DeltaTracker counter) {
		Minecraft mc = Minecraft.getInstance();
		if (current == null || current.path() == 0 || mc.options.hideGui || mc.screen != null || ClientGhost.cutscene > 0) return;
		if (mc.options.renderDebug) return;
		int col = current.path() == 2 ? 0xFFFF4FC8 : current.path() == 3 ? 0xFF5AE1FF : 0xFF55FF99;
		int w = 170, x = 4, y = 4;
		List<FormattedCharSequence> obj = mc.font.split(Component.literal(current.objective()), w - 10);
		List<FormattedCharSequence> title = mc.font.split(Component.literal(current.title()), w - 10);
		int h = 8 + title.size() * 10 + obj.size() * 10 + 10;
		ctx.fill(x, y, x + w, y + h, 0x99050A08);
		ctx.fill(x, y, x + 2, y + h, col);
		int ty = y + 4;
		for (FormattedCharSequence t : title) {
			ctx.drawString(mc.font, t, x + 6, ty, col);
			ty += 10;
		}
		boolean fresh = ticks - changedAt < 60 && (ticks / 5) % 2 == 0;
		for (FormattedCharSequence t : obj) {
			ctx.drawString(mc.font, t, x + 6, ty, fresh ? 0xFFFFFF80 : 0xFFE0E8E4);
			ty += 10;
		}
		// progress pips
		for (int i = 0; i < current.steps(); i++) {
			int px = x + 6 + i * 9;
			ctx.fill(px, ty + 2, px + 7, ty + 5, i < current.step() ? col : 0x55FFFFFF);
		}
	}
}
