package com.ejafi.egmd.dimension;

import net.datafaker.Faker;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;

final class SpawnCandidateFaker {
    static final int SURFACE_MIN_Y = 51;
    static final int SURFACE_MAX_Y = 69;

    private boolean vanillaAllowed;
    private MobSpawnType spawnType;
    private Difficulty difficulty;
    private boolean inFullMoonBiome = true;
    private int y;

    SpawnCandidateFaker(Faker faker) {
        spawnType = faker.selection().oneOf(MobSpawnType.NATURAL, MobSpawnType.CHUNK_GENERATION);
        difficulty = faker.selection().oneOf(Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD);
        y = faker.number().numberBetween(SURFACE_MIN_Y, SURFACE_MAX_Y + 1);
    }

    SpawnCandidateFaker withVanillaAllowed(boolean vanillaAllowed) {
        this.vanillaAllowed = vanillaAllowed;
        return this;
    }

    SpawnCandidateFaker withSpawnType(MobSpawnType spawnType) {
        this.spawnType = spawnType;
        return this;
    }

    SpawnCandidateFaker withDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        return this;
    }

    SpawnCandidateFaker withInFullMoonBiome(boolean inFullMoonBiome) {
        this.inFullMoonBiome = inFullMoonBiome;
        return this;
    }

    SpawnCandidateFaker withY(int y) {
        this.y = y;
        return this;
    }

    SlimeSpawnChecker.SpawnCandidate generate() {
        return new SlimeSpawnChecker.SpawnCandidate(vanillaAllowed, spawnType, difficulty, inFullMoonBiome, y);
    }
}
