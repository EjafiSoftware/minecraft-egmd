package com.ejafi.egmd.portal;

import static com.ejafi.egmd.portal.PortalGameTestSupport.FLOOR_CENTER;
import static com.ejafi.egmd.portal.PortalGameTestSupport.ORIGIN;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.GameTestFakers;
import com.ejafi.egmd.GameTestTemplates;
import java.util.Optional;
import net.datafaker.Faker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Egmd.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExitPortalFinderGameTests {
    private static final BlockPos RAISED_PORTAL = new BlockPos(3, 5, 3);

    private ExitPortalFinderGameTests() {}

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void find_portal_around_returns_portal_when_it_sits_far_above_target(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        PortalVariant variant = PortalGameTestSupport.pickVariant(faker);
        helper.setBlock(RAISED_PORTAL, PortalGameTestSupport.getPortalState(variant, Axis.X));

        Optional<BlockPos> found =
                new ExitPortalFinder(helper.getLevel(), variant).findPortalAround(helper.absolutePos(FLOOR_CENTER));

        helper.assertValueEqual(found, Optional.of(helper.absolutePos(RAISED_PORTAL)), "found portal");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void find_portal_around_returns_farther_portal_when_nearer_poi_holds_vanilla_nether_portal(
            GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        PortalVariant variant = PortalGameTestSupport.pickVariant(faker);
        BlockPos stalePos = helper.absolutePos(ORIGIN);
        helper.setBlock(ORIGIN, PortalGameTestSupport.getPortalState(variant, Axis.X));
        helper.getLevel().getChunkAt(stalePos).setBlockState(stalePos, Blocks.NETHER_PORTAL.defaultBlockState(), false);
        helper.setBlock(RAISED_PORTAL, PortalGameTestSupport.getPortalState(variant, Axis.X));

        Optional<BlockPos> found =
                new ExitPortalFinder(helper.getLevel(), variant).findPortalAround(helper.absolutePos(FLOOR_CENTER));

        helper.assertValueEqual(found, Optional.of(helper.absolutePos(RAISED_PORTAL)), "found portal");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void locate_returns_frame_of_existing_portal_when_portal_stands_near_target(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        PortalVariant variant = PortalGameTestSupport.pickVariant(faker);
        PortalGameTestSupport.buildOpenPortalAtOrigin(
                helper, PortalGameTestSupport.createBuilder(faker, variant), Axis.X);
        var target = new ArrivalTarget.OnTerrain(new PortalFootprint(helper.absolutePos(FLOOR_CENTER), Axis.X));

        ExitPortalFinder.ExitPortal located = new ExitPortalFinder(helper.getLevel(), variant)
                .locate(target, new PortalCornersFaker(faker).generate());

        helper.assertValueEqual(locateLowestCorner(located), Optional.of(helper.absolutePos(ORIGIN)), "lowest corner");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void create_builds_portal_at_target_when_target_site_is_open(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        PortalVariant variant = PortalGameTestSupport.pickVariant(faker);
        var target = new ArrivalTarget.OnFlatSurface(new PortalFootprint(helper.absolutePos(ORIGIN), Axis.X));

        new ExitPortalFinder(helper.getLevel(), variant).create(target, new PortalCornersFaker(faker).generate());

        PortalGameTestSupport.assertInteriorHolds(
                helper, Axis.X, PortalGameTestSupport.getPortalState(variant, Axis.X));
        helper.succeed();
    }

    private static Optional<BlockPos> locateLowestCorner(ExitPortalFinder.ExitPortal exitPortal) {
        return switch (exitPortal) {
            case ExitPortalFinder.ExitPortal.Ready(PortalFrame frame) -> Optional.of(frame.interior().minCorner);
            case ExitPortalFinder.ExitPortal.NoSafeSite noSafeSite -> Optional.empty();
        };
    }
}
