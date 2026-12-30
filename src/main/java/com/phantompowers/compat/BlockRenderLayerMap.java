package com.phantompowers.compat;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BlockRenderLayerMap {
	public static final BlockRenderLayerMap INSTANCE = new BlockRenderLayerMap();

	static final Map<Block, RenderType> LAYERS = new LinkedHashMap<>();

	public void putBlock(Block block, RenderType layer) {
		LAYERS.put(block, layer);
	}

	public void putBlocks(RenderType layer, Block... blocks) {
		for (Block b : blocks) LAYERS.put(b, layer);
	}
}
