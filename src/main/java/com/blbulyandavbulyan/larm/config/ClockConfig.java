package com.blbulyandavbulyan.larm.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    /**
     * Set explicitly, so that the day of the user doesn't depend on the computer where the app runs, e.g. containers
     * usually run in UTC.
     */
    private static final ZoneId TIMEZONE = ZoneId.of("Asia/Yerevan");

    @Bean
    public Clock clock() {
        return Clock.system(TIMEZONE);
    }
}
