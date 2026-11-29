package com.ejafi.egmd.portal;

import com.ejafi.egmd.dimension.EgmdDimensions;
import com.ejafi.egmd.dimension.HostileMobGuard;
import com.ejafi.egmd.dimension.Restriction;
import com.ejafi.egmd.dimension.Terrain;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import org.slf4j.Logger;

final class PortalTravel {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final PortalVariant variant;
    private final DimensionPortalBlock portalBlock;

    PortalTravel(PortalVariant variant) {
        this.variant = variant;
        this.portalBlock = PortalRegisters.getPortalBlock(variant).get();
    }

    Passage findPassage(ServerLevel source, Entity entity, BlockPos portalPos) {
        ResourceKey<Level> destinationKey;
        PortalRoute route = chooseRoute(
                source.dimension(),
                variant.dimension().levelKey(),
                restrictions -> HostileMobGuard.canEnter(entity, restrictions));
        switch (route) {
            case PortalRoute.Travel travel -> destinationKey = travel.destination();
            case PortalRoute.Unlinked unlinked -> {
                return new Passage.Closed();
            }
            case PortalRoute.Refused refused -> {
                return new Passage.Closed();
            }
        }

        ServerLevel destination = source.getServer().getLevel(destinationKey);
        if (destination == null) {
            LOGGER.warn("Portal destination dimension {} does not exist", destinationKey.location());
            return new Passage.Closed();
        }

        Axis sourceAxis = source.getBlockState(portalPos)
                .getOptionalValue(DimensionPortalBlock.AXIS)
                .orElse(Axis.X);
        ArrivalTarget target = computeArrivalTarget(
                new PortalFootprint(scaleOrigin(entity, source, destination), sourceAxis), destinationKey);
        var exitPortals = new ExitPortalFinder(destination, variant);
        return switch (exitPortals.locate(target, copyExitCorners(source, portalPos, sourceAxis))) {
            case ExitPortalFinder.ExitPortal.Ready(PortalFrame frame) ->
                new Passage.Open(destination, new PortalExitSelector(destination, entity).select(frame));
            case ExitPortalFinder.ExitPortal.NoSafeSite noSafeSite -> new Passage.NoSafeSite();
        };
    }

    static PortalRoute chooseRoute(
            ResourceKey<Level> current, ResourceKey<Level> portalDimension, Predicate<Set<Restriction>> admission) {
        Optional<ResourceKey<Level>> found = resolveDestination(current, portalDimension);
        if (found.isEmpty()) {
            return new PortalRoute.Unlinked();
        }

        ResourceKey<Level> destination = found.orElseThrow();
        if (!admission.test(EgmdDimensions.getRestrictions(destination))) {
            return new PortalRoute.Refused();
        }

        return new PortalRoute.Travel(destination);
    }

    static Optional<ResourceKey<Level>> resolveDestination(
            ResourceKey<Level> current, ResourceKey<Level> portalDimension) {
        if (current.equals(Level.OVERWORLD)) {
            return Optional.of(portalDimension);
        }
        if (current.equals(portalDimension)) {
            return Optional.of(Level.OVERWORLD);
        }
        return Optional.empty();
    }

    static ArrivalTarget computeArrivalTarget(PortalFootprint scaled, ResourceKey<Level> destination) {
        return EgmdDimensions.find(destination)
                .<ArrivalTarget>map(dimension -> switch (dimension.terrain()) {
                    case Terrain.Flat flat ->
                        new ArrivalTarget.OnFlatSurface(
                                new PortalFootprint(scaled.origin().atY(flat.computeSurfaceY()), scaled.axis()));
                    case Terrain.Generated generated -> new ArrivalTarget.OnTerrain(scaled);
                })
                .orElseGet(() -> new ArrivalTarget.OnTerrain(scaled));
    }

    private static BlockPos scaleOrigin(Entity entity, ServerLevel source, ServerLevel destination) {
        double scale = DimensionType.getTeleportationScale(source.dimensionType(), destination.dimensionType());
        return destination.getWorldBorder().clampToBounds(entity.getX() * scale, entity.getY(), entity.getZ() * scale);
    }

    private Map<PortalCorner, BlockState> copyExitCorners(BlockGetter level, BlockPos portalPos, Axis axis) {
        var sourceFrames = new PortalFrameReader(level, portalBlock);
        return PortalCornerMaterials.create(variant)
                .copyAll(sourceFrames
                        .find(portalPos, axis)
                        .map(sourceFrames::readCorners)
                        .orElse(Map.of()));
    }

    sealed interface PortalRoute {
        record Travel(ResourceKey<Level> destination) implements PortalRoute {}

        record Unlinked() implements PortalRoute {}

        record Refused() implements PortalRoute {}
    }

    sealed interface Passage {
        record Open(ServerLevel destination, PortalExit exit) implements Passage {}

        record Closed() implements Passage {}

        record NoSafeSite() implements Passage {}
    }
}
