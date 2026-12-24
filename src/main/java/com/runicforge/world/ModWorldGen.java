package com.runicforge.world;

import com.runicforge.RunicForgeMod;
import com.runicforge.world.feature.ForgottenFoundryFeature;
import com.runicforge.world.feature.MossyCryptFeature;
import com.runicforge.world.feature.SkySanctumFeature;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;

public class ModWorldGen {
    public static final Feature<DefaultFeatureConfig> FORGOTTEN_FOUNDRY = Registry.register(
            Registries.FEATURE,
            RunicForgeMod.id("forgotten_foundry"),
            new ForgottenFoundryFeature(DefaultFeatureConfig.CODEC)
    );
    public static final Feature<DefaultFeatureConfig> SKY_SANCTUM = Registry.register(
            Registries.FEATURE,
            RunicForgeMod.id("sky_sanctum"),
            new SkySanctumFeature(DefaultFeatureConfig.CODEC)
    );
    public static final Feature<DefaultFeatureConfig> MOSSY_CRYPT = Registry.register(
            Registries.FEATURE,
            RunicForgeMod.id("mossy_crypt"),
            new MossyCryptFeature(DefaultFeatureConfig.CODEC)
    );

    public static final RegistryKey<PlacedFeature> FORGOTTEN_FOUNDRY_PLACED = RegistryKey.of(
            RegistryKeys.PLACED_FEATURE, RunicForgeMod.id("forgotten_foundry"));
    public static final RegistryKey<PlacedFeature> SKY_SANCTUM_PLACED = RegistryKey.of(
            RegistryKeys.PLACED_FEATURE, RunicForgeMod.id("sky_sanctum"));
    public static final RegistryKey<PlacedFeature> MOSSY_CRYPT_PLACED = RegistryKey.of(
            RegistryKeys.PLACED_FEATURE, RunicForgeMod.id("mossy_crypt"));

    public static void register() {
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Feature.SURFACE_STRUCTURES,
                FORGOTTEN_FOUNDRY_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Feature.SURFACE_STRUCTURES,
                SKY_SANCTUM_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Feature.SURFACE_STRUCTURES,
                MOSSY_CRYPT_PLACED
        );
    }
}
