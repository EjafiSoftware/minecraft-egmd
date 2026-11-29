package com.ejafi.egmd;

import com.mojang.logging.LogUtils;
import java.util.Locale;
import java.util.Random;
import net.datafaker.Faker;
import net.minecraft.gametest.framework.GameTestHelper;
import org.slf4j.Logger;

public final class GameTestFakers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String SEED_PROPERTY = "faker.seed";

    private GameTestFakers() {}

    public static Faker create(GameTestHelper helper) {
        long seed = Long.getLong(SEED_PROPERTY, new Random().nextLong());
        LOGGER.info("GameTest {} draws test data from -D{}={}", helper.testInfo.getTestName(), SEED_PROPERTY, seed);
        return new Faker(Locale.US, new Random(seed));
    }
}
