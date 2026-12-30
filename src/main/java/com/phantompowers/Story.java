package com.phantompowers;

import java.util.List;
import java.util.UUID;
import com.phantompowers.entity.AbstractGhostEntity;
import com.phantompowers.entity.ChefGhoulashEntity;
import com.phantompowers.entity.CollectorEntity;
import com.phantompowers.entity.CrateKingEntity;
import com.phantompowers.entity.HostileGhostEntity;
import com.phantompowers.entity.RageWyvernEntity;
import com.phantompowers.network.StoryPayload;
import com.phantompowers.world.AmityPark;
import com.phantompowers.world.AmityPark500;
import com.phantompowers.compat.ServerPlayNetworking;
import com.phantompowers.entity.TownspersonEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Story mode. Pick a path (half-ghost, evil half-ghost or ghost hunter) and play its missions in Amity Park.
 * Each mission is a list of objectives; each objective has a goal (go somewhere, use a power, beat a boss...)
 * that's checked twice a second. The path is yours alone: only your own path's objectives move your story on.
 * Restart the story (/story restart) to pick a different path.
 */
public final class Story {
	public static final int NONE = 0, HERO = 1, EVIL = 2, HUNTER = 3;
	public static final String[] PATHS = {"", "Half-Ghost", "Evil Half-Ghost", "Ghost Hunter"};
	/**
	 * storyMission is 1..MISSIONS while playing; 98 + n means "finished mission n and it was the last one at the time".
	 * When new missions are added, those players move straight on to the next one.
	 */
	private static final int MISSIONS = Episodes.LAST, LEGACY_DONE = 99, DONE = 98 + MISSIONS;
	/** Objective lists got longer in version 2: anyone part-way through a mission from before starts its objectives again. */
	private static final int VERSION = 4;

	// objective goals
	private static final String LAB_DOOR = "lab_door", LAB_FLOOR = "lab_floor", CONSOLES = "consoles", SCAN = "scan", POWERS = "powers",
			TRANSFORMED = "transformed", INTANGIBLE = "intangible", INVISIBLE = "invisible", FLY = "fly", KILL3 = "kill3", HUMAN = "human",
			PROTO = "proto", ACNE_GONE = "acne_gone", DARK = "dark", SUIT_ITEM = "suit_item", SUIT_ON = "suit_on", THERMOS = "thermos",
			TRAP_ANY = "trap_any", SCHOOL = "school", FRIEND = "friend", CAFETERIA = "cafeteria", CHEF1 = "chef1", CHEF_DAZED = "chef_dazed",
			CHEF_TRAPPED = "chef_trapped", AMULET = "amulet", TALK_PAIGE = "talk_paige", SNEAK_PAIGE = "sneak_paige", OVERSHADOW = "overshadow",
			TUNIC = "tunic", FOUNTAIN = "fountain", DANCE = "dance", WYVERN_DAZED = "wyvern_dazed", AMULET_PULLED = "amulet_pulled",
			CHECK_PAIGE = "check_paige", BOX = "box", ESCAPE = "escape", NAP = "nap", LIBRARY = "library", FOX = "fox",
			COLLECTOR_DAZED = "collector_dazed", COLLECTOR_TRAPPED = "collector_trapped", TEACHER = "teacher", JUMPSUIT = "jumpsuit", TROUBLE = "trouble", DAD = "dad",
			LANCER = "lancer", TUCKER = "tucker", ASK_SAM = "ask_sam", BATHROOM = "bathroom";
	private static final int SCAN_CHECKS = 20, DANCE_CHECKS = 40, NAP_CHECKS = 20, STUDY_CHECKS = 20, LANCER_CHECKS = 8, BATH_CHECKS = 26;   // checks happen twice a second

	private Story() {}

	private record Step(String goal, String text) {}

	private static Step s(String goal, String text) {
		return new Step(goal, text);
	}

	public static String missionTitle(int path, int mission) {
		if (path == NONE) return "";
		Episodes.Ep ep = Episodes.get(mission);
		if (Episodes.special(mission)) return "Special: " + ep.title();
		if (mission >= LEGACY_DONE) return "Mission complete!";
		if (ep != null) return "Mission " + mission + ": " + ep.title() + (path == EVIL ? " (Dark Side)" : "");
		if (mission == 2) return path == EVIL ? "Mission 2: Lunch Rush (Dark Side)" : "Mission 2: Lunch Rush";
		if (mission == 3) return path == EVIL ? "Mission 3: Dance Disaster (Dark Side)" : "Mission 3: Dance Disaster";
		if (mission == 4) return path == EVIL ? "Mission 4: Rare Catch (Dark Side)" : "Mission 4: Rare Catch";
		return switch (path) {
			case HUNTER -> "Mission 1: Ghost Must Die";
			case EVIL -> "Mission 1: My Molecules Got All Rearranged (Dark Side)";
			default -> "Mission 1: My Molecules Got All Rearranged";
		};
	}

	/** The objectives of a mission for each path. */
	private static Step[] steps(int path, int mission) {
		Episodes.Ep ep = Episodes.get(mission);
		if (ep != null) {
			Step[] out = new Step[ep.steps().length];
			for (int i = 0; i < out.length; i++) out[i] = new Step(ep.steps()[i].kind(), epText(path, ep.steps()[i]));
			return out;
		}
		if (mission == 1) return switch (path) {
			case HERO -> new Step[]{
					s(LAB_DOOR, "Head to the Ghost Lab house in Amity Park"),
					s(LAB_FLOOR, "Your parents' Ghost Portal is in the basement. Go down the stairs to the lab"),
					s(CONSOLES, "Read your parents' notes on the lab consoles (stand at the consoles)"),
					s(JUMPSUIT, "Safety first! Put on the lab jumpsuit, pants and boots (they're by the consoles, and in the gear locker)"),
					s(POWERS, "The portal doesn't work... Step inside the Ghost Portal and press the switch"),
					s(TRANSFORMED, "Something's different about you. Go ghost! (press V)"),
					s(INTANGIBLE, "Your molecules got rearranged! Try going intangible and pass through a wall"),
					s(INVISIBLE, "Now try turning invisible"),
					s(FLY, "Fly! (double-tap jump in ghost form)"),
					s(KILL3, "Ghosts came through the portal! Blast them back"),
					s(HUMAN, "Change back to human before anyone sees you (press V)")};
			case EVIL -> new Step[]{
					s(LAB_DOOR, "Head to the Ghost Lab house in Amity Park"),
					s(LAB_FLOOR, "Sneak down the stairs to the basement lab"),
					s(CONSOLES, "Read the notes about the prototype portal on the lab consoles"),
					s(PROTO, "Switch on the Prototype Portal (right-click it) and stand in front of it"),
					s(ACNE_GONE, "Wait for the ecto acne to wear off..."),
					s(TRANSFORMED, "Feel that power? Go ghost! (press V)"),
					s(INTANGIBLE, "Go intangible and slip through a wall"),
					s(FLY, "Fly! (double-tap jump in ghost form)"),
					s(KILL3, "Ghosts came through the prototype portal. Show them who's boss"),
					s(DARK, "Embrace the dark side: Dark Form (Ghost Skills) and go ghost")};
			case HUNTER -> new Step[]{
					s(LAB_DOOR, "Head to the Ghost Lab house in Amity Park"),
					s(LAB_FLOOR, "Go down the stairs to the basement lab"),
					s(CONSOLES, "Read the hunter suit blueprints on the lab consoles"),
					s(SUIT_ITEM, "Build your own Ghost Hunter Suit: craft it from 7 iron, 2 white wool and 1 ectoplasm (there's ectoplasm in the lab's gear locker)"),
					s(SUIT_ON, "Wear the suit (chest slot) and suit up! (press B)"),
					s(KILL3, "Ghosts broke out of the portal! Destroy them"),
					s(THERMOS, "Grab a Thermos from the lab's gear locker"),
					s(TRAP_ANY, "One more ghost slipped out! Trap it in the Thermos (right-click it)"),
					s(LAB_DOOR, "Report back: head outside the Ghost Lab house")};
			default -> new Step[0];
		};
		if (mission == 2) return switch (path) {
			case HERO -> new Step[]{
					s(SCHOOL, "Head to Casper High (your new powers keep glitching!)"),
					s(FRIEND, "Your friend Sam is starting a petition for a healthy lunch menu. Find her outside school and sign it"),
					s(CAFETERIA, "The petition worked! Check out the new healthy menu in the school cafeteria"),
					s(CHEF1, "Lunch Lady hates the new menu! Fight her"),
					s(THERMOS, "She got away! Get a Thermos from the Ghost Lab gear locker"),
					s(CAFETERIA, "She'll be back for lunch. Get back to the cafeteria"),
					s(CHEF_DAZED, "Round two! Fight Lunch Lady until she's dazed"),
					s(CHEF_TRAPPED, "Trap Lunch Lady in the Thermos (right-click her with it)"),
					s(FRIEND, "Tell Sam the cafeteria is safe again")};
			case EVIL -> new Step[]{
					s(SCHOOL, "Head to Casper High (your dark powers keep glitching!)"),
					s(FRIEND, "Sam is collecting signatures for a healthy-menu petition outside school. Go and talk to her"),
					s(CAFETERIA, "The menu changed and somebody's furious. Go and see in the school cafeteria"),
					s(CHEF1, "Some ghost is haunting YOUR school. Fight her"),
					s(THERMOS, "She ran off! Get a Thermos from the Ghost Lab gear locker"),
					s(CAFETERIA, "She'll be back for lunch. Wait for her in the cafeteria"),
					s(CHEF_DAZED, "Show Lunch Lady who's in charge: beat her until she's dazed"),
					s(CHEF_TRAPPED, "Trap her in the Thermos. She works for you now"),
					s(FRIEND, "Let Sam know there's a new boss in town")};
			case HUNTER -> new Step[]{
					s(SCHOOL, "Ghost activity at Casper High! Suit up and head there"),
					s(FRIEND, "Ask Sam outside school about the ghost sightings"),
					s(CAFETERIA, "She says the cafeteria's haunted since the menu changed. Investigate"),
					s(CHEF1, "Ghost! Fight Lunch Lady"),
					s(THERMOS, "She escaped! Get a Thermos from the Ghost Lab gear locker"),
					s(CAFETERIA, "Stake out the cafeteria: she'll be back for lunch"),
					s(CHEF_DAZED, "Fight Lunch Lady until she's dazed"),
					s(CHEF_TRAPPED, "Trap Lunch Lady in the Thermos (right-click her with it)"),
					s(FRIEND, "Let Sam know the ghost is caught")};
			default -> new Step[0];
		};
		if (mission == 4) return switch (path) {
			case HERO -> new Step[]{
					s(BOX, "It's late, and the Box Ghost is wrecking the Quick Stop! Stop him (beat him, or trap him in the Thermos)"),
					s(ESCAPE, "Something's been watching you... Skulker! He's too strong to fight. Get back to the Ghost Lab house!"),
					s(NAP, "You were up all night. Take a nap on the couch in the Ghost Lab house (sit on it)"),
					s(FRIEND, "You flunked your biology test! Find Sam outside Casper High"),
					s(LIBRARY, "Sam says do an extra-credit report on a rare animal. Read up in the library (stay inside a while)"),
					s(FOX, "Observe the rare snow fox in the park for your report (stay close to it)"),
					s(COLLECTOR_DAZED, "Skulker stole Sam's tablet to upgrade his gear, and now he wants the fox AND you! Fight him until he's dazed"),
					s(COLLECTOR_TRAPPED, "Trap the Skulker in the Thermos (right-click him with it)"),
					s(TEACHER, "Hand your report in to Mr. Lancer outside Casper High")};
			case EVIL -> new Step[]{
					s(BOX, "The Box Ghost is making a mess of YOUR town at the Quick Stop. Teach him a lesson (beat him or trap him)"),
					s(ESCAPE, "A ghost hunter is stalking you: the Skulker! Not now. Get back to the Ghost Lab house!"),
					s(NAP, "Even villains need sleep. Nap on the couch in the Ghost Lab house (sit on it)"),
					s(FRIEND, "You flunked biology. Annoying. Find Sam outside Casper High"),
					s(LIBRARY, "Extra credit, ugh. Read up on rare animals in the library (stay inside a while)"),
					s(FOX, "Find the rare snow fox in the park and study it (stay close to it)"),
					s(COLLECTOR_DAZED, "Skulker stole Sam's tablet and upgraded his gear. Nobody collects YOU. Beat him until he's dazed"),
					s(COLLECTOR_TRAPPED, "Trap the Skulker in the Thermos. Your trophy now"),
					s(TEACHER, "Hand your report in to Mr. Lancer outside Casper High")};
			case HUNTER -> new Step[]{
					s(BOX, "Night patrol: the Box Ghost is wrecking the Quick Stop! Stop him (beat him, or trap him in the Thermos)"),
					s(ESCAPE, "Ghost readings off the charts... the Skulker wants your suit for his collection! Fall back to the Ghost Lab house!"),
					s(NAP, "You've been on patrol all night. Rest on the couch in the Ghost Lab house (sit on it)"),
					s(FRIEND, "You flunked your biology test! Find Sam outside Casper High"),
					s(LIBRARY, "Sam suggests an extra-credit report on a rare animal. Read up in the library (stay inside a while)"),
					s(FOX, "Observe the rare snow fox in the park for your report (stay close to it)"),
					s(COLLECTOR_DAZED, "Skulker stole Sam's tablet to upgrade his gear and he's hunting the fox! Fight him until he's dazed"),
					s(COLLECTOR_TRAPPED, "Trap the Skulker in the Thermos (right-click him with it)"),
					s(TEACHER, "Hand your report in to Mr. Lancer outside Casper High")};
			default -> new Step[0];
		};
		if (mission == 3) return switch (path) {
			case HERO -> new Step[]{
					s(AMULET, "Something is glowing by the park pond. Go and find it"),
					s(TALK_PAIGE, "It'd make a perfect necklace for Paulina! Find her by the park gate, give it to her and ask her to the dance"),
					s(TROUBLE, "Your powers glitched in class and Mr. Lancer blames YOU! He called your dad in. Meet your dad outside Casper High"),
					s(DAD, "If Dad talks to Mr. Lancer you'll miss the dance! Go ghost and fly at your dad to stop him"),
					s(LANCER, "Whoa, you're INSIDE your dad! Walk his body over to Mr. Lancer and talk your way out of trouble"),
					s(TUCKER, "Sam has nobody to go to the dance with. Ask Tucker outside Casper High to take her, as a favor to you"),
					s(ASK_SAM, "Walk Tucker over to Sam and ask her to the dance yourself, in his body"),
					s(TUNIC, "Get dressed up for the dance: put on your suit, tie and dress shoes (they're laid out at home, by the Ghost Lab house door)"),
					s(FOUNTAIN, "Go to the school dance on the top floor of Casper High to meet Paulina"),
					s(DANCE, "Dance with Paulina! Stay on the dance floor"),
					s(BATHROOM, "Paulina and Sam both went into the girls' bathroom... Turn invisible and sneak in to listen"),
					s(WYVERN_DAZED, "Sam got so angry she turned into a dragon and smashed out of the school! Fight her until she's dazed"),
					s(AMULET_PULLED, "Pull the necklace off the dazed dragon to turn Sam back (right-click it)"),
					s(CHECK_PAIGE, "Check that Sam is okay")};
			case EVIL -> new Step[]{
					s(AMULET, "Something full of rage is glowing by the park pond. Go and take it"),
					s(SNEAK_PAIGE, "Paulina is by the park gate. Turn invisible, sneak up on her and slip the necklace into her bag"),
					s(TROUBLE, "Your powers glitched in class and Mr. Lancer blames you. He called your dad in. Meet your dad outside Casper High"),
					s(DAD, "Can't have Dad talking to Lancer, not before the dance. Go ghost and fly at your dad"),
					s(LANCER, "You're inside your dad's body! Walk him over to Mr. Lancer and make this problem go away"),
					s(TUCKER, "Sam's got no date for the dance. Go and ask Tucker outside Casper High to take her, as a favor"),
					s(ASK_SAM, "Walk Tucker over to Sam and ask her to the dance in his body (this should be fun)"),
					s(TUNIC, "Crash the dance in style: put on the suit, tie and dress shoes laid out by the Ghost Lab house door"),
					s(FOUNTAIN, "Crash the school dance on the top floor of Casper High"),
					s(DANCE, "Make a scene: stay on the dance floor"),
					s(BATHROOM, "Paulina and Sam went into the girls' bathroom. Go invisible and eavesdrop"),
					s(WYVERN_DAZED, "Sam's rage turned her into a dragon and she smashed out of the school! Beat her until she's dazed"),
					s(AMULET_PULLED, "Rip the necklace off the dragon (right-click it). Its power is yours now"),
					s(CHECK_PAIGE, "Go and see if Sam is okay")};
			case HUNTER -> new Step[]{
					s(AMULET, "Strange ghost readings by the park pond. Find what's causing them"),
					s(LAB_FLOOR, "Take the amulet to the Ghost Lab basement"),
					s(SCAN, "Scan the amulet at the lab consoles (stay there while it scans)"),
					s(TUNIC, "You're chaperoning the dance tonight. Put on the suit, tie and dress shoes laid out by the Ghost Lab house door"),
					s(FOUNTAIN, "Chaperone the school dance on the top floor of Casper High (bring the amulet)"),
					s(DANCE, "Keep watch over the dance floor"),
					s(BATHROOM, "Paulina swiped the amulet from your pocket! Your scanner tracks it to the girls' bathroom. Check it out"),
					s(WYVERN_DAZED, "Sam put on the amulet and turned into a dragon, and she smashed out of the school! Fight it until it's dazed"),
					s(AMULET_PULLED, "Pull the amulet off the dazed wyvern (right-click it)"),
					s(CHECK_PAIGE, "Check that Sam is okay")};
			default -> new Step[0];
		};
		return new Step[0];
	}

