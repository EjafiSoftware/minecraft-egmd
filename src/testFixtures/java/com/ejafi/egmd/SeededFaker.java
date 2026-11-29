package com.ejafi.egmd;

import java.util.Locale;
import java.util.Random;
import net.datafaker.Faker;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

public final class SeededFaker extends Faker implements TestExecutionExceptionHandler {
    private static final String SEED_PROPERTY = "faker.seed";

    private final long seed;

    public SeededFaker() {
        this(Long.getLong(SEED_PROPERTY, new Random().nextLong()));
    }

    private SeededFaker(long seed) {
        super(Locale.US, new Random(seed));
        this.seed = seed;
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        throwable.addSuppressed(new IllegalStateException("Replay with -D" + SEED_PROPERTY + "=" + seed));
        throw throwable;
    }
}
