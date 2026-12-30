package com.phantompowers.client;

import com.phantompowers.network.ClonePayload;
import com.phantompowers.compat.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Cloning Pod: pick a female or male clone of yourself. */
public class CloneChoiceScreen extends Screen {
	private final BlockPos pos;
	private int left, top;
	private static final int W = 240, H = 130;
	private int ticks;

	public CloneChoiceScreen(BlockPos pos) {
		super(Component.literal("Cloning Pod"));
		this.pos = pos;
	}

	@Override
	protected void init() {
		left = (width - W) / 2;
		top = (height - H) / 2;
		addRenderableWidget(Button.builder(Component.literal("Female clone"), b -> pick(true)).bounds(left + 14, top + 62, 100, 24).build());
		addRenderableWidget(Button.builder(Component.literal("Male clone"), b -> pick(false)).bounds(left + W - 114, top + 62, 100, 24).build());
		addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose()).bounds(left + W / 2 - 40, top + H - 30, 80, 20).build());
	}

	private void pick(boolean female) {
		ClientPlayNetworking.send(new ClonePayload(pos, female));
		onClose();
	}

	@Override
	public void tick() {
		ticks++;
	}

		public void renderBackground(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx);
		for (int i = 4; i >= 1; i--) ctx.fill(left - i, top - i, left + W + i, top + H + i, (0x10 * (5 - i)) << 24 | 0x33FF77);
		ctx.fillGradient(left, top, left + W, top + H, 0xF00A1A12, 0xF0050A08);
		ctx.fill(left, top, left + W, top + 2, 0xFF33FF77);
		// bubbling fluid bar along the bottom
		float t = ticks + delta;
		for (int x = left + 4; x < left + W - 4; x += 3) {
			int h = 3 + (int) (2 * Mth.sin(t * 0.2f + x * 0.3f));
			ctx.fill(x, top + H - 4 - h, x + 2, top + H - 4, 0x6033FF77);
		}
	}

	@Override
	public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
		this.renderBackground(ctx, mouseX, mouseY, delta);
		super.render(ctx, mouseX, mouseY, delta);
		ctx.drawCenteredString(font, "CLONING POD", left + W / 2, top + 10, 0xFF66FF99);
		ctx.drawCenteredString(font, "Grow a clone from this DNA.", left + W / 2, top + 28, 0xFFDDEEE4);
		ctx.drawCenteredString(font, "Which version do you want?", left + W / 2, top + 40, 0xFFB8C8BE);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
