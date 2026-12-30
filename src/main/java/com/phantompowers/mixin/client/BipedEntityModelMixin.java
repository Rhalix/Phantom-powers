package com.phantompowers.mixin.client;

import com.phantompowers.entity.GliderEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Riding the Hover Glider: stand on it in a surfer stance, knees bent, arms out for balance.
 * Holding the Thunder Guitar: hold it like a real guitar (right hand strumming, left hand on the neck)
 * and rock out when you play it.
 */
@Mixin(HumanoidModel.class)
public abstract class BipedEntityModelMixin {
	@Shadow @Final public ModelPart head;
	@Shadow @Final public ModelPart hat;
	@org.spongepowered.asm.mixin.Unique
	private static final java.util.Map<LivingEntity, Integer> phantom$played = new java.util.WeakHashMap<>();
	@Shadow @Final public ModelPart body;
	@Shadow @Final public ModelPart rightArm;
	@Shadow @Final public ModelPart leftArm;
	@Shadow @Final public ModelPart rightLeg;
	@Shadow @Final public ModelPart leftLeg;

	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void phantom$poses(LivingEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, CallbackInfo ci) {
		if (entity instanceof com.phantompowers.entity.GhostCloneEntity clone) {
			phantom$clonePose(clone.wailing(), age);
			return;
		}
		if (!(entity instanceof Player)) return;
		if (entity.getVehicle() instanceof GliderEntity) phantom$gliderPose(age);
		if (entity.getVehicle() instanceof com.phantompowers.entity.GhostBikeEntity) phantom$bikePose(age);
		if (entity.getVehicle() instanceof com.phantompowers.entity.SkimmerEntity sk) phantom$skimmerPose(sk, age - (int) age, age);
		if (com.phantompowers.client.GuitarFeature.guitarOf(entity) != null) phantom$guitarPose(entity, age);
		float hero = com.phantompowers.client.ClientRings.transformProgress(entity.getId(), age - (int) age);
		if (hero >= 0f) {
			float release = com.phantompowers.client.ClientRings.heroRelease(entity.getId(), age - (int) age);
			phantom$heroPose(hero, release, age);
		}
		float wail = com.phantompowers.client.ClientRings.wailProgress(entity.getId(), age - (int) age);
		if (wail >= 0f) phantom$wailPose(wail, age);
		float lean = com.phantompowers.client.SupermanFlight.lean(entity, age - (int) age);
		if (lean > 0f) phantom$supermanPose(lean, age);
		float aim = com.phantompowers.client.WristGadgetFeature.aim(entity, age - (int) age);
		if (aim > 0f) phantom$aimPose(aim);
		float portal = com.phantompowers.client.ClientCutscene.portalTime(entity, age - (int) age);
		if (portal >= 0f) phantom$portalPose(portal, age);
		float dark = com.phantompowers.client.ClientCutscene.darkTime(entity, age - (int) age);
		if (dark >= 0f) phantom$darkPose(dark, age);
		float origin = com.phantompowers.client.ClientCutscene.originTime(entity, age - (int) age);
		if (origin >= 0f) phantom$originPose(origin, age);
		if (com.phantompowers.client.ClientCutscene.spinning(entity)) phantom$spinPose(age);
		float heroT = com.phantompowers.client.ClientCutscene.heroTime(entity, age - (int) age);
		if (heroT >= 0f && heroT < com.phantompowers.Cutscenes.HERO_CHANGE - 10) phantom$auraPose(heroT, age);
		float suitT = com.phantompowers.client.ClientCutscene.suitTime(entity, age - (int) age);
		if (suitT >= 0f) phantom$suitUpPose(suitT, age);
		float heroOff = com.phantompowers.client.ClientCutscene.offTime(entity, age - (int) age, 9);
		if (heroOff >= 0f) phantom$heroOffPose(heroOff, age);
		float darkOff = com.phantompowers.client.ClientCutscene.offTime(entity, age - (int) age, 10);
		if (darkOff >= 0f) phantom$darkOffPose(darkOff, age);
		float suitOff = com.phantompowers.client.ClientCutscene.offTime(entity, age - (int) age, 11);
		if (suitOff >= 0f) phantom$suitOffPose(suitOff, age);
	}

