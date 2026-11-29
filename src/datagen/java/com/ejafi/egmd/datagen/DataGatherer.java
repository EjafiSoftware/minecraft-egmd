package com.ejafi.egmd.datagen;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.datagen.dimension.EgmdLevels;
import com.ejafi.egmd.datagen.lang.EgmdLanguageProvider;
import com.ejafi.egmd.datagen.loot.EgmdBlockLootProvider;
import com.ejafi.egmd.datagen.model.EgmdBlockStateProvider;
import com.ejafi.egmd.datagen.particle.EgmdParticleDescriptionProvider;
import com.ejafi.egmd.datagen.tag.EgmdBiomeTagsProvider;
import com.ejafi.egmd.datagen.tag.EgmdBlockTagsProvider;
import com.ejafi.egmd.datagen.tag.EgmdItemTagsProvider;
import com.ejafi.egmd.datagen.worldgen.HauntedBiomes;
import com.ejafi.egmd.datagen.worldgen.HauntedFeatures;
import com.ejafi.egmd.datagen.worldgen.MiningBiomes;
import com.ejafi.egmd.datagen.worldgen.MiningOres;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = Egmd.MOD_ID)
public final class DataGatherer {
    private DataGatherer() {}

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();
        boolean client = event.includeClient();
        boolean server = event.includeServer();

        DatapackBuiltinEntriesProvider datapackEntries = generator.addProvider(
                server,
                new DatapackBuiltinEntriesProvider(
                        output, event.getLookupProvider(), createRegistrySet(), Set.of(Egmd.MOD_ID)));
        CompletableFuture<HolderLookup.Provider> lookup = datapackEntries.getRegistryProvider();

        generator.addProvider(client, new EgmdBlockStateProvider(output, fileHelper));
        generator.addProvider(client, new EgmdParticleDescriptionProvider(output, fileHelper));
        generator.addProvider(client, new EgmdLanguageProvider(output));
        generator.addProvider(
                server,
                new LootTableProvider(
                        output,
                        Set.of(),
                        List.of(new LootTableProvider.SubProviderEntry(
                                EgmdBlockLootProvider::new, LootContextParamSets.BLOCK)),
                        lookup));
        generator.addProvider(server, new EgmdBiomeTagsProvider(output, lookup, fileHelper));
        EgmdBlockTagsProvider blockTags =
                generator.addProvider(server, new EgmdBlockTagsProvider(output, lookup, fileHelper));
        generator.addProvider(server, new EgmdItemTagsProvider(output, lookup, blockTags.contentsGetter(), fileHelper));
    }

    private static RegistrySetBuilder createRegistrySet() {
        return new RegistrySetBuilder()
                .add(Registries.DIMENSION_TYPE, EgmdLevels::bootstrapDimensionTypes)
                .add(Registries.CONFIGURED_FEATURE, context -> {
                    MiningOres.bootstrapConfiguredFeatures(context);
                    HauntedFeatures.bootstrapConfiguredFeatures(context);
                })
                .add(Registries.PLACED_FEATURE, context -> {
                    MiningOres.bootstrapPlacedFeatures(context);
                    HauntedFeatures.bootstrapPlacedFeatures(context);
                })
                .add(Registries.BIOME, context -> {
                    MiningBiomes.bootstrap(context);
                    HauntedBiomes.bootstrap(context);
                })
                .add(Registries.LEVEL_STEM, EgmdLevels::bootstrapLevelStems);
    }
}
