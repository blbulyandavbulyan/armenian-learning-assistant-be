package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class ExerciseSessionCompletedException extends ConflictException {
    ExerciseSessionCompletedException(UUID sessionId) {
        super("exercise-session-completed", "Session %s is already completed".formatted(sessionId));
    }
}
