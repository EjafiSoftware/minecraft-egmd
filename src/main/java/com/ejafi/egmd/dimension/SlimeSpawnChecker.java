package com.ejafi.egmd.dimension;

import com.ejafi.egmd.Egmd;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

@EventBusSubscriber(modid = Egmd.MOD_ID)
public final class SlimeSpawnChecker {
    public static final TagKey<Biome> ALLOWS_FULL_MOON_SLIME_SPAWNS =
            TagKey.create(Registries.BIOME, Egmd.createLocation("allows_full_moon_slime_spawns"));
    private static final int SURFACE_MIN_Y = 51;
    private static final int SURFACE_MAX_Y = 69;
    private static final float SPAWN_CHANCE = 0.5F;
    private static final int DARKNESS_BOUND = 8;

    private SlimeSpawnChecker() {}

    @SubscribeEvent
    public static void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (!EntityType.SLIME.equals(event.getEntityType())) {
            return;
        }

        ServerLevelAccessor level = event.getLevel();
        BlockPos pos = event.getPos();
        RandomSource random = event.getRandom();
        var candidate = new SpawnCandidate(
                event.getDefaultResult(),
                event.getSpawnType(),
                level.getDifficulty(),
                level.getBiome(pos).is(ALLOWS_FULL_MOON_SLIME_SPAWNS),
                pos.getY());
        Supplier<SurfaceConditions> conditions = () -> new SurfaceConditions(
                SurfaceRoll.roll(random),
                level.getMaxLocalRawBrightness(pos),
                Mob.checkMobSpawnRules(EntityType.SLIME, level, event.getSpawnType(), pos, random));
        if (canGrantFullMoonSpawn(candidate, conditions)) {
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.SUCCEED);
        }
    }

    static boolean canGrantFullMoonSpawn(SpawnCandidate candidate, Supplier<SurfaceConditions> conditions) {
        if (candidate.vanillaAllowed()
                || MobSpawnType.isSpawner(candidate.spawnType())
                || candidate.difficulty() == Difficulty.PEACEFUL
                || !candidate.inFullMoonBiome()
                || !isInSurfaceBand(candidate.y())) {
            return false;
        }

        SurfaceConditions surface = conditions.get();
        return isPassingRoll(surface.roll(), surface.light()) && surface.passingMobSpawnRules();
    }

    static boolean isInSurfaceBand(int y) {
        return y >= SURFACE_MIN_Y && y <= SURFACE_MAX_Y;
    }

    static boolean isPassingRoll(SurfaceRoll roll, int light) {
        return roll.chance() < SPAWN_CHANCE && light <= roll.darkness();
    }

    record SpawnCandidate(
            boolean vanillaAllowed, MobSpawnType spawnType, Difficulty difficulty, boolean inFullMoonBiome, int y) {}

    record SurfaceConditions(SurfaceRoll roll, int light, boolean passingMobSpawnRules) {}

    record SurfaceRoll(float chance, int darkness) {
        static SurfaceRoll roll(RandomSource random) {
            return new SurfaceRoll(random.nextFloat(), random.nextInt(DARKNESS_BOUND));
        }
    }
}
