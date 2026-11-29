package com.ejafi.egmd.portal;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.BlockPosFaker;
import com.ejafi.egmd.SeededFaker;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PortalExitTest {
    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    private final BlockPos minCorner = new BlockPosFaker(faker).generate();
    private final int height =
            faker.number().numberBetween(PortalFrameFaker.MIN_HEIGHT, PortalFrameFaker.MAX_HEIGHT + 1);
    private final BlockUtil.FoundRectangle narrowestPortal = new BlockUtil.FoundRectangle(minCorner, 2, height);

    @ParameterizedTest
    @CsvSource({"X, 1.0, 1.5, 0", "Z, -0.5, 1.0, 90"})
    void computeFront_centersSpawnOnBlockInFrontOfPortal_whenPortalHasMinimumWidth(
            Axis axis, double offsetX, double offsetZ, float yRot) {
        PortalExit exit = PortalExit.computeFront(new PortalFrame(narrowestPortal, axis));

        assertThat(exit).isEqualTo(new PortalExit(resolveFromMinCorner(offsetX, offsetZ), yRot));
    }

    @ParameterizedTest
    @CsvSource({"X, 1.0, -0.5, 180", "Z, 1.5, 1.0, 270"})
    void computeBack_centersSpawnOnBlockBehindPortal_whenPortalHasMinimumWidth(
            Axis axis, double offsetX, double offsetZ, float yRot) {
        PortalExit exit = PortalExit.computeBack(new PortalFrame(narrowestPortal, axis));

        assertThat(exit).isEqualTo(new PortalExit(resolveFromMinCorner(offsetX, offsetZ), yRot));
    }

    @ParameterizedTest
    @CsvSource({"X, 1.0, 0.5, 0", "Z, 0.5, 1.0, 90"})
    void computeInside_centersSpawnOnPortalBottomRow_whenPortalHasMinimumWidth(
            Axis axis, double offsetX, double offsetZ, float yRot) {
        PortalExit exit = PortalExit.computeInside(new PortalFrame(narrowestPortal, axis));

        assertThat(exit).isEqualTo(new PortalExit(resolveFromMinCorner(offsetX, offsetZ), yRot));
    }

    @Test
    void computeFront_centersSpawnOnPortalWidth_whenPortalIsWiderThanMinimum() {
        PortalExit exit =
                PortalExit.computeFront(new PortalFrame(new BlockUtil.FoundRectangle(minCorner, 5, height), Axis.X));

        assertThat(exit).isEqualTo(new PortalExit(resolveFromMinCorner(2.5, 1.5), 0.0F));
    }

    private Vec3 resolveFromMinCorner(double offsetX, double offsetZ) {
        return Vec3.atLowerCornerOf(minCorner).add(offsetX, 0.0, offsetZ);
    }
}
