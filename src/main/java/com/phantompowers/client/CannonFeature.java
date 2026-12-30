package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.GhostFlags;
import com.phantompowers.PhantomMod;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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

/** Backpack cannons: twin shoulder-mounted blasters that unfold from the suit pack and aim where you look. */
public class CannonFeature extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(PhantomMod.id("backpack_cannons"), "main");
	private static final ResourceLocation TEXTURE = PhantomMod.id("textures/entity/backpack_cannons.png");
	private static final ResourceLocation GLOW = PhantomMod.id("textures/entity/backpack_cannons_glow.png");
	/** Unfold progress per player (0 stowed .. 1 deployed). */
	private static final Map<UUID, Float> DEPLOY = new ConcurrentHashMap<>();
	private final ModelPart root, mountL, mountR, jointL, jointR, cannonL, cannonR;

	public CannonFeature(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx, ModelPart root) {
		super(ctx);
		this.root = root;
		mountL = root.getChild("mount_left");
		mountR = root.getChild("mount_right");
		jointL = mountL.getChild("joint_left");
		jointR = mountR.getChild("joint_right");
		cannonL = jointL.getChild("cannon_left");
		cannonR = jointR.getChild("cannon_right");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition r = data.getRoot();
		PartDefinition p_mount_left = r.addOrReplaceChild("mount_left", CubeListBuilder.create()
				.texOffs(24, 26).addBox(-1.5f, -1f, -1.5f, 3f, 2f, 3f)
				.texOffs(16, 19).addBox(-1f, -5f, -1f, 2f, 4f, 2f),
				PartPose.offsetAndRotation(4f, 1f, 4f, 0f, 0f, 0f));
		PartDefinition p_joint_left = p_mount_left.addOrReplaceChild("joint_left", CubeListBuilder.create()
				.texOffs(24, 19).addBox(-1.5f, -1.5f, -1.5f, 3f, 3f, 3f)
				.texOffs(32, 32).addBox(0.25f, -1f, -1f, 2f, 2f, 2f, new CubeDeformation(-0.25f, 0f, 0f)),
				PartPose.offsetAndRotation(0f, -5f, 0f, 0f, 0f, 0f));
		PartDefinition p_cannon_left = p_joint_left.addOrReplaceChild("cannon_left", CubeListBuilder.create()
				.texOffs(0, 0).addBox(0f, -2f, -2f, 4f, 4f, 7f)
				.texOffs(44, 0).addBox(0.5f, -1.5f, -7f, 3f, 3f, 5f)
				.texOffs(36, 26).addBox(0f, -2f, -5f, 4f, 4f, 1f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(46, 26).addBox(0f, -2f, -3f, 4f, 4f, 1f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(16, 11).addBox(-0.5f, -2.5f, -9f, 5f, 5f, 2f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(30, 11).addBox(0.5f, -3.75f, -1f, 3f, 2f, 5f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(40, 32).addBox(1.5f, -4.5f, 0f, 1f, 1f, 3f)
				.texOffs(48, 32).addBox(1f, -5.75f, -1f, 2f, 2f, 2f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(36, 19).addBox(3.75f, -1f, 0f, 2f, 2f, 4f, new CubeDeformation(-0.25f, 0f, 0f)),
				PartPose.offsetAndRotation(1.5f, -1f, 0f, 0f, 0f, 0f));
		PartDefinition p_mount_right = r.addOrReplaceChild("mount_right", CubeListBuilder.create()
				.texOffs(0, 32).addBox(-1.5f, -1f, -1.5f, 3f, 2f, 3f)
				.texOffs(48, 19).addBox(-1f, -5f, -1f, 2f, 4f, 2f),
				PartPose.offsetAndRotation(-4f, 1f, 4f, 0f, 0f, 0f));
		PartDefinition p_joint_right = p_mount_right.addOrReplaceChild("joint_right", CubeListBuilder.create()
				.texOffs(0, 26).addBox(-1.5f, -1.5f, -1.5f, 3f, 3f, 3f)
				.texOffs(56, 32).addBox(-2.25f, -1f, -1f, 2f, 2f, 2f, new CubeDeformation(-0.25f, 0f, 0f)),
				PartPose.offsetAndRotation(0f, -5f, 0f, 0f, 0f, 0f));
		PartDefinition p_cannon_right = p_joint_right.addOrReplaceChild("cannon_right", CubeListBuilder.create()
				.texOffs(22, 0).addBox(-4f, -2f, -2f, 4f, 4f, 7f)
				.texOffs(0, 11).addBox(-3.5f, -1.5f, -7f, 3f, 3f, 5f)
				.texOffs(12, 32).addBox(-4f, -2f, -5f, 4f, 4f, 1f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(22, 32).addBox(-4f, -2f, -3f, 4f, 4f, 1f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(46, 11).addBox(-4.5f, -2.5f, -9f, 5f, 5f, 2f, new CubeDeformation(-0.25f, -0.25f, 0f))
				.texOffs(0, 19).addBox(-3.5f, -3.75f, -1f, 3f, 2f, 5f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(0, 37).addBox(-2.5f, -4.5f, 0f, 1f, 1f, 3f)
				.texOffs(8, 37).addBox(-3f, -5.75f, -1f, 2f, 2f, 2f, new CubeDeformation(0f, -0.25f, 0f))
				.texOffs(12, 26).addBox(-5.75f, -1f, 0f, 2f, 2f, 4f, new CubeDeformation(-0.25f, 0f, 0f)),
				PartPose.offsetAndRotation(-1.5f, -1f, 0f, 0f, 0f, 0f));
		return LayerDefinition.create(data, 64, 64);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource consumers, int light, AbstractClientPlayer p,
			float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
		boolean on = !GhostFlags.CLIENT_CANNONS.isEmpty() && GhostFlags.CLIENT_CANNONS.contains(p.getUUID());
		float d = DEPLOY.getOrDefault(p.getUUID(), 0f);
		d = Mth.clamp(d + (on ? 0.02f : -0.03f) * Math.max(1f, 60f / Math.max(1f, net.minecraft.client.Minecraft.getInstance().getFps())), 0f, 1f);
		if (d <= 0f) {
			DEPLOY.remove(p.getUUID());
			return;
		}
		DEPLOY.put(p.getUUID(), d);
		if (p.isInvisible()) return;
		float e = d * d * (3 - 2 * d);
		// mounts swing up out of the pack, then the barrels track your aim
		mountL.xRot = mountR.xRot = (1 - e) * 1.6f;
		mountL.y = mountR.y = 1f + (1 - e) * 4f;
		float yaw = Mth.clamp(headYaw, -60f, 60f) * Mth.DEG_TO_RAD * e;
		float pitch = Mth.clamp(headPitch, -50f, 60f) * Mth.DEG_TO_RAD * e;
		float recoil = Mth.sin(age * 0.9f) * 0.02f * e;
		// the elbow joints lift the guns clear of your shoulders, the barrels follow your aim
		jointL.xRot = jointR.xRot = -(1 - e) * 1.2f;
		jointL.zRot = -0.12f * e;
		jointR.zRot = 0.12f * e;
		cannonL.yRot = cannonR.yRot = yaw;
		cannonL.xRot = cannonR.xRot = pitch + recoil;
		matrices.pushPose();
		getParentModel().body.translateAndRotate(matrices);
		root.render(matrices, consumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
		root.render(matrices, consumers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY);
		matrices.popPose();
	}
}
