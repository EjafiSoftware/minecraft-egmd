package com.ejafi.egmd.dimension;

import com.ejafi.egmd.Egmd;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.datafaker.Faker;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class EgmdDimensionFaker {
    private final ResourceKey<Level> levelKey;
    private final Terrain terrain;
    private final Set<Restriction> restrictions;

    public EgmdDimensionFaker(Faker faker) {
        levelKey = Egmd.createKey(Registries.DIMENSION, faker.internet().uuid());
        terrain = new FlatTerrainFaker(faker).generate();
        restrictions = new RestrictionsFaker(faker).generate();
    }

    public static EgmdDimension pickRegistered(Faker faker) {
        return faker.options().nextElement(EgmdDimensions.ALL);
    }

    public static EgmdDimension pickRegistered(Faker faker, Predicate<EgmdDimension> filter) {
        List<EgmdDimension> matching =
                EgmdDimensions.ALL.stream().filter(filter).toList();
        return faker.options().nextElement(matching);
    }

    public EgmdDimension generate() {
        return new EgmdDimension(levelKey, terrain, restrictions);
    }
}
