package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;

public class LearningItemNotFoundException extends EntityNotFoundException {
    public LearningItemNotFoundException(UUID learningItemId) {
        super("learning-item-not-found", "Learning item %s not found".formatted(learningItemId));
    }
}
