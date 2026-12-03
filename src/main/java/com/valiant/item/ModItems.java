package com.valiant.item;

import com.valiant.ValiantCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
	// ITEM
	public static final Item AMETHYST_DUST = register("amethyst_dust", new Item.Properties());

	// ORE
	public static final Item RAW_ADAMANTINE = register("raw_adamantine", new Item.Properties());
	public static final Item ADAMANTINE = register("adamantine", new Item.Properties());
	public static final Item RAW_SILVER = register("raw_silver", new Item.Properties());
	public static final Item SILVER_INGOT = register("silver_ingot", new Item.Properties());
	public static final Item SILVER_NUGGET = register("silver_nugget", new Item.Properties());

	private static Item register(String path, Item.Properties properties) {
		var id = ValiantCraft.id(path);
		return Registry.register(BuiltInRegistries.ITEM, id,
				new Item(properties.setId(ResourceKey.create(Registries.ITEM, id))));
	}

	public static void registerModItems() {
		ValiantCraft.LOGGER.info("Registered Mod Items for ", ValiantCraft.MOD_ID);
	}
}