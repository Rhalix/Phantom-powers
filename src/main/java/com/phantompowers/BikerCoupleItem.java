package com.phantompowers;

import com.phantompowers.entity.RevEntity;
import com.phantompowers.entity.RoxyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Spawn egg for the Biker Couple fight: Rev on his bike with Roxy riding on the back. */
public class BikerCoupleItem extends Item {
	public BikerCoupleItem(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		if (!(ctx.getLevel() instanceof ServerLevel w)) return InteractionResult.SUCCESS;
		BlockPos at = ctx.getClickedPos().relative(ctx.getClickedFace());
		spawnCouple(w, Vec3.atBottomCenterOf(at), ctx.getPlayer() == null ? 0 : ctx.getPlayer().getYRot() + 180);
		if (ctx.getPlayer() != null && !ctx.getPlayer().isCreative()) ctx.getItemInHand().shrink(1);
		return InteractionResult.CONSUME;
	}

	/** Rev with Roxy on the back seat. */
	public static RevEntity spawnCouple(ServerLevel w, Vec3 at, float yaw) {
		RevEntity rev = ModEntities.REV.create(w);
		RoxyEntity roxy = ModEntities.ROXY.create(w);
		if (rev == null || roxy == null) return null;
		rev.moveTo(at.x, at.y, at.z, yaw, 0);
		roxy.moveTo(at.x, at.y + 1, at.z, yaw, 0);
		rev.setPersistenceRequired();
		roxy.setPersistenceRequired();
		w.addFreshEntity(rev);
		w.addFreshEntity(roxy);
		roxy.startRiding(rev, true);
		return rev;
	}
}
