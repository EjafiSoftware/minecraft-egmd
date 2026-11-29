package com.ejafi.egmd.portal;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PortalFootprintTest {
    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    @Test
    void locateCorners_placesCornersDiagonalToPortal_whenAxisIsX() {
        PortalFootprint alongX =
                new PortalFootprintFaker(faker).withAxis(Axis.X).generate();
        BlockPos origin = alongX.origin();

        Map<PortalCorner, BlockPos> corners = alongX.locateCorners();

        assertThat(corners)
                .isEqualTo(Map.of(
                        PortalCorner.LOW_BOTTOM, origin.offset(-1, -1, 0),
                        PortalCorner.HIGH_BOTTOM, origin.offset(2, -1, 0),
                        PortalCorner.LOW_TOP, origin.offset(-1, 3, 0),
                        PortalCorner.HIGH_TOP, origin.offset(2, 3, 0)));
    }

    @Test
    void locateCorners_placesCornersDiagonalToPortal_whenAxisIsZ() {
        PortalFootprint alongZ =
                new PortalFootprintFaker(faker).withAxis(Axis.Z).generate();
        BlockPos origin = alongZ.origin();

        Map<PortalCorner, BlockPos> corners = alongZ.locateCorners();

        assertThat(corners)
                .isEqualTo(Map.of(
                        PortalCorner.LOW_BOTTOM, origin.offset(0, -1, -1),
                        PortalCorner.HIGH_BOTTOM, origin.offset(0, -1, 2),
                        PortalCorner.LOW_TOP, origin.offset(0, 3, -1),
                        PortalCorner.HIGH_TOP, origin.offset(0, 3, 2)));
    }
}
