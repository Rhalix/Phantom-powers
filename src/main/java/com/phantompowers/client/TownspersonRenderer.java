package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.TownspersonEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Amity Park locals: player-shaped people with their own skins (slim arms for the girls), who bop along when dancing. */
public class TownspersonRenderer extends MobRenderer<TownspersonEntity, TownspersonRenderer.Model> {
	private final Model wide, slim, sam, lancer, princess, paulina, paulinaDance, samDance, tucker;

	public TownspersonRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new Model(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
		this.wide = this.model;
		this.slim = new Model(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
		this.sam = new Model(SamModelData.getTexturedModelData().bakeRoot(), true);
		this.lancer = new Model(LancerModelData.getTexturedModelData().bakeRoot(), false);
		this.princess = new Model(PrincessModelData.getTexturedModelData().bakeRoot(), true);
		this.paulina = new Model(PaulinaModelData.getTexturedModelData().bakeRoot(), true);
		this.paulinaDance = new Model(PaulinaDanceModelData.getTexturedModelData().bakeRoot(), true);
		this.samDance = new Model(SamDanceModelData.getTexturedModelData().bakeRoot(), true);
		this.tucker = new Model(TuckerModelData.getTexturedModelData().bakeRoot(), false);
	}

	@Override
	public void render(TownspersonEntity e, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light) {
		this.model = DanceWardrobe.select(e, SamModelSelector.select(e, wide, slim, sam, lancer, princess, paulina, tucker), paulinaDance, samDance);
		super.render(e, yaw, tickDelta, matrices, consumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(TownspersonEntity e) {
		return DanceWardrobe.texture(e, PhantomMod.id("textures/entity/townsperson/" + TownspersonEntity.SKINS[e.variant()] + ".png"));
	}

	@Override
	protected void scale(TownspersonEntity e, PoseStack matrices, float amount) {
		float s = 0.9375f;
		matrices.scale(s, s, s);
	}

	public static class Model extends PlayerModel<TownspersonEntity> {
		public Model(ModelPart root, boolean thinArms) {
			super(root, thinArms);
		}

		@Override
		public void setupAnim(TownspersonEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
			super.setupAnim(e, limbAngle, limbDistance, age, headYaw, headPitch);
			if (!e.dancing()) return;
			float beat = age * 0.35f + e.getId();
			rightArm.xRot = -2.5f + Mth.sin(beat) * 0.45f;
			leftArm.xRot = -2.5f + Mth.cos(beat) * 0.45f;
			rightArm.zRot = 0.3f;
			leftArm.zRot = -0.3f;
			head.xRot = Mth.sin(beat * 2f) * 0.15f;
			head.zRot = Mth.sin(beat) * 0.12f;
			rightLeg.xRot = Mth.sin(beat) * 0.25f;
			leftLeg.xRot = -Mth.sin(beat) * 0.25f;
			body.zRot = Mth.sin(beat) * 0.05f;
			hat.copyFrom(head);
			rightSleeve.copyFrom(rightArm);
			leftSleeve.copyFrom(leftArm);
			rightPants.copyFrom(rightLeg);
			leftPants.copyFrom(leftLeg);
			jacket.copyFrom(body);
		}
	}
}
