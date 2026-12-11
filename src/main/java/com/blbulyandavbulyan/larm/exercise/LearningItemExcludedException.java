package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class LearningItemExcludedException extends ConflictException {
    LearningItemExcludedException(UUID learningItemId) {
        super("learning-item-excluded", "Learning item %s is excluded".formatted(learningItemId));
    }
}
