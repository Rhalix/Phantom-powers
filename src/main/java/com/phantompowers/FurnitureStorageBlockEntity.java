package com.phantompowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The storage inside a fridge or locker: 27 slots, like a chest. */
public class FurnitureStorageBlockEntity extends BlockEntity implements MenuProvider {
	public final SimpleContainer inventory = new SimpleContainer(27) {
		@Override
		public void setChanged() {
			super.setChanged();
			FurnitureStorageBlockEntity.this.setChanged();
		}
	};

	public FurnitureStorageBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.STORAGE_FURNITURE, pos, state);
	}

	@Override
	public Component getDisplayName() {
		return getBlockState().getBlock().getName();
	}

	@Override
	public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
		return ChestMenu.threeRows(syncId, playerInventory, inventory);
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.put("Items", inventory.createTag());
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		inventory.clearContent();
		inventory.fromTag(nbt.getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND));
	}
}
