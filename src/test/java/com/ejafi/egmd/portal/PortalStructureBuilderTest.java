package com.ejafi.egmd.portal;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PortalStructureBuilderTest {
    private static final List<BlockPos> NON_CORNER_FRAME_OFFSETS_ALONG_X = List.of(
            new BlockPos(-1, 0, 0),
            new BlockPos(-1, 1, 0),
            new BlockPos(-1, 2, 0),
            new BlockPos(2, 0, 0),
            new BlockPos(2, 1, 0),
            new BlockPos(2, 2, 0),
            new BlockPos(0, 3, 0),
            new BlockPos(1, 3, 0),
            new BlockPos(-1, -1, -1),
            new BlockPos(0, -1, -1),
            new BlockPos(1, -1, -1),
            new BlockPos(2, -1, -1),
            new BlockPos(0, -1, 0),
            new BlockPos(1, -1, 0),
            new BlockPos(-1, -1, 1),
            new BlockPos(0, -1, 1),
            new BlockPos(1, -1, 1),
            new BlockPos(2, -1, 1));
    private static final List<BlockPos> EXIT_OFFSETS_ALONG_X =
            List.of(new BlockPos(0, 0, 1), new BlockPos(1, 0, 1), new BlockPos(0, 1, 1), new BlockPos(1, 1, 1));

    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    private final FakeLevel level = new FakeLevel();
    private final DimensionPortalBlock portalBlock = PortalRegisters.getPortalBlock(
                    faker.options().nextElement(PortalVariants.ALL))
            .get();
    private final Map<PortalCorner, BlockState> corners = new PortalCornersFaker(faker).generate();
    private final PortalStructureBuilder builder = new PortalStructureBuilder(portalBlock, corners);

    @Test
    void build_placesCornerStatesAtFootprintCorners_whenAxisIsX() {
        PortalFootprint footprint =
                new PortalFootprintFaker(faker).withAxis(Axis.X).generate();

        builder.build(level, new PortalSite.Open(footprint));

        assertThat(readCorners(footprint)).isEqualTo(corners);
    }

    @Test
    void build_placesCornerStatesAtFootprintCorners_whenAxisIsZ() {
        PortalFootprint footprint =
                new PortalFootprintFaker(faker).withAxis(Axis.Z).generate();

        builder.build(level, new PortalSite.Open(footprint));

        assertThat(readCorners(footprint)).isEqualTo(corners);
    }

    @Test
    void build_placesFrameBlocksAroundPortal_whenCellIsNotACorner() {
        PortalFootprint footprint =
                new PortalFootprintFaker(faker).withAxis(Axis.X).generate();

        builder.build(level, new PortalSite.Open(footprint));

        assertThat(readStates(footprint.origin(), NON_CORNER_FRAME_OFFSETS_ALONG_X))
                .containsOnly(portalBlock.getFrameBlock().defaultBlockState());
    }

    @Test
    void build_clearsExitCells_whenSiteIsForced() {
        PortalFootprint footprint =
                new PortalFootprintFaker(faker).withAxis(Axis.X).generate();
        fillWithStone(footprint.origin(), EXIT_OFFSETS_ALONG_X);

        builder.build(level, new PortalSite.Forced(footprint));

        assertThat(readStates(footprint.origin(), EXIT_OFFSETS_ALONG_X)).containsOnly(Blocks.AIR.defaultBlockState());
    }

    private Map<PortalCorner, BlockState> readCorners(PortalFootprint footprint) {
        var reader = new PortalFrameReader(level, portalBlock);
        return reader.find(footprint.origin(), footprint.axis())
                .map(reader::readCorners)
                .orElse(Map.of());
    }

    private List<BlockState> readStates(BlockPos origin, List<BlockPos> offsets) {
        return offsets.stream()
                .map(offset -> level.getBlockState(origin.offset(offset)))
                .toList();
    }

    private void fillWithStone(BlockPos origin, List<BlockPos> offsets) {
        offsets.forEach(
                offset -> level.setBlock(origin.offset(offset), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL));
    }
}
