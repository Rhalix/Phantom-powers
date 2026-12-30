package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.PlayerCloneEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Your clone, grown from ghost DNA, so it always shows up in ghost form: shorter than you, with spiky 3D white
 * hair and glowing eyes. A girl clone has slim arms, a crop-top suit, silver sleeves and a swishing ponytail; a boy
 * clone has broad shoulders and a full jumpsuit with white gloves, belt and boots. Evil half-ghost DNA makes an
 * evil clone: black and hot pink with red eyes. When you change back to human, so does the clone: a girl in a red
 * beanie, blue hoodie, red shorts and sneakers with long dark wavy hair, or a boy in the same outfit with messy dark hair.
 */
public class PlayerCloneRenderer extends LivingEntityRenderer<PlayerCloneEntity, PlayerModel<PlayerCloneEntity>> {
	public static final ModelLayerLocation HAIR_F = new ModelLayerLocation(PhantomMod.id("clone_hair_female"), "main");
	public static final ModelLayerLocation HAIR_M = new ModelLayerLocation(PhantomMod.id("clone_hair_male"), "main");
	public static final ModelLayerLocation GEAR_F = new ModelLayerLocation(PhantomMod.id("clone_gear_female"), "main");
	public static final ModelLayerLocation GEAR_M = new ModelLayerLocation(PhantomMod.id("clone_gear_male"), "main");
	public static final ModelLayerLocation HUMAN_F = new ModelLayerLocation(PhantomMod.id("clone_human_female"), "main");
	public static final ModelLayerLocation HUMAN_M = new ModelLayerLocation(PhantomMod.id("clone_human_male"), "main");
	private static final ResourceLocation HAIR_TEX_F = PhantomMod.id("textures/entity/clone_hair_female.png");
	private static final ResourceLocation HAIR_TEX_M = PhantomMod.id("textures/entity/clone_hair_male.png");
	private final PlayerModel<PlayerCloneEntity> wide, slim;
	private final ModelPart hairF, hairM, gearF, gearM, humanF, humanM;

