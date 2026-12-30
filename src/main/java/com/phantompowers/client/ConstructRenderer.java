package com.phantompowers.client;

import com.phantompowers.entity.EctoConstructEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phantompowers.PhantomMod;

/**
 * Ecto Constructs, drawn as huge see-through weapons of glowing green energy: they fade in high above
 * the target, hang there turning, then come crashing down and dissolve.
 */
public class ConstructRenderer extends EntityRenderer<EctoConstructEntity> {
	private static final String[] NAMES = {"construct_sword", "construct_hammer", "construct_fist"};
	private static final int[] TEX_H = {64, 64, 128};
	private static final ResourceLocation[] TEX = new ResourceLocation[3], GLOW = new ResourceLocation[3];
	private static ModelPart[] models;

	static {
		for (int i = 0; i < 3; i++) {
			TEX[i] = PhantomMod.id("textures/entity/" + NAMES[i] + ".png");
			GLOW[i] = PhantomMod.id("textures/entity/" + NAMES[i] + "_glow.png");
		}
	}

	public ConstructRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		if (models == null) models = new ModelPart[]{sword().bakeRoot(), hammer().bakeRoot(), fist().bakeRoot()};
	}

	private static LayerDefinition sword() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_sword = r.addOrReplaceChild("sword", CubeListBuilder.create()
				.texOffs(122, 43).addBox(-1f, -2f, -0.5f, 2f, 2f, 1f)
				.texOffs(62, 43).addBox(-2f, -5f, -1f, 4f, 3f, 2f)
				.texOffs(0, 43).addBox(-3f, -9f, -1f, 6f, 4f, 2f)
				.texOffs(10, 0).addBox(-4f, -38f, -1f, 8f, 29f, 2f)
				.texOffs(0, 0).addBox(-0.5f, -37f, -2f, 1f, 30f, 4f, new CubeDeformation(0f, 0f, -0.4f))
				.texOffs(82, 43).addBox(-5f, -34f, -0.5f, 1f, 3f, 1f)
				.texOffs(86, 43).addBox(-5f, -28f, -0.5f, 1f, 3f, 1f)
				.texOffs(90, 43).addBox(-5f, -22f, -0.5f, 1f, 3f, 1f)
				.texOffs(94, 43).addBox(-5f, -16f, -0.5f, 1f, 3f, 1f)
				.texOffs(98, 43).addBox(-5f, -10f, -0.5f, 1f, 3f, 1f)
				.texOffs(102, 43).addBox(4f, -34f, -0.5f, 1f, 3f, 1f)
				.texOffs(106, 43).addBox(4f, -28f, -0.5f, 1f, 3f, 1f)
				.texOffs(110, 43).addBox(4f, -22f, -0.5f, 1f, 3f, 1f)
				.texOffs(114, 43).addBox(4f, -16f, -0.5f, 1f, 3f, 1f)
				.texOffs(118, 43).addBox(4f, -10f, -0.5f, 1f, 3f, 1f)
				.texOffs(16, 43).addBox(-5f, -41f, -1.5f, 10f, 3f, 3f)
				.texOffs(70, 34).addBox(-11f, -43f, -2f, 22f, 3f, 4f)
				.texOffs(114, 0).addBox(-13f, -47f, -2f, 3f, 5f, 4f)
				.texOffs(0, 34).addBox(10f, -47f, -2f, 3f, 5f, 4f)
				.texOffs(42, 43).addBox(-14f, -50f, -1.5f, 2f, 3f, 3f)
				.texOffs(52, 43).addBox(12f, -50f, -1.5f, 2f, 3f, 3f)
				.texOffs(94, 0).addBox(-2f, -45f, -3f, 4f, 4f, 6f)
				.texOffs(30, 0).addBox(-1.5f, -56f, -1.5f, 3f, 11f, 3f)
				.texOffs(50, 34).addBox(-2.5f, -59f, -2.5f, 5f, 3f, 5f)
				.texOffs(74, 43).addBox(-1f, -62f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_ring_a = p_sword.addOrReplaceChild("ring_a", CubeListBuilder.create()
				.texOffs(0, 49).addBox(-7f, -0.5f, -7f, 14f, 1f, 1f)
				.texOffs(30, 49).addBox(-7f, -0.5f, 6f, 14f, 1f, 1f)
				.texOffs(42, 0).addBox(-7f, -0.5f, -6f, 1f, 1f, 12f)
				.texOffs(68, 0).addBox(6f, -0.5f, -6f, 1f, 1f, 12f),
				PartPose.offsetAndRotation(0f, -22f, 0f, 0.3f, 0f, 0f));
		PartDefinition p_ring_b = p_sword.addOrReplaceChild("ring_b", CubeListBuilder.create()
				.texOffs(60, 49).addBox(-5f, -0.5f, -5f, 10f, 1f, 1f)
				.texOffs(82, 49).addBox(-5f, -0.5f, 4f, 10f, 1f, 1f)
				.texOffs(14, 34).addBox(-5f, -0.5f, -4f, 1f, 1f, 8f)
				.texOffs(32, 34).addBox(4f, -0.5f, -4f, 1f, 1f, 8f),
				PartPose.offsetAndRotation(0f, -12f, 0f, -0.3f, 0.6f, 0f));
		return LayerDefinition.create(data, 128, 128);
	}

	private static LayerDefinition hammer() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_hammer = r.addOrReplaceChild("hammer", CubeListBuilder.create()
				.texOffs(16, 0).addBox(-9f, -13f, -6f, 18f, 13f, 12f)
				.texOffs(76, 0).addBox(-10f, -12f, -5f, 1f, 11f, 10f)
				.texOffs(98, 0).addBox(9f, -12f, -5f, 1f, 11f, 10f)
				.texOffs(36, 32).addBox(-11f, -11f, -4f, 1f, 9f, 8f)
				.texOffs(54, 32).addBox(10f, -11f, -4f, 1f, 9f, 8f)
				.texOffs(34, 50).addBox(-8f, -14f, -5f, 16f, 1f, 10f)
				.texOffs(86, 50).addBox(-6f, -11f, -7f, 12f, 9f, 1f)
				.texOffs(0, 67).addBox(-6f, -11f, 6f, 12f, 9f, 1f)
				.texOffs(0, 32).addBox(-1.5f, -17f, -7.5f, 3f, 3f, 15f)
				.texOffs(122, 67).addBox(-12.75f, -8f, -0.5f, 2f, 2f, 1f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(0, 77).addBox(10.75f, -8f, -0.5f, 2f, 2f, 1f, new CubeDeformation(-0.25f, 0f, 0f))
				.texOffs(26, 67).addBox(-3f, -17f, -3f, 6f, 4f, 6f)
				.texOffs(0, 0).addBox(-2f, -45f, -2f, 4f, 28f, 4f)
				.texOffs(74, 67).addBox(-2.5f, -30f, -2.5f, 5f, 2f, 5f)
				.texOffs(94, 67).addBox(-2.5f, -40f, -2.5f, 5f, 2f, 5f)
				.texOffs(50, 67).addBox(-3f, -48f, -3f, 6f, 3f, 6f)
				.texOffs(114, 67).addBox(-1f, -51f, -1f, 2f, 3f, 2f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_ring_a = p_hammer.addOrReplaceChild("ring_a", CubeListBuilder.create()
				.texOffs(6, 77).addBox(-14f, -0.5f, -9f, 28f, 1f, 1f)
				.texOffs(64, 77).addBox(-14f, -0.5f, 8f, 28f, 1f, 1f)
				.texOffs(72, 32).addBox(-14f, -0.5f, -8f, 1f, 1f, 16f)
				.texOffs(0, 50).addBox(13f, -0.5f, -8f, 1f, 1f, 16f),
				PartPose.offsetAndRotation(0f, -7f, 0f, 0f, 0f, 0.4f));
		return LayerDefinition.create(data, 128, 128);
	}

	private static LayerDefinition fist() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_fist = r.addOrReplaceChild("fist", CubeListBuilder.create()
				.texOffs(50, 0).addBox(-8f, -17f, -5f, 16f, 11f, 11f)
				.texOffs(62, 46).addBox(-8.2f, -7f, -7f, 4f, 7f, 8f, new CubeDeformation(-0.2f, 0f, 0f))
				.texOffs(86, 46).addBox(-4.1f, -7f, -7f, 4f, 7f, 8f, new CubeDeformation(-0.2f, 0f, 0f))
				.texOffs(0, 62).addBox(0f, -7f, -7f, 4f, 7f, 8f, new CubeDeformation(-0.2f, 0f, 0f))
				.texOffs(24, 62).addBox(4.1f, -7f, -7f, 4f, 7f, 8f, new CubeDeformation(-0.2f, 0f, 0f))
				.texOffs(92, 77).addBox(-7.7f, -1.6f, -6.6f, 3f, 2f, 7f, new CubeDeformation(-0.1f, -0.4f, 0f))
				.texOffs(0, 91).addBox(-3.6f, -1.6f, -6.6f, 3f, 2f, 7f, new CubeDeformation(-0.1f, -0.4f, 0f))
				.texOffs(20, 91).addBox(0.5f, -1.6f, -6.6f, 3f, 2f, 7f, new CubeDeformation(-0.1f, -0.4f, 0f))
				.texOffs(40, 91).addBox(4.6f, -1.6f, -6.6f, 3f, 2f, 7f, new CubeDeformation(-0.1f, -0.4f, 0f))
				.texOffs(76, 27).addBox(-11.5f, -15f, -6f, 4f, 10f, 7f)
				.texOffs(60, 91).addBox(-11f, -8f, -8f, 7f, 3f, 4f)
				.texOffs(0, 46).addBox(-9f, -20f, -6.5f, 18f, 3f, 13f)
				.texOffs(0, 0).addBox(-7f, -36f, -5.5f, 14f, 16f, 11f)
				.texOffs(48, 62).addBox(-7.5f, -31f, -6f, 15f, 2f, 12f)
				.texOffs(0, 77).addBox(-7.5f, -26f, -6f, 15f, 2f, 12f)
				.texOffs(54, 77).addBox(-5.5f, -42f, -4f, 11f, 6f, 8f),
				PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
		PartDefinition p_ring_a = p_fist.addOrReplaceChild("ring_a", CubeListBuilder.create()
				.texOffs(82, 91).addBox(-11f, -0.5f, -10f, 22f, 1f, 1f)
				.texOffs(0, 100).addBox(-11f, -0.5f, 9f, 22f, 1f, 1f)
				.texOffs(0, 27).addBox(-11f, -0.5f, -9f, 1f, 1f, 18f)
				.texOffs(38, 27).addBox(10f, -0.5f, -9f, 1f, 1f, 18f),
				PartPose.offsetAndRotation(0f, -28f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 128, 128);
	}

	@Override
	public void render(EctoConstructEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		int kind = Mth.clamp(e.kind(), 0, 2);
		float t = e.tickCount + tickDelta;
		float slam = EctoConstructEntity.SLAM;
		float grow = Mth.clamp(t / 8f, 0f, 1f);
		float fade = t < slam ? 1f : Mth.clamp(1f - (t - slam - 6f) / (EctoConstructEntity.LIFE - slam - 6f), 0f, 1f);
		// height above the target: rises in, hovers, then drops like a stone
		float height;
		if (t < slam - 6) height = 7f + 1.5f * (1 - grow) + Mth.sin(t * 0.25f) * 0.25f;
		else if (t < slam) {
			float k = (t - (slam - 6)) / 6f;
			height = 7.4f * (1 - k * k);
		} else height = 0f;
		float spin = t < slam ? t * 6f : slam * 6f;
		matrices.pushPose();
		matrices.translate(0, height, 0);
		matrices.mulPose(Axis.YP.rotationDegrees(-yaw + (kind == 0 ? spin * 0.3f : 0)));
		if (kind == 1 && t < slam) {
			// the hammer winds up, head high, then swings down onto the target
			float k = t < slam - 6 ? 0f : (t - (slam - 6)) / 6f;
			matrices.translate(0, 2.8, 0);
			matrices.mulPose(Axis.XP.rotationDegrees(180f - 180f * k * k));
			matrices.translate(0, -2.8, 0);
		}
		float s = 0.2f + 0.8f * grow;
		float pulse = 1f + Mth.sin(t * 0.6f) * 0.03f;
		matrices.scale(-s * pulse, -s * pulse, s * pulse);
		// rune rings spin around the weapon
		ModelPart body = models[kind].getChild(kind == 0 ? "sword" : kind == 1 ? "hammer" : "fist");
		ModelPart ringA = body.getChild("ring_a");
		ringA.yRot = t * 0.25f;
		if (kind == 0) body.getChild("ring_b").yRot = -t * 0.35f;
		int a = (int) (200 * fade);
		int argb = a << 24 | 0xFFFFFF;
		if (a > 4) {
			models[kind].render(matrices, consumers.getBuffer(RenderType.entityTranslucentEmissive(TEX[kind])), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(argb), com.phantompowers.compat.Col.g(argb), com.phantompowers.compat.Col.b(argb), com.phantompowers.compat.Col.a(argb));
			models[kind].render(matrices, consumers.getBuffer(RenderType.eyes(GLOW[kind])), 0xF000F0, OverlayTexture.NO_OVERLAY, com.phantompowers.compat.Col.r(((int) (255 * fade)) << 24 | 0xFFFFFF), com.phantompowers.compat.Col.g(((int) (255 * fade)) << 24 | 0xFFFFFF), com.phantompowers.compat.Col.b(((int) (255 * fade)) << 24 | 0xFFFFFF), com.phantompowers.compat.Col.a(((int) (255 * fade)) << 24 | 0xFFFFFF));
		}
		matrices.popPose();
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public boolean shouldRender(EctoConstructEntity e, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
		return true;
	}

	@Override
	public ResourceLocation getTextureLocation(EctoConstructEntity e) {
		return TEX[Mth.clamp(e.kind(), 0, 2)];
	}
}
