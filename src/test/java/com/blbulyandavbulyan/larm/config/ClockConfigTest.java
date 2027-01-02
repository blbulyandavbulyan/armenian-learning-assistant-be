package com.blbulyandavbulyan.larm.config;

import java.time.Clock;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests replace the clock with a mock, so the real one can only be checked here.
 */
class ClockConfigTest {

    @Test
    void clock_usesYerevanTimezone() {
        assertThat(new ClockConfig().clock()).isEqualTo(Clock.system(ZoneId.of("Asia/Yerevan")));
    }
}
