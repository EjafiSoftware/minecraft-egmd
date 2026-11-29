package com.ejafi.egmd.dimension;

import java.util.List;
import java.util.Set;
import net.datafaker.Faker;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

final class BedClickFaker {
    static final BedGuard.HeldItem EMPTY_HAND = new BedGuard.HeldItem(true, true);

    private static final List<Block> BEDS =
            BuiltInRegistries.BLOCK.stream().filter(BedBlock.class::isInstance).toList();

    private final BlockState state;
    private InteractionHand hand = InteractionHand.MAIN_HAND;
    private Set<Restriction> restrictions;
    private BedGuard.Hands hands = new BedGuard.Hands(false, EMPTY_HAND, EMPTY_HAND);

    BedClickFaker(Faker faker) {
        state = generateBedState(faker);
        restrictions = new RestrictionsFaker(faker)
                .withRestriction(Restriction.NO_BEDS)
                .generate();
    }

    static BlockState generateBedState(Faker faker) {
        return faker.options()
                .nextElement(BEDS)
                .defaultBlockState()
                .setValue(BedBlock.PART, faker.options().option(BedPart.class));
    }

    BedClickFaker withHand(InteractionHand hand) {
        this.hand = hand;
        return this;
    }

    BedClickFaker withRestrictions(Set<Restriction> restrictions) {
        this.restrictions = restrictions;
        return this;
    }

    BedClickFaker withHands(BedGuard.Hands hands) {
        this.hands = hands;
        return this;
    }

    BedGuard.BedClick generate() {
        return new BedGuard.BedClick(hand, state, restrictions, hands);
    }
}
