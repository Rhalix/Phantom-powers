package com.phantompowers.compat;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class ServerLivingEntityEvents {
	private ServerLivingEntityEvents() {}

	public static final Event<AllowDamage> ALLOW_DAMAGE = new Event<>();
	public static final Event<AllowDeath> ALLOW_DEATH = new Event<>();
	public static final Event<AfterDeath> AFTER_DEATH = new Event<>();

	public interface AllowDamage {
		boolean allowDamage(LivingEntity entity, DamageSource source, float amount);
	}

	public interface AllowDeath {
		boolean allowDeath(LivingEntity entity, DamageSource source, float amount);
	}

	public interface AfterDeath {
		void afterDeath(LivingEntity entity, DamageSource source);
	}
}
