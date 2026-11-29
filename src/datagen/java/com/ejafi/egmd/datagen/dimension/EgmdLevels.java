package com.ejafi.egmd.datagen.dimension;

import com.ejafi.egmd.dimension.EgmdBiomes;
import com.ejafi.egmd.dimension.EgmdDimension;
import com.ejafi.egmd.dimension.EgmdDimensions;
import com.ejafi.egmd.dimension.Restriction;
import com.ejafi.egmd.dimension.Terrain;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

public final class EgmdLevels {
    private static final long NOON = 6000L;
    private static final long MIDNIGHT = 18000L;
    private static final int OVERWORLD_HEIGHT = 384;
    private static final int MINING_CAVERN_HEIGHT = 256;
    private static final double OVERWORLD_COORDINATE_SCALE = 1.0;
    private static final double NETHER_COORDINATE_SCALE = 8.0;
    private static final float NO_AMBIENT_LIGHT = 0.0F;
    private static final float FULL_AMBIENT_LIGHT = 1.0F;
    private static final int DARKNESS = 0;
    private static final int BRIGHTEST_OVERWORLD_SPAWN_LIGHT = 7;
    private static final int FULL_LIGHT = 15;
    private static final DimensionType.MonsterSettings MINING_MONSTERS =
            new DimensionType.MonsterSettings(false, false, ConstantInt.of(DARKNESS), DARKNESS);
    private static final DimensionType.MonsterSettings OVERWORLD_MONSTERS = new DimensionType.MonsterSettings(
            false, false, UniformInt.of(DARKNESS, BRIGHTEST_OVERWORLD_SPAWN_LIGHT), DARKNESS);
    private static final Function<EgmdDimension, DimensionType> OVERWORLD_MINING_TYPE =
            createOverworldLikeTypeFactory(NOON, MINING_MONSTERS);
    private static final Function<EgmdDimension, DimensionType> HAUNTED_TYPE =
            createOverworldLikeTypeFactory(MIDNIGHT, OVERWORLD_MONSTERS);
    private static final List<LevelDefinition> ALL = List.of(
            new LevelDefinition(EgmdDimensions.OVERWORLD_MINING, EgmdBiomes.MINING_PLAINS, OVERWORLD_MINING_TYPE),
            new LevelDefinition(
                    EgmdDimensions.NETHER_MINING, EgmdBiomes.NETHER_MINING_WASTES, EgmdLevels::createNetherMiningType),
            new LevelDefinition(
                    EgmdDimensions.END_MINING, EgmdBiomes.END_MINING_WASTES, EgmdLevels::createEndMiningType),
            new LevelDefinition(EgmdDimensions.HAUNTED, EgmdBiomes.HAUNTED_WOODS, HAUNTED_TYPE));

    private EgmdLevels() {}

    public static void bootstrapDimensionTypes(BootstrapContext<DimensionType> context) {
        for (LevelDefinition level : ALL) {
            context.register(level.toTypeKey(), level.typeFactory().apply(level.dimension()));
        }
    }

    public static void bootstrapLevelStems(BootstrapContext<LevelStem> context) {
        HolderGetter<DimensionType> types = context.lookup(Registries.DIMENSION_TYPE);
        for (LevelDefinition level : ALL) {
            context.register(
                    level.toStemKey(),
                    new LevelStem(types.getOrThrow(level.toTypeKey()), createGenerator(context, level)));
        }
    }

    private static ChunkGenerator createGenerator(BootstrapContext<LevelStem> context, LevelDefinition level) {
        Holder<Biome> biome = context.lookup(Registries.BIOME).getOrThrow(level.biome());
        return switch (level.dimension().terrain()) {
            case Terrain.Flat flat -> createFlatSource(biome, flat);
            case Terrain.Generated generated ->
                new NoiseBasedChunkGenerator(
                        new FixedBiomeSource(biome),
                        context.lookup(Registries.NOISE_SETTINGS).getOrThrow(generated.noiseSettings()));
        };
    }

    private static FlatLevelSource createFlatSource(Holder<Biome> biome, Terrain.Flat flat) {
        FlatLevelGeneratorSettings settings = new FlatLevelGeneratorSettings(Optional.empty(), biome, List.of())
                .withBiomeAndLayers(flat.layers(), Optional.empty(), biome);
        settings.setDecoration();
        return new FlatLevelSource(settings);
    }

    private static Function<EgmdDimension, DimensionType> createOverworldLikeTypeFactory(
            long fixedTime, DimensionType.MonsterSettings monsters) {
        return dimension -> new DimensionType(
                OptionalLong.of(fixedTime),
                true,
                false,
                false,
                true,
                OVERWORLD_COORDINATE_SCALE,
                canUseBeds(dimension),
                false,
                dimension.terrain().minY(),
                OVERWORLD_HEIGHT,
                OVERWORLD_HEIGHT,
                BlockTags.INFINIBURN_OVERWORLD,
                BuiltinDimensionTypes.OVERWORLD_EFFECTS,
                NO_AMBIENT_LIGHT,
                monsters);
    }

    private static DimensionType createNetherMiningType(EgmdDimension dimension) {
        return new DimensionType(
                OptionalLong.empty(),
                false,
                false,
                true,
                false,
                NETHER_COORDINATE_SCALE,
                canUseBeds(dimension),
                true,
                dimension.terrain().minY(),
                MINING_CAVERN_HEIGHT,
                MINING_CAVERN_HEIGHT,
                BlockTags.INFINIBURN_NETHER,
                BuiltinDimensionTypes.NETHER_EFFECTS,
                FULL_AMBIENT_LIGHT,
                new DimensionType.MonsterSettings(true, false, ConstantInt.of(FULL_LIGHT), FULL_LIGHT));
    }

    private static DimensionType createEndMiningType(EgmdDimension dimension) {
        return new DimensionType(
                OptionalLong.empty(),
                false,
                false,
                false,
                false,
                OVERWORLD_COORDINATE_SCALE,
                canUseBeds(dimension),
                false,
                dimension.terrain().minY(),
                MINING_CAVERN_HEIGHT,
                MINING_CAVERN_HEIGHT,
                BlockTags.INFINIBURN_END,
                BuiltinDimensionTypes.END_EFFECTS,
                FULL_AMBIENT_LIGHT,
                new DimensionType.MonsterSettings(false, false, ConstantInt.of(FULL_LIGHT), FULL_LIGHT));
    }

    private static boolean canUseBeds(EgmdDimension dimension) {
        return !dimension.restrictions().contains(Restriction.NO_BEDS);
    }

    private record LevelDefinition(
            EgmdDimension dimension, ResourceKey<Biome> biome, Function<EgmdDimension, DimensionType> typeFactory) {
        ResourceKey<DimensionType> toTypeKey() {
            return ResourceKey.create(
                    Registries.DIMENSION_TYPE, dimension.levelKey().location().withSuffix("_type"));
        }

        ResourceKey<LevelStem> toStemKey() {
            return ResourceKey.create(
                    Registries.LEVEL_STEM, dimension.levelKey().location());
        }
    }
}
