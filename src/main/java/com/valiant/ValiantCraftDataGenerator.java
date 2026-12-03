package com.valiant;

import com.valiant.datagen.ModBlockLootTableProvider;
import com.valiant.datagen.ModBlockTagsProvider;
import com.valiant.datagen.ModModelProvider;
import com.valiant.datagen.ModRecipeProvider;
import com.valiant.datagen.ModLanguageProvider;
import com.valiant.datagen.ModBiomeTagsProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class ValiantCraftDataGenerator implements DataGeneratorEntrypoint
{
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator)
	{
		var pack = fabricDataGenerator.createPack();

		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModBlockTagsProvider::new);
		pack.addProvider(ModBiomeTagsProvider::new);
		pack.addProvider(ModBlockLootTableProvider::new);
		pack.addProvider(ModRecipeProvider::new);
		pack.addProvider((output, registries) -> new ModLanguageProvider(output, registries, "en_us"));
		pack.addProvider((output, registries) -> new ModLanguageProvider(output, registries, "tr_tr"));
	}
}