package com.phantompowers.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;

/** How many boss bars are showing, so the quest compass can sit underneath them. */
@Mixin(BossHealthOverlay.class)
public interface BossBarHudAccessor {
	@Accessor("events")
	Map<UUID, LerpingBossEvent> phantom$bossBars();
}
