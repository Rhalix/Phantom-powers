package com.phantompowers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phantompowers.PhantomMod;
import com.phantompowers.entity.DoloraEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Draws Dolora in whichever form she's in. While she transforms she shudders and swells out of a violet flash;
 * the wraith grows bigger the more misery it eats.
 */
public class DoloraRenderer extends MobRenderer<DoloraEntity, DoloraModel> {
	private static final String[] NAMES = {"dolora_counselor", "dolora_misery", "dolora_queen"};
	private static final ResourceLocation[] TEX = new ResourceLocation[3], GLOW = new ResourceLocation[3];

	static {
		for (int i = 0; i < 3; i++) {
			TEX[i] = PhantomMod.id("textures/entity/" + NAMES[i] + ".png");
			GLOW[i] = PhantomMod.id("textures/entity/" + NAMES[i] + "_glow.png");
		}
	}

	public DoloraRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new DoloraModel(ctx.bakeLayer(DoloraModel.COUNSELOR), ctx.bakeLayer(DoloraModel.MISERY), ctx.bakeLayer(DoloraModel.QUEEN)), 0.5f);
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack matrices, MultiBufferSource consumers, int light, DoloraEntity e, float limbAngle, float limbDistance,
					float tickDelta, float age, float headYaw, float headPitch) {
				if (e.isInvisible()) return;
				getParentModel().renderToBuffer(matrices, consumers.getBuffer(RenderType.eyes(GLOW[phase(e)])), 0xF000F0, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
			}
		});
	}

	private static int phase(DoloraEntity e) {
		return Mth.clamp(e.phase(), 0, 2);
	}

	@Override
	protected void scale(DoloraEntity e, PoseStack matrices, float amount) {
		float s = e.phase() == DoloraEntity.WRAITH ? 1.1f + e.fed() * 0.6f : e.phase() == DoloraEntity.QUEEN ? 1.15f : 1f;
		int ch = e.changing();
		if (ch > 0) {
			// shuddering and swelling into the new form
			float k = 1f - ch / 60f;
			s *= 0.55f + 0.45f * k * k;
			float shake = Mth.sin((e.tickCount + amount) * 2.3f) * 0.05f * (1 - k);
			matrices.translate(shake, 0, -shake);
		}
		matrices.scale(s, s, s);
	}

	@Override
	protected int getBlockLightLevel(DoloraEntity e, BlockPos pos) {
		return e.phase() == DoloraEntity.HUMAN ? super.getBlockLightLevel(e, pos) : 12;
	}

	@Override
	protected RenderType getRenderType(DoloraEntity e, boolean showBody, boolean translucent, boolean showOutline) {
		if (showBody && e.phase() != DoloraEntity.HUMAN) return RenderType.entityTranslucent(getTextureLocation(e));
		return super.getRenderType(e, showBody, translucent, showOutline);
	}

	@Override
	public ResourceLocation getTextureLocation(DoloraEntity e) {
		return TEX[phase(e)];
	}
}