	private static Step current(GhostData d) {
		Step[] all = steps(d.storyPath, d.storyMission);
		return d.storyStep >= 0 && d.storyStep < all.length ? all[d.storyStep] : null;
	}

	private static String goal(GhostData d) {
		Step st = current(d);
		return st == null ? "" : st.goal();
	}

	public static String objective(GhostData d) {
		if (d.storyMission >= LEGACY_DONE && !Episodes.special(d.storyMission)) return "You've finished the whole story! Replay the movies and specials from Story Mode (or /story restart to play another path)";
		Step st = current(d);
		if (st == null) return "";
		String o = st.text();
		switch (st.goal()) {
			case KILL3 -> o += " (" + Math.min(3, d.storyCount) + "/3)";
			case SCAN -> o += " (" + Math.min(100, d.storyCount * 100 / SCAN_CHECKS) + "%)";
			case LIBRARY, FOX -> o += " (" + Math.min(100, d.storyCount * 100 / STUDY_CHECKS) + "%)";
			case NAP -> o += " (" + Math.max(0, (NAP_CHECKS - d.storyCount) / 2) + "s)";
			case DANCE -> o += " (" + Math.max(0, (DANCE_CHECKS - d.storyCount) / 2) + "s left)";
			case Episodes.STAY -> {
				Episodes.S es = Episodes.step(d.storyMission, d.storyStep);
				if (es != null) o += " (" + Math.min(100, d.storyCount * 100 / Math.max(1, es.n())) + "%)";
			}
			case Episodes.KILL -> {
				Episodes.S es = Episodes.step(d.storyMission, d.storyStep);
				if (es != null) o += " (" + Math.min(es.n(), d.storyCount) + "/" + es.n() + ")";
			}
			case TUCKER -> {
				if (d.storyCount > 0) o = "Tucker said no! Fine... overshadow him and do it yourself (go ghost, look at him, use Possession)";
			}
			default -> {}
		}
		return o;
	}

	// -------------------------------------------------------------- start

	/** Show the path picker (if no story is running) or the current objective. */
	public static void open(ServerPlayer p) {
		GhostData d = GhostState.of(p.getServer()).data(p.getUUID());
		if (d.storyPath == NONE) send(p, d, true);
		else {
			send(p, d, false);
			p.displayClientMessage(Component.literal("Story (" + PATHS[d.storyPath] + "): " + missionTitle(d.storyPath, d.storyMission)).withStyle(ChatFormatting.GREEN), false);
			p.displayClientMessage(Component.literal("Objective: " + objective(d)).withStyle(ChatFormatting.GRAY), false);
		}
	}