	/** Ecto-Skimmer: vault over the side into the cockpit, then grab the twin control sticks. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$skimmerPose(com.phantompowers.entity.SkimmerEntity sk, float partial, float age) {
		float seat = sk.seatProgress(partial);
		float vault = seat < 1f ? Mth.sin(seat * Mth.PI) : 0f;
		float fly = sk.enginePower(partial);
		// hands on the sticks
		rightArm.xRot = Mth.lerp(vault, -1.05f - 0.08f * Mth.sin(age * 0.2f) * fly, -2.7f);
		leftArm.xRot = Mth.lerp(vault, -1.05f + 0.08f * Mth.sin(age * 0.2f) * fly, -2.7f);
		rightArm.yRot = Mth.lerp(vault, 0.18f, -0.1f);
		leftArm.yRot = Mth.lerp(vault, -0.18f, 0.1f);
		rightArm.zRot = 0f;
		leftArm.zRot = 0f;
		if (vault > 0f) {
			// knees tucked up as you hop the cockpit wall
			rightLeg.xRot = Mth.lerp(vault, rightLeg.xRot, -2.0f);
			leftLeg.xRot = Mth.lerp(vault, leftLeg.xRot, -1.7f);
			body.xRot = 0.35f * vault;
		}
	}

	/** Hero powering down: a big exhale, shoulders drop, then a relaxed stretch with one arm and a casual stance. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$heroOffPose(float t, float age) {
		float change = com.phantompowers.Cutscenes.HERO_OFF_CHANGE;
		float sigh = phantom$ease(t / 14f) * (1 - phantom$ease((t - 22f) / 10f));
		float stretch = phantom$ease((t - change + 2f) / 10f);
		head.xRot = 0.3f * sigh - 0.25f * stretch;
		head.yRot = 0f;
		hat.copyFrom(head);
		body.xRot = 0.12f * sigh;
		rightArm.xRot = 0.1f * sigh - 2.6f * stretch;
		rightArm.zRot = 0.1f + 0.3f * stretch;
		rightArm.yRot = 0f;
		leftArm.xRot = 0.1f * sigh + 0.15f * stretch;
		leftArm.zRot = -0.15f - 0.35f * stretch;   // hand on hip
		leftArm.yRot = 0.3f * stretch;
		rightLeg.zRot = 0.08f;
		leftLeg.zRot = -0.08f;
	}

	/** The dark form fighting to stay: doubled over clutching your head, shaking, then thrown back as it bursts free. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$darkOffPose(float t, float age) {
		float change = com.phantompowers.Cutscenes.DARK_OFF_CHANGE;
		float clutch = phantom$ease((t - 6f) / 10f) * (1 - phantom$ease((t - change + 2f) / 4f));
		float burst = phantom$ease((t - change + 2f) / 4f) * (1 - phantom$ease((t - change - 6f) / 10f));
		float shake = Mth.sin(age * 3.3f) * 0.07f * clutch;
		body.xRot = 0.35f * clutch - 0.2f * burst;
		head.xRot = 0.5f * clutch - 0.6f * burst + shake;
		head.yRot = shake;
		hat.copyFrom(head);
		// hands up to the head
		rightArm.xRot = -2.6f * clutch + 0.3f * burst + shake;
		rightArm.zRot = 0.6f * clutch + 0.9f * burst;
		rightArm.yRot = -0.4f * clutch;
		leftArm.xRot = -2.6f * clutch + 0.3f * burst - shake;
		leftArm.zRot = -0.6f * clutch - 0.9f * burst;
		leftArm.yRot = 0.4f * clutch;
		rightLeg.xRot = 0.2f * clutch;
		leftLeg.xRot = -0.15f * clutch;
	}

	/** Suit coming off: arms held out as the plates pull away, then a shoulder roll and a shake of the hands. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$suitOffPose(float t, float age) {
		float done = com.phantompowers.Cutscenes.SUIT_OFF_DONE;
		float out = phantom$ease(t / 8f) * (1 - phantom$ease((t - done + 8f) / 8f));
		float roll = phantom$ease((t - done + 4f) / 6f);
		float shakeHands = Mth.sin(age * 1.8f) * 0.15f * roll * (1 - phantom$ease((t - done - 8f) / 6f));
		head.xRot = 0.1f * out - 0.05f * roll;
		head.zRot = Mth.sin(t * 0.2f) * 0.12f * roll;
		hat.copyFrom(head);
		rightArm.xRot = -0.2f * out + shakeHands;
		rightArm.zRot = 1.0f * out + 0.15f;
		leftArm.xRot = -0.2f * out - shakeHands;
		leftArm.zRot = -1.0f * out - 0.15f;
		rightArm.yRot = leftArm.yRot = 0f;
	}

	/**
	 * The hero's aura farm: feet set wide, fists clenched at the sides and head down while the energy builds...
	 * then the chin comes up, the fists draw back to the hips, ready (the rings and the sky punch take it from there).
	 */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$auraPose(float t, float age) {
		float set = phantom$ease(t / 10f);
		float rise = phantom$ease((t - 28f) / 18f);
		float breathe = Mth.sin(age * 0.15f) * 0.03f;
		float tremble = Mth.sin(age * 2.5f) * 0.015f * rise;
		head.xRot = 0.5f * set * (1 - rise) - 0.12f * rise + breathe;
		head.yRot = 0f;
		hat.copyFrom(head);
		body.xRot = 0.08f * set * (1 - rise);
		rightLeg.zRot = 0.2f * set;
		leftLeg.zRot = -0.2f * set;
		rightLeg.xRot = leftLeg.xRot = 0f;
		// clenched fists held a little out from the sides, drawing back to the hips
		rightArm.xRot = Mth.lerp(rise, 0.05f, 0.35f) + tremble;
		rightArm.yRot = 0f;
		rightArm.zRot = Mth.lerp(rise, 0.32f, 0.55f) + breathe;
		leftArm.xRot = Mth.lerp(rise, 0.05f, 0.35f) - tremble;
		leftArm.yRot = 0f;
		leftArm.zRot = Mth.lerp(rise, -0.32f, -0.55f) - breathe;
	}

