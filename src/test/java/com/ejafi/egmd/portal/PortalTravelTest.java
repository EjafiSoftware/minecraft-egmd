package com.ejafi.egmd.portal;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import com.ejafi.egmd.dimension.EgmdDimension;
import com.ejafi.egmd.dimension.EgmdDimensionFaker;
import com.ejafi.egmd.dimension.EgmdDimensions;
import com.ejafi.egmd.dimension.Restriction;
import com.ejafi.egmd.dimension.Terrain;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PortalTravelTest {
    private static final int OVERWORLD_MINING_SURFACE_Y = 68;

    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    private final EgmdDimension portalDimension = EgmdDimensionFaker.pickRegistered(faker);

    @Test
    void resolveDestination_leadsToEgmdDimension_whenTravelingFromOverworld() {
        Optional<ResourceKey<Level>> destination =
                PortalTravel.resolveDestination(Level.OVERWORLD, portalDimension.levelKey());

        assertThat(destination).contains(portalDimension.levelKey());
    }

    @Test
    void resolveDestination_leadsToOverworld_whenTravelingFromPortalsOwnDimension() {
        Optional<ResourceKey<Level>> destination =
                PortalTravel.resolveDestination(portalDimension.levelKey(), portalDimension.levelKey());

        assertThat(destination).contains(Level.OVERWORLD);
    }

    @Test
    void resolveDestination_leadsNowhere_whenPortalStandsInVanillaDimensionOtherThanOverworld() {
        Optional<ResourceKey<Level>> destination = PortalTravel.resolveDestination(
                faker.selection().oneOf(Level.NETHER, Level.END), portalDimension.levelKey());

        assertThat(destination).isEmpty();
    }

    @Test
    void resolveDestination_leadsNowhere_whenPortalStandsInAnotherEgmdDimension() {
        EgmdDimension other = new EgmdDimensionFaker(faker).generate();

        Optional<ResourceKey<Level>> destination =
                PortalTravel.resolveDestination(other.levelKey(), portalDimension.levelKey());

        assertThat(destination).isEmpty();
    }

    @Test
    void chooseRoute_travelsToPortalDimension_whenTravelerIsAdmittedFromOverworld() {
        PortalTravel.PortalRoute route =
                PortalTravel.chooseRoute(Level.OVERWORLD, portalDimension.levelKey(), restrictions -> true);

        assertThat(route).isEqualTo(new PortalTravel.PortalRoute.Travel(portalDimension.levelKey()));
    }

    @Test
    void chooseRoute_leavesPortalUnlinked_whenPortalStandsInAnotherDimension() {
        PortalTravel.PortalRoute route = PortalTravel.chooseRoute(
                faker.selection().oneOf(Level.NETHER, Level.END), portalDimension.levelKey(), restrictions -> true);

        assertThat(route).isEqualTo(new PortalTravel.PortalRoute.Unlinked());
    }

    @Test
    void chooseRoute_refusesTraveler_whenDestinationRestrictionsFailAdmission() {
        EgmdDimension destination = EgmdDimensionFaker.pickRegistered(
                faker, dimension -> dimension.restrictions().contains(Restriction.NO_HOSTILE_MOBS));

        PortalTravel.PortalRoute route =
                PortalTravel.chooseRoute(Level.OVERWORLD, destination.levelKey(), PortalTravelTest::canAdmitHostileMob);

        assertThat(route).isEqualTo(new PortalTravel.PortalRoute.Refused());
    }

    @Test
    void chooseRoute_travelsToPortalDimension_whenDestinationRestrictionsPassAdmission() {
        EgmdDimension destination = EgmdDimensionFaker.pickRegistered(
                faker, dimension -> !dimension.restrictions().contains(Restriction.NO_HOSTILE_MOBS));

        PortalTravel.PortalRoute route =
                PortalTravel.chooseRoute(Level.OVERWORLD, destination.levelKey(), PortalTravelTest::canAdmitHostileMob);

        assertThat(route).isEqualTo(new PortalTravel.PortalRoute.Travel(destination.levelKey()));
    }

    @Test
    void computeArrivalTarget_snapsTargetToFlatSurface_whenDestinationTerrainIsFlat() {
        PortalFootprint scaled = new PortalFootprintFaker(faker).generate();

        ArrivalTarget target = PortalTravel.computeArrivalTarget(scaled, EgmdDimensions.OVERWORLD_MINING.levelKey());

        assertThat(target)
                .isEqualTo(new ArrivalTarget.OnFlatSurface(
                        new PortalFootprint(scaled.origin().atY(OVERWORLD_MINING_SURFACE_Y), scaled.axis())));
    }

    @Test
    void computeArrivalTarget_keepsTargetOnTerrain_whenDestinationTerrainIsGenerated() {
        PortalFootprint scaled = new PortalFootprintFaker(faker).generate();
        EgmdDimension destination =
                EgmdDimensionFaker.pickRegistered(faker, dimension -> dimension.terrain() instanceof Terrain.Generated);

        ArrivalTarget target = PortalTravel.computeArrivalTarget(scaled, destination.levelKey());

        assertThat(target).isEqualTo(new ArrivalTarget.OnTerrain(scaled));
    }

    @Test
    void computeArrivalTarget_keepsTargetOnTerrain_whenDestinationIsOverworld() {
        PortalFootprint scaled = new PortalFootprintFaker(faker).generate();

        ArrivalTarget target = PortalTravel.computeArrivalTarget(scaled, Level.OVERWORLD);

        assertThat(target).isEqualTo(new ArrivalTarget.OnTerrain(scaled));
    }

    private static boolean canAdmitHostileMob(Set<Restriction> restrictions) {
        return !restrictions.contains(Restriction.NO_HOSTILE_MOBS);
    }
}
