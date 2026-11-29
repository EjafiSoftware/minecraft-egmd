package com.ejafi.egmd.portal;

import static com.ejafi.egmd.portal.PortalGameTestSupport.ORIGIN;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.GameTestFakers;
import com.ejafi.egmd.GameTestTemplates;
import java.util.List;
import net.datafaker.Faker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Egmd.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PortalExitSelectorGameTests {
    private static final List<BlockPos> FRONT_EXIT =
            List.of(new BlockPos(2, 2, 3), new BlockPos(3, 2, 3), new BlockPos(2, 3, 3), new BlockPos(3, 3, 3));
    private static final List<BlockPos> BACK_EXIT =
            List.of(new BlockPos(2, 2, 1), new BlockPos(3, 2, 1), new BlockPos(2, 3, 1), new BlockPos(3, 3, 1));

    private PortalExitSelectorGameTests() {}

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void select_returns_back_side_when_front_is_blocked(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        buildOpenPortalAtOrigin(helper, faker);
        blockCells(helper, FRONT_EXIT);

        PortalExit exit = selectExitAtOrigin(helper);

        Vec3 behindPortalSeam =
                Vec3.atBottomCenterOf(helper.absolutePos(ORIGIN.north())).add(0.5, 0.0, 0.0);
        helper.assertValueEqual(exit, new PortalExit(behindPortalSeam, Direction.NORTH.toYRot()), "exit");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void select_returns_back_side_when_lava_fills_front(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        buildOpenPortalAtOrigin(helper, faker);
        pourLava(helper, FRONT_EXIT);

        PortalExit exit = selectExitAtOrigin(helper);

        Vec3 behindPortalSeam =
                Vec3.atBottomCenterOf(helper.absolutePos(ORIGIN.north())).add(0.5, 0.0, 0.0);
        helper.assertValueEqual(exit, new PortalExit(behindPortalSeam, Direction.NORTH.toYRot()), "exit");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void select_returns_inside_portal_when_both_sides_are_blocked(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        buildOpenPortalAtOrigin(helper, faker);
        blockCells(helper, FRONT_EXIT);
        blockCells(helper, BACK_EXIT);

        PortalExit exit = selectExitAtOrigin(helper);

        Vec3 portalSeam = Vec3.atBottomCenterOf(helper.absolutePos(ORIGIN)).add(0.5, 0.0, 0.0);
        helper.assertValueEqual(exit, new PortalExit(portalSeam, Direction.SOUTH.toYRot()), "exit");
        helper.succeed();
    }

    private static void buildOpenPortalAtOrigin(GameTestHelper helper, Faker faker) {
        PortalGameTestSupport.buildOpenPortalAtOrigin(
                helper, PortalGameTestSupport.createBuilder(faker, PortalGameTestSupport.pickVariant(faker)), Axis.X);
    }

    private static void blockCells(GameTestHelper helper, List<BlockPos> cells) {
        cells.forEach(cell -> helper.setBlock(cell, Blocks.STONE));
    }

    private static void pourLava(GameTestHelper helper, List<BlockPos> cells) {
        cells.forEach(cell -> helper.setBlock(cell, Blocks.LAVA));
    }

    private static PortalExit selectExitAtOrigin(GameTestHelper helper) {
        return new PortalExitSelector(helper.getLevel(), helper.makeMockPlayer(GameType.SURVIVAL))
                .select(PortalGameTestSupport.locateFrameAtOrigin(helper, Axis.X));
    }
}
