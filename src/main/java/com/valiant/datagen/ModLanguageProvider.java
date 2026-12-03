package com.valiant.datagen;

import com.valiant.block.ModBlocks;
import com.valiant.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public final class ModLanguageProvider extends FabricLanguageProvider {
    private final String language;

    public ModLanguageProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries,
            String language) {
        super(output, language, registries);
        this.language = language;
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        boolean turkish = language.equals("tr_tr");
        translations.add("creativemodetab.valiantcraft", "ValiantCraft");
        translations.add(ModItems.AMETHYST_DUST, turkish ? "Ametist Tozu" : "Amethyst Dust");
        translations.add(ModItems.ADAMANTINE, "Adamantine");
        translations.add(ModItems.RAW_ADAMANTINE, turkish ? "Ham Adamantine" : "Raw Adamantine");
        translations.add(ModBlocks.ADAMANTINE_BLOCK, turkish ? "Adamantine Bloğu" : "Adamantine Block");
        translations.add(ModBlocks.ADAMANTINE_ORE, turkish ? "Adamantine Cevheri" : "Adamantine Ore");
        translations.add(ModBlocks.ADAMANTINE_DEEPSLATE_ORE,
                turkish ? "Derin Kayrak Adamantine Cevheri" : "Deepslate Adamantine Ore");
        translations.add("block.valiantcraft.advanced_brewing_stand",
                turkish ? "Gelişmiş İksir Standı" : "Advanced Brewing Stand");
        translations.add("container.valiantcraft.advanced_brewing_stand",
                turkish ? "Gelişmiş İksir Standı" : "Advanced Brewing Stand");
        translations.add(ModItems.RAW_SILVER, turkish ? "Ham Gümüş" : "Raw Silver");
        translations.add(ModItems.SILVER_INGOT, turkish ? "Gümüş Külçesi" : "Silver Ingot");
        translations.add(ModItems.SILVER_NUGGET, turkish ? "Gümüş Parçası" : "Silver Nugget");
        translations.add(ModBlocks.SILVER_ORE, turkish ? "Gümüş Cevheri" : "Silver Ore");
        translations.add(ModBlocks.DEEPSLATE_SILVER_ORE,
                turkish ? "Derin Kayrak Gümüş Cevheri" : "Deepslate Silver Ore");
        translations.add(ModBlocks.SILVER_BLOCK, turkish ? "Gümüş Bloğu" : "Block of Silver");
    }
}
