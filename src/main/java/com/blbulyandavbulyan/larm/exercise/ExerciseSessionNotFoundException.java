package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;

public class ExerciseSessionNotFoundException extends EntityNotFoundException {
    ExerciseSessionNotFoundException(UUID sessionId) {
        super("exercise-session-not-found", "Exercise session %s not found".formatted(sessionId));
    }
}
