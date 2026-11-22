package com.valiant.client;

import com.valiant.menu.AdvancedBrewingStandMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class AdvancedBrewingStandScreen extends AbstractContainerScreen<AdvancedBrewingStandMenu>
{
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("valiantcraft", "ui/advanced_brewing_stand");
	private static final Identifier FUEL_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/fuel_length");
	private static final Identifier PROGRESS_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/brew_progress");
	private static final Identifier BUBBLES_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/bubbles");
	private static final int[] BUBBLE_HEIGHTS = {29, 24, 20, 16, 11, 6, 0};

	public AdvancedBrewingStandScreen(AdvancedBrewingStandMenu menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title, 176, 166);
		inventoryLabelY = 72;
	}

	@Override
	protected void init()
	{
		super.init();
		titleLabelX = (imageWidth - font.width(title)) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0,
				imageWidth, imageHeight, 256, 256);
		int fuelHeight = Math.clamp(18 * menu.getFuel() / 20, 0, 18);
		if (fuelHeight > 0)
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FUEL_SPRITE, 18, 4, 0, 0,
					leftPos + 60, topPos + 44, fuelHeight, 4);

		int remaining = menu.getBrewingTicks();
		if (remaining > 0)
		{
			int progress = Math.clamp(28 * (400 - remaining) / 400, 0, 28);
			if (progress > 0)
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PROGRESS_SPRITE, 9, 28, 0, 0,
						leftPos + 97, topPos + 16, 9, progress);
			int bubbles = BUBBLE_HEIGHTS[(remaining / 2) % BUBBLE_HEIGHTS.length];
			if (bubbles > 0)
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BUBBLES_SPRITE, 12, 29, 0, 29 - bubbles,
						leftPos + 63, topPos + 43 - bubbles, 12, bubbles);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		graphics.text(font, title, titleLabelX, titleLabelY, 0x404040, false);
		graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
	}
}
