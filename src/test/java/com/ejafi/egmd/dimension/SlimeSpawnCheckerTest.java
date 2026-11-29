package com.ejafi.egmd.dimension;

import static com.ejafi.egmd.dimension.SpawnCandidateFaker.SURFACE_MAX_Y;
import static com.ejafi.egmd.dimension.SpawnCandidateFaker.SURFACE_MIN_Y;
import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.dimension.DimensionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class SlimeSpawnCheckerTest {
    private static final double SPAWN_CHANCE = 0.5;
    private static final int DARKNESS_BOUND = 8;
    private static final int MAX_LIGHT = 15;

    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    @Test
    void isInSurfaceBand_acceptsY_whenYIsInSurfaceBand() {
        int y = faker.number().numberBetween(SURFACE_MIN_Y, SURFACE_MAX_Y + 1);

        boolean inBand = SlimeSpawnChecker.isInSurfaceBand(y);

        assertThat(inBand).isTrue();
    }

    @Test
    void isInSurfaceBand_rejectsY_whenYIsBelowSurfaceBand() {
        int y = faker.number().numberBetween(DimensionType.MIN_Y, SURFACE_MIN_Y);

        boolean inBand = SlimeSpawnChecker.isInSurfaceBand(y);

        assertThat(inBand).isFalse();
    }

    @Test
    void isInSurfaceBand_rejectsY_whenYIsAboveSurfaceBand() {
        int y = faker.number().numberBetween(SURFACE_MAX_Y + 1, DimensionType.MAX_Y);

        boolean inBand = SlimeSpawnChecker.isInSurfaceBand(y);

        assertThat(inBand).isFalse();
    }

    @Test
    void isPassingRoll_acceptsSpawn_whenLightIsWithinDarknessRoll() {
        SlimeSpawnChecker.SurfaceRoll roll = generatePassingRoll();

        boolean passed = SlimeSpawnChecker.isPassingRoll(roll, faker.number().numberBetween(0, roll.darkness() + 1));

        assertThat(passed).isTrue();
    }

    @Test
    void isPassingRoll_refusesSpawn_whenChanceRollFails() {
        SlimeSpawnChecker.SurfaceRoll roll = generateFailingRoll();

        boolean passed = SlimeSpawnChecker.isPassingRoll(roll, 0);

        assertThat(passed).isFalse();
    }

    @Test
    void isPassingRoll_refusesSpawn_whenLightExceedsDarknessRoll() {
        SlimeSpawnChecker.SurfaceRoll roll = generatePassingRoll();

        boolean passed =
                SlimeSpawnChecker.isPassingRoll(roll, faker.number().numberBetween(roll.darkness() + 1, MAX_LIGHT + 1));

        assertThat(passed).isFalse();
    }

    @Test
    void canGrantFullMoonSpawn_grantsSpawn_whenVanillaRefusedNaturalSlimeOnSurfaceOfFullMoonBiome() {
        SlimeSpawnChecker.SpawnCandidate candidate = new SpawnCandidateFaker(faker).generate();

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, this::generatePassingConditions);

        assertThat(granted).isTrue();
    }

    @Test
    void canGrantFullMoonSpawn_declinesSpawn_whenSurfaceRollFails() {
        SlimeSpawnChecker.SpawnCandidate candidate = new SpawnCandidateFaker(faker).generate();
        var conditions = new SlimeSpawnChecker.SurfaceConditions(generateFailingRoll(), 0, true);

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, () -> conditions);

        assertThat(granted).isFalse();
    }

    @Test
    void canGrantFullMoonSpawn_declinesSpawn_whenMobSpawnRulesFail() {
        SlimeSpawnChecker.SpawnCandidate candidate = new SpawnCandidateFaker(faker).generate();
        var conditions = new SlimeSpawnChecker.SurfaceConditions(generatePassingRoll(), 0, false);

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, () -> conditions);

        assertThat(granted).isFalse();
    }

    @Test
    void canGrantFullMoonSpawn_declinesSpawn_whenVanillaAlreadyAllowsIt() {
        SlimeSpawnChecker.SpawnCandidate candidate =
                new SpawnCandidateFaker(faker).withVanillaAllowed(true).generate();

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, this::generatePassingConditions);

        assertThat(granted).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = MobSpawnType.class,
            names = {"SPAWNER", "TRIAL_SPAWNER"})
    void canGrantFullMoonSpawn_declinesSpawn_whenSlimeComesFromSpawner(MobSpawnType spawnType) {
        SlimeSpawnChecker.SpawnCandidate candidate =
                new SpawnCandidateFaker(faker).withSpawnType(spawnType).generate();

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, this::generatePassingConditions);

        assertThat(granted).isFalse();
    }

    @Test
    void canGrantFullMoonSpawn_declinesSpawn_whenDifficultyIsPeaceful() {
        SlimeSpawnChecker.SpawnCandidate candidate = new SpawnCandidateFaker(faker)
                .withDifficulty(Difficulty.PEACEFUL)
                .generate();

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, this::generatePassingConditions);

        assertThat(granted).isFalse();
    }

    @Test
    void canGrantFullMoonSpawn_declinesSpawn_whenBiomeLacksFullMoonTag() {
        SlimeSpawnChecker.SpawnCandidate candidate =
                new SpawnCandidateFaker(faker).withInFullMoonBiome(false).generate();

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, this::generatePassingConditions);

        assertThat(granted).isFalse();
    }

    @ParameterizedTest
    @ValueSource(ints = {50, 70})
    void canGrantFullMoonSpawn_declinesSpawn_whenYIsOutsideSurfaceBand(int y) {
        SlimeSpawnChecker.SpawnCandidate candidate =
                new SpawnCandidateFaker(faker).withY(y).generate();

        boolean granted = SlimeSpawnChecker.canGrantFullMoonSpawn(candidate, this::generatePassingConditions);

        assertThat(granted).isFalse();
    }

    private SlimeSpawnChecker.SurfaceConditions generatePassingConditions() {
        return new SlimeSpawnChecker.SurfaceConditions(generatePassingRoll(), 0, true);
    }

    private SlimeSpawnChecker.SurfaceRoll generatePassingRoll() {
        return new SlimeSpawnChecker.SurfaceRoll(
                (float) faker.random().nextDouble(0, SPAWN_CHANCE),
                faker.number().numberBetween(0, DARKNESS_BOUND));
    }

    private SlimeSpawnChecker.SurfaceRoll generateFailingRoll() {
        return new SlimeSpawnChecker.SurfaceRoll(
                (float) faker.random().nextDouble(SPAWN_CHANCE, 1),
                faker.number().numberBetween(0, DARKNESS_BOUND));
    }
}
