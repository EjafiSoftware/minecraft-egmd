package com.ejafi.egmd.portal;

import com.ejafi.egmd.BlockPosFaker;
import net.datafaker.Faker;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;

final class PortalFrameFaker {
    static final int MIN_WIDTH = 2;
    static final int MAX_WIDTH = 21;
    static final int MIN_HEIGHT = 3;
    static final int MAX_HEIGHT = 21;
    private static final int LOWEST_MIN_CORNER_Y = BlockPosFaker.MIN_BUILD_Y + 1;
    private static final int HIGHEST_MIN_CORNER_Y = BlockPosFaker.MAX_BUILD_Y - MAX_HEIGHT - 3;

    private final BlockPos minCorner;
    private int width;
    private int height;
    private Axis axis;

    PortalFrameFaker(Faker faker) {
        minCorner = new BlockPosFaker(faker)
                .withY(faker.number().numberBetween(LOWEST_MIN_CORNER_Y, HIGHEST_MIN_CORNER_Y + 1))
                .generate();
        width = faker.number().numberBetween(MIN_WIDTH, MAX_WIDTH + 1);
        height = faker.number().numberBetween(MIN_HEIGHT, MAX_HEIGHT + 1);
        axis = PortalFootprintFaker.generateAxis(faker);
    }

    PortalFrameFaker withWidth(int width) {
        this.width = width;
        return this;
    }

    PortalFrameFaker withHeight(int height) {
        this.height = height;
        return this;
    }

    PortalFrameFaker withAxis(Axis axis) {
        this.axis = axis;
        return this;
    }

    PortalFrame generate() {
        return new PortalFrame(new BlockUtil.FoundRectangle(minCorner, width, height), axis);
    }
}
