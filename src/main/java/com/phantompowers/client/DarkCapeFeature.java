package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.PhantomMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * The dark half-ghost's regalia: a tall flared collar, spiked pauldrons, a jewelled clasp and a long
 * black cape with a crimson lining. The cape is six rows of three panels that curve around your back;
 * each row bends on its own, so the cloth ripples, streams out behind you when you run or fly,
 * swings when you turn, and settles back down when you stop.
 */
public class DarkCapeFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("dark_cape"), "main");
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/dark_cape.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/dark_cape_glow.png");
	private static final int ROWS = 6;

	private final ModelPart root, pauldronLeft, pauldronRight;
	private final ModelPart[] rows = new ModelPart[ROWS], left = new ModelPart[ROWS], right = new ModelPart[ROWS];

	public DarkCapeFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx, ModelPart root) {
		super(ctx);
		this.root = root;
		this.pauldronLeft = root.getChild("pauldron_left");
		this.pauldronRight = root.getChild("pauldron_right");
		ModelPart parent = root;
		for (int i = 0; i < ROWS; i++) {
			rows[i] = parent.getChild("cape" + i);
			left[i] = rows[i].getChild("cape" + i + "_l");
			right[i] = rows[i].getChild("cape" + i + "_r");
			parent = rows[i];
		}
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_collar_back = r.addOrReplaceChild("collar_back", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5f, -7f, -0.5f, 10f, 7f, 1f)
				.texOffs(0, 30).addBox(-1f, -8f, -0.5f, 2f, 1f, 1f),
				PartPose.offsetAndRotation(0f, 0f, 2.2f, -0.3f, 0f, 0f));
		PartDefinition p_collar_left = p_collar_back.addOrReplaceChild("collar_left", CubeListBuilder.create()
				.texOffs(22, 0).addBox(0f, -6f, -0.5f, 4f, 6f, 1f)
				.texOffs(38, 25).addBox(3f, -7.75f, -0.5f, 1f, 2f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(4.5f, 0f, 0f, 0f, -0.8f, 0.12f));
		PartDefinition p_collar_right = p_collar_back.addOrReplaceChild("collar_right", CubeListBuilder.create()
				.texOffs(32, 0).addBox(-4f, -6f, -0.5f, 4f, 6f, 1f)
				.texOffs(42, 25).addBox(-4f, -7.75f, -0.5f, 1f, 2f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-4.5f, 0f, 0f, 0f, 0.8f, -0.12f));
		PartDefinition p_pauldron_left = r.addOrReplaceChild("pauldron_left", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-1f, -1.5f, -2.5f, 5f, 2f, 5f, new CubeDeformation(0.25f, 0f, 0.25f))
				.texOffs(46, 25).addBox(1f, -3.5f, -0.5f, 1f, 2f, 1f)
				.texOffs(6, 30).addBox(2.5f, -2.5f, -0.5f, 1f, 1f, 1f),
				PartPose.offsetAndRotation(5f, 0f, 0f, 0f, 0f, -0.25f));
		PartDefinition p_pauldron_right = r.addOrReplaceChild("pauldron_right", CubeListBuilder.create()
				.texOffs(0, 8).addBox(-4f, -1.5f, -2.5f, 5f, 2f, 5f, new CubeDeformation(0.25f, 0f, 0.25f))
				.texOffs(50, 25).addBox(-2f, -3.5f, -0.5f, 1f, 2f, 1f)
				.texOffs(10, 30).addBox(-3.5f, -2.5f, -0.5f, 1f, 1f, 1f),
				PartPose.offsetAndRotation(-5f, 0f, 0f, 0f, 0f, 0.25f));
		PartDefinition p_clasp = r.addOrReplaceChild("clasp", CubeListBuilder.create()
				.texOffs(54, 25).addBox(-1f, -1f, -0.5f, 2f, 2f, 1f)
				.texOffs(14, 30).addBox(-4f, -1.75f, -0.25f, 3f, 1f, 1f, new CubeDeformation(0f, -0.25f, -0.25f))
				.texOffs(22, 30).addBox(1f, -1.75f, -0.25f, 3f, 1f, 1f, new CubeDeformation(0f, -0.25f, -0.25f)),
				PartPose.offsetAndRotation(0f, 1f, -2.4f, 0f, 0f, 0f));
		PartDefinition p_cape0 = r.addOrReplaceChild("cape0", CubeListBuilder.create()
				.texOffs(20, 8).addBox(-3f, 0f, 0f, 6f, 4f, 1f),
				PartPose.offsetAndRotation(0f, 0.5f, 2.6f, 0.12f, 0f, 0f));
		PartDefinition p_cape0_l = p_cape0.addOrReplaceChild("cape0_l", CubeListBuilder.create()
				.texOffs(34, 8).addBox(0f, 0f, 0f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(3f, 0f, 0f, 0f, 0.45f, 0f));
		PartDefinition p_cape0_r = p_cape0.addOrReplaceChild("cape0_r", CubeListBuilder.create()
				.texOffs(42, 8).addBox(-3f, 0f, 0f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(-3f, 0f, 0f, 0f, -0.45f, 0f));
		PartDefinition p_cape1 = p_cape0.addOrReplaceChild("cape1", CubeListBuilder.create()
				.texOffs(50, 8).addBox(-3f, 0f, 0f, 6f, 4f, 1f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_cape1_l = p_cape1.addOrReplaceChild("cape1_l", CubeListBuilder.create()
				.texOffs(0, 15).addBox(0f, 0f, 0f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(3f, 0f, 0f, 0f, 0.45f, 0f));
		PartDefinition p_cape1_r = p_cape1.addOrReplaceChild("cape1_r", CubeListBuilder.create()
				.texOffs(8, 15).addBox(-3f, 0f, 0f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(-3f, 0f, 0f, 0f, -0.45f, 0f));
		PartDefinition p_cape2 = p_cape1.addOrReplaceChild("cape2", CubeListBuilder.create()
				.texOffs(16, 15).addBox(-3.5f, 0f, 0f, 7f, 4f, 1f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_cape2_l = p_cape2.addOrReplaceChild("cape2_l", CubeListBuilder.create()
				.texOffs(32, 15).addBox(0f, 0f, 0f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(3.5f, 0f, 0f, 0f, 0.45f, 0f));
		PartDefinition p_cape2_r = p_cape2.addOrReplaceChild("cape2_r", CubeListBuilder.create()
				.texOffs(40, 15).addBox(-3f, 0f, 0f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(-3.5f, 0f, 0f, 0f, -0.45f, 0f));
		PartDefinition p_cape3 = p_cape2.addOrReplaceChild("cape3", CubeListBuilder.create()
				.texOffs(48, 15).addBox(-3.5f, 0f, 0f, 7f, 4f, 1f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_cape3_l = p_cape3.addOrReplaceChild("cape3_l", CubeListBuilder.create()
				.texOffs(0, 20).addBox(0f, 0f, 0f, 4f, 4f, 1f),
				PartPose.offsetAndRotation(3.5f, 0f, 0f, 0f, 0.45f, 0f));
		PartDefinition p_cape3_r = p_cape3.addOrReplaceChild("cape3_r", CubeListBuilder.create()
				.texOffs(10, 20).addBox(-4f, 0f, 0f, 4f, 4f, 1f),
				PartPose.offsetAndRotation(-3.5f, 0f, 0f, 0f, -0.45f, 0f));
		PartDefinition p_cape4 = p_cape3.addOrReplaceChild("cape4", CubeListBuilder.create()
				.texOffs(20, 20).addBox(-4f, 0f, 0f, 8f, 4f, 1f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_cape4_l = p_cape4.addOrReplaceChild("cape4_l", CubeListBuilder.create()
				.texOffs(38, 20).addBox(0f, 0f, 0f, 4f, 4f, 1f),
				PartPose.offsetAndRotation(4f, 0f, 0f, 0f, 0.45f, 0f));
		PartDefinition p_cape4_r = p_cape4.addOrReplaceChild("cape4_r", CubeListBuilder.create()
				.texOffs(48, 20).addBox(-4f, 0f, 0f, 4f, 4f, 1f),
				PartPose.offsetAndRotation(-4f, 0f, 0f, 0f, -0.45f, 0f));
		PartDefinition p_cape5 = p_cape4.addOrReplaceChild("cape5", CubeListBuilder.create()
				.texOffs(0, 25).addBox(-4f, 0f, 0f, 8f, 4f, 1f),
				PartPose.offsetAndRotation(0f, 4f, 0f, 0.03f, 0f, 0f));
		PartDefinition p_cape5_l = p_cape5.addOrReplaceChild("cape5_l", CubeListBuilder.create()
				.texOffs(18, 25).addBox(0f, 0f, 0f, 4f, 4f, 1f),
				PartPose.offsetAndRotation(4f, 0f, 0f, 0f, 0.45f, 0f));
		PartDefinition p_cape5_r = p_cape5.addOrReplaceChild("cape5_r", CubeListBuilder.create()
				.texOffs(28, 25).addBox(-4f, 0f, 0f, 4f, 4f, 1f),
				PartPose.offsetAndRotation(-4f, 0f, 0f, 0f, -0.45f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static boolean wearing(AbstractClientPlayer p) {
		return !GhostFlags.CLIENT_DARK.isEmpty() && GhostFlags.CLIENT_DARK.contains(p.getUUID())
				&& (GhostFlags.CLIENT_GHOSTS.contains(p.getUUID()) || previewing(p));
	}

	private static boolean previewing(AbstractClientPlayer p) {
		return GhostSuitScreen.previewing && p == net.minecraft.client.Minecraft.getInstance().player;
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer p,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		if (p.isInvisible() || !wearing(p)) return;
		animate(p, limbAngle, limbDistance, tickDelta, age);

		// (always fetch a buffer right before drawing with it: asking for another layer can close the previous one)
		PlayerModel<AbstractClientPlayer> body = getParentModel();
		// collar, clasp and cape ride on the torso
		pauldronLeft.visible = pauldronRight.visible = false;
		matrices.pushPose();
		body.body.translateAndRotate(matrices);
		root.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		root.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		matrices.popPose();
		// pauldrons ride on the shoulders, so they lift with your arms
		pauldronLeft.visible = pauldronRight.visible = true;
		pauldronLeft.setPos(0f, -2f, 0f);
		pauldronRight.setPos(0f, -2f, 0f);
		for (int side = 0; side < 2; side++) {
			ModelPart arm = side == 0 ? body.leftArm : body.rightArm;
			ModelPart pd = side == 0 ? pauldronLeft : pauldronRight;
			matrices.pushPose();
			arm.translateAndRotate(matrices);
			pd.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			pd.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			matrices.popPose();
		}
	}

	/** Cloth motion, driven by the same cape-lag physics vanilla capes use, plus layered ripples. */
	private void animate(AbstractClientPlayer p, float limbAngle, float limbDistance, float td, float age) {
		double dx = Mth.lerp(td, p.xCloakO, p.xCloak) - Mth.lerp(td, p.xo, p.getX());
		double dy = Mth.lerp(td, p.yCloakO, p.yCloak) - Mth.lerp(td, p.yo, p.getY());
		double dz = Mth.lerp(td, p.zCloakO, p.zCloak) - Mth.lerp(td, p.zo, p.getZ());
		float yaw = Mth.lerp(td, p.yBodyRotO, p.yBodyRot) * Mth.DEG_TO_RAD;
		double sin = Mth.sin(yaw), cos = -Mth.cos(yaw);
		float fall = Mth.clamp((float) dy * 10f, -6f, 32f);
		float forward = Mth.clamp((float) (dx * sin + dz * cos) * 100f, 0f, 150f);
		float sideways = Mth.clamp((float) (dx * cos - dz * sin) * 100f, -20f, 20f);
		float stride = Mth.lerp(td, p.oBob, p.bob);
		float bob = Mth.sin(Mth.lerp(td, p.walkDistO, p.walkDist) * 6f) * 32f * stride;
		float liftDeg = 6f + forward / 2f + fall + bob + (p.isCrouching() ? 25f : 0f);
		float lift = Mth.clamp(liftDeg, 0f, 95f) * Mth.DEG_TO_RAD;
		// how hard the wind is blowing through the cloth (0 = standing still)
		float speed = Mth.clamp(forward / 90f + Math.abs(fall) / 40f, 0f, 1f);
		// flying Superman-style the body is already level, so the cape lies along your back and snaps in the wind
		float lean = SupermanFlight.lean(p, td);
		lift *= 1f - lean * 0.9f;
		float flap = 0.04f + speed * 0.22f + lean * 0.18f;
		float freq = 0.12f + speed * 0.28f + lean * 0.2f;
		// keep it off your legs while you walk
		float legs = Math.abs(Mth.cos(limbAngle * 0.6662f)) * Math.min(1f, limbDistance) * 0.35f * (1f - lean);

		rows[0].xRot = 0.1f + lift * 0.55f + legs * 0.6f + Mth.sin(age * freq) * flap * 0.25f;
		rows[0].zRot = sideways * 0.5f * Mth.DEG_TO_RAD;
		rows[0].yRot = -sideways * 0.25f * Mth.DEG_TO_RAD;
		for (int i = 0; i < ROWS; i++) {
			float k = (i + 1) / (float) ROWS; // lower rows move more
			float wave = Mth.sin(age * freq - i * 0.95f);
			float wave2 = Mth.sin(age * freq * 1.7f - i * 1.3f + 1.1f);
			if (i > 0) {
				// gravity curls the cloth back down; wind keeps it streaming
				rows[i].xRot = (lift * 0.09f) + legs * 0.12f - lift * 0.05f * k + wave * flap * (0.6f + k) + 0.02f;
				rows[i].zRot = wave2 * flap * 0.35f * k + sideways * 0.15f * k * Mth.DEG_TO_RAD;
			}
			// the side panels wrap around you when still and open up in the wind
			float wrap = 0.5f - speed * 0.3f - lean * 0.25f + (1 - k) * 0.08f;
			left[i].yRot = wrap + wave2 * flap * 0.8f * k;
			right[i].yRot = -wrap + Mth.sin(age * freq * 1.7f - i * 1.3f + 2.4f) * flap * 0.8f * k;
			left[i].xRot = right[i].xRot = 0f;
		}
	}
}
