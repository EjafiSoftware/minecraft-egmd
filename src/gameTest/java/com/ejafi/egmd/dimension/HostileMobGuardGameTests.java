package com.ejafi.egmd.dimension;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.GameTestFakers;
import com.ejafi.egmd.GameTestTemplates;
import java.util.Set;
import net.datafaker.Faker;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.vehicle.Boat;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Egmd.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostileMobGuardGameTests {

    private HostileMobGuardGameTests() {}

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_enter_refuses_zombie_when_destination_forbids_hostile_mobs(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, GameTestTemplates.EMPTY_7X7X7_CENTER);

        boolean entered = HostileMobGuard.canEnter(zombie, generateForbiddingHostileMobs(faker));

        helper.assertValueEqual(entered, false, "zombie can enter");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_enter_refuses_boat_when_it_carries_a_zombie_into_dimension_forbidding_hostile_mobs(
            GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        Boat boat = helper.spawn(EntityType.BOAT, GameTestTemplates.EMPTY_7X7X7_CENTER);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, GameTestTemplates.EMPTY_7X7X7_CENTER);
        zombie.startRiding(boat, true);

        boolean entered = HostileMobGuard.canEnter(boat, generateForbiddingHostileMobs(faker));

        helper.assertValueEqual(entered, false, "boat carrying a zombie can enter");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_enter_accepts_cow_when_destination_forbids_hostile_mobs(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        Cow cow = helper.spawn(EntityType.COW, GameTestTemplates.EMPTY_7X7X7_CENTER);

        boolean entered = HostileMobGuard.canEnter(cow, generateForbiddingHostileMobs(faker));

        helper.assertValueEqual(entered, true, "cow can enter");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_enter_accepts_wither_when_destination_forbids_hostile_mobs(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        WitherBoss wither = helper.spawn(EntityType.WITHER, GameTestTemplates.EMPTY_7X7X7_CENTER);

        boolean entered = HostileMobGuard.canEnter(wither, generateForbiddingHostileMobs(faker));

        helper.assertValueEqual(entered, true, "wither can enter");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_enter_refuses_wither_when_it_carries_a_zombie_into_dimension_forbidding_hostile_mobs(
            GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        WitherBoss wither = helper.spawn(EntityType.WITHER, GameTestTemplates.EMPTY_7X7X7_CENTER);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, GameTestTemplates.EMPTY_7X7X7_CENTER);
        zombie.startRiding(wither, true);

        boolean entered = HostileMobGuard.canEnter(wither, generateForbiddingHostileMobs(faker));

        helper.assertValueEqual(entered, false, "wither carrying a zombie can enter");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_enter_accepts_zombie_when_destination_allows_hostile_mobs(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, GameTestTemplates.EMPTY_7X7X7_CENTER);

        boolean entered = HostileMobGuard.canEnter(
                zombie,
                new RestrictionsFaker(faker)
                        .withoutRestriction(Restriction.NO_HOSTILE_MOBS)
                        .generate());

        helper.assertValueEqual(entered, true, "zombie can enter");
        helper.succeed();
    }

    private static Set<Restriction> generateForbiddingHostileMobs(Faker faker) {
        return new RestrictionsFaker(faker)
                .withRestriction(Restriction.NO_HOSTILE_MOBS)
                .generate();
    }
}
