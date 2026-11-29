package com.ejafi.egmd.portal;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.TriState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PortalIgnitionHandlerTest {
    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    private final FakeLevel level = new FakeLevel();
    private final PortalVariant variant = faker.options().nextElement(PortalVariants.ALL);
    private final PortalFrame frame = new PortalFrameFaker(faker).generate();

    @Test
    void isIgniter_acceptsItem_whenItIsFlintAndSteel() {
        var stack = new ItemStack(Items.FLINT_AND_STEEL);

        boolean igniter = PortalIgnitionHandler.isIgniter(stack);

        assertThat(igniter).isTrue();
    }

    @Test
    void isIgniter_rejectsItem_whenItCannotStartFire() {
        var stack = new ItemStack(faker.options().option(Items.STONE, Items.STICK, Items.DIAMOND_PICKAXE));

        boolean igniter = PortalIgnitionHandler.isIgniter(stack);

        assertThat(igniter).isFalse();
    }

    @Test
    void chooseIgnition_reportsMissingCorners_whenCornersAreFrameBlocks() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition =
                PortalIgnitionHandler.chooseIgnition(level, new IgnitionAttemptFaker(faker, frame).generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.MissingCorners(variant));
    }

    @Test
    void chooseIgnition_ignoresClick_whenCornersAreFrameBlocksInPortalDimension() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition = PortalIgnitionHandler.chooseIgnition(
                level,
                new IgnitionAttemptFaker(faker, frame)
                        .withDimension(variant.dimension().levelKey())
                        .generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    @Test
    void chooseIgnition_ignoresClick_whenItemIsNotIgniter() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition = PortalIgnitionHandler.chooseIgnition(
                level,
                new IgnitionAttemptFaker(faker, frame)
                        .withIgniter(new ItemStack(Items.STICK))
                        .generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    @Test
    void chooseIgnition_ignoresClick_whenPlayerIsSpectator() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition = PortalIgnitionHandler.chooseIgnition(
                level,
                new IgnitionAttemptFaker(faker, frame).withSpectator(true).generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    @Test
    void chooseIgnition_ignoresClick_whenItemUseIsDenied() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition = PortalIgnitionHandler.chooseIgnition(
                level,
                new IgnitionAttemptFaker(faker, frame)
                        .withItemUse(TriState.FALSE)
                        .generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    @Test
    void chooseIgnition_ignoresClick_whenBuildPermissionIsRefused() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition = PortalIgnitionHandler.chooseIgnition(
                level,
                new IgnitionAttemptFaker(faker, frame)
                        .withBuildPermission(target -> false)
                        .generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    @Test
    void chooseIgnition_ignoresClick_whenFrameStandsInUnlinkedDimension() {
        buildFrame();

        PortalIgnitionHandler.Ignition ignition = PortalIgnitionHandler.chooseIgnition(
                level,
                new IgnitionAttemptFaker(faker, frame)
                        .withDimension(faker.options().option(Level.NETHER, Level.END))
                        .generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    @Test
    void chooseIgnition_ignoresClick_whenClickHitsNoFrame() {
        PortalIgnitionHandler.Ignition ignition =
                PortalIgnitionHandler.chooseIgnition(level, new IgnitionAttemptFaker(faker, frame).generate());

        assertThat(ignition).isEqualTo(new PortalIgnitionHandler.Ignition.Ignored());
    }

    private void buildFrame() {
        new PortalFrameBuilder(level, variant.frameBlock()).build(frame);
    }
}
