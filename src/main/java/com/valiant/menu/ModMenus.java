package com.valiant.menu;

import com.valiant.ValiantCraft;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModMenus
{
	public static final ExtendedMenuType<AdvancedBrewingStandMenu, net.minecraft.core.BlockPos> ADVANCED_BREWING_STAND =
			Registry.register(BuiltInRegistries.MENU, ValiantCraft.id("advanced_brewing_stand"),
					new ExtendedMenuType<>(AdvancedBrewingStandMenu::new, net.minecraft.core.BlockPos.STREAM_CODEC));

	private ModMenus() {}

	public static void register()
	{
		ValiantCraft.LOGGER.info("Registered ValiantCraft menus");
	}
}