	public PlayerCloneRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.4f);
		this.wide = this.model;
		this.slim = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
		this.hairF = ctx.bakeLayer(HAIR_F);
		this.hairM = ctx.bakeLayer(HAIR_M);
		this.gearF = ctx.bakeLayer(GEAR_F);
		this.gearM = ctx.bakeLayer(GEAR_M);
		this.humanF = ctx.bakeLayer(HUMAN_F);
		this.humanM = ctx.bakeLayer(HUMAN_M);
		// Human form: beanie (or cap), long wavy hair, hoodie with hood and pocket, sneakers
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, PlayerCloneEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				if (e.isGhostForm()) return;
				ModelPart gear = e.isFemale() ? humanF : humanM;
				PlayerModel<PlayerCloneEntity> m = getParentModel();
				gear.getChild("head").copyFrom(m.head);
				gear.getChild("body").copyFrom(m.body);
				gear.getChild("right_arm").copyFrom(m.rightArm);
				gear.getChild("left_arm").copyFrom(m.leftArm);
				gear.getChild("right_leg").copyFrom(m.rightLeg);
				gear.getChild("left_leg").copyFrom(m.leftLeg);
				ResourceLocation tex = PhantomMod.id("textures/entity/clone_human_gear_" + (e.isFemale() ? "female" : "male") + ".png");
				gear.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(tex)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
		// 3D gear: collar, raised glowing emblem, belt and buckle, shoulder pads, bracers, chunky boots
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, PlayerCloneEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				if (!e.isGhostForm()) return;
				ModelPart gear = e.isFemale() ? gearF : gearM;
				PlayerModel<PlayerCloneEntity> m = getParentModel();
				gear.getChild("body").copyFrom(m.body);
				gear.getChild("right_arm").copyFrom(m.rightArm);
				gear.getChild("left_arm").copyFrom(m.leftArm);
				gear.getChild("right_leg").copyFrom(m.rightLeg);
				gear.getChild("left_leg").copyFrom(m.leftLeg);
				String n = "textures/entity/clone_gear_" + (e.isFemale() ? "female" : "male") + (e.isDark() ? "_dark" : "");
				gear.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(PhantomMod.id(n + ".png"))), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
				gear.render(matrices, consumers.getBuffer(RenderType.eyes(PhantomMod.id(n + "_glow.png"))), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
		// glowing eyes and chest emblem
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, PlayerCloneEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				if (!e.isGhostForm()) return;
				float pulse = 0.8f + 0.2f * Mth.sin(age * 0.15f);
				int c = (int) (255 * pulse);
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(glow(e))), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(0xFF000000 | (c << 16) | (c << 8) | c), com.phantompowers.compat.Col.g(0xFF000000 | (c << 16) | (c << 8) | c), com.phantompowers.compat.Col.b(0xFF000000 | (c << 16) | (c << 8) | c), com.phantompowers.compat.Col.a(0xFF000000 | (c << 16) | (c << 8) | c));
			}
		});
		// 3D spiky hair (and the girl's ponytail, swaying as she moves)
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, PlayerCloneEntity e,
					float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
				if (!e.isGhostForm()) return;
				ModelPart hair = e.isFemale() ? hairF : hairM;
				if (e.isFemale()) {
					ModelPart tail = hair.getChild("pony");
					tail.xRot = 0.5f + Math.min(1f, limbDistance) * 0.45f + Mth.sin(age * 0.12f) * 0.06f;
					tail.zRot = Mth.sin(limbAngle * 0.6662f) * 0.18f * Math.min(1f, limbDistance);
				}
				matrices.pushPose();
				getParentModel().head.translateAndRotate(matrices);
				hair.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(e.isFemale() ? HAIR_TEX_F : HAIR_TEX_M)), light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
				matrices.popPose();
			}
		});
	}

	public static LayerDefinition hairFemale() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_hairtop = r.addOrReplaceChild("hairtop", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.5f, -9.25f, -4.5f, 9f, 2f, 9f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_s0 = r.addOrReplaceChild("s0", CubeListBuilder.create()
				.texOffs(8, 19).addBox(-1.5f, -0.25f, -0.5f, 3f, 4f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-2.5f, -8.2f, -4.6f, -0.2f, 0f, -0.7f));
		PartDefinition p_s1 = r.addOrReplaceChild("s1", CubeListBuilder.create()
				.texOffs(34, 25).addBox(-1.5f, 0f, -0.5f, 3f, 3f, 1f),
				PartPose.offsetAndRotation(0.5f, -8.2f, -4.6f, -0.2f, 0f, -0.45f));
		PartDefinition p_s2 = r.addOrReplaceChild("s2", CubeListBuilder.create()
				.texOffs(42, 25).addBox(-1f, -0.25f, -0.5f, 2f, 3f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(3f, -8.2f, -4.6f, -0.15f, 0f, 0.3f));
		PartDefinition p_s3 = r.addOrReplaceChild("s3", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-0.5f, 0f, -2.5f, 1f, 6f, 5f),
				PartPose.offsetAndRotation(-4.6f, -8f, -2f, 0f, 0f, 0.25f));
		PartDefinition p_s4 = r.addOrReplaceChild("s4", CubeListBuilder.create()
				.texOffs(48, 0).addBox(-0.5f, 0f, -2.5f, 1f, 5f, 5f),
				PartPose.offsetAndRotation(4.6f, -8f, -2f, 0f, 0f, -0.25f));
		PartDefinition p_s5 = r.addOrReplaceChild("s5", CubeListBuilder.create()
				.texOffs(16, 19).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-2f, -8.5f, -2f, 0.5f, 0f, -0.4f));
		PartDefinition p_s6 = r.addOrReplaceChild("s6", CubeListBuilder.create()
				.texOffs(24, 19).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(2f, -8.5f, -1f, 0.4f, 0f, 0.5f));
		PartDefinition p_s7 = r.addOrReplaceChild("s7", CubeListBuilder.create()
				.texOffs(32, 19).addBox(-1.5f, -3f, -1f, 3f, 3f, 2f),
				PartPose.offsetAndRotation(0f, -8.5f, 2f, -0.6f, 0f, 0f));
		PartDefinition p_s8 = r.addOrReplaceChild("s8", CubeListBuilder.create()
				.texOffs(0, 19).addBox(-1.5f, 0f, -0.5f, 3f, 5f, 1f),
				PartPose.offsetAndRotation(-3.5f, -7f, 4.4f, 0.25f, 0f, -0.3f));
		PartDefinition p_s9 = r.addOrReplaceChild("s9", CubeListBuilder.create()
				.texOffs(20, 11).addBox(-1.5f, 0f, -0.5f, 3f, 6f, 1f),
				PartPose.offsetAndRotation(1f, -7f, 4.4f, 0.2f, 0f, 0.3f));
		PartDefinition p_s10 = r.addOrReplaceChild("s10", CubeListBuilder.create()
				.texOffs(0, 11).addBox(-0.5f, 0f, -2f, 1f, 4f, 4f),
				PartPose.offsetAndRotation(-4.7f, -5f, 0f, 0f, 0f, 0.45f));
		PartDefinition p_s11 = r.addOrReplaceChild("s11", CubeListBuilder.create()
				.texOffs(10, 11).addBox(-0.5f, 0f, -2f, 1f, 4f, 4f),
				PartPose.offsetAndRotation(4.7f, -5f, 0f, 0f, 0f, -0.45f));
		PartDefinition p_s12 = r.addOrReplaceChild("s12", CubeListBuilder.create()
				.texOffs(42, 19).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-3f, -8.5f, 1f, 0.3f, 0.3f, -0.9f));
		PartDefinition p_s13 = r.addOrReplaceChild("s13", CubeListBuilder.create()
				.texOffs(50, 19).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(3f, -8.5f, 1f, 0.3f, -0.3f, 0.9f));
		PartDefinition p_s14 = r.addOrReplaceChild("s14", CubeListBuilder.create()
				.texOffs(0, 25).addBox(-1f, -2.75f, -1f, 2f, 3f, 2f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-1f, -8.5f, -3f, -0.6f, 0f, -0.3f));
		PartDefinition p_s15 = r.addOrReplaceChild("s15", CubeListBuilder.create()
				.texOffs(8, 25).addBox(-1f, -2.75f, -1f, 2f, 3f, 2f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(1.5f, -8.5f, -3f, -0.7f, 0f, 0.4f));
		PartDefinition p_s16 = r.addOrReplaceChild("s16", CubeListBuilder.create()
				.texOffs(16, 25).addBox(-1.5f, 0f, -0.5f, 3f, 4f, 1f),
				PartPose.offsetAndRotation(-2f, -4f, 4.5f, 0.35f, 0f, -0.2f));
		PartDefinition p_s17 = r.addOrReplaceChild("s17", CubeListBuilder.create()
				.texOffs(48, 25).addBox(-1.5f, 0f, -0.5f, 3f, 3f, 1f),
				PartPose.offsetAndRotation(2f, -4f, 4.5f, 0.35f, 0f, 0.2f));
		PartDefinition p_pony = r.addOrReplaceChild("pony", CubeListBuilder.create()
				.texOffs(0, 30).addBox(-1.5f, -1f, 0f, 3f, 2f, 2f, new CubeDeformation(0.2f))
				.texOffs(28, 11).addBox(-2f, 1f, 0f, 4f, 4f, 3f, new CubeDeformation(0f, 0f, -0.2f))
				.texOffs(42, 11).addBox(-2.5f, 5f, 0.3f, 5f, 4f, 3f)
				.texOffs(24, 25).addBox(-1.5f, 9f, 0.5f, 3f, 3f, 2f),
				PartPose.offsetAndRotation(0f, -7f, 4.2f, 0.5f, 0f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static LayerDefinition hairMale() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_hairtop = r.addOrReplaceChild("hairtop", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.5f, -9.25f, -4.5f, 9f, 2f, 9f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_s0 = r.addOrReplaceChild("s0", CubeListBuilder.create()
				.texOffs(0, 21).addBox(-1.5f, 0f, -0.5f, 3f, 2f, 1f),
				PartPose.offsetAndRotation(-2.5f, -8.2f, -4.6f, -0.2f, 0f, -0.7f));
		PartDefinition p_s1 = r.addOrReplaceChild("s1", CubeListBuilder.create()
				.texOffs(8, 21).addBox(-1.5f, 0f, -0.5f, 3f, 2f, 1f),
				PartPose.offsetAndRotation(0.5f, -8.2f, -4.6f, -0.2f, 0f, -0.45f));
		PartDefinition p_s2 = r.addOrReplaceChild("s2", CubeListBuilder.create()
				.texOffs(16, 21).addBox(-1f, 0f, -0.5f, 2f, 2f, 1f),
				PartPose.offsetAndRotation(3f, -8.2f, -4.6f, -0.15f, 0f, 0.3f));
		PartDefinition p_s3 = r.addOrReplaceChild("s3", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-0.5f, 0f, -2.5f, 1f, 4f, 5f),
				PartPose.offsetAndRotation(-4.6f, -8f, -2f, 0f, 0f, 0.25f));
		PartDefinition p_s4 = r.addOrReplaceChild("s4", CubeListBuilder.create()
				.texOffs(48, 0).addBox(-0.5f, 0f, -2.5f, 1f, 3f, 5f),
				PartPose.offsetAndRotation(4.6f, -8f, -2f, 0f, 0f, -0.25f));
		PartDefinition p_s5 = r.addOrReplaceChild("s5", CubeListBuilder.create()
				.texOffs(0, 11).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-2f, -8.5f, -2f, 0.5f, 0f, -0.4f));
		PartDefinition p_s6 = r.addOrReplaceChild("s6", CubeListBuilder.create()
				.texOffs(8, 11).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(2f, -8.5f, -1f, 0.4f, 0f, 0.5f));
		PartDefinition p_s7 = r.addOrReplaceChild("s7", CubeListBuilder.create()
				.texOffs(16, 11).addBox(-1.5f, -3f, -1f, 3f, 3f, 2f),
				PartPose.offsetAndRotation(0f, -8.5f, 2f, -0.6f, 0f, 0f));
		PartDefinition p_s8 = r.addOrReplaceChild("s8", CubeListBuilder.create()
				.texOffs(26, 11).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-3f, -8.5f, 1f, 0.3f, 0.3f, -0.9f));
		PartDefinition p_s9 = r.addOrReplaceChild("s9", CubeListBuilder.create()
				.texOffs(34, 11).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(3f, -8.5f, 1f, 0.3f, -0.3f, 0.9f));
		PartDefinition p_s10 = r.addOrReplaceChild("s10", CubeListBuilder.create()
				.texOffs(42, 11).addBox(-1f, -2.75f, -1f, 2f, 3f, 2f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-1f, -8.5f, -3f, -0.6f, 0f, -0.3f));
		PartDefinition p_s11 = r.addOrReplaceChild("s11", CubeListBuilder.create()
				.texOffs(50, 11).addBox(-1f, -2.75f, -1f, 2f, 3f, 2f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(1.5f, -8.5f, -3f, -0.7f, 0f, 0.4f));
		PartDefinition p_m0 = r.addOrReplaceChild("m0", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-2.5f, -9f, -2f, 0.3f, 0f, -0.5f));
		PartDefinition p_m1 = r.addOrReplaceChild("m1", CubeListBuilder.create()
				.texOffs(8, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(0.5f, -9f, -1f, 0.2f, 0f, 0.4f));
		PartDefinition p_m2 = r.addOrReplaceChild("m2", CubeListBuilder.create()
				.texOffs(16, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-1f, -9f, 2f, -0.5f, 0f, -0.2f));
		PartDefinition p_m3 = r.addOrReplaceChild("m3", CubeListBuilder.create()
				.texOffs(24, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(2.5f, -9f, 2f, -0.4f, 0f, 0.5f));
		PartDefinition p_m4 = r.addOrReplaceChild("m4", CubeListBuilder.create()
				.texOffs(32, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-3.5f, -9f, 0.5f, 0f, 0f, -0.8f));
		PartDefinition p_m5 = r.addOrReplaceChild("m5", CubeListBuilder.create()
				.texOffs(40, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(3.5f, -9f, 0f, 0f, 0f, 0.8f));
		PartDefinition p_m6 = r.addOrReplaceChild("m6", CubeListBuilder.create()
				.texOffs(48, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(0f, -9f, 3.8f, -0.9f, 0f, 0f));
		PartDefinition p_m7 = r.addOrReplaceChild("m7", CubeListBuilder.create()
				.texOffs(56, 16).addBox(-1f, -3f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(-1.5f, -9f, -3.6f, 0.8f, 0f, -0.2f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static LayerDefinition gearFemale() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(20, 10).addBox(-2.5f, -0.95f, -3f, 5f, 2f, 6f, new CubeDeformation(0f, -0.35f, -0.4f))
				.texOffs(0, 35).addBox(-3f, 1f, -2.8f, 6f, 5f, 1f, new CubeDeformation(0f, 0f, -0.2f))
				.texOffs(24, 27).addBox(-4.5f, 9.1f, -2.5f, 9f, 2f, 5f, new CubeDeformation(-0.2f, -0.3f, -0.2f))
				.texOffs(28, 47).addBox(-1.5f, 9.1f, -2.8f, 3f, 2f, 1f, new CubeDeformation(-0.3f, -0.1f, -0.15f))
				.texOffs(14, 35).addBox(-4.5f, 5.55f, -2.5f, 9f, 1f, 5f, new CubeDeformation(-0.25f, -0.05f, -0.25f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(42, 10).addBox(-2.5f, -3f, -2.5f, 4f, 3f, 5f, new CubeDeformation(0f, -0.4f, 0f))
				.texOffs(0, 0).addBox(-2.5f, 5f, -2.5f, 4f, 5f, 5f, new CubeDeformation(-0.05f, -0.4f, -0.05f))
				.texOffs(42, 35).addBox(-2.5f, 9.3f, -2.5f, 4f, 1f, 5f, new CubeDeformation(-0.2f, -0.1f, -0.2f))
				.texOffs(36, 47).addBox(-1.5f, 6.5f, -2.95f, 2f, 2f, 1f, new CubeDeformation(-0.4f, 0f, -0.25f)),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(0, 19).addBox(-1.5f, -3f, -2.5f, 4f, 3f, 5f, new CubeDeformation(0f, -0.4f, 0f))
				.texOffs(18, 0).addBox(-1.5f, 5f, -2.5f, 4f, 5f, 5f, new CubeDeformation(-0.05f, -0.4f, -0.05f))
				.texOffs(0, 41).addBox(-1.5f, 9.3f, -2.5f, 4f, 1f, 5f, new CubeDeformation(-0.2f, -0.1f, -0.2f))
				.texOffs(42, 47).addBox(-0.5f, 6.5f, -2.95f, 2f, 2f, 1f, new CubeDeformation(-0.4f, 0f, -0.25f)),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-2.5f, 8.1f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.1f, -0.3f, -0.1f))
				.texOffs(0, 47).addBox(-2.5f, 10.05f, -3.8f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.25f, -0.3f))
				.texOffs(18, 19).addBox(-2.5f, 11.4f, -4.05f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.45f))
				.texOffs(18, 41).addBox(-2.5f, 8f, -2.5f, 5f, 1f, 5f, new CubeDeformation(-0.05f, -0.2f, -0.05f))
				.texOffs(48, 47).addBox(-1f, 3.95f, -2.75f, 2f, 2f, 1f, new CubeDeformation(0f, -0.25f, -0.25f)),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(0, 10).addBox(-2.5f, 8.1f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.1f, -0.3f, -0.1f))
				.texOffs(14, 47).addBox(-2.5f, 10.05f, -3.8f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.25f, -0.3f))
				.texOffs(0, 27).addBox(-2.5f, 11.4f, -4.05f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.45f))
				.texOffs(38, 41).addBox(-2.5f, 8f, -2.5f, 5f, 1f, 5f, new CubeDeformation(-0.05f, -0.2f, -0.05f))
				.texOffs(54, 47).addBox(-1f, 3.95f, -2.75f, 2f, 2f, 1f, new CubeDeformation(0f, -0.25f, -0.25f)),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static LayerDefinition gearMale() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(20, 10).addBox(-2.5f, -0.95f, -3f, 5f, 2f, 6f, new CubeDeformation(0f, -0.35f, -0.4f))
				.texOffs(0, 36).addBox(-3f, 1f, -2.8f, 6f, 5f, 1f, new CubeDeformation(0f, 0f, -0.2f))
				.texOffs(24, 28).addBox(-4.5f, 9.1f, -2.5f, 9f, 2f, 5f, new CubeDeformation(-0.2f, -0.3f, -0.2f))
				.texOffs(28, 48).addBox(-1.5f, 9.1f, -2.8f, 3f, 2f, 1f, new CubeDeformation(-0.3f, -0.1f, -0.15f))
				.texOffs(14, 36).addBox(-4.5f, 0.2f, -2.5f, 9f, 1f, 5f, new CubeDeformation(-0.25f, 0f, -0.25f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(42, 10).addBox(-3.5f, -3f, -2.5f, 5f, 3f, 5f, new CubeDeformation(0f, -0.4f, 0f))
				.texOffs(0, 0).addBox(-3.5f, 5f, -2.5f, 5f, 5f, 5f, new CubeDeformation(-0.05f, -0.4f, -0.05f))
				.texOffs(42, 36).addBox(-3.5f, 9.3f, -2.5f, 5f, 1f, 5f, new CubeDeformation(-0.2f, -0.1f, -0.2f))
				.texOffs(36, 48).addBox(-2f, 6.5f, -2.95f, 2f, 2f, 1f, new CubeDeformation(-0.4f, 0f, -0.25f)),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(0, 20).addBox(-1.5f, -3f, -2.5f, 5f, 3f, 5f, new CubeDeformation(0f, -0.4f, 0f))
				.texOffs(20, 0).addBox(-1.5f, 5f, -2.5f, 5f, 5f, 5f, new CubeDeformation(-0.05f, -0.4f, -0.05f))
				.texOffs(0, 42).addBox(-1.5f, 9.3f, -2.5f, 5f, 1f, 5f, new CubeDeformation(-0.2f, -0.1f, -0.2f))
				.texOffs(42, 48).addBox(0f, 6.5f, -2.95f, 2f, 2f, 1f, new CubeDeformation(-0.4f, 0f, -0.25f)),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(40, 0).addBox(-2.5f, 7.1f, -2.5f, 5f, 5f, 5f, new CubeDeformation(-0.1f, -0.3f, -0.1f))
				.texOffs(0, 48).addBox(-2.5f, 10.05f, -3.8f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.25f, -0.3f))
				.texOffs(20, 20).addBox(-2.5f, 11.4f, -4.05f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.45f))
				.texOffs(20, 42).addBox(-2.5f, 7f, -2.5f, 5f, 1f, 5f, new CubeDeformation(-0.05f, -0.2f, -0.05f))
				.texOffs(48, 48).addBox(-1f, 3.95f, -2.75f, 2f, 2f, 1f, new CubeDeformation(0f, -0.25f, -0.25f)),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(0, 10).addBox(-2.5f, 7.1f, -2.5f, 5f, 5f, 5f, new CubeDeformation(-0.1f, -0.3f, -0.1f))
				.texOffs(14, 48).addBox(-2.5f, 10.05f, -3.8f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.25f, -0.3f))
				.texOffs(0, 28).addBox(-2.5f, 11.4f, -4.05f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.45f))
				.texOffs(40, 42).addBox(-2.5f, 7f, -2.5f, 5f, 1f, 5f, new CubeDeformation(-0.05f, -0.2f, -0.05f))
				.texOffs(54, 48).addBox(-1f, 3.95f, -2.75f, 2f, 2f, 1f, new CubeDeformation(0f, -0.25f, -0.25f)),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	public static LayerDefinition humanFemale() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-5f, -9.6f, -5f, 10f, 3f, 10f, new CubeDeformation(-0.4f, -0.2f, -0.4f))
				.texOffs(76, 0).addBox(-5f, -7.5f, -5f, 10f, 2f, 10f, new CubeDeformation(-0.2f, -0.3f, -0.2f))
				.texOffs(0, 16).addBox(-5f, -7f, 3.1f, 10f, 10f, 2f, new CubeDeformation(-0.4f, 0f, -0.2f))
				.texOffs(0, 0).addBox(-5.3f, -6.5f, -3.25f, 2f, 9f, 7f, new CubeDeformation(-0.4f, 0f, -0.25f))
				.texOffs(18, 0).addBox(3.3f, -6.5f, -3.25f, 2f, 9f, 7f, new CubeDeformation(-0.4f, 0f, -0.25f))
				.texOffs(58, 36).addBox(-4.5f, 2.5f, 2.5f, 9f, 3f, 2f)
				.texOffs(64, 16).addBox(-5.6f, 1f, -1f, 2f, 4f, 4f, new CubeDeformation(-0.4f, 0f, 0f))
				.texOffs(76, 16).addBox(3.6f, 1f, -1f, 2f, 4f, 4f, new CubeDeformation(-0.4f, 0f, 0f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(40, 36).addBox(-3.5f, -0.6f, 1.7f, 7f, 4f, 2f, new CubeDeformation(-0.3f, -0.2f, -0.2f))
				.texOffs(80, 36).addBox(-2.5f, 6.4f, -2.75f, 5f, 4f, 1f, new CubeDeformation(0f, -0.4f, -0.2f))
				.texOffs(92, 36).addBox(-1.05f, 0.6f, -2.85f, 1f, 3f, 1f, new CubeDeformation(-0.25f, -0.2f, -0.25f))
				.texOffs(96, 36).addBox(0.05f, 0.4f, -2.85f, 1f, 3f, 1f, new CubeDeformation(-0.25f, -0.4f, -0.25f))
				.texOffs(88, 28).addBox(-4.5f, 10.45f, -2.5f, 9f, 2f, 5f, new CubeDeformation(-0.25f, -0.45f, -0.25f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(88, 16).addBox(-2.5f, 7.5f, -2.5f, 4f, 3f, 5f, new CubeDeformation(-0.2f, -0.4f, -0.2f)),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(106, 16).addBox(-1.5f, 7.5f, -2.5f, 4f, 3f, 5f, new CubeDeformation(-0.2f, -0.4f, -0.2f)),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(0, 36).addBox(-2.5f, 7.2f, -2.5f, 5f, 2f, 5f, new CubeDeformation(-0.3f, -0.4f, -0.3f))
				.texOffs(0, 28).addBox(-2.5f, 9.15f, -2.5f, 5f, 3f, 5f, new CubeDeformation(-0.1f, -0.45f, -0.1f))
				.texOffs(100, 36).addBox(-2.5f, 10f, -3.9f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.3f, -0.3f))
				.texOffs(0, 43).addBox(-1.5f, 9.4f, -2.6f, 3f, 1f, 1f, new CubeDeformation(-0.1f, 0f, 0f))
				.texOffs(20, 28).addBox(-2.5f, 11.3f, -4.1f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.4f))
				.texOffs(24, 16).addBox(-2.5f, -0.25f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.25f)),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(20, 36).addBox(-2.5f, 7.2f, -2.5f, 5f, 2f, 5f, new CubeDeformation(-0.3f, -0.4f, -0.3f))
				.texOffs(44, 28).addBox(-2.5f, 9.15f, -2.5f, 5f, 3f, 5f, new CubeDeformation(-0.1f, -0.45f, -0.1f))
				.texOffs(114, 36).addBox(-2.5f, 10f, -3.9f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.3f, -0.3f))
				.texOffs(8, 43).addBox(-1.5f, 9.4f, -2.6f, 3f, 1f, 1f, new CubeDeformation(-0.1f, 0f, 0f))
				.texOffs(64, 28).addBox(-2.5f, 11.3f, -4.1f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.4f))
				.texOffs(44, 16).addBox(-2.5f, -0.25f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.25f)),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 128, 128);
	}

	public static LayerDefinition humanMale() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_head = r.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5f, -9.6f, -5f, 10f, 3f, 10f, new CubeDeformation(-0.4f, -0.2f, -0.4f))
				.texOffs(40, 0).addBox(-5f, -7.5f, -5f, 10f, 2f, 10f, new CubeDeformation(-0.2f, -0.3f, -0.2f))
				.texOffs(32, 37).addBox(-4.5f, -6.2f, -4.75f, 9f, 1f, 1f)
				.texOffs(80, 0).addBox(-5.3f, -6.5f, -4f, 2f, 4f, 8f, new CubeDeformation(-0.4f, 0f, 0f))
				.texOffs(100, 0).addBox(3.3f, -6.5f, -4f, 2f, 4f, 8f, new CubeDeformation(-0.4f, 0f, 0f))
				.texOffs(44, 22).addBox(-5f, -6.5f, 3.15f, 10f, 5f, 2f, new CubeDeformation(-0.4f, 0f, -0.35f))
				.texOffs(38, 30).addBox(-5f, -2f, 1.8f, 10f, 2f, 3f, new CubeDeformation(-0.3f, -0.2f, -0.4f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_tuft0 = p_head.addOrReplaceChild("tuft0", CubeListBuilder.create()
				.texOffs(14, 37).addBox(-1f, -0.25f, -0.5f, 2f, 2f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-3f, -5.6f, -4.9f, -0.45f, 0f, -0.6f));
		PartDefinition p_tuft1 = p_head.addOrReplaceChild("tuft1", CubeListBuilder.create()
				.texOffs(20, 37).addBox(-1f, -0.2f, -0.5f, 2f, 2f, 1f, new CubeDeformation(0f, -0.2f, 0f)),
				PartPose.offsetAndRotation(-0.5f, -5.6f, -4.9f, -0.45f, 0f, 0.2f));
		PartDefinition p_tuft2 = p_head.addOrReplaceChild("tuft2", CubeListBuilder.create()
				.texOffs(26, 37).addBox(-1f, -0.3f, -0.5f, 2f, 2f, 1f, new CubeDeformation(0f, -0.3f, 0f)),
				PartPose.offsetAndRotation(2.2f, -5.6f, -4.9f, -0.45f, 0f, 0.6f));
		PartDefinition p_tuft3 = p_head.addOrReplaceChild("tuft3", CubeListBuilder.create()
				.texOffs(76, 30).addBox(-0.5f, -0.25f, -0.5f, 1f, 3f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-4.9f, -3f, -1f, 0f, 0f, 0.5f));
		PartDefinition p_tuft4 = p_head.addOrReplaceChild("tuft4", CubeListBuilder.create()
				.texOffs(80, 30).addBox(-0.5f, -0.25f, -0.5f, 1f, 3f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(4.9f, -3f, 0f, 0f, 0f, -0.5f));
		PartDefinition p_tuft5 = p_head.addOrReplaceChild("tuft5", CubeListBuilder.create()
				.texOffs(84, 30).addBox(-1f, -0.25f, -0.5f, 2f, 3f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(-2f, -2.5f, 4.4f, 0.5f, 0f, -0.3f));
		PartDefinition p_tuft6 = p_head.addOrReplaceChild("tuft6", CubeListBuilder.create()
				.texOffs(90, 30).addBox(-1f, -0.25f, -0.5f, 2f, 3f, 1f, new CubeDeformation(0f, -0.25f, 0f)),
				PartPose.offsetAndRotation(2f, -2.5f, 4.4f, 0.5f, 0f, 0.3f));
		PartDefinition p_body = r.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(20, 30).addBox(-3.5f, -0.6f, 1.7f, 7f, 4f, 2f, new CubeDeformation(-0.3f, -0.2f, -0.2f))
				.texOffs(64, 30).addBox(-2.5f, 6.4f, -2.75f, 5f, 4f, 1f, new CubeDeformation(0f, -0.4f, -0.2f))
				.texOffs(96, 30).addBox(-1.05f, 0.6f, -2.85f, 1f, 3f, 1f, new CubeDeformation(-0.25f, -0.2f, -0.25f))
				.texOffs(100, 30).addBox(0.05f, 0.4f, -2.85f, 1f, 3f, 1f, new CubeDeformation(-0.25f, -0.4f, -0.25f))
				.texOffs(68, 22).addBox(-4.5f, 10.45f, -2.5f, 9f, 2f, 5f, new CubeDeformation(-0.25f, -0.45f, -0.25f)),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_arm = r.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(40, 13).addBox(-3.5f, 7.5f, -2.5f, 5f, 3f, 5f, new CubeDeformation(-0.2f, -0.4f, -0.2f)),
				PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_arm = r.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(60, 13).addBox(-1.5f, 7.5f, -2.5f, 5f, 3f, 5f, new CubeDeformation(-0.2f, -0.4f, -0.2f)),
				PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
		PartDefinition p_right_leg = r.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(96, 22).addBox(-2.5f, 7.2f, -2.5f, 5f, 2f, 5f, new CubeDeformation(-0.3f, -0.4f, -0.3f))
				.texOffs(80, 13).addBox(-2.5f, 9.15f, -2.5f, 5f, 3f, 5f, new CubeDeformation(-0.1f, -0.45f, -0.1f))
				.texOffs(104, 30).addBox(-2.5f, 10f, -3.9f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.3f, -0.3f))
				.texOffs(52, 37).addBox(-1.5f, 9.4f, -2.6f, 3f, 1f, 1f, new CubeDeformation(-0.1f, 0f, 0f))
				.texOffs(100, 13).addBox(-2.5f, 11.3f, -4.1f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.4f))
				.texOffs(0, 13).addBox(-2.5f, -0.25f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.25f)),
				PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
		PartDefinition p_left_leg = r.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(0, 30).addBox(-2.5f, 7.2f, -2.5f, 5f, 2f, 5f, new CubeDeformation(-0.3f, -0.4f, -0.3f))
				.texOffs(0, 22).addBox(-2.5f, 9.15f, -2.5f, 5f, 3f, 5f, new CubeDeformation(-0.1f, -0.45f, -0.1f))
				.texOffs(0, 37).addBox(-2.5f, 10f, -3.9f, 5f, 2f, 2f, new CubeDeformation(-0.2f, -0.3f, -0.3f))
				.texOffs(60, 37).addBox(-1.5f, 9.4f, -2.6f, 3f, 1f, 1f, new CubeDeformation(-0.1f, 0f, 0f))
				.texOffs(20, 22).addBox(-2.5f, 11.3f, -4.1f, 5f, 1f, 7f, new CubeDeformation(0f, -0.2f, -0.4f))
				.texOffs(20, 13).addBox(-2.5f, -0.25f, -2.5f, 5f, 4f, 5f, new CubeDeformation(-0.25f)),
				PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 128, 128);
	}

	@Override
	public void render(PlayerCloneEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		this.model = e.isFemale() ? slim : wide;
		this.model.hat.visible = true;
		this.model.jacket.visible = this.model.leftSleeve.visible = this.model.rightSleeve.visible = true;
		this.model.leftPants.visible = this.model.rightPants.visible = true;
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	protected void scale(PlayerCloneEntity e, PoseStack matrices, float amount) {
		float s = e.isFemale() ? 0.78f : 0.8f;
		matrices.scale(s, s, s);
	}

	private static String name(PlayerCloneEntity e) {
		return "clone_" + (e.isFemale() ? "female" : "male") + (e.isDark() ? "_dark" : "");
	}

	private static ResourceLocation glow(PlayerCloneEntity e) {
		return PhantomMod.id("textures/entity/" + name(e) + "_glow.png");
	}

	@Override
	public ResourceLocation getTextureLocation(PlayerCloneEntity e) {
		if (!e.isGhostForm()) return PhantomMod.id("textures/entity/clone_human_" + (e.isFemale() ? "female" : "male") + ".png");
		return PhantomMod.id("textures/entity/" + name(e) + ".png");
	}

	@Override
	protected boolean shouldShowName(PlayerCloneEntity e) {
		return e.hasCustomName() && net.minecraft.client.Minecraft.getInstance().crosshairPickEntity == e;
	}
}
