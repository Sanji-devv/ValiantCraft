package com.valiant.menu;

import com.valiant.block.ModBlocks;
import com.valiant.block.entity.AdvancedBrewingStandBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AdvancedBrewingStandMenu extends AbstractContainerMenu
{
	private static final int PLAYER_START = AdvancedBrewingStandBlockEntity.CONTAINER_SIZE;
	private static final int PLAYER_END = PLAYER_START + 36;
	private final Container container;
	private final ContainerLevelAccess access;
	private final ContainerData data;

	public AdvancedBrewingStandMenu(int id, Inventory inventory, BlockPos pos)
	{
		this(id, inventory, getClientContainer(inventory, pos), new net.minecraft.world.inventory.SimpleContainerData(2),
				getAccess(inventory, pos));
	}

	public AdvancedBrewingStandMenu(int id, Inventory inventory, AdvancedBrewingStandBlockEntity stand,
			ContainerData data, ContainerLevelAccess access)
	{
		this(id, inventory, (Container) stand, data, access);
	}

	private AdvancedBrewingStandMenu(int id, Inventory inventory, Container container, ContainerData data, ContainerLevelAccess access)
	{
		super(ModMenus.ADVANCED_BREWING_STAND, id);
		checkContainerSize(container, AdvancedBrewingStandBlockEntity.CONTAINER_SIZE);
		checkContainerDataCount(data, 2);
		this.container = container;
		this.data = data;
		this.access = access;
		container.startOpen(inventory.player);

		int[] potionX = {33, 56, 79, 102, 125};
		for (int i = 0; i < potionX.length; i++)
			addSlot(new Slot(container, i, potionX[i], i == 2 ? 58 : 51)
			{
				@Override public boolean mayPlace(ItemStack stack)
				{
					return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
				}
			});
		addSlot(new Slot(container, AdvancedBrewingStandBlockEntity.INGREDIENT_SLOT, 79, 17)
		{
			@Override public boolean mayPlace(ItemStack stack) { return !stack.isEmpty() && !stack.is(Items.BLAZE_POWDER); }
		});
		addSlot(new Slot(container, AdvancedBrewingStandBlockEntity.FUEL_SLOT, 17, 17)
		{
			@Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.BLAZE_POWDER); }
		});
		addDataSlots(data);
		addStandardInventorySlots(inventory, 8, 84);
	}

	private static Container getClientContainer(Inventory inventory, BlockPos pos)
	{
		if (inventory.player.level().getBlockEntity(pos) instanceof AdvancedBrewingStandBlockEntity stand) return stand;
		return new SimpleContainer(AdvancedBrewingStandBlockEntity.CONTAINER_SIZE);
	}

	private static ContainerLevelAccess getAccess(Inventory inventory, BlockPos pos)
	{
		return inventory.player.level().isClientSide() ? ContainerLevelAccess.NULL : ContainerLevelAccess.create(inventory.player.level(), pos);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index)
	{
		if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
		Slot slot = slots.get(index);
		if (!slot.hasItem()) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < PLAYER_START)
		{
			if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) return ItemStack.EMPTY;
		}
		else if (stack.is(Items.BLAZE_POWDER))
		{
			if (!moveItemStackTo(stack, AdvancedBrewingStandBlockEntity.FUEL_SLOT, AdvancedBrewingStandBlockEntity.FUEL_SLOT + 1, false))
				return ItemStack.EMPTY;
		}
		else if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION))
		{
			if (!moveItemStackTo(stack, 0, AdvancedBrewingStandBlockEntity.POTION_SLOT_COUNT, false)) return ItemStack.EMPTY;
		}
		else if (!moveItemStackTo(stack, AdvancedBrewingStandBlockEntity.INGREDIENT_SLOT,
				AdvancedBrewingStandBlockEntity.INGREDIENT_SLOT + 1, false)) return ItemStack.EMPTY;

		if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
		else slot.setChanged();
		if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
		slot.onTake(player, stack);
		return original;
	}

	@Override public boolean stillValid(Player player) { return stillValid(access, player, ModBlocks.ADVANCED_BREWING_STAND); }
	@Override public void removed(Player player)
	{
		super.removed(player);
		container.stopOpen(player);
	}
	public int getBrewingTicks() { return data.get(0); }
	public int getFuel() { return data.get(1); }
}
