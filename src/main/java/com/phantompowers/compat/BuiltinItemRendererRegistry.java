package com.phantompowers.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.HashMap;
import java.util.Map;

public final class BuiltinItemRendererRegistry {
	public static final BuiltinItemRendererRegistry INSTANCE = new BuiltinItemRendererRegistry();

	public interface DynamicItemRenderer {
		void render(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay);
	}

	static final Map<Item, DynamicItemRenderer> RENDERERS = new HashMap<>();
	private static BlockEntityWithoutLevelRenderer bewlr;

	public void register(ItemLike item, DynamicItemRenderer renderer) {
		RENDERERS.put(item.asItem(), renderer);
	}

	/** The renderer items with a built-in model hand to Forge (from their initializeClient). */
	public static BlockEntityWithoutLevelRenderer renderer() {
		if (bewlr == null) {
			Minecraft mc = Minecraft.getInstance();
			bewlr = new BlockEntityWithoutLevelRenderer(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels()) {
				@Override
				public void renderByItem(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource buffers, int light, int overlay) {
					DynamicItemRenderer r = RENDERERS.get(stack.getItem());
					if (r != null) r.render(stack, mode, matrices, buffers, light, overlay);
				}
			};
		}
		return bewlr;
	}
}