	/** Suiting up: arms out wide while the plates fly round you, then the fists clench and come down as it locks on. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$suitUpPose(float t, float age) {
		float plates = com.phantompowers.Cutscenes.SUIT_PLATES, done = com.phantompowers.Cutscenes.SUIT_DONE;
		float out = phantom$ease((t - 4f) / 10f) * (1 - phantom$ease((t - done + 6f) / 8f));
		float lock = phantom$ease((t - done + 6f) / 8f);
		head.xRot = -0.1f * out + 0.15f * lock;
		head.yRot = Mth.sin(t * 0.05f) * 0.2f * out;   // glancing at the plates as they come
		hat.copyFrom(head);
		rightArm.xRot = -0.1f * out - 0.5f * lock;
		rightArm.zRot = 1.25f * out + 0.15f * lock;
		leftArm.xRot = -0.1f * out - 0.5f * lock;
		leftArm.zRot = -1.25f * out - 0.15f * lock;
		rightArm.yRot = leftArm.yRot = 0f;
		rightLeg.zRot = 0.1f * (out + lock);
		leftLeg.zRot = -0.1f * (out + lock);
	}

	@org.spongepowered.asm.mixin.Unique
	private static float phantom$ease(float v) {
		v = Mth.clamp(v, 0f, 1f);
		return v * v * (3 - 2 * v);
	}

	/**
	 * The evil transformation: arms folded and head bowed while the aura builds... then the head comes up slowly,
	 * the arms open wide, palms up, as the power pours in, and at the change everything is flung outward.
	 */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$darkPose(float t, float age) {
		float change = com.phantompowers.Cutscenes.DARK_CHANGE;
		float open = phantom$ease((t - 30f) / 35f);
		float fling = phantom$ease((t - (change - 3)) / 4f);
		float bow = 1f - phantom$ease((t - 20f) / 30f);
		float breathe = Mth.sin(age * 0.12f) * 0.03f;
		head.xRot = 0.55f * bow - 0.25f * fling + breathe;
		head.yRot = 0f;
		hat.copyFrom(head);
		body.xRot = -0.1f * fling;
		// folded arms -> open, palms up -> flung out wide
		rightArm.xRot = Mth.lerp(open, -1.15f, -0.35f) + breathe;
		rightArm.yRot = Mth.lerp(open, 0.85f, 0f);
		rightArm.zRot = Mth.lerp(open, -0.1f, 0.85f) + 0.5f * fling;
		leftArm.xRot = Mth.lerp(open, -1.15f, -0.35f) + breathe;
		leftArm.yRot = Mth.lerp(open, -0.85f, 0f);
		leftArm.zRot = Mth.lerp(open, 0.1f, -0.85f) - 0.5f * fling;
		rightLeg.zRot = 0.12f * open;
		leftLeg.zRot = -0.12f * open;
		rightLeg.xRot = leftLeg.xRot = 0f;
	}

