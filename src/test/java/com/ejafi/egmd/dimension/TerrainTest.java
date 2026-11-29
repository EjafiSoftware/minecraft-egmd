package com.ejafi.egmd.dimension;

import static org.assertj.core.api.Assertions.assertThat;

import com.ejafi.egmd.SeededFaker;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class TerrainTest {
    @RegisterExtension
    final SeededFaker faker = new SeededFaker();

    @Test
    void computeSurfaceY_returnsFirstYAboveTopLayer_whenLayersStackUpFromMinY() {
        Terrain.Flat terrain = new FlatTerrainFaker(faker)
                .withMinY(-64)
                .withLayers(List.of(FlatTerrainFaker.generateLayer(faker, 3), FlatTerrainFaker.generateLayer(faker, 5)))
                .generate();

        int surfaceY = terrain.computeSurfaceY();

        assertThat(surfaceY).isEqualTo(-56);
    }
}
