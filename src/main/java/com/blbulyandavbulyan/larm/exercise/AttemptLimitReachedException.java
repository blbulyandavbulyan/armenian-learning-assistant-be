package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class AttemptLimitReachedException extends ConflictException {
    AttemptLimitReachedException(UUID subItemId, UUID sessionId, int maxAttempts) {
        super("attempt-limit-reached", "All %d attempts for sub-item %s in session %s are used".formatted(maxAttempts, subItemId, sessionId));
    }
}
