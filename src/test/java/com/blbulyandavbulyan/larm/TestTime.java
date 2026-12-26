package com.blbulyandavbulyan.larm;

import java.time.Instant;

/**
 * The time which the mocked clock returns in the integration tests.
 */
public final class TestTime {

    public static final Instant NOW = Instant.parse("2026-08-15T10:00:00Z");

    private TestTime() {
    }
}
