package com.ejafi.egmd.portal;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.BlockPosFaker;
import com.ejafi.egmd.SeededFaker;
import java.util.Map;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DimensionPortalBlockTest {
    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    @Test
    void fill_placesPortalBlocksAlignedToAxisThroughoutInterior_whenAxisIsX() {
        var level = new FakeLevel();
        DimensionPortalBlock portalBlock = PortalRegisters.getPortalBlock(
                        faker.options().nextElement(PortalVariants.ALL))
                .get();
        BlockPos minCorner = new BlockPosFaker(faker).generate();

        portalBlock.fill(level, new PortalFrame(new BlockUtil.FoundRectangle(minCorner, 2, 3), Axis.X));

        BlockState portal = portalBlock.defaultBlockState().setValue(DimensionPortalBlock.AXIS, Axis.X);
        assertThat(level.getBlocks())
                .isEqualTo(Map.of(
                        minCorner,
                        portal,
                        minCorner.offset(1, 0, 0),
                        portal,
                        minCorner.offset(0, 1, 0),
                        portal,
                        minCorner.offset(1, 1, 0),
                        portal,
                        minCorner.offset(0, 2, 0),
                        portal,
                        minCorner.offset(1, 2, 0),
                        portal));
    }

    @Test
    void chooseDelayRule_returnsCreativeDelay_whenPlayerIsInvulnerable() {
        GameRules.Key<GameRules.IntegerValue> rule = DimensionPortalBlock.chooseDelayRule(true);

        assertThat(rule).isEqualTo(GameRules.RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY);
    }

    @Test
    void chooseDelayRule_returnsDefaultDelay_whenPlayerIsVulnerable() {
        GameRules.Key<GameRules.IntegerValue> rule = DimensionPortalBlock.chooseDelayRule(false);

        assertThat(rule).isEqualTo(GameRules.RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY);
    }

    @ParameterizedTest
    @CsvSource({"X, NORTH", "X, SOUTH", "Z, EAST", "Z, WEST"})
    void isAcrossPlane_reportsAcross_whenNeighborFacesPortalFrontOrBack(Axis portalAxis, Direction direction) {
        boolean across = DimensionPortalBlock.isAcrossPlane(portalAxis, direction);

        assertThat(across).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"X, EAST", "X, WEST", "Z, NORTH", "Z, SOUTH"})
    void isAcrossPlane_reportsInPlane_whenNeighborSitsBesidePortal(Axis portalAxis, Direction direction) {
        boolean across = DimensionPortalBlock.isAcrossPlane(portalAxis, direction);

        assertThat(across).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"X, UP", "X, DOWN", "Z, UP", "Z, DOWN"})
    void isAcrossPlane_reportsInPlane_whenNeighborSitsAboveOrBelowPortal(Axis portalAxis, Direction direction) {
        boolean across = DimensionPortalBlock.isAcrossPlane(portalAxis, direction);

        assertThat(across).isFalse();
    }
}
