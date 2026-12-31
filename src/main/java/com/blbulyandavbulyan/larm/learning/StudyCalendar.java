package com.blbulyandavbulyan.larm.learning;

import java.time.Clock;
import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * The only place which decides what day it is for the user. Reviews are planned for a day, not for a moment, so everything
 * which plans or looks for them must take the date from here.
 *
 * <p>It uses the timezone of the clock, {@code Asia/Yerevan}. To support users in other timezones, take the timezone of the user here.
 */
@Component
@RequiredArgsConstructor
public class StudyCalendar {

    private final Clock clock;

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
