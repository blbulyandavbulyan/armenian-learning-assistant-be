package com.blbulyandavbulyan.larm.exercise;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Settings of the exercise sessions.
 *
 * @param maxAttemptsPerSubItem how many times the user can answer one sub-item (a line of a dialogue) within one session
 */
@Validated
@ConfigurationProperties(prefix = "app.exercise")
public record ExerciseProperties(@Min(1) int maxAttemptsPerSubItem) {
}
