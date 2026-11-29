package com.ejafi.egmd.dimension;

import static com.ejafi.egmd.dimension.BedClickFaker.EMPTY_HAND;
import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import java.util.stream.Stream;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BedGuardTest {
    private static final BedGuard.HeldItem ITEM = new BedGuard.HeldItem(false, false);
    private static final BedGuard.HeldItem SNEAK_BYPASSING_ITEM = new BedGuard.HeldItem(false, true);

    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    static Stream<Arguments> provideSneakingHandsHoldingItem() {
        return Stream.of(
                Arguments.argumentSet("item in main hand", new BedGuard.Hands(true, ITEM, EMPTY_HAND)),
                Arguments.argumentSet("item in off hand", new BedGuard.Hands(true, EMPTY_HAND, ITEM)));
    }

    static Stream<Arguments> provideStandingHandsHoldingItem() {
        return Stream.of(
                Arguments.argumentSet("item in main hand", new BedGuard.Hands(false, ITEM, EMPTY_HAND)),
                Arguments.argumentSet("item in off hand", new BedGuard.Hands(false, EMPTY_HAND, ITEM)));
    }

    static Stream<Arguments> provideSneakingHandsHoldingOnlySneakBypassingItems() {
        return Stream.of(
                Arguments.argumentSet("main hand", new BedGuard.Hands(true, SNEAK_BYPASSING_ITEM, EMPTY_HAND)),
                Arguments.argumentSet("off hand", new BedGuard.Hands(true, EMPTY_HAND, SNEAK_BYPASSING_ITEM)),
                Arguments.argumentSet(
                        "both hands", new BedGuard.Hands(true, SNEAK_BYPASSING_ITEM, SNEAK_BYPASSING_ITEM)));
    }

    @ParameterizedTest
    @MethodSource("provideSneakingHandsHoldingItem")
    void isBypassingBlockUse_reportsBypass_whenSneakingPlayerHoldsItem(BedGuard.Hands hands) {
        boolean bypassing = BedGuard.isBypassingBlockUse(hands);

        assertThat(bypassing).isTrue();
    }

    @ParameterizedTest
    @MethodSource("provideStandingHandsHoldingItem")
    void isBypassingBlockUse_reportsNoBypass_whenPlayerIsNotSneaking(BedGuard.Hands hands) {
        boolean bypassing = BedGuard.isBypassingBlockUse(hands);

        assertThat(bypassing).isFalse();
    }

    @Test
    void isBypassingBlockUse_reportsNoBypass_whenSneakingPlayerHasEmptyHands() {
        var hands = new BedGuard.Hands(true, EMPTY_HAND, EMPTY_HAND);

        boolean bypassing = BedGuard.isBypassingBlockUse(hands);

        assertThat(bypassing).isFalse();
    }

    @ParameterizedTest
    @MethodSource("provideSneakingHandsHoldingOnlySneakBypassingItems")
    void isBypassingBlockUse_reportsNoBypass_whenEveryHeldItemLetsSneakingPlayerUseBlocks(BedGuard.Hands hands) {
        boolean bypassing = BedGuard.isBypassingBlockUse(hands);

        assertThat(bypassing).isFalse();
    }

    @Test
    void isRefused_refusesClick_whenMainHandClicksBedWhereBedsAreForbidden() {
        BedGuard.BedClick click = new BedClickFaker(faker).generate();

        boolean refused = BedGuard.isRefused(click);

        assertThat(refused).isTrue();
    }

    @Test
    void isRefused_allowsClick_whenClickComesFromOffHand() {
        BedGuard.BedClick click =
                new BedClickFaker(faker).withHand(InteractionHand.OFF_HAND).generate();

        boolean refused = BedGuard.isRefused(click);

        assertThat(refused).isFalse();
    }

    @Test
    void isRefused_allowsClick_whenDimensionAllowsBeds() {
        BedGuard.BedClick click = new BedClickFaker(faker)
                .withRestrictions(new RestrictionsFaker(faker)
                        .withoutRestriction(Restriction.NO_BEDS)
                        .generate())
                .generate();

        boolean refused = BedGuard.isRefused(click);

        assertThat(refused).isFalse();
    }

    @Test
    void isRefused_allowsClick_whenSneakingPlayerHoldsItem() {
        BedGuard.BedClick click = new BedClickFaker(faker)
                .withHands(new BedGuard.Hands(true, ITEM, EMPTY_HAND))
                .generate();

        boolean refused = BedGuard.isRefused(click);

        assertThat(refused).isFalse();
    }

    @Test
    void canUse_refusesBed_whenDimensionForbidsBeds() {
        boolean allowed = BedGuard.canUse(
                BedClickFaker.generateBedState(faker),
                new RestrictionsFaker(faker)
                        .withRestriction(Restriction.NO_BEDS)
                        .generate());

        assertThat(allowed).isFalse();
    }

    @Test
    void canUse_acceptsBed_whenDimensionAllowsBeds() {
        boolean allowed = BedGuard.canUse(
                BedClickFaker.generateBedState(faker),
                new RestrictionsFaker(faker)
                        .withoutRestriction(Restriction.NO_BEDS)
                        .generate());

        assertThat(allowed).isTrue();
    }

    @Test
    void canUse_acceptsRespawnAnchor_whenDimensionForbidsBeds() {
        boolean allowed = BedGuard.canUse(
                Blocks.RESPAWN_ANCHOR.defaultBlockState(),
                new RestrictionsFaker(faker)
                        .withRestriction(Restriction.NO_BEDS)
                        .generate());

        assertThat(allowed).isTrue();
    }
}