	/** The portal surge: twisting and shaking as the energy rips through you, then thrown out, dazed. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$originPose(float t, float age) {
		float blast = com.phantompowers.Cutscenes.ORIGIN_BLAST;
		if (t < 18f) {
			head.xRot = -0.2f;
			head.yRot = Mth.sin(t * 0.3f) * 0.4f;   // looking around, confused
		} else if (t < blast) {
			float k = phantom$ease((t - 18f) / 6f);
			float shake = Mth.sin(age * 3.1f) * 0.12f * k;
			body.xRot = -0.25f * k;
			head.xRot = -0.7f * k + shake;
			head.yRot = shake;
			rightArm.xRot = -0.4f * k + shake;
			rightArm.zRot = 1.3f * k;
			leftArm.xRot = -0.4f * k - shake;
			leftArm.zRot = -1.3f * k;
			rightLeg.zRot = 0.2f * k;
			leftLeg.zRot = -0.2f * k;
		} else {
			float k = 1f - phantom$ease((t - blast - 10f) / 25f);
			body.xRot = 0.25f * k;
			head.xRot = 0.3f * k;
			head.zRot = Mth.sin(age * 0.2f) * 0.15f * k;
			rightArm.xRot = -0.6f * k;
			leftArm.xRot = 0.3f * k;
		}
		hat.copyFrom(head);
	}

	/** Flying round in circles: leaning hard into the turn, arms swept back. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$spinPose(float age) {
		body.zRot = 0f;
		head.xRot = -0.4f;
		hat.copyFrom(head);
		rightArm.xRot = 0.5f;
		rightArm.zRot = 0.6f;
		leftArm.xRot = 0.5f;
		leftArm.zRot = -0.6f;
		rightLeg.xRot = 0.2f + Mth.sin(age * 0.6f) * 0.08f;
		leftLeg.xRot = 0.25f - Mth.sin(age * 0.6f) * 0.08f;
	}

	/** Aiming the wrist launcher: right arm held straight out where you look, left hand steadying the wrist. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$aimPose(float a) {
		rightArm.xRot = Mth.lerp(a, rightArm.xRot, head.xRot - Mth.HALF_PI);
		rightArm.yRot = Mth.lerp(a, rightArm.yRot, head.yRot - 0.08f);
		rightArm.zRot = Mth.lerp(a, rightArm.zRot, 0f);
		leftArm.xRot = Mth.lerp(a, leftArm.xRot, head.xRot - 1.3f);
		leftArm.yRot = Mth.lerp(a, leftArm.yRot, head.yRot + 0.6f);
		leftArm.zRot = Mth.lerp(a, leftArm.zRot, 0f);
	}

	/**
	 * The prototype portal: lean in curiously and poke the switch... then get blasted, arms flung up over your face,
	 * thrown back, and finally swaying dizzily.
	 */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$portalPose(float t, float age) {
		float blast = com.phantompowers.DarkPowers.PORTAL_BLAST;
		if (t < blast) {
			float lean = Mth.clamp(t / 12f, 0f, 1f);
			float poke = Mth.clamp((t - 14f) / 6f, 0f, 1f) * (1f - Mth.clamp((t - 30f) / 6f, 0f, 1f));
			body.xRot = 0.18f * lean;
			head.xRot = 0.25f * lean;
			head.yRot = Mth.sin(t * 0.15f) * 0.15f * (1 - poke);
			rightArm.xRot = -0.4f * lean - 1.1f * poke;
			rightArm.yRot = -0.15f * poke;
			leftArm.xRot = -0.2f * lean;
			// scratching your head while it hums
			float scratch = Mth.clamp((t - 34f) / 4f, 0f, 1f);
			leftArm.xRot = Mth.lerp(scratch, leftArm.xRot, -2.6f + Mth.sin(age * 1.6f) * 0.08f);
			leftArm.zRot = Mth.lerp(scratch, leftArm.zRot, -0.5f);
		} else {
			float k = t - blast;
			float in = Mth.clamp(k / 3f, 0f, 1f);
			in = in * in * (3 - 2 * in);
			float hit = Mth.clamp(1f - (k - 14f) / 14f, 0f, 1f) * in;
			float shake = Mth.sin(age * 2.9f) * 0.08f * hit;
			body.xRot = -0.35f * hit;
			head.xRot = -0.6f * hit + shake;
			head.yRot = shake;
			rightArm.xRot = Mth.lerp(hit, rightArm.xRot, -2.4f + shake);
			rightArm.zRot = Mth.lerp(hit, rightArm.zRot, -0.7f);
			leftArm.xRot = Mth.lerp(hit, leftArm.xRot, -2.4f - shake);
			leftArm.zRot = Mth.lerp(hit, leftArm.zRot, 0.7f);
			rightLeg.xRot = 0.35f * hit;
			leftLeg.xRot = -0.2f * hit;
			// dizzy wobble afterwards
			float dizzy = 1f - hit;
			body.zRot = Mth.sin(age * 0.2f) * 0.08f * dizzy;
			head.zRot = Mth.sin(age * 0.2f + 0.6f) * 0.15f * dizzy;
		}
		hat.copyFrom(head);
	}

