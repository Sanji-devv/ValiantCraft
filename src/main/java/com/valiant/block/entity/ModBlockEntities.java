package com.valiant.block.entity;

import com.valiant.ValiantCraft;
import com.valiant.block.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Set;

public final class ModBlockEntities
{
	public static final net.minecraft.world.level.block.entity.BlockEntityType<AdvancedBrewingStandBlockEntity> ADVANCED_BREWING_STAND =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ValiantCraft.id("advanced_brewing_stand"),
					new net.minecraft.world.level.block.entity.BlockEntityType<>(AdvancedBrewingStandBlockEntity::new,
							Set.of(ModBlocks.ADVANCED_BREWING_STAND)));

	private ModBlockEntities() {}

	public static void register()
	{
		ValiantCraft.LOGGER.info("Registered ValiantCraft block entities");
	}
}
