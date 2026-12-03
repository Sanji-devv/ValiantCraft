package com.valiant.worldgen;

import com.valiant.ValiantCraft;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModOreGeneration {
    public static final TagKey<Biome> SILVER_RICH = TagKey.create(Registries.BIOME, ValiantCraft.id("silver_rich"));
    private static final ResourceKey<PlacedFeature> SILVER = ResourceKey.create(Registries.PLACED_FEATURE,
            ValiantCraft.id("ore_silver"));
    private static final ResourceKey<PlacedFeature> SILVER_BONUS = ResourceKey.create(Registries.PLACED_FEATURE,
            ValiantCraft.id("ore_silver_bonus"));

    private ModOreGeneration() {
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.UNDERGROUND_ORES, SILVER);
        BiomeModifications.addFeature(BiomeSelectors.tag(SILVER_RICH),
                GenerationStep.Decoration.UNDERGROUND_ORES, SILVER_BONUS);
    }
}
