package com.phantompowers;

import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.phantompowers.compat.CustomData;
import net.minecraft.world.level.Level;

/** The DNA Sampler: right-click to take a sample of your own ghost DNA (a reusable tool). The filled sample goes into a Cloning Pod. */
public class DnaSamplerItem extends Item {
	private final boolean filled;

	public DnaSamplerItem(boolean filled, Properties settings) {
		super(settings);
		this.filled = filled;
	}

	public static UUID owner(ItemStack s) {
		CompoundTag n = com.phantompowers.compat.CustomData.get(s).copyTag();
		return n.hasUUID("DnaOwner") ? n.getUUID("DnaOwner") : null;
	}

	public static String ownerName(ItemStack s) {
		return com.phantompowers.compat.CustomData.get(s).copyTag().getString("DnaName");
	}

	public static boolean darkDna(ItemStack s) {
		return com.phantompowers.compat.CustomData.get(s).copyTag().getBoolean("DnaDark");
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (filled) return InteractionResultHolder.pass(stack);
		if (!world.isClientSide && user instanceof net.minecraft.server.level.ServerPlayer sp) {
			GhostData d = GhostState.of(sp.getServer()).data(sp.getUUID());
			boolean dark = d.dark && d.darkMode;
			world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1f, 1.4f);
			world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, dark ? 0.6f : 1.4f);
			ItemStack sample = new ItemStack(ModItems.DNA_SAMPLE);
			CompoundTag n = new CompoundTag();
			n.putUUID("DnaOwner", user.getUUID());
			n.putString("DnaName", user.getName().getString());
			n.putBoolean("DnaDark", dark);
			com.phantompowers.compat.CustomData.set(sample, CustomData.of(n));
			// The sampler is a tool: it wears down a little each time instead of being used up
			stack.hurtAndBreak(1, sp, ent -> ent.broadcastBreakEvent(hand));
			if (!user.addItem(sample)) user.drop(sample, false);
			((net.minecraft.server.level.ServerLevel) world).sendParticles(dark ? new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1f, 0.31f, 0.78f), 1.2f) : GhostPowers.GREEN,
					user.getX(), user.getY() + 1, user.getZ(), 20, 0.3, 0.5, 0.3, 0);
			user.displayClientMessage(Component.literal(dark ? "You took a sample of your evil ghost DNA. Put it in a Cloning Pod!"
					: "You took a sample of your ghost DNA. Put it in a Cloning Pod!").withStyle(dark ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GREEN), true);
		}
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag type) {
		if (!filled) {
			tooltip.add(Component.literal("Right-click to sample your ghost DNA").withStyle(ChatFormatting.GRAY));
			tooltip.add(Component.literal("Reusable. Clones always come out in ghost form").withStyle(ChatFormatting.DARK_GRAY));
			return;
		}
		String name = ownerName(stack);
		tooltip.add(Component.literal("Ghost DNA of: " + (name.isEmpty() ? "unknown" : name)).withStyle(darkDna(stack) ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GREEN));
		if (darkDna(stack)) tooltip.add(Component.literal("Evil half-ghost DNA").withStyle(ChatFormatting.DARK_PURPLE));
		tooltip.add(Component.literal("Use it on a Cloning Pod").withStyle(ChatFormatting.GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return filled;
	}
}
