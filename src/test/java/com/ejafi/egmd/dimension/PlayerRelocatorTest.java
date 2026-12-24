package com.ejafi.egmd.dimension;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.BlockPosFaker;
import com.ejafi.egmd.SeededFaker;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PlayerRelocatorTest {
    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    private final ResourceKey<Level> flat = EgmdDimensionFaker.pickRegistered(
                    faker, dimension -> dimension.terrain() instanceof Terrain.Flat)
            .levelKey();

    @Test
    void chooseRescue_leavesPlayerInPlace_whenDimensionIsVanilla() {
        ResourceKey<Level> vanilla = faker.selection().oneOf(Level.OVERWORLD, Level.NETHER, Level.END);

        PlayerRelocator.LoginRescue rescue = PlayerRelocator.chooseRescue(vanilla, this::generateFooting);

        assertThat(rescue).isEqualTo(new PlayerRelocator.LoginRescue.Stay());
    }

    @Test
    void chooseRescue_leavesPlayerInPlace_whenBuriedInGeneratedTerrain() {
        ResourceKey<Level> generated = EgmdDimensionFaker.pickRegistered(
                        faker, dimension -> dimension.terrain() instanceof Terrain.Generated)
                .levelKey();
        BlockPos clearSpace = new BlockPosFaker(faker).generate();

        PlayerRelocator.LoginRescue rescue =
                PlayerRelocator.chooseRescue(generated, () -> new PlayerRelocator.Footing.Buried(clearSpace));

        assertThat(rescue).isEqualTo(new PlayerRelocator.LoginRescue.Stay());
    }

    @Test
    void chooseRescue_leavesPlayerInPlace_whenPlayerIsStanding() {
        PlayerRelocator.LoginRescue rescue = PlayerRelocator.chooseRescue(flat, PlayerRelocator.Footing.Standing::new);

        assertThat(rescue).isEqualTo(new PlayerRelocator.LoginRescue.Stay());
    }

    @Test
    void chooseRescue_liftsPlayerToClearSpace_whenPlayerIsBuriedBelowClearSpace() {
        BlockPos clearSpace = new BlockPosFaker(faker).generate();

        PlayerRelocator.LoginRescue rescue =
                PlayerRelocator.chooseRescue(flat, () -> new PlayerRelocator.Footing.Buried(clearSpace));

        assertThat(rescue).isEqualTo(new PlayerRelocator.LoginRescue.LiftToClearSpace(clearSpace));
    }

    @Test
    void chooseRescue_sendsPlayerToOverworld_whenPlayerIsEntombed() {
        PlayerRelocator.LoginRescue rescue = PlayerRelocator.chooseRescue(flat, PlayerRelocator.Footing.Entombed::new);

        assertThat(rescue).isEqualTo(new PlayerRelocator.LoginRescue.SendToOverworld());
    }

    private PlayerRelocator.Footing generateFooting() {
        return faker.selection()
                .oneOf(
                        new PlayerRelocator.Footing.Standing(),
                        new PlayerRelocator.Footing.Buried(new BlockPosFaker(faker).generate()),
                        new PlayerRelocator.Footing.Entombed());
    }
}
