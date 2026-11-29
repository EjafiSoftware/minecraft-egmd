package com.ejafi.egmd.portal;

import java.util.function.Predicate;
import net.datafaker.Faker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.TriState;

final class IgnitionAttemptFaker {
    private final BlockHitResult hit;
    private ItemStack igniter = new ItemStack(Items.FLINT_AND_STEEL);
    private ResourceKey<Level> dimension = Level.OVERWORLD;
    private boolean spectator;
    private TriState itemUse = TriState.DEFAULT;
    private Predicate<PortalIgnitionHandler.IgnitionTarget> buildPermission = target -> true;

    IgnitionAttemptFaker(Faker faker, PortalFrame frame) {
        int floorOffset = faker.number().numberBetween(0, frame.interior().axis1Size);
        this.hit = aimUpAt(frame.interior().minCorner.below().relative(frame.getAlongDirection(), floorOffset));
    }

    static BlockHitResult aimUpAt(BlockPos clickedFrame) {
        return new BlockHitResult(Vec3.atCenterOf(clickedFrame), Direction.UP, clickedFrame, false);
    }

    IgnitionAttemptFaker withIgniter(ItemStack igniter) {
        this.igniter = igniter;
        return this;
    }

    IgnitionAttemptFaker withDimension(ResourceKey<Level> dimension) {
        this.dimension = dimension;
        return this;
    }

    IgnitionAttemptFaker withSpectator(boolean spectator) {
        this.spectator = spectator;
        return this;
    }

    IgnitionAttemptFaker withItemUse(TriState itemUse) {
        this.itemUse = itemUse;
        return this;
    }

    IgnitionAttemptFaker withBuildPermission(Predicate<PortalIgnitionHandler.IgnitionTarget> buildPermission) {
        this.buildPermission = buildPermission;
        return this;
    }

    PortalIgnitionHandler.IgnitionAttempt generate() {
        return new PortalIgnitionHandler.IgnitionAttempt(igniter, hit, dimension, spectator, itemUse, buildPermission);
    }
}
