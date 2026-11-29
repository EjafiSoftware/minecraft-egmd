package com.ejafi.egmd.portal;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;

final class PortalGameTestSupport {
    static final BlockPos ORIGIN = new BlockPos(2, 2, 2);
    static final BlockPos FLOOR_CENTER = new BlockPos(3, 0, 3);
    private static final List<BlockPos> X_AXIS_INTERIOR = List.of(
            new BlockPos(2, 2, 2),
            new BlockPos(3, 2, 2),
            new BlockPos(2, 3, 2),
            new BlockPos(3, 3, 2),
            new BlockPos(2, 4, 2),
            new BlockPos(3, 4, 2));
    private static final List<BlockPos> Z_AXIS_INTERIOR = List.of(
            new BlockPos(2, 2, 2),
            new BlockPos(2, 2, 3),
            new BlockPos(2, 3, 2),
            new BlockPos(2, 3, 3),
            new BlockPos(2, 4, 2),
            new BlockPos(2, 4, 3));

    private PortalGameTestSupport() {}

    static PortalVariant pickVariant(Faker faker) {
        return faker.options().nextElement(PortalVariants.ALL);
    }

    static BlockState getPortalState(PortalVariant variant, Axis axis) {
        return PortalRegisters.getPortalBlock(variant)
                .get()
                .defaultBlockState()
                .setValue(DimensionPortalBlock.AXIS, axis);
    }

    static PortalFrame locateFrameAtOrigin(GameTestHelper helper, Axis axis) {
        return new PortalFrame(
                new BlockUtil.FoundRectangle(
                        helper.absolutePos(ORIGIN), PortalFrameFaker.MIN_WIDTH, PortalFrameFaker.MIN_HEIGHT),
                axis);
    }

    static PortalStructureBuilder createBuilder(Faker faker, PortalVariant variant) {
        return new PortalStructureBuilder(
                PortalRegisters.getPortalBlock(variant).get(), new PortalCornersFaker(faker).generate());
    }

    static void buildOpenPortalAtOrigin(GameTestHelper helper, PortalStructureBuilder builder, Axis axis) {
        builder.build(helper.getLevel(), new PortalSite.Open(new PortalFootprint(helper.absolutePos(ORIGIN), axis)));
    }

    static void assertInteriorHolds(GameTestHelper helper, Axis axis, BlockState expected) {
        List<BlockPos> interior = axis == Axis.X ? X_AXIS_INTERIOR : Z_AXIS_INTERIOR;
        Map<BlockPos, BlockState> actual =
                interior.stream().collect(Collectors.toUnmodifiableMap(Function.identity(), helper::getBlockState));
        Map<BlockPos, BlockState> filled =
                interior.stream().collect(Collectors.toUnmodifiableMap(Function.identity(), pos -> expected));
        helper.assertValueEqual(actual, filled, "interior");
    }
}
