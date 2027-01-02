package com.blbulyandavbulyan.larm;

import java.time.Instant;
import java.time.LocalDate;

/**
 * The time which the mocked clock returns in the integration tests.
 */
public final class TestTime {

    public static final Instant NOW = Instant.parse("2026-08-15T10:00:00Z");

    /**
     * The day of {@link #NOW} in UTC, the timezone of the mocked clock.
     */
    public static final LocalDate TODAY = LocalDate.parse("2026-08-15");

    private TestTime() {
    }
}