	public static void restart(ServerPlayer p) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		d.storyPath = NONE;
		d.storyMission = 0;
		d.storyStep = 0;
		d.storyCount = 0;
		d.storyVersion = VERSION;
		st.setDirty();
		p.displayClientMessage(Component.literal("Story reset. Pick a new path!").withStyle(ChatFormatting.YELLOW), false);
		send(p, d, true);
	}

	/** The player picked a path on the story screen. */
	public static void choose(ServerPlayer p, int path) {
		if (path < HERO || path > HUNTER) return;
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.storyPath != NONE) {
			p.displayClientMessage(Component.literal("You're already on the " + PATHS[d.storyPath] + " path. Use /story restart to change it.").withStyle(ChatFormatting.YELLOW), false);
			return;
		}
		d.storyPath = path;
		d.storyMission = 1;
		d.storyStep = 0;
		d.storyCount = 0;
		d.storyVersion = VERSION;
		st.setDirty();
		boolean ready = AmityPark.request(p.getServer());
		BlockPos c = AmityPark.state(p.getServer()).center;
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
		showMissionTitle(p, path, 1);
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1.2f);
		if (ready) p.displayClientMessage(Component.literal("Amity Park is at " + c.getX() + ", " + c.getZ() + " in the Overworld. The tracker shows the way, or fast travel there from the Phantom Menu (Story Mode).")
				.withStyle(ChatFormatting.AQUA), false);
		else p.displayClientMessage(Component.literal("Amity Park is being built in the background (you can keep playing). You'll get a message when it's ready.")
				.withStyle(ChatFormatting.AQUA), false);
		p.displayClientMessage(Component.literal("Story mode: " + PATHS[path] + " path").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
		p.displayClientMessage(Component.literal(intro(path)).withStyle(ChatFormatting.GRAY), false);
		send(p, d, false);
	}

	private static String intro(int path) {
		return switch (path) {
			case HUNTER -> "Amity Park is crawling with ghosts, and somebody has to stop them. Build yourself a hunter suit at the Ghost Lab. Ghosts must die!";
			case EVIL -> "There's a prototype portal in the Ghost Lab basement. It's unstable. It's dangerous. It's exactly what you need...";
			default -> "Your parents built a Ghost Portal in the basement of the Ghost Lab, but it doesn't work. Maybe you should take a look inside...";
		};
	}

	/** Fast travel to Amity Park. */
	public static void fastTravel(ServerPlayer p) {
		if (!AmityPark.request(p.getServer())) {
			p.displayClientMessage(Component.literal("Amity Park is still being built (" + AmityPark.progress(p.getServer()) + "%). Try again in a moment!").withStyle(ChatFormatting.YELLOW), true);
			return;
		}
		BlockPos c = AmityPark.state(p.getServer()).center;
		Vec3 at = AmityPark.entrance(c);
		ServerLevel ow = p.getServer().overworld();
		p.serverLevel().sendParticles(GhostPowers.GREEN, p.getX(), p.getY() + 1, p.getZ(), 40, 0.4, 0.8, 0.4, 0.05);
		p.teleportTo(ow, at.x, at.y, at.z, -90f, 0f);
		ow.sendParticles(GhostPowers.GREEN, at.x, at.y + 1, at.z, 40, 0.4, 0.8, 0.4, 0.05);
		ow.playSound(null, at.x, at.y, at.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1.2f);
		p.displayClientMessage(Component.literal("Welcome to Amity Park!").withStyle(ChatFormatting.GREEN), true);
	}

	/** The town finished building: tell everyone who's on a story path. */
	public static void townReady(MinecraftServer server, BlockPos c) {
		GhostState st = GhostState.of(server);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			GhostData d = st.data(p.getUUID());
			if (d.storyPath == NONE) continue;
			p.displayClientMessage(Component.literal("Amity Park is ready! It's at " + c.getX() + ", " + c.getZ() + " in the Overworld. Follow the tracker, or fast travel from the Phantom Menu (Story Mode).")
					.withStyle(ChatFormatting.GREEN), false);
			p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1f, 1.2f);
			send(p, d, false);
		}
	}

	/** Where the current objective wants you to go (for the tracker), or null. */
	private static Vec3 destination(GhostData d, BlockPos c) {
		Episodes.S es = Episodes.step(d.storyMission, d.storyStep);
		if (es != null) return es.kind().equals(Episodes.TRAP) || es.kind().equals(Episodes.POWER) ? null : place(es.place(), c);
		return switch (goal(d)) {
			case LAB_DOOR, LAB_FLOOR, CONSOLES, SCAN, THERMOS -> AmityPark.labHouseDoor(c);
			case SCHOOL, FRIEND, OVERSHADOW, TROUBLE, DAD, LANCER, TUCKER, ASK_SAM, WYVERN_DAZED, CHECK_PAIGE -> AmityPark.schoolDoor(c);
			case JUMPSUIT -> AmityPark.labConsoles(c);
			case TUNIC -> AmityPark.labHouseDoor(c);
			case BATHROOM -> AmityPark.bathroom(c);
			case CAFETERIA -> AmityPark.cafeteria(c);
			case AMULET -> AmityPark.parkPond(c);
			case TALK_PAIGE, SNEAK_PAIGE -> AmityPark.parkGate(c);
			case FOUNTAIN, DANCE -> AmityPark.danceFloor(c);
			case BOX -> AmityPark.store(c);
			case ESCAPE, NAP -> AmityPark.labHouseDoor(c);
			case LIBRARY -> AmityPark.library(c);
			case FOX, COLLECTOR_DAZED -> AmityPark.parkMeadow(c);
			case TEACHER -> AmityPark.schoolDoor(c);
			default -> null;
		};
	}

	/** Where the compass points: the ghost or person you're after if they're around, otherwise the objective's spot. */
	private static Vec3 compassTarget(ServerPlayer p, GhostData d) {
		ServerLevel w = p.serverLevel();
		String g = goal(d);
		String tag = g.equals(Episodes.BOSS) || g.equals(Episodes.TRAP) ? "phantom_ep_boss" : g.equals(Episodes.KILL) ? "phantom_ep_minion"
				: g.equals(Episodes.TALK) ? "phantom_ep_npc" : null;
		if (tag != null) {
			Entity best = null;
			for (Entity e : epTagged(w, p.position(), tag, 160))
				if (best == null || e.distanceToSqr(p) < best.distanceToSqr(p)) best = e;
			if (best != null) return best.position();
		}
		if (g.equals(Episodes.ITEM)) {
			Episodes.S s = Episodes.step(d.storyMission, d.storyStep);
			if (s != null) for (var item : w.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(160),
					e -> e.getItem().getHoverName().getString().equals(s.name()))) return item.position();
		}
		return destination(d, AmityPark.state(p.getServer()).center);
	}

	/** "(312 blocks north-east)" toward the current objective. */
	private static String direction(ServerPlayer p, GhostData d) {
		BlockPos c = AmityPark.state(p.getServer()).center;
		Vec3 goal = destination(d, c);
		if (goal == null) return "";
		if (p.level() != p.getServer().overworld()) return " (it's in the Overworld)";
		Vec3 to = goal.subtract(p.position());
		int dist = (int) Math.sqrt(to.x * to.x + to.z * to.z);
		if (dist < 20) return "";
		String[] dirs = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
		float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
		String dir = dirs[Math.floorMod(Math.round(yaw / 45f), 8)];
		return " (" + dist + " blocks " + dir + ")";
	}

	// --------------------------------------------------------------- tick

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 10 != 0) return;
		GhostState st = GhostState.of(server);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			GhostData d = st.data(p.getUUID());
			if (d.storyPath == NONE || (d.storyMission >= DONE && !Episodes.special(d.storyMission))) continue;
			if (d.storyMission >= LEGACY_DONE && !Episodes.special(d.storyMission)) {   // finished what was the last mission at the time: on to the next one
				d.storyVersion = VERSION;
				startMission(p, d, d.storyMission - 98 + 1);
				st.setDirty();
				continue;
			}
			if (d.storyVersion < VERSION) {
				d.storyVersion = VERSION;
				if (d.storyStep > 0) {
					d.storyStep = 0;
					d.storyCount = 0;
					p.displayClientMessage(Component.literal("Story missions are longer now, with more from the show! Your current mission's objectives start again.")
							.withStyle(ChatFormatting.YELLOW), false);
				}
				st.setDirty();
			}
			if (!AmityPark.request(server)) {   // the town is still going up (or this world never started it)
				if (server.getTickCount() % 20 == 0) send(p, d, false);
				continue;
			}
			if (check(p, d)) {
				int mission = d.storyMission, step = d.storyStep;
				advance(p, d, st);
				// the whole party finishes the objective together, even if only one of them did it
				for (UUID id : Party.partyOf(p.getUUID())) {
					if (id.equals(p.getUUID())) continue;
					ServerPlayer m = server.getPlayerList().getPlayer(id);
					if (m == null) continue;
					GhostData md = st.data(id);
					if (md.storyPath == NONE || md.storyMission != mission || md.storyStep != step) continue;
					m.displayClientMessage(Component.literal(p.getName().getString() + " finished the objective for your party!").withStyle(ChatFormatting.AQUA), true);
					advance(m, md, st);
				}
			} else if (server.getTickCount() % 20 == 0) {
				send(p, d, false);
			}
			if (active(d)) upkeep(p, d, st);
		}
	}

	/** Move on to the next objective (or finish the mission). */
	private static void advance(ServerPlayer p, GhostData d, GhostState st) {
		String done = goal(d);
		if ((done.equals(TALK_PAIGE) || done.equals(SNEAK_PAIGE)) && has(p, ModItems.RAGE_AMULET)) {
			removeOne(p, ModItems.RAGE_AMULET);
			p.displayClientMessage(Component.literal(done.equals(TALK_PAIGE)
					? "You give Paulina the necklace. Paulina: \"Hmm, cute I guess. Fine, I'll go to the dance with you.\""
					: "You slip the glowing necklace into Paulina's bag. She has no idea.").withStyle(ChatFormatting.LIGHT_PURPLE), false);
		}
		if (done.equals(ASK_SAM)) {
			p.displayClientMessage(Component.literal("You (as Tucker): \"Uh, hey Sam... wanna go to the dance with me? As friends?\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
			p.displayClientMessage(Component.literal("Sam: \"...Sure, Tucker. As friends. Why are your eyes glowing green?\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
			p.displayClientMessage(Component.literal("You slip out of Tucker. Tucker: \"Wait... did I just ask Sam to the dance?!\"").withStyle(ChatFormatting.GRAY), false);
		}
		if ((done.equals(ASK_SAM) || done.equals(LANCER)) && d.possessing != null) GhostPowers.stopPossess(p, d, false);
		Episodes.S finished = Episodes.step(d.storyMission, d.storyStep);
		if (finished != null && finished.kind().equals(Episodes.TALK))
			for (String line : finished.lines()) p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.LIGHT_PURPLE), false);
		d.storyStep++;
		d.storyCount = 0;
		st.setDirty();
		if (d.storyStep >= steps(d.storyPath, d.storyMission).length) complete(p, d);
		else stepStarted(p, d);
		dismissExtras(p.getServer());
		epTidy(p, d);
		send(p, d, false);
	}

	private static boolean has(ServerPlayer p, net.minecraft.world.item.Item item) {
		return p.getInventory().contains(new ItemStack(item));
	}

	private static boolean near(ServerPlayer p, Vec3 at, double r) {
		return p.level() == p.getServer().overworld() && p.position().distanceToSqr(at) < r * r;
	}

	/** Is the current objective done? */
	private static boolean check(ServerPlayer p, GhostData d) {
		BlockPos c = AmityPark.state(p.getServer()).center;
		ServerLevel w = p.serverLevel();
		return switch (goal(d)) {
			case LAB_DOOR -> near(p, AmityPark.labHouseDoor(c), 12);
			case LAB_FLOOR -> near(p, Vec3.atBottomCenterOf(AmityPark.lab(c)), 10) && p.getY() < c.getY() - 3;
			case CONSOLES -> near(p, AmityPark.labConsoles(c), 3.5);
			case SCAN -> d.storyCount >= SCAN_CHECKS;
			case POWERS -> d.powers;
			case TRANSFORMED -> d.transformed;
			case INTANGIBLE -> d.intangible;
			case INVISIBLE -> d.invisible;
			case FLY -> p.getAbilities().flying && d.transformed;
			case KILL3 -> d.storyCount >= 3;
			case HUMAN -> !d.transformed;
			case PROTO -> d.acneTicks > 0 || d.dark;
			case ACNE_GONE -> d.dark && d.acneTicks <= 0;
			case DARK -> d.dark && d.darkMode && d.transformed;
			case SUIT_ITEM -> p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.HUNTER_SUIT) || has(p, ModItems.HUNTER_SUIT);
			case SUIT_ON -> d.suitOn;
			case THERMOS -> has(p, ModItems.THERMOS);
			case TRAP_ANY, CHEF1, CHEF_TRAPPED, AMULET_PULLED -> d.storyCount > 0;
			case SCHOOL -> near(p, AmityPark.schoolDoor(c), 12);
			case FRIEND -> npcNear(w, p, "phantom_story_friend", 3.5);
			case CAFETERIA -> near(p, AmityPark.cafeteria(c), 9);
			case CHEF_DAZED -> d.storyCount > 0 || (near(p, AmityPark.cafeteria(c), 64) && !w.getEntitiesOfClass(ChefGhoulashEntity.class,
					new AABB(BlockPos.containing(AmityPark.cafeteria(c))).inflate(64), e -> e.storyMode() && e.dazed()).isEmpty());
			case AMULET -> has(p, ModItems.RAGE_AMULET);
			case TALK_PAIGE -> npcNear(w, p, "phantom_paige_park", 3.5) && has(p, ModItems.RAGE_AMULET);
			case SNEAK_PAIGE -> d.invisible && npcNear(w, p, "phantom_paige_park", 4) && has(p, ModItems.RAGE_AMULET);
			case OVERSHADOW -> d.possessing != null && d.possessing.getTags().contains("phantom_story_teacher");
			case TUNIC -> p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.DANCE_JACKET) && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.DANCE_PANTS)
					&& p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.DANCE_SHOES);
			case FOUNTAIN -> near(p, AmityPark.danceFloor(c), 8) && (d.storyPath != HUNTER || has(p, ModItems.RAGE_AMULET));
			case JUMPSUIT -> p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.JUMPSUIT_TOP) && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.JUMPSUIT_PANTS)
					&& p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.JUMPSUIT_BOOTS);
			case TROUBLE -> npcNear(w, p, "phantom_story_dad", 4);
			case DAD -> possessingTag(d, "phantom_story_dad");
			case LANCER -> d.storyCount >= LANCER_CHECKS;
			case TUCKER -> possessingTag(d, "phantom_story_tucker");
			case ASK_SAM -> possessingTag(d, "phantom_story_tucker") && npcNear(w, p, "phantom_story_friend", 3.5);
			case BATHROOM -> d.storyCount >= BATH_CHECKS;
			case DANCE -> d.storyCount >= DANCE_CHECKS;
			case WYVERN_DAZED -> d.storyCount > 0 || (near(p, AmityPark.schoolDoor(c), 80) && !w.getEntitiesOfClass(RageWyvernEntity.class,
					new AABB(BlockPos.containing(AmityPark.schoolDoor(c))).inflate(80), e -> e.storyMode() && e.dazed()).isEmpty());
			case CHECK_PAIGE -> npcNear(w, p, "phantom_paige_saved", 4);
			case BOX, COLLECTOR_TRAPPED -> d.storyCount > 0;
			case ESCAPE -> near(p, AmityPark.labHouseDoor(c), 10);
			case NAP -> d.storyCount >= NAP_CHECKS || p.isSleeping();
			case LIBRARY, FOX -> d.storyCount >= STUDY_CHECKS;
			case COLLECTOR_DAZED -> d.storyCount > 0 || (near(p, AmityPark.parkMeadow(c), 80) && !w.getEntitiesOfClass(com.phantompowers.entity.CollectorEntity.class,
					new AABB(BlockPos.containing(AmityPark.parkMeadow(c))).inflate(80), e -> e.storyMode() && !e.chasing() && e.dazed()).isEmpty());
			case TEACHER -> npcNear(w, p, "phantom_story_teacher", 3.5);
			case Episodes.GO, Episodes.ZONE, Episodes.TALK, Episodes.BOSS, Episodes.TRAP, Episodes.KILL, Episodes.ITEM, Episodes.STAY,
					Episodes.POWER -> epCheck(p, d, c);
			default -> false;
		};
	}

	private static boolean possessingTag(GhostData d, String tag) {
		return d.possessing != null && d.possessing.getTags().contains(tag);
	}

	private static boolean npcNear(ServerLevel w, ServerPlayer p, String tag, double r) {
		if (w != p.getServer().overworld()) return false;
		return !w.getEntitiesOfClass(TownspersonEntity.class, p.getBoundingBox().inflate(r), v -> v.getTags().contains(tag)).isEmpty();
	}

	/** A new objective just started: set the scene. */
	private static void stepStarted(ServerPlayer p, GhostData d) {
		ServerLevel w = p.serverLevel();
		BlockPos c = AmityPark.state(p.getServer()).center;
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.4f);
		p.displayClientMessage(Component.literal("New objective: " + objective(d)).withStyle(ChatFormatting.YELLOW), true);
		switch (goal(d)) {
			case INTANGIBLE -> learn(p, d, GhostPowers.INTANGIBLE, "Intangibility", "Use it to walk through walls.");
			case INVISIBLE -> learn(p, d, GhostPowers.INVISIBLE, "Invisibility", "Nobody can see you while it's on.");
			case OVERSHADOW -> {
				learn(p, d, GhostPowers.POSSESS, "Overshadowing (Possession)", "Go ghost, look at someone and use it to take them over.");
				spawnTeacher(w, c);
			}
			case KILL3 -> spawnStoryGhosts(p, 3, "phantom_story");
			case TRAP_ANY -> spawnStoryGhosts(p, 1, "phantom_story_trap");
			case FRIEND -> spawnFriend(w, c);
			case CHEF1 -> spawnChef(p, true, true);
			case CHEF_DAZED -> spawnChef(p, true, false);
			case TALK_PAIGE, SNEAK_PAIGE -> spawnPaigeInPark(w, c);
			case FOUNTAIN -> {
				AmityPark.ensureDanceHall(p.getServer());
				spawnDance(w, c);
			}
			case JUMPSUIT -> placeJumpsuit(w, p, c);
			case Episodes.GO, Episodes.ZONE, Episodes.TALK, Episodes.BOSS, Episodes.TRAP, Episodes.KILL, Episodes.ITEM, Episodes.STAY,
					Episodes.POWER -> epStarted(p, d, c);
			case TUNIC -> placeOutfit(w, p, AmityPark.labHouseDoor(c).add(0, 0, -2), ModItems.DANCE_JACKET, ModItems.DANCE_PANTS, ModItems.DANCE_SHOES);
			case TROUBLE -> {
				p.displayClientMessage(Component.literal("Mr. Lancer: \"Your father will be here shortly to discuss your... behaviour. And if this keeps up, you can forget about the dance!\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
				spawnDad(w, c);
				spawnTeacher(w, c);
			}
			case DAD -> p.displayClientMessage(Component.literal("If your dad talks to Mr. Lancer you're grounded for life! Go ghost and fly at him... maybe you can stop him?").withStyle(ChatFormatting.GRAY), false);
			case TUCKER -> {
				learn(p, d, GhostPowers.POSSESS, "Overshadowing (Possession)", "Go ghost, look at someone and use it to take them over.");
				spawnTucker(w, c);
				spawnFriend(w, c);
			}
			case ASK_SAM -> spawnFriend(w, c);
			case BATHROOM -> {
				if (d.storyPath == HUNTER) removeOne(p, ModItems.RAGE_AMULET);
				p.displayClientMessage(Component.literal(d.storyPath == HUNTER ? "Paulina bumps into you on the dance floor... and the amulet is gone from your pocket!"
						: "Paulina: \"I have to go powder my nose.\" She heads for the girls' bathroom. A moment later, Sam follows her in...").withStyle(ChatFormatting.GRAY), false);
				spawnBathroom(w, c);
			}
			case WYVERN_DAZED -> startWyvern(p, c);
			case BOX -> spawnBoxGhost(p, c);
			case ESCAPE -> spawnCollector(p, c, true);
			case NAP -> callOffChase(w, p);
			case FOX -> spawnFox(w, c);
			case COLLECTOR_DAZED -> {
				p.displayClientMessage(Component.literal("Sam: \"My tablet! It's gone! I had your whole schedule on it...\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
				spawnCollector(p, c, false);
			}
			case TEACHER -> spawnTeacher(w, c);
			case SCAN -> p.displayClientMessage(Component.literal("The amulet hums and gets warmer whenever someone nearby is angry...").withStyle(ChatFormatting.GRAY), false);
			case HUMAN -> p.displayClientMessage(Component.literal("Half human, half ghost... This is going to take some getting used to.").withStyle(ChatFormatting.GRAY), false);
			default -> {}
		}
	}

	/** Unlock a power for the story (if you didn't have it yet) and put it on a Power Slot. */
	private static void learn(ServerPlayer p, GhostData d, int skill, String name, String how) {
		if (d.has(skill) && Slots.slotOf(d, skill) >= 0) return;
		d.unlocked |= 1 << skill;
		Slots.autoAdd(d, skill);
		if (Slots.slotOf(d, skill) < 0) {
			d.slots[Slots.COUNT - 1] = skill;
			Slots.ensure(d);
		}
		GhostPowers.syncNow(p);
		p.displayClientMessage(Component.literal("You discovered a new power: " + name + "! It's on Power Slot " + (Slots.slotOf(d, skill) + 1) + ". " + how)
				.withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
	}

	/** Every half second while a mission is running: keep the scene in place, count timers, glitch powers... */
	private static void upkeep(ServerPlayer p, GhostData d, GhostState st) {
		ServerLevel w = p.serverLevel();
		if (Episodes.step(d.storyMission, d.storyStep) != null && AmityPark.ready(p.getServer())) {
			epUpkeep(p, d, st, AmityPark.state(p.getServer()).center, w.getServer().getTickCount());
			return;
		}
		if (w != p.getServer().overworld() || !AmityPark.ready(p.getServer())) return;
		BlockPos c = AmityPark.state(p.getServer()).center;
		long t = w.getServer().getTickCount();
		String g = goal(d);
		// mission 2: brand-new powers misfire on the way to school
		if (d.storyMission == 2 && d.storyStep <= 2 && d.storyPath != HUNTER && w.random.nextInt(24) == 0) glitch(p, w);
		switch (g) {
			case KILL3 -> {
				if (t % 40 == 0 && d.storyCount < 3 && w.getEntitiesOfClass(com.phantompowers.entity.HostileGhostEntity.class, p.getBoundingBox().inflate(40),
						e -> e.getTags().contains("phantom_story")).isEmpty()) spawnStoryGhosts(p, 3 - d.storyCount, "phantom_story");
			}
			case TRAP_ANY -> {
				if (t % 40 == 0 && w.getEntitiesOfClass(com.phantompowers.entity.HostileGhostEntity.class, p.getBoundingBox().inflate(40),
						e -> e.getTags().contains("phantom_story_trap")).isEmpty()) spawnStoryGhosts(p, 1, "phantom_story_trap");
			}
			case SCAN -> {
				if (near(p, AmityPark.labConsoles(c), 4) && has(p, ModItems.RAGE_AMULET)) {
					d.storyCount++;
					st.setDirty();
					Vec3 at = AmityPark.labConsoles(c);
					w.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 1.2, at.z - 1.2, 4, 1.5, 0.3, 0.2, 0.02);
					if (d.storyCount % 4 == 0) w.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.8f, 1.6f);
					if (d.storyCount == SCAN_CHECKS)
						p.displayClientMessage(Component.literal("Scan complete: a ghost artifact that feeds on anger. Whoever wears it and loses their temper... changes.").withStyle(ChatFormatting.AQUA), false);
				} else if (t % 40 == 0 && near(p, AmityPark.labConsoles(c), 12) && !has(p, ModItems.RAGE_AMULET))
					p.displayClientMessage(Component.literal("You need the amulet to scan it! (Lost it? It's back by the park pond.)").withStyle(ChatFormatting.YELLOW), true);
			}
			case FRIEND -> {
				if (t % 60 == 0) spawnFriend(w, c);
			}
			case CHEF1, CHEF_DAZED -> {
				if (t % 40 == 0 && d.storyCount == 0) spawnChef(p, false, g.equals(CHEF1));
			}
			case AMULET -> {
				Vec3 at = AmityPark.parkPond(c);
				if (t % 40 == 0) placeAmulet(w, p, at);
				if (near(p, at, 40)) w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.6, at.z, 3, 0.2, 0.3, 0.2, 0.01);
			}
			case TALK_PAIGE, SNEAK_PAIGE -> {
				if (t % 60 == 0) spawnPaigeInPark(w, c);
				if (t % 40 == 0 && !has(p, ModItems.RAGE_AMULET)) {
					placeAmulet(w, p, AmityPark.parkPond(c));
					if (near(p, AmityPark.parkGate(c), 8)) p.displayClientMessage(Component.literal("You need the necklace first! (Lost it? It's back by the park pond.)").withStyle(ChatFormatting.YELLOW), true);
				}
			}
			case OVERSHADOW -> {
				if (t % 60 == 0) spawnTeacher(w, c);
			}
			case FOUNTAIN, DANCE -> {
				Vec3 f = AmityPark.danceFloor(c);
				if (near(p, f, 48)) {
					if (t % 20 == 0) spawnDance(w, c);
					for (int i = 0; i < 3; i++) {
						double a = w.random.nextDouble() * Math.PI * 2;
						w.sendParticles(ParticleTypes.NOTE, f.x + Math.cos(a) * 4, f.y + 2.2, f.z + Math.sin(a) * 4, 0, w.random.nextDouble(), 0, 0, 1);
					}
				}
				if (g.equals(DANCE)) {
					if (near(p, f, 7)) {
						d.storyCount++;
						st.setDirty();
						if (d.storyCount % 8 == 0) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.RECORDS, 0.8f, 0.8f + w.random.nextFloat() * 0.6f);
						if (d.storyCount == DANCE_CHECKS / 2) danceLine(p, d);
					} else if (t % 40 == 0) p.displayClientMessage(Component.literal("Get back on the dance floor!").withStyle(ChatFormatting.YELLOW), true);
				}
				if (d.storyPath == HUNTER && t % 40 == 0 && !has(p, ModItems.RAGE_AMULET)) {
					placeAmulet(w, p, AmityPark.parkPond(c));
					if (near(p, f, 16)) p.displayClientMessage(Component.literal("You need the amulet you found! (Lost it? It's back by the park pond.)").withStyle(ChatFormatting.YELLOW), true);
				}
			}
			case JUMPSUIT -> {
				if (t % 40 == 0) placeJumpsuit(w, p, c);
			}
			case Episodes.GO, Episodes.ZONE, Episodes.TALK, Episodes.BOSS, Episodes.TRAP, Episodes.KILL, Episodes.ITEM, Episodes.STAY,
					Episodes.POWER -> epUpkeep(p, d, st, c, t);
			case TUNIC -> {
				if (t % 40 == 0) placeOutfit(w, p, AmityPark.labHouseDoor(c).add(0, 0, -2), ModItems.DANCE_JACKET, ModItems.DANCE_PANTS, ModItems.DANCE_SHOES);
			}
			case TROUBLE -> {
				if (t % 60 == 0) {
					spawnDad(w, c);
					spawnTeacher(w, c);
				}
			}
			case DAD -> {
				if (t % 60 == 0) {
					spawnDad(w, c);
					spawnTeacher(w, c);
				}
				if (d.possessing == null) {
					for (TownspersonEntity dad : w.getEntitiesOfClass(TownspersonEntity.class, p.getBoundingBox().inflate(1.6), v -> v.getTags().contains("phantom_story_dad"))) {
						if (!d.transformed) {
							if (t % 40 == 0) p.displayClientMessage(Component.literal("Go ghost first! (press V)").withStyle(ChatFormatting.YELLOW), true);
							break;
						}
						// you fly right into him... and you're overshadowing your dad
						learn(p, d, GhostPowers.POSSESS, "Overshadowing (Possession)", "Go ghost, look at someone and use it to take them over.");
						GhostPowers.forcePossess(p, dad);
						p.displayClientMessage(Component.literal("WHOA! You flew right INTO your dad... and now you're controlling him! You just learned to overshadow people!").withStyle(ChatFormatting.GREEN), false);
						break;
					}
				}
			}
			case LANCER -> {
				if (t % 60 == 0) spawnTeacher(w, c);
				if (!possessingTag(d, "phantom_story_dad")) {
					for (TownspersonEntity dad : w.getEntitiesOfClass(TownspersonEntity.class, p.getBoundingBox().inflate(1.6), v -> v.getTags().contains("phantom_story_dad"))) {
						if (d.transformed && d.possessing == null) GhostPowers.forcePossess(p, dad);
						break;
					}
					if (!possessingTag(d, "phantom_story_dad") && t % 40 == 0)
						p.displayClientMessage(Component.literal("You slipped out of your dad! Go ghost and fly back into him (or use Possession on him).").withStyle(ChatFormatting.YELLOW), true);
				} else if (npcNear(w, p, "phantom_story_teacher", 3.5)) {
					d.storyCount++;
					st.setDirty();
					lancerLine(p, d.storyCount);
				}
			}
			case TUCKER, ASK_SAM -> {
				if (t % 60 == 0) {
					spawnTucker(w, c);
					spawnFriend(w, c);
				}
				if (g.equals(TUCKER) && d.storyCount == 0 && d.possessing == null && npcNear(w, p, "phantom_story_tucker", 3.5)) {
					d.storyCount = 1;
					st.setDirty();
					p.displayClientMessage(Component.literal("You: \"Tucker, can you do me a favor? Take Sam to the dance so she's not stuck at home.\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
					p.displayClientMessage(Component.literal("Tucker: \"No way, dude! Me and Sam at a dance? She'd make me eat tofu all night. Ask her yourself!\"").withStyle(ChatFormatting.LIGHT_PURPLE), false);
					p.displayClientMessage(Component.literal("He won't do it... but you could always do it FOR him. Go ghost and overshadow him!").withStyle(ChatFormatting.GRAY), false);
					send(p, d, false);
				}
			}
			case BATHROOM -> {
				Vec3 b = AmityPark.bathroom(c);
				if (t % 40 == 0) spawnBathroom(w, c);
				if (near(p, b, 5)) {
					if (d.storyPath != HUNTER && !d.invisible) {
						if (t % 40 == 0) p.displayClientMessage(Component.literal("Paulina: \"EW! Get OUT! This is the GIRLS' bathroom!\" (Turn invisible to listen in.)").withStyle(ChatFormatting.LIGHT_PURPLE), true);
					} else {
						d.storyCount++;
						st.setDirty();
						bathroomLine(p, d);
					}
				}
			}
			case WYVERN_DAZED -> {
				if (t % 40 == 0 && d.storyCount == 0 && near(p, AmityPark.schoolDoor(c), 48)
						&& w.getEntitiesOfClass(RageWyvernEntity.class, new AABB(BlockPos.containing(AmityPark.schoolDoor(c))).inflate(80), RageWyvernEntity::storyMode).isEmpty())
					spawnWyvern(w, c, p, AmityPark.schoolDoor(c).add(0, 8, 12));
			}
			case BOX -> {
				if (t % 40 == 0 && d.storyCount == 0 && near(p, AmityPark.store(c), 40) && w.getEntitiesOfClass(com.phantompowers.entity.CrateKingEntity.class,
						new AABB(BlockPos.containing(AmityPark.store(c))).inflate(64), e -> e.getTags().contains("phantom_story_box")).isEmpty()) spawnBoxGhost(p, c);
			}
			case ESCAPE -> {
				if (t % 40 == 0 && w.getEntitiesOfClass(com.phantompowers.entity.CollectorEntity.class, p.getBoundingBox().inflate(64), com.phantompowers.entity.CollectorEntity::chasing).isEmpty())
					spawnCollector(p, c, true);
			}
			case NAP -> {
				if (p.getVehicle() instanceof com.phantompowers.entity.SeatEntity && w.getBlockState(p.getVehicle().blockPosition()).getBlock() instanceof SofaBlock) {
					d.storyCount++;
					st.setDirty();
					if (d.storyCount % 6 == 0) w.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 1.6, p.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
					if (d.storyCount == NAP_CHECKS) p.displayClientMessage(Component.literal("Zzz... You wake up feeling a lot better. Wait, the biology test was TODAY?!").withStyle(ChatFormatting.GRAY), false);
				}
			}
			case TEACHER -> {
				if (t % 60 == 0) spawnTeacher(w, c);
			}
			case LIBRARY -> {
				if (near(p, AmityPark.library(c), 9)) {
					d.storyCount++;
					st.setDirty();
					if (d.storyCount % 4 == 0) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1f);
					if (d.storyCount == STUDY_CHECKS) p.displayClientMessage(Component.literal("You read all about the rare snow fox. Somebody spotted one in the park!").withStyle(ChatFormatting.AQUA), false);
				}
			}
			case FOX -> {
				Vec3 meadow = AmityPark.parkMeadow(c);
				var foxes = w.getEntitiesOfClass(net.minecraft.world.entity.animal.Fox.class, new AABB(BlockPos.containing(meadow)).inflate(160),
						f -> f.getTags().contains("phantom_story_fox"));
				if (!foxes.isEmpty() && foxes.get(0).distanceToSqr(meadow) > 14 * 14) {
					// the fox ran off: it trots back to the meadow
					Vec3 back = clearSpot(w, meadow);
					foxes.get(0).moveTo(back.x, back.y, back.z, 0f, 0f);
					foxes.get(0).getNavigation().stop();
				}
				if (!foxes.isEmpty()) foxes.get(0).setGlowingTag(true);
				if (foxes.isEmpty()) {
					if (t % 40 == 0) spawnFox(w, c);
					if (t % 40 == 0 && near(p, meadow, 40)) p.displayClientMessage(Component.literal("Look for the glowing snow fox in the park meadow!").withStyle(ChatFormatting.AQUA), true);
				} else if (p.distanceToSqr(foxes.get(0)) < 7 * 7) {
					d.storyCount++;
					st.setDirty();
					if (d.storyCount == STUDY_CHECKS) p.displayClientMessage(Component.literal("Great notes! ...Uh oh. Something else is interested in the fox.").withStyle(ChatFormatting.AQUA), false);
				}
			}
			case COLLECTOR_DAZED -> {
				if (t % 40 == 0 && d.storyCount == 0 && near(p, AmityPark.parkMeadow(c), 48) && w.getEntitiesOfClass(com.phantompowers.entity.CollectorEntity.class,
						new AABB(BlockPos.containing(AmityPark.parkMeadow(c))).inflate(80), e -> e.storyMode() && !e.chasing()).isEmpty()) spawnCollector(p, c, false);
			}
			case CHECK_PAIGE -> {
				if (t % 60 == 0 && w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(AmityPark.schoolDoor(c))).inflate(64),
						v -> v.getTags().contains("phantom_paige_saved")).isEmpty()) {
					spawnNpc(w, AmityPark.schoolDoor(c).add(3, 0, 8), "Sam", "phantom_paige_saved", true, TownspersonEntity.LENA);
				}
			}
			default -> {}
		}
	}

	private static void danceLine(ServerPlayer p, GhostData d) {
		String line = switch (d.storyPath) {
			case HUNTER -> "Paulina is eyeing the glowing amulet in your pocket... and Sam is glaring at Paulina.";
			case EVIL -> "Paulina found the necklace in her bag. She's acting weird... and Sam is glaring at her.";
			default -> "Paulina keeps checking her phone and yawning. Sam is glaring at her from across the room...";
		};
		p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.LIGHT_PURPLE), false);
	}

	private static void glitch(ServerPlayer p, ServerLevel w) {
		if (w.random.nextBoolean()) {
			p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, 60, 0, false, false));
			p.displayClientMessage(Component.literal("Whoa! Your powers glitched and you turned invisible!").withStyle(ChatFormatting.AQUA), true);
		} else {
			p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 20, 0, false, false));
			p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 80, 0, false, false));
			p.displayClientMessage(Component.literal("Whoa! Your powers glitched and you started floating!").withStyle(ChatFormatting.AQUA), true);
		}
		w.sendParticles(GhostPowers.GREEN, p.getX(), p.getY() + 1, p.getZ(), 20, 0.4, 0.8, 0.4, 0.04);
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.6f);
	}

	// ------------------------------------------------------------ scenery

	private static void spawnStoryGhosts(ServerPlayer p, int n, String tag) {
		ServerLevel w = p.serverLevel();
		for (int i = 0; i < n; i++) {
			var g = ModEntities.HOSTILE_GHOST.create(w);
			if (g == null) continue;
			double a = i * Math.PI * 2 / Math.max(1, n) + w.random.nextDouble();
			g.moveTo(p.getX() + Math.cos(a) * 4, p.getY() + 1, p.getZ() + Math.sin(a) * 4, 0, 0);
			g.addTag(tag);
			if (tag.equals("phantom_story_trap")) g.setCustomName(Component.literal("Escaped Ghost"));
			w.addFreshEntity(g);
			w.sendParticles(GhostPowers.GREEN, g.getX(), g.getY() + 1, g.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
		}
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1f, 1.2f);
	}

	/** A story character (standing still until the story lets them move). Only one per tag. */
	private static TownspersonEntity spawnNpc(ServerLevel w, Vec3 at, String name, String tag, boolean showName, int look) {
		return DanceWardrobeState.initialize(spawnNpcBeforeWardrobe(w, at, name, tag, showName, look), tag);
	}

	private static TownspersonEntity spawnNpcBeforeWardrobe(ServerLevel w, Vec3 at, String name, String tag, boolean showName, int look) {
		if (!w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(at)).inflate(64), v -> v.getTags().contains(tag)).isEmpty()) return null;
		var v = ModEntities.TOWNSPERSON.create(w);
		if (v == null) return null;
		v.setVariant(look);
		at = clearSpot(w, at);
		v.moveTo(at.x, at.y, at.z, w.random.nextFloat() * 360f, 0f);
		v.setCustomName(Component.literal(name));
		v.setCustomNameVisible(showName);
		v.setPersistenceRequired();
		v.setNoAi(true);
		v.addTag(tag);
		v.addTag("phantom_story_npc");
		w.addFreshEntity(v);
		return v;
	}

	/** The nearest spot to stand on (solid ground, two blocks of room) so people don't end up inside trees or walls. */
	private static Vec3 clearSpot(ServerLevel w, Vec3 at) {
		BlockPos base = BlockPos.containing(at);
		for (int r = 0; r <= 5; r++)
			for (int dx = -r; dx <= r; dx++)
				for (int dz = -r; dz <= r; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
					for (int dy : new int[]{0, 1, -1}) {
						BlockPos q = base.offset(dx, dy, dz);
						if (w.getBlockState(q).getCollisionShape(w, q).isEmpty() && w.getBlockState(q.above()).getCollisionShape(w, q.above()).isEmpty()
								&& w.getBlockState(q).getFluidState().isEmpty() && !w.getBlockState(q.below()).getCollisionShape(w, q.below()).isEmpty()
								&& !(w.getBlockState(q.below()).getBlock() instanceof net.minecraft.world.level.block.LeavesBlock))
							return new Vec3(q.getX() + (r == 0 ? at.x - Math.floor(at.x) : 0.5), q.getY(), q.getZ() + (r == 0 ? at.z - Math.floor(at.z) : 0.5));
					}
				}
		return at;
	}

	private static void spawnFriend(ServerLevel w, BlockPos c) {
		spawnNpc(w, AmityPark.schoolDoor(c).add(-4, 0, 1.5), "Sam (your friend)", "phantom_story_friend", true, TownspersonEntity.LENA);
	}

	private static void spawnTeacher(ServerLevel w, BlockPos c) {
		spawnNpc(w, AmityPark.schoolDoor(c).add(0, 0, 2), "Mr. Lancer (teacher)", "phantom_story_teacher", true, TownspersonEntity.PEMBERTON);
	}

	private static void spawnDad(ServerLevel w, BlockPos c) {
		spawnNpc(w, AmityPark.schoolDoor(c).add(7, 0, 6), "Dad", "phantom_story_dad", true, TownspersonEntity.OWEN);
	}

	private static void spawnTucker(ServerLevel w, BlockPos c) {
		spawnNpc(w, AmityPark.schoolDoor(c).add(4, 0, 5), "Tucker", "phantom_story_tucker", true, TownspersonEntity.LEON);
	}

	/** Paulina and Sam in the girls' bathroom (they leave the dance floor). */
	private static void spawnBathroom(ServerLevel w, BlockPos c) {
		Vec3 f = AmityPark.danceFloor(c);
		for (var v : w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(f)).inflate(12),
				v -> v.getTags().contains("phantom_dance_date") || v.getTags().contains("phantom_dance_sam"))) v.discard();
		Vec3 b = AmityPark.bathroom(c);
		spawnNpc(w, b.add(1, 0, -2), "Paulina", "phantom_bath_paulina", true, TownspersonEntity.TIFFANY);
		var sam = spawnNpc(w, b.add(1, 0, 2), "Sam", "phantom_bath_sam", true, TownspersonEntity.LENA);
		if (sam != null) sam.addTag("phantom_dance_sam");
	}

	/** The lab jumpsuit hangs by the consoles until you've got all of it. */
	private static void placeJumpsuit(ServerLevel w, ServerPlayer p, BlockPos c) {
		placeOutfit(w, p, AmityPark.labConsoles(c).add(0, 0, -1.5), ModItems.JUMPSUIT_TOP, ModItems.JUMPSUIT_PANTS, ModItems.JUMPSUIT_BOOTS);
	}

	/** Glowing clothes waiting at a spot until you've picked up (or put on) all of them. */
	private static void placeOutfit(ServerLevel w, ServerPlayer p, Vec3 at, net.minecraft.world.item.Item... parts) {
		if (!near(p, at, 48)) return;
		at = clearSpot(w, at);
		for (int i = 0; i < parts.length; i++) {
			net.minecraft.world.item.Item part = parts[i];
			if (has(p, part) || p.getInventory().armor.stream().anyMatch(st -> st.is(part))) continue;
			if (!w.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(BlockPos.containing(at)).inflate(6), e -> e.getItem().is(part)).isEmpty()) continue;
			var item = new net.minecraft.world.entity.item.ItemEntity(w, at.x + (i - 1) * 0.6, at.y + 0.3, at.z, new ItemStack(part), 0, 0, 0);
			item.setUnlimitedLifetime();
			item.setGlowingTag(true);
			w.addFreshEntity(item);
		}
	}

	private static void lancerLine(ServerPlayer p, int n) {
		String line = switch (n) {
			case 1 -> "Mr. Lancer: \"Ah, Mr. Fenton. Your child has been... disruptive. Desks floating! Walls with holes in them!\"";
			case 3 -> "You (as your dad): \"MY kid? Nah! Best kid in Amity Park! Probably a ghost did it. Give 'em another chance!\"";
			case 5 -> "Mr. Lancer: \"Hmm. You ARE very... enthusiastic. Very well. No detention. THIS time.\"";
			case 7 -> "Mr. Lancer walks off. You slip out of your dad's body. He blinks: \"...Why am I at the school?\"";
			default -> null;
		};
		if (line != null) p.displayClientMessage(Component.literal(line).withStyle(n == 7 ? ChatFormatting.GRAY : ChatFormatting.LIGHT_PURPLE), false);
	}

	/** What you overhear in the girls' bathroom. */
	private static void bathroomLine(ServerPlayer p, GhostData d) {
		String date = d.storyPath == HUNTER ? "Dash" : p.getName().getString();
		String line = switch (d.storyCount) {
			case 2 -> "Paulina: \"Ugh, this dance is SO lame. And I came with " + date + ". Can you believe it?\"";
			case 6 -> "Sam: \"Then why did you even say yes?\"";
			case 10 -> "Paulina: \"For the necklace, duh! I was going to dump " + date + " right after the slow dance.\"";
			case 14 -> "Sam: \"You were going to WHAT? That's so cruel! You are SO shallow!\"";
			case 18 -> "Paulina: \"Whatever. Here, you can have this tacky necklace. It's SO not my style.\"";
			case 22 -> "Sam puts on the necklace. Sam: \"Fine! I'll keep it. And YOU can keep your stupid... SHALLOW... ATTITUDE!\"";
			default -> null;
		};
		if (line != null) p.displayClientMessage(Component.literal(line).withStyle(d.storyCount == 22 ? ChatFormatting.RED : ChatFormatting.LIGHT_PURPLE), false);
	}

	private static void spawnPaigeInPark(ServerLevel w, BlockPos c) {
		spawnNpc(w, AmityPark.parkGate(c), "Paulina", "phantom_paige_park", true, TownspersonEntity.TIFFANY);
	}

	/** The glowing amulet waiting by the pond (unless you've got it, or it's already there). */
	private static void placeAmulet(ServerLevel w, ServerPlayer p, Vec3 at) {
		if (has(p, ModItems.RAGE_AMULET) || !near(p, at, 64)) return;
		if (!w.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(BlockPos.containing(at)).inflate(6), e -> e.getItem().is(ModItems.RAGE_AMULET)).isEmpty()) return;
		var item = new net.minecraft.world.entity.item.ItemEntity(w, at.x, at.y + 0.3, at.z, new ItemStack(ModItems.RAGE_AMULET), 0, 0, 0);
		item.setUnlimitedLifetime();
		item.setGlowingTag(true);
		w.addFreshEntity(item);
	}

	/** The dance around the park fountain: your date and a few classmates. */
	private static void spawnDance(ServerLevel w, BlockPos c) {
		Vec3 f = AmityPark.danceFloor(c);
		for (var v : w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(f)).inflate(64), v -> v.getTags().contains("phantom_paige_park"))) v.discard();
		if (!w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(f)).inflate(24), v -> v.getTags().contains("phantom_dance")).isEmpty()) return;
		int[] looks = {TownspersonEntity.TIFFANY, TownspersonEntity.LENA, TownspersonEntity.LEON, TownspersonEntity.MARCUS, TownspersonEntity.JASMINE, TownspersonEntity.OWEN};
		for (int i = 0; i < looks.length; i++) {
			var v = ModEntities.TOWNSPERSON.create(w);
			if (v == null) continue;
			v.setVariant(looks[i]);
			v.setDancing(true);
			String[] names = TownspersonEntity.NAMES;
			double a = i * Math.PI * 2 / looks.length;
			v.moveTo(f.x + Math.cos(a) * 3.5, f.y, f.z + Math.sin(a) * 3.5, (float) Math.toDegrees(a) + 90f, 0f);
			v.setCustomName(Component.literal(i == 0 ? "Paulina" : i == 2 ? "Tucker" : names[looks[i]]));
			v.setCustomNameVisible(i < 3);
			v.setPersistenceRequired();
			v.setNoAi(true);
			v.addTag("phantom_dance");
			v.addTag("phantom_story_npc");
			if (i == 0) v.addTag("phantom_dance_date");
			if (i == 1) v.addTag("phantom_dance_sam");
			w.addFreshEntity(v);
		}
	}

	/** Sam loses her temper in the girls' bathroom... and the dragon smashes out of the school. */
	private static void startWyvern(ServerPlayer p, BlockPos c) {
		ServerLevel w = p.serverLevel();
		Vec3 from = AmityPark.bathroom(c);
		for (var v : w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(from)).inflate(32),
				v -> v.getTags().contains("phantom_dance_sam"))) {
			from = v.position();
			v.discard();
		}
		p.displayClientMessage(Component.literal("The necklace flares red as Sam gets angrier and angrier... and she TRANSFORMS!").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), false);
		p.displayClientMessage(Component.literal("CRASH! A huge dragon bursts out of the bathroom and smashes its way outside the school!").withStyle(ChatFormatting.RED), false);
		w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, from.x, from.y + 1, from.z, 1, 0, 0, 0, 0);
		w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, from.x, from.y + 1, from.z, 80, 1.2, 1.2, 1.2, 0.2);
		w.playSound(null, from.x, from.y, from.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2f, 0.8f);
		spawnWyvern(w, c, p, AmityPark.schoolDoor(c).add(0, 8, 12));
	}

	private static void spawnWyvern(ServerLevel w, BlockPos c, ServerPlayer p, Vec3 at) {
		RageWyvernEntity wy = ModEntities.RAGE_WYVERN.create(w);
		if (wy == null) return;
		wy.moveTo(at.x, at.y + 1, at.z, 0f, 0f);
		wy.addTag(RageWyvernEntity.STORY_TAG);
		wy.setWearer("Sam", TownspersonEntity.LENA);
		wy.setCustomName(Component.literal("Sam (Dragon)"));
		wy.setHome(BlockPos.containing(AmityPark.schoolDoor(c).add(0, 0, 14)).above(6), 26f);
		wy.setTarget(p);
		w.addFreshEntity(wy);
		w.sendParticles(ParticleTypes.FLASH, at.x, at.y + 1, at.z, 1, 0, 0, 0, 0);
		w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 1, at.z, 120, 1.2, 1.5, 1.2, 0.15);
		w.playSound(null, at.x, at.y, at.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.5f, 1.1f);
		p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 15));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("DRAGON!").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Sam turned into a dragon!").withStyle(ChatFormatting.GRAY)));
		// the other dancers run for it
		for (var v : w.getEntitiesOfClass(TownspersonEntity.class, new AABB(BlockPos.containing(at)).inflate(24),
				v -> v.getTags().contains("phantom_dance") && !v.getTags().contains("phantom_dance_sam"))) {
			v.setDancing(false);
			v.setNoAi(false);
		}
	}

	/** The Box Ghost, crashing around outside the Quick Stop (a little weaker in the story). */
	private static void spawnBoxGhost(ServerPlayer p, BlockPos c) {
		ServerLevel w = p.serverLevel();
		if (w != p.getServer().overworld()) return;
		Vec3 at = AmityPark.store(c);
		if (!w.getEntitiesOfClass(com.phantompowers.entity.CrateKingEntity.class, new AABB(BlockPos.containing(at)).inflate(64), e -> e.getTags().contains("phantom_story_box")).isEmpty()) return;
		var k = ModEntities.CRATE_KING.create(w);
		if (k == null) return;
		k.moveTo(at.x, at.y + 1, at.z + 3, 0f, 0f);
		k.addTag("phantom_story_box");
		var hp = k.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
		if (hp != null) hp.setBaseValue(120);
		k.setHealth(120);
		k.setHome(BlockPos.containing(at), 16f);
		k.setTarget(p);
		w.addFreshEntity(k);
		w.sendParticles(GhostPowers.GREEN, k.getX(), k.getY() + 1, k.getZ(), 60, 0.8, 1, 0.8, 0.1);
	}

	/** The Collector: chasing you (round one, untouchable) or ready for the real fight in the park. */
	private static void spawnCollector(ServerPlayer p, BlockPos c, boolean chase) {
		ServerLevel w = p.serverLevel();
		if (w != p.getServer().overworld()) return;
		if (!chase && p.position().distanceToSqr(AmityPark.parkMeadow(c)) > 48 * 48) return;
		if (!w.getEntitiesOfClass(com.phantompowers.entity.CollectorEntity.class, p.getBoundingBox().inflate(80), e -> e.storyMode() && e.chasing() == chase).isEmpty()) return;
		var col = ModEntities.COLLECTOR.create(w);
		if (col == null) return;
		Vec3 at;
		if (chase) {
			Vec3 back = p.getViewVector(1f).multiply(-1, 0, -1);
			if (back.lengthSqr() < 1.0E-4) back = new Vec3(1, 0, 0);
			at = p.position().add(back.normalize().scale(8)).add(0, 2, 0);
			col.addTag(com.phantompowers.entity.CollectorEntity.CHASE_TAG);
		} else {
			at = AmityPark.parkMeadow(c).add(0, 2, 0);
			col.setHome(BlockPos.containing(AmityPark.parkMeadow(c)).above(2), 28f);
		}
		col.moveTo(at.x, at.y, at.z, 0f, 0f);
		col.addTag(com.phantompowers.entity.CollectorEntity.STORY_TAG);
		col.setTarget(p);
		w.addFreshEntity(col);
		w.sendParticles(GhostPowers.GREEN, at.x, at.y + 1, at.z, 70, 0.6, 1, 0.6, 0.1);
		w.playSound(null, at.x, at.y, at.z, ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2f, 0.6f);
		p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 15));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Skulker").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(chase ? "\"Such a RARE specimen...\"" : "\"Now, where were we?\"").withStyle(ChatFormatting.GRAY)));
	}

	/** You made it to the Ghost Lab: the Collector backs off (for now). */
	private static void callOffChase(ServerLevel w, ServerPlayer p) {
		for (var col : w.getEntitiesOfClass(com.phantompowers.entity.CollectorEntity.class, p.getBoundingBox().inflate(96), com.phantompowers.entity.CollectorEntity::chasing)) {
			w.sendParticles(GhostPowers.GREEN, col.getX(), col.getY() + 1, col.getZ(), 60, 0.6, 1, 0.6, 0.1);
			col.discard();
		}
		p.displayClientMessage(Component.literal("Skulker: \"Hide, then. I can wait. Every hunt ends with a trophy...\"").withStyle(ChatFormatting.GOLD), false);
	}

	/** The rare snow fox in the park. */
	private static void spawnFox(ServerLevel w, BlockPos c) {
		Vec3 at = AmityPark.parkMeadow(c);
		if (!w.getEntitiesOfClass(net.minecraft.world.entity.animal.Fox.class, new AABB(BlockPos.containing(at)).inflate(80), f -> f.getTags().contains("phantom_story_fox")).isEmpty()) return;
		var fox = net.minecraft.world.entity.EntityType.FOX.create(w);
		if (fox == null) return;
		fox.setVariant(net.minecraft.world.entity.animal.Fox.Type.SNOW);
		at = clearSpot(w, at);
		fox.moveTo(at.x, at.y, at.z, 0f, 0f);
		fox.setGlowingTag(true);   // easy to spot, even at night
		fox.setCustomName(Component.literal("Rare Snow Fox"));
		fox.setCustomNameVisible(true);
		fox.setPersistenceRequired();
		fox.setInvulnerable(true);
		fox.addTag("phantom_story_fox");
		w.addFreshEntity(fox);
	}

	/** Chef Ghoulash bursts out of the cafeteria kitchen (unless she's already around). Round one: she escapes when hurt. */
	private static void spawnChef(ServerPlayer p, boolean announce, boolean roundOne) {
		ServerLevel w = p.serverLevel();
		if (w != p.getServer().overworld()) return;
		BlockPos c = AmityPark.state(p.getServer()).center;
		Vec3 at = AmityPark.cafeteria(c);
		if (p.position().distanceToSqr(at) > 24 * 24) return;
		if (!w.getEntitiesOfClass(ChefGhoulashEntity.class, new AABB(BlockPos.containing(at)).inflate(64), ChefGhoulashEntity::storyMode).isEmpty()) return;
		ChefGhoulashEntity chef = ModEntities.CHEF_GHOULASH.create(w);
		if (chef == null) return;
		Vec3 kitchen = AmityPark.cafeteriaKitchen(c);
		chef.moveTo(kitchen.x, kitchen.y + 0.5, kitchen.z, 90f, 0f);
		chef.addTag(ChefGhoulashEntity.STORY_TAG);
		if (roundOne) chef.addTag(ChefGhoulashEntity.ROUND1_TAG);
		chef.setHome(BlockPos.containing(at).above(), 13f);
		chef.setTarget(p);
		w.addFreshEntity(chef);
		w.sendParticles(GhostPowers.GREEN, chef.getX(), chef.getY() + 1, chef.getZ(), 80, 0.8, 1.2, 0.8, 0.1);
		w.playSound(null, chef.getX(), chef.getY(), chef.getZ(), ModSounds.GHOSTLY_WAIL, SoundSource.HOSTILE, 2f, 0.7f);
		if (announce) {
			p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 15));
			p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Lunch Lady").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
			p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(roundOne ? "\"WHO CHANGED MY MENU?!\"" : "\"Lunch is SERVED!\"").withStyle(ChatFormatting.GRAY)));
		}
	}

	// ------------------------------------------------------- story events

	/** Moves everyone near {@code at} who's on {@code goal} past it. */
	private static void advanceNearby(ServerLevel w, ServerPlayer by, Entity at, String goalName, double r) {
		GhostState st = GhostState.of(w.getServer());
		for (ServerPlayer p : w.getPlayers(sp -> sp == by || sp.distanceToSqr(at) < r * r)) {
			GhostData d = st.data(p.getUUID());
			if (goal(d).equals(goalName)) {
				d.storyCount = 1;
				st.setDirty();
			}
		}
	}

	/** Round one is over: Chef Ghoulash got away. */
	public static void onChefEscaped(ServerLevel w, ChefGhoulashEntity chef) {
		advanceNearby(w, null, chef, CHEF1, 48);
	}

	/** Something got sucked into a Thermos. */
	public static void onTrapped(ServerLevel w, ServerPlayer by, Entity ghost) {
		if (ghost.getTags().contains("phantom_ep_boss")) {
			GhostState st = GhostState.of(w.getServer());
			for (ServerPlayer p : w.getPlayers(sp -> sp == by || sp.distanceToSqr(ghost) < 64 * 64)) {
				GhostData d = st.data(p.getUUID());
				if (goal(d).equals(Episodes.BOSS) || goal(d).equals(Episodes.TRAP)) {
					d.storyCount = 1;
					st.setDirty();
				}
			}
			return;
		}
		if (ghost instanceof ChefGhoulashEntity chef && chef.storyMode()) {
			GhostState st = GhostState.of(w.getServer());
			for (ServerPlayer p : w.getPlayers(sp -> sp == by || sp.distanceToSqr(ghost) < 48 * 48)) {
				GhostData d = st.data(p.getUUID());
				// trapped while still on "until she's dazed": skip ahead to the trapping step and count it
				if (goal(d).equals(CHEF_DAZED)) d.storyStep++;
				if (goal(d).equals(CHEF_TRAPPED)) d.storyCount = 1;
				st.setDirty();
			}
			for (var g : w.getEntitiesOfClass(com.phantompowers.entity.HostileGhostEntity.class, ghost.getBoundingBox().inflate(40),
					e -> e.getTags().contains("phantom_kitchen"))) {
				w.sendParticles(ParticleTypes.SOUL, g.getX(), g.getY() + 1, g.getZ(), 12, 0.3, 0.5, 0.3, 0.03);
				g.discard();
			}
			return;
		}
		if (ghost instanceof com.phantompowers.entity.CollectorEntity col && col.storyMode()) {
			GhostState st = GhostState.of(w.getServer());
			for (ServerPlayer p : w.getPlayers(sp -> sp == by || sp.distanceToSqr(ghost) < 64 * 64)) {
				GhostData d = st.data(p.getUUID());
				if (goal(d).equals(COLLECTOR_DAZED)) d.storyStep++;
				if (goal(d).equals(COLLECTOR_TRAPPED)) d.storyCount = 1;
				st.setDirty();
			}
			if (by != null) {
				ItemStack tablet = new ItemStack(Items.MAP);
				tablet.setHoverName(Component.literal("Sam's Tablet"));
				give(by, tablet);
				by.displayClientMessage(Component.literal("Skulker dropped Sam's tablet! You got it back.").withStyle(ChatFormatting.GREEN), false);
			}
			return;
		}
		if (ghost.getTags().contains("phantom_story_box")) {
			advanceNearby(w, by, ghost, BOX, 64);
			return;
		}
		if (ghost instanceof AbstractGhostEntity && by != null) {
			GhostState st = GhostState.of(w.getServer());
			GhostData d = st.data(by.getUUID());
			if (goal(d).equals(TRAP_ANY)) {
				d.storyCount = 1;
				st.setDirty();
			}
		}
	}

	/** The amulet came off the wyvern. */
	public static void onAmuletPulled(ServerLevel w, ServerPlayer by, Entity wyvern) {
		GhostState st = GhostState.of(w.getServer());
		for (ServerPlayer p : w.getPlayers(sp -> sp == by || sp.distanceToSqr(wyvern) < 64 * 64)) {
			GhostData d = st.data(p.getUUID());
			if (goal(d).equals(WYVERN_DAZED)) d.storyStep++;
			if (goal(d).equals(AMULET_PULLED)) d.storyCount = 1;
			st.setDirty();
		}
		// Sam is back (the dragon spawns her): tag her so "check on Paige" can find her
		for (var v : w.getEntitiesOfClass(TownspersonEntity.class, wyvern.getBoundingBox().inflate(6), v -> v.getTags().contains("phantom_dance")
				&& v.getCustomName() != null && v.getCustomName().getString().startsWith("Sam"))) {
			v.addTag("phantom_paige_saved");
			v.setNoAi(true);
			v.setCustomNameVisible(true);
		}
	}

	/** Ghost kills count for "destroy the ghosts" objectives. */
	public static void onDeath(LivingEntity victim, DamageSource source) {
		if (victim.getTags().contains("phantom_ep_minion") && victim.level() instanceof ServerLevel ew) {
			GhostState st = GhostState.of(ew.getServer());
			for (ServerPlayer p : ew.getPlayers(sp -> sp.distanceToSqr(victim) < 64 * 64 || sp == source.getEntity())) {
				GhostData d = st.data(p.getUUID());
				if (!goal(d).equals(Episodes.KILL)) continue;
				d.storyCount++;
				st.setDirty();
				Episodes.S es = Episodes.step(d.storyMission, d.storyStep);
				if (es != null) p.displayClientMessage(Component.literal("Defeated: " + Math.min(es.n(), d.storyCount) + "/" + es.n()).withStyle(ChatFormatting.AQUA), true);
				send(p, d, false);
			}
			return;
		}
		if (!(victim instanceof AbstractGhostEntity)) return;
		Entity killer = source.getEntity();
		if (victim.getTags().contains("phantom_story_box") && victim.level() instanceof ServerLevel w) {
			advanceNearby(w, killer instanceof ServerPlayer sp ? sp : null, victim, BOX, 64);
			return;
		}
		if (!(killer instanceof ServerPlayer p)) return;
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (goal(d).equals(KILL3)) {
			d.storyCount++;
			st.setDirty();
			p.displayClientMessage(Component.literal("Ghosts destroyed: " + Math.min(3, d.storyCount) + "/3").withStyle(ChatFormatting.AQUA), true);
			send(p, d, false);
		}
	}

	// ------------------------------------------------------------ episodes (missions 5+, and the specials)

	/** On a mission right now (a story mission or a special)? */
	static boolean active(GhostData d) {
		return (d.storyMission >= 1 && d.storyMission <= MISSIONS) || Episodes.special(d.storyMission);
	}

	/** Ghost hunters have no ghost powers: power objectives become "suit up" for them. */
	private static String epText(int path, Episodes.S s) {
		if (path == HUNTER && s.kind().equals(Episodes.POWER))
			return s.id().equals(Episodes.HUMAN) ? "Take the suit off (press B) and blend in" : "Suit up! (press B)";
		return s.text();
	}

	private static boolean inZone(ServerPlayer p) {
		return p.level().dimension().equals(PortalLogic.GHOST_ZONE);
	}

	/** A spot in Amity Park (the bigger buildings are out in the new neighbourhoods). */
	static Vec3 place(Episodes.P where, BlockPos c) {
		return switch (where) {
			case LAB_DOOR -> AmityPark.labHouseDoor(c);
			case LAB -> Vec3.atBottomCenterOf(AmityPark.lab(c));
			case CONSOLES -> AmityPark.labConsoles(c);
			case TOWER -> new Vec3(c.getX() + 30.5, c.getY() + 22, c.getZ() - 33.5);
			case SCHOOL -> AmityPark.schoolDoor(c);
			case CAFETERIA -> AmityPark.cafeteria(c);
			case DANCE_HALL -> AmityPark.danceFloor(c);
			case PARK_GATE -> AmityPark.parkGate(c);
			case FOUNTAIN -> AmityPark.parkFountain(c);
			case POND -> AmityPark.parkPond(c);
			case MEADOW -> AmityPark.parkMeadow(c);
			case STORE -> AmityPark.store(c);
			case LIBRARY -> AmityPark.library(c);
			case DINER -> new Vec3(c.getX() - 37.5, c.getY(), c.getZ() - 12.5);
			case TOWN_HALL -> new Vec3(c.getX() - 79.5, c.getY(), c.getZ() - 11.5);
			case APARTMENTS -> new Vec3(c.getX() - 31.5, c.getY(), c.getZ() + 9.5);
			case ENTRANCE -> AmityPark.entrance(c);
			case MANSION -> new Vec3(c.getX() - 197.5, c.getY(), c.getZ() - 178.5);
			case VLADCO -> new Vec3(c.getX() + 26.5, c.getY(), c.getZ() - 178.5);
			case AXION -> new Vec3(c.getX() + 138.5, c.getY(), c.getZ() - 178.5);
			case HOSPITAL -> new Vec3(c.getX() - 135.5, c.getY(), c.getZ() - 178.5);
			case MUSEUM -> new Vec3(c.getX() - 197.5, c.getY(), c.getZ() - 66.5);
			case MALL -> new Vec3(c.getX() - 78.5, c.getY(), c.getZ() - 178.5);
			case CINEMA -> new Vec3(c.getX() + 138.5, c.getY(), c.getZ() - 118.5);
			case LAKE -> new Vec3(c.getX() + 200.5, c.getY(), c.getZ() + 138.5);
			case GARDENS -> new Vec3(c.getX() + 200.5, c.getY(), c.getZ() + 200.5);
			case WAREHOUSE -> new Vec3(c.getX() - 197.5, c.getY(), c.getZ() - 118.5);
			case POOL -> new Vec3(c.getX() - 197.5, c.getY(), c.getZ() + 45.5);
			case FIRE_STATION -> new Vec3(c.getX() + 200.5, c.getY(), c.getZ() - 178.5);
			default -> null;
		};
	}

	/** Is the player at this objective's spot (the Ghost Zone counts anywhere in it; "anywhere" always does)? */
	private static boolean atPlace(ServerPlayer p, Episodes.P where, BlockPos c, double r) {
		if (where == Episodes.P.ZONE) return inZone(p);
		if (where == Episodes.P.ANY) return true;
		Vec3 at = place(where, c);
		return at != null && near(p, at, r);
	}

	/** Where to put things for this objective: its spot, or near the player in the Ghost Zone / anywhere. */
	private static Vec3 spawnSpot(ServerPlayer p, Episodes.P where, BlockPos c, double ahead) {
		if (where == Episodes.P.ZONE || where == Episodes.P.ANY || place(where, c) == null || atPlace(p, where, c, 40)) {
			Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
			return p.position().add(look.scale(ahead));
		}
		return place(where, c).add(0, 0, 3);
	}

	private static java.util.List<Entity> epTagged(ServerLevel w, Vec3 around, String tag, double r) {
		return w.getEntitiesOfClass(Entity.class, new AABB(BlockPos.containing(around)).inflate(r), e -> e.getTags().contains(tag) && e.isAlive());
	}

	private static boolean epCheck(ServerPlayer p, GhostData d, BlockPos c) {
		Episodes.S s = Episodes.step(d.storyMission, d.storyStep);
		if (s == null) return false;
		return switch (s.kind()) {
			case Episodes.GO -> atPlace(p, s.place(), c, 10);
			case Episodes.ZONE -> inZone(p);
			case Episodes.TALK -> !epTagged(p.serverLevel(), p.position(), "phantom_ep_npc", 3.5).isEmpty();
			case Episodes.BOSS, Episodes.TRAP -> d.storyCount > 0;
			case Episodes.KILL, Episodes.STAY -> d.storyCount >= s.n();
			case Episodes.ITEM -> hasNamed(p, s.name());
			case Episodes.POWER -> d.storyPath == HUNTER
					? (s.id().equals(Episodes.HUMAN) ? !d.suitOn : d.suitOn)
					: switch (s.id()) {
						case Episodes.HUMAN -> !d.transformed;
						case Episodes.INVISIBLE -> d.invisible;
						case Episodes.INTANGIBLE -> d.intangible;
						case Episodes.FLY -> d.transformed && p.getAbilities().flying;
						default -> d.transformed;
					};
			default -> false;
		};
	}

	private static boolean hasNamed(ServerPlayer p, String name) {
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
			ItemStack st = p.getInventory().getItem(i);
			if (!st.isEmpty() && st.hasCustomHoverName() && st.getHoverName().getString().equals(name)) return true;
		}
		return false;
	}

	private static void epStarted(ServerPlayer p, GhostData d, BlockPos c) {
		Episodes.S s = Episodes.step(d.storyMission, d.storyStep);
		if (s == null) return;
		ServerLevel w = p.serverLevel();
		switch (s.kind()) {
			case Episodes.TALK -> {
				for (Entity e : epTagged(p.getServer().overworld(), Vec3.atCenterOf(c), "phantom_ep_npc", 300)) e.discard();
				for (Entity e : epTagged(w, p.position(), "phantom_ep_npc", 200)) e.discard();
				epNpc(p, s, c);
			}
			case Episodes.BOSS -> {
				// whoever you fought before slips away
				for (Entity e : epTagged(w, p.position(), "phantom_ep_boss", 160)) {
					w.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 1, e.getZ(), 12, 0.4, 0.6, 0.4, 0.02);
					e.discard();
				}
				if (atPlace(p, s.place(), c, 40)) spawnEpBoss(p, s, c);
			}
			case Episodes.KILL -> {
				if (atPlace(p, s.place(), c, 30)) spawnEpMinions(p, s, c, s.n());
			}
			case Episodes.ITEM -> placeEpItem(p, s, c);
			case Episodes.TRAP -> p.displayClientMessage(Component.literal(d.storyPath == HUNTER || has(p, ModItems.THERMOS)
					? "Aim the Thermos at the weakened ghost and right-click!"
					: "You need a Thermos! There's one in the Ghost Lab gear locker.").withStyle(ChatFormatting.AQUA), true);
			default -> {}
		}
	}

	private static void epUpkeep(ServerPlayer p, GhostData d, GhostState st, BlockPos c, long t) {
		Episodes.S s = Episodes.step(d.storyMission, d.storyStep);
		if (s == null) return;
		ServerLevel w = p.serverLevel();
		switch (s.kind()) {
			case Episodes.TALK -> {
				if (t % 60 == 0) epNpc(p, s, c);
			}
			case Episodes.BOSS -> {
				var bosses = epTagged(w, p.position(), "phantom_ep_boss", 96);
				if (bosses.isEmpty()) {
					if (t % 40 == 0 && d.storyCount == 0 && atPlace(p, s.place(), c, 40)) spawnEpBoss(p, s, c);
				} else if (bosses.get(0) instanceof LivingEntity boss) {
					if (!boss.getTags().contains("phantom_ep_dazed") && boss.getHealth() <= boss.getMaxHealth() * 0.25f) dazeBoss(boss);
					if (boss.getTags().contains("phantom_ep_dazed") && d.storyCount == 0) {
						d.storyCount = 1;
						st.setDirty();
					}
				}
			}
			case Episodes.TRAP -> {
				if (t % 20 == 0 && d.storyCount == 0 && epTagged(w, p.position(), "phantom_ep_boss", 96).isEmpty()) {
					d.storyCount = 1;   // it's gone (trapped by someone else, or finished off)
					st.setDirty();
				}
			}
			case Episodes.KILL -> {
				if (t % 20 == 0 && d.storyCount < s.n() && atPlace(p, s.place(), c, 30)
						&& epTagged(w, p.position(), "phantom_ep_minion", 64).isEmpty()) spawnEpMinions(p, s, c, s.n() - d.storyCount);
			}
			case Episodes.ITEM -> {
				if (t % 40 == 0) placeEpItem(p, s, c);
			}
			case Episodes.STAY -> {
				if (atPlace(p, s.place(), c, 7)) {
					d.storyCount++;
					st.setDirty();
					if (d.storyCount % 4 == 0) w.sendParticles(GhostPowers.GREEN, p.getX(), p.getY() + 1, p.getZ(), 6, 0.4, 0.6, 0.4, 0.01);
				} else if (t % 40 == 0 && atPlace(p, s.place(), c, 30)) {
					p.displayClientMessage(Component.literal("Get a little closer!").withStyle(ChatFormatting.YELLOW), true);
				}
			}
			default -> {}
		}
	}

	private static void epNpc(ServerPlayer p, Episodes.S s, BlockPos c) {
		ServerLevel w = s.place() == Episodes.P.ZONE || s.place() == Episodes.P.ANY ? p.serverLevel() : p.getServer().overworld();
		if (s.place() == Episodes.P.ZONE && !inZone(p)) return;
		Vec3 at = spawnSpot(p, s.place(), c, 4);
		if (!epTagged(w, at, "phantom_ep_npc", 64).isEmpty()) return;
		var v = spawnNpc(w, at, s.name(), "phantom_ep_npc", true, s.look());
		if (v != null) v.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
	}

	/** Create one of the mod's (or Minecraft's) creatures by id. */
	private static Entity epCreate(ServerLevel w, String id) {
		var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(new net.minecraft.resources.ResourceLocation(id));
		return type == null ? null : type.create(w);
	}

	private static void spawnEpBoss(ServerPlayer p, Episodes.S s, BlockPos c) {
		ServerLevel w = p.serverLevel();
		if (!epTagged(w, p.position(), "phantom_ep_boss", 96).isEmpty()) return;
		if (w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
			p.displayClientMessage(Component.literal("Ghosts can't appear on Peaceful! Turn the difficulty up to Easy or higher for this mission.").withStyle(ChatFormatting.RED), true);
			return;
		}
		Entity e = epCreate(w, s.id());
		if (!(e instanceof LivingEntity boss)) return;
		Vec3 at = clearSpot(w, spawnSpot(p, s.place(), c, 7));
		boss.moveTo(at.x, at.y + (boss instanceof AbstractGhostEntity ? 1 : 0), at.z, p.getYRot() + 180f, 0f);
		var hp = boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
		if (hp != null) hp.setBaseValue(s.n());
		boss.setHealth(boss.getMaxHealth());
		boss.setCustomName(Component.literal(s.name()));
		boss.setCustomNameVisible(true);
		boss.addTag("phantom_ep_boss");
		if (boss instanceof Mob m) {
			m.setPersistenceRequired();
			m.setTarget(p);
		}
		if (boss instanceof AbstractGhostEntity g) g.setHome(BlockPos.containing(at), 24f);
		w.addFreshEntity(boss);
		w.sendParticles(ParticleTypes.FLASH, at.x, at.y + 1, at.z, 1, 0, 0, 0, 0);
		w.sendParticles(GhostPowers.GREEN, at.x, at.y + 1, at.z, 60, 0.8, 1.2, 0.8, 0.1);
		w.playSound(null, at.x, at.y, at.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6f, 1.4f);
		p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 40, 10));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(s.name()).withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Weaken it, then trap it!").withStyle(ChatFormatting.GRAY)));
	}

	private static void spawnEpMinions(ServerPlayer p, Episodes.S s, BlockPos c, int n) {
		ServerLevel w = p.serverLevel();
		if (w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
			p.displayClientMessage(Component.literal("Ghosts can't appear on Peaceful! Turn the difficulty up to Easy or higher for this mission.").withStyle(ChatFormatting.RED), true);
			return;
		}
		Vec3 base = spawnSpot(p, s.place(), c, 6);
		for (int i = 0; i < n; i++) {
			Entity e = epCreate(w, s.id());
			if (e == null) continue;
			double a = i * Math.PI * 2 / Math.max(1, n) + w.random.nextDouble();
			Vec3 at = clearSpot(w, base.add(Math.cos(a) * 4, 0, Math.sin(a) * 4));
			e.moveTo(at.x, at.y + (e instanceof AbstractGhostEntity ? 1 : 0), at.z, 0f, 0f);
			e.addTag("phantom_ep_minion");
			e.setGlowingTag(true);
			if (s.name() != null) e.setCustomName(Component.literal(s.name()));
			if (e instanceof Mob m) {
				m.setPersistenceRequired();
				m.setTarget(p);
			}
			w.addFreshEntity(e);
			w.sendParticles(GhostPowers.GREEN, at.x, at.y + 1, at.z, 20, 0.4, 0.6, 0.4, 0.05);
		}
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1f, 1.2f);
		p.displayClientMessage(Component.literal("Here they come!").withStyle(ChatFormatting.RED), true);
	}

	private static void placeEpItem(ServerPlayer p, Episodes.S s, BlockPos c) {
		if (hasNamed(p, s.name())) return;
		ServerLevel w = p.serverLevel();
		if (s.place() == Episodes.P.ZONE ? !inZone(p) : !atPlace(p, s.place(), c, 64)) return;
		Vec3 at = clearSpot(w, spawnSpot(p, s.place(), c, 3));
		if (!w.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(BlockPos.containing(at)).inflate(16),
				e -> e.getItem().getHoverName().getString().equals(s.name())).isEmpty()) return;
		var type = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(s.id()));
		ItemStack stack = new ItemStack(type);
		stack.setHoverName(Component.literal(s.name()).withStyle(ChatFormatting.GREEN));
		var item = new net.minecraft.world.entity.item.ItemEntity(w, at.x, at.y + 0.3, at.z, stack, 0, 0, 0);
		item.setUnlimitedLifetime();
		item.setGlowingTag(true);
		w.addFreshEntity(item);
	}

	/** An episode ghost has had enough: it slows right down and can be trapped. */
	private static void dazeBoss(LivingEntity boss) {
		boss.addTag("phantom_ep_dazed");
		boss.setHealth(Math.max(1f, Math.min(boss.getHealth(), boss.getMaxHealth() * 0.2f)));
		boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 20 * 600, 4, false, true));
		boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 20 * 600, 2, false, true));
		boss.setGlowingTag(true);
		if (boss instanceof Mob m) m.setTarget(null);
		boss.setCustomName(Component.literal((boss.getCustomName() == null ? boss.getName().getString() : boss.getCustomName().getString()) + " (weak!)"));
		if (boss.level() instanceof ServerLevel w) {
			w.sendParticles(ParticleTypes.WAX_ON, boss.getX(), boss.getY() + boss.getBbHeight(), boss.getZ(), 20, 0.5, 0.3, 0.5, 0.05);
			for (ServerPlayer p : w.getPlayers(p -> p.distanceToSqr(boss) < 64 * 64))
				p.displayClientMessage(Component.literal(boss.getName().getString() + " is worn out!").withStyle(ChatFormatting.YELLOW), true);
		}
	}

	/** Episode ghosts can't be finished off before they're weakened (then they can be trapped). */
	public static boolean allowDeath(LivingEntity e) {
		if (!e.getTags().contains("phantom_ep_boss") || e.getTags().contains("phantom_ep_dazed")) return true;
		dazeBoss(e);
		return false;
	}

	/** Clear away episode creatures nobody's current objective needs. */
	private static void epTidy(ServerPlayer p, GhostData d) {
		String g = goal(d);
		ServerLevel w = p.serverLevel();
		if (!g.equals(Episodes.BOSS) && !g.equals(Episodes.TRAP))
			for (Entity e : epTagged(w, p.position(), "phantom_ep_boss", 200)) e.discard();
		if (!g.equals(Episodes.KILL))
			for (Entity e : epTagged(w, p.position(), "phantom_ep_minion", 200)) e.discard();
		if (!g.equals(Episodes.TALK))
			for (Entity e : epTagged(w, p.position(), "phantom_ep_npc", 300)) e.discard();
	}

	private static void epRewards(ServerPlayer p, GhostData d, int mission) {
		give(p, new ItemStack(ModItems.SPECTRAL_SHARD, 2));
		give(p, new ItemStack(d.storyPath == HUNTER ? ModItems.GHOST_CORE : ModItems.ESSENCES[d.storyPath == EVIL ? GhostPowers.ESS_SHADE : GhostPowers.ESS_FRIENDLY]));
		Episodes.Ep ep = Episodes.get(mission);
		boolean big = ep != null && (Episodes.special(mission) || ep.title().contains("Part 2") || mission == Episodes.LAST);
		if (big) {
			give(p, new ItemStack(ModItems.PHANTOM_HEART));
			give(p, new ItemStack(ModItems.GHOST_CORE, 2));
		}
	}

	/** Play one of the TV movies or specials (your story waits until you're done). */
	public static void startSpecial(ServerPlayer p, int index) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (index < 0 || index >= Episodes.SPECIALS.size()) return;
		if (d.storyPath == NONE) {
			p.displayClientMessage(Component.literal("Pick a story path first (Story Mode), then you can play the movies and specials.").withStyle(ChatFormatting.YELLOW), false);
			return;
		}
		if (Episodes.special(d.storyMission)) {
			p.displayClientMessage(Component.literal("You're already playing a special. Finish it or leave it first.").withStyle(ChatFormatting.YELLOW), false);
			return;
		}
		if (d.possessing != null) GhostPowers.stopPossess(p, d, false);
		d.storyResumeMission = d.storyMission;
		d.storyResumeStep = d.storyStep;
		d.storyMission = Episodes.SPECIAL_BASE + index;
		d.storyStep = 0;
		d.storyCount = 0;
		st.setDirty();
		dismissExtras(p.getServer());
		epTidy(p, d);
		announce(p, d);
		stepStarted(p, d);
		send(p, d, false);
	}

	/** /story info: what the story thinks is going on (handy when something seems stuck). */
	public static void debug(ServerPlayer p) {
		GhostData d = GhostState.of(p.getServer()).data(p.getUUID());
		Episodes.S s = Episodes.step(d.storyMission, d.storyStep);
		BlockPos c = AmityPark.state(p.getServer()).center;
		String where = s == null || place(s.place(), c) == null ? "-" : (int) Math.sqrt(p.position().distanceToSqr(place(s.place(), c))) + " blocks away";
		p.displayClientMessage(Component.literal("Mission " + d.storyMission + ", objective " + (d.storyStep + 1) + ", progress " + d.storyCount
				+ (s == null ? "" : ", type " + s.kind() + ", place " + s.place() + " (" + where + ")")
				+ ", minions nearby " + epTagged(p.serverLevel(), p.position(), "phantom_ep_minion", 64).size()
				+ ", bosses nearby " + epTagged(p.serverLevel(), p.position(), "phantom_ep_boss", 96).size()
				+ ", difficulty " + p.serverLevel().getDifficulty().getKey()).withStyle(ChatFormatting.GRAY), false);
	}

	/** Leave a special early and go back to your story. */
	public static void quitSpecial(ServerPlayer p) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (!Episodes.special(d.storyMission)) return;
		d.storyMission = d.storyResumeMission;
		d.storyStep = d.storyResumeStep;
		d.storyCount = 0;
		d.storyResumeMission = 0;
		st.setDirty();
		epTidy(p, d);
		dismissExtras(p.getServer());
		p.displayClientMessage(Component.literal("You left the special. Back to your story!").withStyle(ChatFormatting.YELLOW), false);
		if (active(d)) stepStarted(p, d);
		send(p, d, false);
	}

	// ------------------------------------------------------------ the end

	private static void complete(ServerPlayer p, GhostData d) {
		int mission = d.storyMission;
		ServerLevel w = p.serverLevel();
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 80, 20));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Complete!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(missionTitle(d.storyPath, mission).replace(" (Dark Side)", "")).withStyle(ChatFormatting.GRAY)));
		w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1f, 1f);
		give(p, new ItemStack(ModItems.ECTOPLASM, 16));
		if (mission == 1) {
			switch (d.storyPath) {
				case HUNTER -> {
					give(p, new ItemStack(ModItems.SUIT_UPGRADE));
					give(p, new ItemStack(ModItems.ECTO_SWORD));
				}
				case EVIL -> give(p, new ItemStack(ModItems.ESSENCES[GhostPowers.ESS_SHADE]));
				default -> give(p, new ItemStack(ModItems.ESSENCES[GhostPowers.ESS_FRIENDLY], 2));
			}
		} else if (mission == 4) {
			give(p, new ItemStack(ModItems.PHANTOM_HEART));
			give(p, new ItemStack(ModItems.GHOST_CORE));
			give(p, new ItemStack(ModItems.GHOST_NET, 4));
			p.displayClientMessage(Component.literal("Mr. Lancer: \"An A on the extra credit! ...Somehow you've raised your grade to a C. Congratulations.\"").withStyle(ChatFormatting.GRAY), false);
		} else if (mission == 3) {
			give(p, new ItemStack(ModItems.PHANTOM_HEART));
			give(p, new ItemStack(ModItems.SPECTRAL_SHARD, 3));
			if (d.storyPath == HUNTER) give(p, new ItemStack(ModItems.GHOST_CORE, 2));
			else give(p, new ItemStack(ModItems.ESSENCES[d.storyPath == EVIL ? GhostPowers.ESS_SHADE : GhostPowers.ESS_FRIENDLY]));
			p.displayClientMessage(Component.literal("You keep the Rage Amulet: right-click it for a burst of rage-powered strength.").withStyle(ChatFormatting.LIGHT_PURPLE), false);
		} else {
			give(p, new ItemStack(Items.COOKED_BEEF, 8));   // leftovers
			switch (d.storyPath) {
				case HUNTER -> {
					give(p, new ItemStack(ModItems.GHOST_CORE, 2));
					give(p, new ItemStack(ModItems.SPECTRAL_SHARD, 2));
				}
				case EVIL -> {
					give(p, new ItemStack(ModItems.PHANTOM_HEART));
					give(p, new ItemStack(ModItems.SPECTRAL_SHARD, 2));
				}
				default -> {
					give(p, new ItemStack(ModItems.GHOST_CORE));
					give(p, new ItemStack(ModItems.ESSENCES[GhostPowers.ESS_FRIENDLY], 2));
				}
			}
		}
		if (mission >= Episodes.FIRST) epRewards(p, d, mission);
		cleanUpNpcs(w, p);
		epTidy(p, d);
		if (Episodes.special(mission)) {
			p.displayClientMessage(Component.literal("Special complete! You got some rewards. Back to your story...").withStyle(ChatFormatting.GOLD), false);
			d.storyMission = d.storyResumeMission;
			d.storyStep = d.storyResumeStep;
			d.storyCount = 0;
			d.storyResumeMission = 0;
			java.util.UUID id = p.getUUID();
			MinecraftServer server = p.getServer();
			com.phantompowers.entity.BossMoves.later(120, () -> {
				ServerPlayer sp = server.getPlayerList().getPlayer(id);
				if (sp != null) send(sp, GhostState.of(server).data(id), false);
			});
			return;
		}
		if (mission < MISSIONS) {
			p.displayClientMessage(Component.literal("Mission complete! You got some rewards. The next mission starts in a moment...").withStyle(ChatFormatting.GOLD), false);
			d.storyMission = mission + 1;
			d.storyStep = 0;
			d.storyCount = 0;
			java.util.UUID id = p.getUUID();
			MinecraftServer server = p.getServer();
			com.phantompowers.entity.BossMoves.later(120, () -> {
				ServerPlayer sp = server.getPlayerList().getPlayer(id);
				if (sp != null) announce(sp, GhostState.of(server).data(id));
			});
		} else {
			d.storyMission = DONE;
			p.displayClientMessage(Component.literal("You finished the whole story! The world knows Danny Phantom... and you saved it. Replay the movies and specials any time from Story Mode.").withStyle(ChatFormatting.GOLD), false);
		}
	}

	/** Story characters wave goodbye a little while after a mission ends. */
	private static void cleanUpNpcs(ServerLevel w, ServerPlayer p) {
		com.phantompowers.entity.BossMoves.later(400, () -> {
			for (var v : w.getEntitiesOfClass(TownspersonEntity.class, p.getBoundingBox().inflate(128),
					v -> v.getTags().contains("phantom_story_npc") || v.getTags().contains("phantom_dance") || v.getTags().contains("phantom_story_teacher"))) {
				w.sendParticles(ParticleTypes.POOF, v.getX(), v.getY() + 1, v.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
				v.discard();
			}
		});
	}

	/**
	 * Un-stick the story: let go of anyone you were overshadowing, clear away story characters that got left in the
	 * wrong place (they come straight back where they belong), and set the current objective up again.
	 * {@code full} also restarts the objective's timer and re-runs its scene (/story fix).
	 */
	public static void fix(ServerPlayer p, boolean full) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.storyPath == NONE || !active(d)) return;
		if (d.possessing != null) GhostPowers.stopPossess(p, d, false);
		if (AmityPark.ready(p.getServer())) {
			ServerLevel ow = p.getServer().overworld();
			BlockPos c = AmityPark.state(p.getServer()).center;
			for (var v : ow.getEntitiesOfClass(TownspersonEntity.class, new AABB(c).inflate(AmityPark500.HALF, 64, AmityPark500.HALF),
					v -> (v.getTags().contains("phantom_story_npc") || v.getTags().contains("phantom_dance"))
							&& !v.getTags().contains("phantom_paige_saved"))) v.discard();
		}
		dismissExtras(p.getServer());
		if (full) {
			d.storyCount = 0;
			st.setDirty();
			stepStarted(p, d);
			p.displayClientMessage(Component.literal("Story fixed! Your objective has been set up again: " + objective(d)).withStyle(ChatFormatting.GREEN), false);
		}
		send(p, d, false);
	}

	/** The story characters an objective needs in town (everyone else goes home). */
	private static java.util.Set<String> castFor(String goal) {
		return switch (goal) {
			case FRIEND -> java.util.Set.of("phantom_story_friend");
			case TEACHER, OVERSHADOW -> java.util.Set.of("phantom_story_teacher");
			case TROUBLE, DAD, LANCER -> java.util.Set.of("phantom_story_dad", "phantom_story_teacher");
			case TUCKER, ASK_SAM -> java.util.Set.of("phantom_story_tucker", "phantom_story_friend");
			case TALK_PAIGE, SNEAK_PAIGE -> java.util.Set.of("phantom_paige_park");
			case FOUNTAIN, DANCE -> java.util.Set.of("phantom_dance");
			case BATHROOM -> java.util.Set.of("phantom_bath_paulina", "phantom_bath_sam");
			case WYVERN_DAZED, AMULET_PULLED, CHECK_PAIGE -> java.util.Set.of("phantom_paige_saved");
			case Episodes.TALK -> java.util.Set.of("phantom_ep_npc");
			default -> java.util.Set.of();
		};
	}

	/** After an objective: story characters nobody's current objective needs leave town (with a puff). */
	private static void dismissExtras(MinecraftServer server) {
		if (!AmityPark.ready(server)) return;
		GhostState st = GhostState.of(server);
		java.util.Set<String> keep = new java.util.HashSet<>();
		for (ServerPlayer q : server.getPlayerList().getPlayers()) {
			GhostData qd = st.data(q.getUUID());
			if (qd.storyPath != NONE && active(qd)) keep.addAll(castFor(goal(qd)));
		}
		ServerLevel ow = server.overworld();
		BlockPos c = AmityPark.state(server).center;
		for (var v : ow.getEntitiesOfClass(TownspersonEntity.class, new AABB(c).inflate(AmityPark500.HALF, 64, AmityPark500.HALF),
				v -> v.getTags().contains("phantom_story_npc") || v.getTags().contains("phantom_dance"))) {
			if (GhostFlags.HOSTS.contains(v.getUUID())) continue;   // someone's inside them right now
			boolean needed = false;
			for (String tag : v.getTags()) if (keep.contains(tag)) { needed = true; break; }
			if (needed) continue;
			ow.sendParticles(ParticleTypes.POOF, v.getX(), v.getY() + 1, v.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
			v.discard();
		}
	}

	/** Skip the current objective (for when something's gone wrong and it can't be finished). */
	public static void skip(ServerPlayer p) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.storyPath == NONE || !active(d)) {
			p.displayClientMessage(Component.literal("You're not on a story mission right now.").withStyle(ChatFormatting.YELLOW), false);
			return;
		}
		p.displayClientMessage(Component.literal("Skipped: " + objective(d)).withStyle(ChatFormatting.YELLOW), false);
		if (d.possessing != null) GhostPowers.stopPossess(p, d, false);
		advance(p, d, st);
	}

	/** Skip the rest of the current mission (every part that's left) and go straight on to the next one. */
	public static void skipMission(ServerPlayer p) {
		GhostState st = GhostState.of(p.getServer());
		GhostData d = st.data(p.getUUID());
		if (d.storyPath == NONE || !active(d)) {
			p.displayClientMessage(Component.literal("You're not on a story mission right now.").withStyle(ChatFormatting.YELLOW), false);
			return;
		}
		int mission = d.storyMission, path = d.storyPath;
		p.displayClientMessage(Component.literal("Skipping the rest of " + missionTitle(path, mission) + "...").withStyle(ChatFormatting.YELLOW), false);
		if (d.possessing != null) GhostPowers.stopPossess(p, d, false);
		for (int n = 0; n < 40 && d.storyPath == path && d.storyMission == mission && active(d); n++) advance(p, d, st);
	}

	private static void startMission(ServerPlayer p, GhostData d, int mission) {
		d.storyMission = mission;
		d.storyStep = 0;
		d.storyCount = 0;
		announce(p, d);
	}

	/** "Mission 2" big, with the mission's name underneath (the whole title in big letters doesn't fit on screen). */
	private static void showMissionTitle(ServerPlayer p, int path, int mission) {
		String full = missionTitle(path, mission).replace(" (Dark Side)", "");
		int colon = full.indexOf(':');
		String big = colon > 0 ? full.substring(0, colon) : full, small = colon > 0 ? full.substring(colon + 1).trim() : "";
		if (path == EVIL) small += " (Dark Side)";
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(big).withStyle(path == EVIL ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GREEN, ChatFormatting.BOLD)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(small).withStyle(ChatFormatting.WHITE)));
	}

	/** Show a mission's title and intro. */
	private static void announce(ServerPlayer p, GhostData d) {
		showMissionTitle(p, d.storyPath, d.storyMission);
		Episodes.Ep ep = Episodes.get(d.storyMission);
		if (ep != null) p.displayClientMessage(Component.literal(ep.code() + ": " + ep.intro()).withStyle(ChatFormatting.GRAY), false);
		p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1.2f);
		if (d.storyMission == 4) p.displayClientMessage(Component.literal(switch (d.storyPath) {
			case HUNTER -> "Another long night on ghost patrol... and you've got a biology test in the morning. Somewhere out there, a ghost hunter is hunting YOU.";
			case EVIL -> "Busy night. A pest is smashing up the Quick Stop, there's a biology test tomorrow, and something out there has started collecting rare ghosts...";
			default -> "Being half-ghost means a lot of late nights. Tonight the Box Ghost is acting up, and tomorrow is your biology test. Oh, and somebody out there collects rare things...";
		}).withStyle(ChatFormatting.GRAY), false);
		if (d.storyMission == 3) p.displayClientMessage(Component.literal(switch (d.storyPath) {
			case HUNTER -> "The Amity Park dance is tonight and you're on chaperone duty. But the ghost sensors just picked up something strange in the park...";
			case EVIL -> "The big dance is tonight. You've got no date and no patience. But something in the park is calling to you: something angry...";
			default -> "The big dance is tonight and you want to ask Paulina, the most popular girl at Casper High! You just need the perfect gift... and to stay out of trouble at school.";
		}).withStyle(ChatFormatting.GRAY), false);
		if (d.storyMission == 2) p.displayClientMessage(Component.literal(switch (d.storyPath) {
			case HUNTER -> "Ghost sensors are going crazy over at Casper High. Something in the cafeteria is VERY unhappy...";
			case EVIL -> "Your new powers keep acting up on their own. Meanwhile, some ghost is throwing a tantrum at Casper High. Nobody haunts YOUR town but you.";
			default -> "Being half-ghost is harder than it looks: your powers keep going off by themselves! And your friend Sam is trying to change the school lunch menu...";
		}).withStyle(ChatFormatting.GRAY), false);
		send(p, d, false);
	}

	private static void removeOne(ServerPlayer p, net.minecraft.world.item.Item item) {
		var inv = p.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(item)) {
				inv.getItem(i).shrink(1);
				return;
			}
		}
	}

	private static void give(ServerPlayer p, ItemStack s) {
		if (!p.addItem(s)) p.drop(s, false);
	}

	public static void send(ServerPlayer p, GhostData d, boolean openPicker) {
		if (!ServerPlayNetworking.canSend(p, StoryPayload.ID)) return;
		Step[] s = steps(d.storyPath, d.storyMission);
		String obj = objective(d);
		Vec3 target = null;
		String dim = "minecraft:overworld";
		if (d.storyPath != NONE && active(d)) {
			if (!AmityPark.ready(p.getServer())) obj += " (Amity Park is being built: " + AmityPark.progress(p.getServer()) + "%)";
			else {
				target = compassTarget(p, d);
				if (target != null && (goal(d).equals(Episodes.BOSS) || goal(d).equals(Episodes.TRAP) || goal(d).equals(Episodes.KILL)
						|| goal(d).equals(Episodes.TALK) || goal(d).equals(Episodes.ITEM))) dim = p.level().dimension().location().toString();
			}
		}
		ServerPlayNetworking.send(p, new StoryPayload(openPicker, d.storyPath, missionTitle(d.storyPath, d.storyMission), obj,
				Math.min(d.storyStep, s.length), s.length, target != null, target == null ? 0 : target.x, target == null ? 0 : target.y,
				target == null ? 0 : target.z, dim));
	}
}
