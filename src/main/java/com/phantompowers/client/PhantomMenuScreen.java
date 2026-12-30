package com.phantompowers.client;

import com.phantompowers.client.GhostlyUi.GhostButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The Phantom Menu: story mode, party, power slots and ghost skills, all in one ghostly place. */
public class PhantomMenuScreen extends Screen {
	private int left, top, w = 220, h = 222;

	public PhantomMenuScreen() {
		super(Component.literal("Phantom Menu"));
	}

	@Override
	protected void init() {
		left = (width - w) / 2;
		top = (height - h) / 2;
		int bx = left + 30, bw = w - 60, y = top + 40;
		addRenderableWidget(new GhostlyUi.GhostButton(bx, y, bw, 20, Component.literal("Story Mode"), b -> minecraft.setScreen(new StoryScreen()), GhostlyUi.GREEN));
		addRenderableWidget(new GhostlyUi.GhostButton(bx, y + 26, bw, 20, Component.literal("Party"), b -> minecraft.setScreen(new PartyScreen(this)), GhostlyUi.CYAN));
		addRenderableWidget(new GhostlyUi.GhostButton(bx, y + 52, bw, 20, Component.literal("Power Slots"), b -> minecraft.setScreen(new SlotsScreen(this)), GhostlyUi.GREEN));
		var skills = addRenderableWidget(new GhostlyUi.GhostButton(bx, y + 78, bw, 20, Component.literal("Ghost Skills"), b -> minecraft.setScreen(new GhostSkillsScreen(this)), GhostlyUi.GREEN));
		skills.active = ClientGhost.powers;
		addRenderableWidget(new GhostlyUi.GhostButton(bx, y + 104, bw, 20, Component.literal("Movies & Specials"), b -> minecraft.setScreen(new SpecialsScreen(this)), GhostlyUi.CYAN));
		addRenderableWidget(new GhostlyUi.GhostButton(bx, y + 138, bw, 20, Component.literal("Close"), b -> onClose(), 0x8899AA));
	}

		public void renderBackground(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx);
		GhostlyUi.panel(ctx, left, top, w, h, GhostlyUi.GREEN);
		GhostlyUi.title(ctx, font, "PHANTOM MENU", left + w / 2, top + 12, GhostlyUi.GREEN);
		String story = StoryHud.path() == 0 ? "Story: not started" : "Story: " + com.phantompowers.Story.PATHS[StoryHud.path()];
		ctx.drawCenteredString(font, story, left + w / 2, top + h - 30, 0xFFA8C8B8);
		String party = ClientParty.members.size() > 1 ? "Party: " + ClientParty.members.size() + " players" : "Party: just you";
		ctx.drawCenteredString(font, party, left + w / 2, top + h - 18, 0xFFA8C8B8);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
		this.renderBackground(ctx, mouseX, mouseY, delta);
		super.render(ctx, mouseX, mouseY, delta);
	}
}