	/** A ghost clone: floats with its legs hanging; when it wails, head thrust forward and arms flung back. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$clonePose(float wail, float age) {
		float sway = Mth.sin(age * 0.08f) * 0.1f;
		rightLeg.xRot = 0.15f + sway;
		leftLeg.xRot = -0.1f - sway;
		rightLeg.yRot = leftLeg.yRot = 0;
		rightArm.xRot = Mth.lerp(wail, sway * 0.5f, 0.5f);
		leftArm.xRot = Mth.lerp(wail, -sway * 0.5f, 0.5f);
		rightArm.zRot = Mth.lerp(wail, 0.1f, 1.1f);
		leftArm.zRot = Mth.lerp(wail, -0.1f, -1.1f);
		head.xRot = Mth.lerp(wail, head.xRot, 0.15f);
		hat.copyFrom(head);
	}

	/** Riding Rev's bike: tucked forward over the tank, hands on the bars, knees bent to the pegs. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$bikePose(float age) {
		float lean = 0.55f;
		body.xRot = lean;
		// the hips swing back as the torso leans forward
		float hipY = 12f * Mth.cos(lean), hipZ = 12f * Mth.sin(lean);
		rightLeg.y = hipY;
		leftLeg.y = hipY;
		rightLeg.z = hipZ;
		leftLeg.z = hipZ;
		rightLeg.xRot = -1.15f;
		leftLeg.xRot = -1.15f;
		rightLeg.yRot = 0.18f;
		leftLeg.yRot = -0.18f;
		rightLeg.zRot = 0;
		leftLeg.zRot = 0;
		float shoulderY = 2f * Mth.cos(lean), shoulderZ = 2f * Mth.sin(lean);
		rightArm.y = shoulderY;
		leftArm.y = shoulderY;
		rightArm.z = shoulderZ;
		leftArm.z = shoulderZ;
		float bump = Mth.sin(age * 1.3f) * 0.02f;
		rightArm.xRot = -1.25f + bump;
		leftArm.xRot = -1.25f + bump;
		rightArm.yRot = -0.1f;
		leftArm.yRot = 0.1f;
		rightArm.zRot = 0;
		leftArm.zRot = 0;
		head.xRot -= 0.35f;
		hat.copyFrom(head);
	}

	/** Superman flight: head up looking ahead, right fist punched forward, left arm along the side, legs together. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$supermanPose(float l, float age) {
		float flutter = Mth.sin(age * 0.5f) * 0.03f;
		head.xRot = Mth.lerp(l, head.xRot, -1.15f);
		hat.copyFrom(head);
		rightArm.xRot = Mth.lerp(l, rightArm.xRot, -3.0f + flutter);
		rightArm.yRot = Mth.lerp(l, rightArm.yRot, 0f);
		rightArm.zRot = Mth.lerp(l, rightArm.zRot, 0.08f);
		leftArm.xRot = Mth.lerp(l, leftArm.xRot, 0.15f - flutter);
		leftArm.yRot = Mth.lerp(l, leftArm.yRot, 0f);
		leftArm.zRot = Mth.lerp(l, leftArm.zRot, -0.06f);
		rightLeg.xRot = Mth.lerp(l, rightLeg.xRot, 0.05f + flutter);
		leftLeg.xRot = Mth.lerp(l, leftLeg.xRot, 0.12f - flutter);
		rightLeg.zRot = Mth.lerp(l, rightLeg.zRot, 0.02f);
		leftLeg.zRot = Mth.lerp(l, leftLeg.zRot, -0.02f);
	}

	/** The wail finale: head thrown back screaming, arms flung wide and back, the whole body shaking. */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$wailPose(float t, float age) {
		float in = Mth.clamp(t / 0.15f, 0f, 1f);
		float shake = Mth.sin(age * 2.7f) * 0.04f * in;
		body.xRot = -0.18f * in;
		head.xRot = -0.55f * in + shake;
		head.yRot = shake;
		hat.copyFrom(head);
		rightArm.xRot = 0.5f * in + shake;
		rightArm.yRot = 0f;
		rightArm.zRot = 1.25f * in;
		leftArm.xRot = 0.5f * in - shake;
		leftArm.yRot = 0f;
		leftArm.zRot = -1.25f * in;
		rightLeg.zRot = 0.18f * in;
		leftLeg.zRot = -0.18f * in;
		rightLeg.xRot = 0.1f * in;
		leftLeg.xRot = 0.1f * in;
	}

