package com.valiant.client;

import com.valiant.menu.ModMenus;
import com.valiant.mixin.MenuScreensInvoker;
import net.fabricmc.api.ClientModInitializer;

public final class ValiantCraftClient implements ClientModInitializer
{
	@Override
	public void onInitializeClient()
	{
		MenuScreensInvoker.valiantcraft$register(ModMenus.ADVANCED_BREWING_STAND, AdvancedBrewingStandScreen::new);
	}
}
