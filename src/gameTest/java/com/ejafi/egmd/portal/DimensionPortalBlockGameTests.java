package com.ejafi.egmd.portal;

import static com.ejafi.egmd.portal.PortalGameTestSupport.ORIGIN;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.GameTestFakers;
import com.ejafi.egmd.GameTestTemplates;
import net.datafaker.Faker;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Egmd.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DimensionPortalBlockGameTests {
    private static final int WATER_FLOW_TICKS = 40;
    private static final int VANILLA_SURVIVAL_PORTAL_DELAY = 80;

    private DimensionPortalBlockGameTests() {}

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_place_liquid_keeps_portal_intact_when_water_flows_against_it(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        PortalVariant variant = PortalGameTestSupport.pickVariant(faker);
        PortalGameTestSupport.buildOpenPortalAtOrigin(
                helper, PortalGameTestSupport.createBuilder(faker, variant), Axis.X);

        helper.setBlock(ORIGIN.south(), Blocks.WATER);

        helper.runAfterDelay(WATER_FLOW_TICKS, () -> {
            PortalGameTestSupport.assertInteriorHolds(
                    helper, Axis.X, PortalGameTestSupport.getPortalState(variant, Axis.X));
            helper.succeed();
        });
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void get_portal_transition_time_matches_vanilla_delay_when_player_is_in_survival(
            GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        int actual = PortalRegisters.getPortalBlock(PortalGameTestSupport.pickVariant(faker))
                .get()
                .getPortalTransitionTime(helper.getLevel(), player);

        helper.assertValueEqual(actual, VANILLA_SURVIVAL_PORTAL_DELAY, "transition time");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void update_shape_returns_air_when_portal_state_is_placed_on_empty_cell(GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);

        BlockState placed = Block.updateFromNeighbourShapes(
                PortalGameTestSupport.getPortalState(
                        PortalGameTestSupport.pickVariant(faker), PortalFootprintFaker.generateAxis(faker)),
                helper.getLevel(),
                helper.absolutePos(ORIGIN));

        helper.assertValueEqual(placed, Blocks.AIR.defaultBlockState(), "placed state");
        helper.succeed();
    }
}