	/**
	 * Going ghost: feet planted wide, chest out. Arms sweep up as the rings pass,
	 * then one fist punches to the sky while the other plants on the hip.
	 */
	@org.spongepowered.asm.mixin.Unique
	private void phantom$heroPose(float t, float release, float age) {
		// Remember the normal pose so we can blend back into it smoothly afterwards
		float[] normal = {body.xRot, head.xRot, head.yRot, rightLeg.zRot, leftLeg.zRot, rightLeg.xRot, leftLeg.xRot, rightLeg.yRot, leftLeg.yRot,
				rightArm.xRot, rightArm.yRot, rightArm.zRot, leftArm.xRot, leftArm.yRot, leftArm.zRot};
		float rise = Mth.clamp(t / 0.55f, 0f, 1f);
		float punchRaw = Mth.clamp((t - 0.55f) / 0.3f, 0f, 1f);   // a smooth punch, not a snap
		float punch = punchRaw * punchRaw * (3 - 2 * punchRaw);
		float ease = rise * rise * (3 - 2 * rise);
		body.xRot = -0.08f * ease;
		head.xRot = -0.25f * ease - 0.2f * punch;
		head.yRot = 0f;
		hat.copyFrom(head);
		// Wide heroic stance
		rightLeg.zRot = 0.22f * ease;
		leftLeg.zRot = -0.22f * ease;
		rightLeg.xRot = 0f;
		leftLeg.xRot = 0f;
		rightLeg.yRot = 0.15f * ease;
		leftLeg.yRot = -0.15f * ease;
		// Arms: crossed in front, then thrown out wide...
		float cross = 1f - ease;
		rightArm.xRot = -1.2f * cross - 0.2f * ease;
		rightArm.yRot = -0.6f * cross;
		rightArm.zRot = 0.9f * ease;
		leftArm.xRot = -1.2f * cross - 0.2f * ease;
		leftArm.yRot = 0.6f * cross;
		leftArm.zRot = -0.9f * ease;
		// ...then the right fist punches up to the sky, left hand on the hip
		if (punch > 0f) {
			rightArm.xRot = Mth.lerp(punch, rightArm.xRot, -2.9f);
			rightArm.zRot = Mth.lerp(punch, rightArm.zRot, -0.25f);
			rightArm.yRot = 0f;
			leftArm.xRot = Mth.lerp(punch, leftArm.xRot, 0.25f);
			leftArm.zRot = Mth.lerp(punch, leftArm.zRot, -0.75f);
			leftArm.yRot = Mth.lerp(punch, leftArm.yRot, 0.4f);
		}
		// After the rings finish, the fist comes down and the stance relaxes gently
		if (release > 0f) {
			float w = release * release * (3 - 2 * release);
			body.xRot = Mth.lerp(w, body.xRot, normal[0]);
			head.xRot = Mth.lerp(w, head.xRot, normal[1]);
			head.yRot = Mth.lerp(w, head.yRot, normal[2]);
			hat.copyFrom(head);
			rightLeg.zRot = Mth.lerp(w, rightLeg.zRot, normal[3]);
			leftLeg.zRot = Mth.lerp(w, leftLeg.zRot, normal[4]);
			rightLeg.xRot = Mth.lerp(w, rightLeg.xRot, normal[5]);
			leftLeg.xRot = Mth.lerp(w, leftLeg.xRot, normal[6]);
			rightLeg.yRot = Mth.lerp(w, rightLeg.yRot, normal[7]);
			leftLeg.yRot = Mth.lerp(w, leftLeg.yRot, normal[8]);
			rightArm.xRot = Mth.lerp(w, rightArm.xRot, normal[9]);
			rightArm.yRot = Mth.lerp(w, rightArm.yRot, normal[10]);
			rightArm.zRot = Mth.lerp(w, rightArm.zRot, normal[11]);
			leftArm.xRot = Mth.lerp(w, leftArm.xRot, normal[12]);
			leftArm.yRot = Mth.lerp(w, leftArm.yRot, normal[13]);
			leftArm.zRot = Mth.lerp(w, leftArm.zRot, normal[14]);
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private void phantom$guitarPose(LivingEntity entity, float age) {
		if (entity.swinging) phantom$played.put(entity, entity.tickCount);
		Integer last = phantom$played.get(entity);
		float play = last == null ? 0f : (entity.tickCount - last < 50 ? 1f : Math.max(0f, 1f - (entity.tickCount - last - 50) / 10f));
		// Strumming hand: across the body to the strings
		rightArm.xRot = -0.64f + play * 0.34f * Mth.sin(age * 1.8f);
		rightArm.yRot = 0f;
		rightArm.zRot = -0.5f + play * 0.06f * Mth.cos(age * 1.8f);
		// Fretting hand: out to the left, holding the neck, sliding along it while playing
		leftArm.xRot = -0.85f + play * 0.05f * Mth.sin(age * 0.5f);
		leftArm.yRot = 0f;
		leftArm.zRot = -0.91f + play * 0.07f * Mth.sin(age * 0.35f);
		// Headbang to the beat
		if (play > 0f) {
			head.xRot += play * 0.22f * Math.abs(Mth.sin(age * 0.45f));
			hat.copyFrom(head);
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private void phantom$gliderPose(float age) {
		float sway = Mth.sin(age * 0.08f);
		float sway2 = Mth.cos(age * 0.11f);

		// Body twisted sideways like a surfer, leaning slightly into the wind
		float lean = 0.12f;
		float twist = -0.40f;
		body.xRot = lean;
		body.yRot = twist;
		float sin = Mth.sin(twist), cos = Mth.cos(twist);
		float hipZ = Mth.sin(lean) * 12f;

		// Shoulders and hips follow the twist so nothing comes apart
		rightArm.x = -cos * 5f;
		rightArm.z = sin * 5f;
		leftArm.x = cos * 5f;
		leftArm.z = -sin * 5f;
		rightArm.y = 2f;
		leftArm.y = 2f;
		rightLeg.z = sin * 1.9f + hipZ;
		leftLeg.z = -sin * 1.9f + hipZ;
		rightLeg.y = 11.9f;
		leftLeg.y = 11.9f;

		// Front foot forward, back foot back, knees bent
		rightLeg.xRot = -0.50f;
		rightLeg.yRot = twist + 0.15f;
		rightLeg.zRot = 0.12f;
		leftLeg.xRot = 0.42f;
		leftLeg.yRot = twist - 0.15f;
		leftLeg.zRot = -0.12f;

		// Arms out wide for balance, swaying slowly
		rightArm.xRot = -0.25f + sway * 0.08f;
		rightArm.yRot = twist;
		rightArm.zRot = 1.15f + sway2 * 0.10f;
		leftArm.xRot = 0.30f - sway * 0.08f;
		leftArm.yRot = twist;
		leftArm.zRot = -1.05f - sway2 * 0.10f;
	}
}
