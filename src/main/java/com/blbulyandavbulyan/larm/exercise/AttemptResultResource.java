package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import lombok.Builder;

/**
 * Immediate feedback for one attempt; {@code attemptNumber} counts the attempts for this sub-item in the session, starting from 1.
 */
@Builder
public record AttemptResultResource(
        UUID attemptId,
        UUID contentSubItemId,
        boolean usedHint,
        int quality,
        boolean correct,
        int attemptNumber,
        int maxAttempts) {
}
