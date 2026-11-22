package com.valiant.block.entity;

import com.valiant.menu.AdvancedBrewingStandMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import java.util.List;

public class AdvancedBrewingStandBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, ExtendedMenuProvider<BlockPos>
{
	public static final int POTION_SLOT_COUNT = 5;
	public static final int INGREDIENT_SLOT = 5;
	public static final int FUEL_SLOT = 6;
	public static final int CONTAINER_SIZE = 7;
	private static final int DEFAULT_BREW_TIME = 400;
	private static final int DEFAULT_FUEL_USES = 20;
	private static final com.mojang.serialization.Codec<List<ItemStack>> ITEMS_CODEC = ItemStack.CODEC.listOf();
	private static final int[] POTION_SLOTS = {0, 1, 2, 3, 4};
	private static final int[] INGREDIENT_SLOTS = {INGREDIENT_SLOT};
	private static final int[] FUEL_SLOTS = {FUEL_SLOT};

	private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
	private int brewTime;
	private int fuel;
	private final ContainerData data = new ContainerData()
	{
		@Override public int get(int index) { return index == 0 ? brewTime : fuel; }
		@Override public void set(int index, int value) { if (index == 0) brewTime = value; else if (index == 1) fuel = value; }
		@Override public int getCount() { return 2; }
	};

	public AdvancedBrewingStandBlockEntity(BlockPos pos, BlockState state)
	{
		super(ModBlockEntities.ADVANCED_BREWING_STAND, pos, state);
	}

	@Override protected Component getDefaultName() { return Component.translatable("container.valiantcraft.advanced_brewing_stand"); }
	@Override public int getContainerSize() { return CONTAINER_SIZE; }
	@Override protected NonNullList<ItemStack> getItems() { return items; }
	@Override protected void setItems(NonNullList<ItemStack> items) { this.items = items; }

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory)
	{
		return new AdvancedBrewingStandMenu(id, inventory, this, data,
				net.minecraft.world.inventory.ContainerLevelAccess.create(level, worldPosition));
	}

	@Override public BlockPos getScreenOpeningData(net.minecraft.server.level.ServerPlayer player) { return worldPosition; }
	@Override public AbstractContainerMenu createMenu(int id, Inventory inventory, net.minecraft.world.entity.player.Player player) { return createMenu(id, inventory); }

	@Override
	protected void loadAdditional(ValueInput input)
	{
		super.loadAdditional(input);
		input.read("Items", ITEMS_CODEC).ifPresent(saved ->
		{
			items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
			for (int i = 0; i < Math.min(CONTAINER_SIZE, saved.size()); i++) items.set(i, saved.get(i));
		});
		brewTime = input.getIntOr("BrewTime", 0);
		fuel = input.getIntOr("Fuel", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output)
	{
		super.saveAdditional(output);
		output.store("Items", ITEMS_CODEC, items);
		output.putInt("BrewTime", brewTime);
		output.putInt("Fuel", fuel);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack)
	{
		if (slot >= 0 && slot < POTION_SLOT_COUNT)
			return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
		if (slot == INGREDIENT_SLOT) return !stack.isEmpty() && !stack.is(Items.BLAZE_POWDER);
		return slot == FUEL_SLOT && stack.is(Items.BLAZE_POWDER);
	}

	@Override public int[] getSlotsForFace(net.minecraft.core.Direction side)
	{
		if (side == net.minecraft.core.Direction.UP) return INGREDIENT_SLOTS;
		if (side == net.minecraft.core.Direction.DOWN) return POTION_SLOTS;
		return FUEL_SLOTS;
	}
	@Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, net.minecraft.core.Direction side) { return canPlaceItem(slot, stack); }
	@Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, net.minecraft.core.Direction side) { return slot != INGREDIENT_SLOT; }

	@Override
	public void setItem(int slot, ItemStack stack)
	{
		super.setItem(slot, stack);
		updateBottleState();
	}

	@Override
	public ItemStack removeItem(int slot, int amount)
	{
		ItemStack removed = super.removeItem(slot, amount);
		if (slot >= 0 && slot < POTION_SLOT_COUNT) updateBottleState();
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot)
	{
		ItemStack removed = super.removeItemNoUpdate(slot);
		if (slot >= 0 && slot < POTION_SLOT_COUNT) updateBottleState();
		return removed;
	}

	private void updateBottleState()
	{
		if (level == null || level.isClientSide() || !(getBlockState().getBlock() instanceof BrewingStandBlock)) return;
		BlockState state = getBlockState();
		boolean changed = false;
		for (int i = 0; i < 3; i++)
		{
			var property = BrewingStandBlock.HAS_BOTTLE[i];
			boolean hasBottle = !items.get(i).isEmpty();
			if (state.getValue(property) != hasBottle)
			{
				state = state.setValue(property, hasBottle);
				changed = true;
			}
		}
		if (changed) level.setBlock(worldPosition, state, 3);
	}

	public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, AdvancedBrewingStandBlockEntity stand)
	{
		if (stand.fuel <= 0 && stand.items.get(FUEL_SLOT).is(Items.BLAZE_POWDER))
		{
			stand.fuel = DEFAULT_FUEL_USES;
			stand.items.get(FUEL_SLOT).shrink(1);
			stand.setChanged();
		}

		if (stand.brewTime > 0)
		{
			stand.brewTime--;
			if (stand.brewTime == 0) brew(level, stand);
			stand.setChanged();
		}
		else if (stand.fuel > 0 && isBrewable(level, stand))
		{
			stand.fuel--;
			stand.brewTime = DEFAULT_BREW_TIME;
			stand.setChanged();
		}
	}

	private static boolean isBrewable(ServerLevel level, AdvancedBrewingStandBlockEntity stand)
	{
		ItemStack reagent = stand.items.get(INGREDIENT_SLOT);
		if (reagent.isEmpty()) return false;
		for (int i = 0; i < POTION_SLOT_COUNT; i++)
		{
			ItemStack potion = stand.items.get(i);
			if (potion.isEmpty()) continue;
			BrewingInput input = new BrewingInput(potion, reagent);
			if (level.recipeAccess().getRecipeFor(RecipeType.BREWING, input, level).isPresent()) return true;
		}
		return false;
	}

	private static void brew(ServerLevel level, AdvancedBrewingStandBlockEntity stand)
	{
		ItemStack reagent = stand.items.get(INGREDIENT_SLOT);
		boolean brewedAny = false;
		for (int i = 0; i < POTION_SLOT_COUNT; i++)
		{
			ItemStack potion = stand.items.get(i);
			if (potion.isEmpty()) continue;
			BrewingInput input = new BrewingInput(potion, reagent);
			var match = level.recipeAccess().getRecipeFor(RecipeType.BREWING, input, level);
			if (match.isPresent())
			{
				stand.items.set(i, match.get().value().assemble(input));
				brewedAny = true;
			}
		}
		if (brewedAny && !reagent.isEmpty()) reagent.shrink(1);
		stand.updateBottleState();
		stand.setChanged();
	}
}
