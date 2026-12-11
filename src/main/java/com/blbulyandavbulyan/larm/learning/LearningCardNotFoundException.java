package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;

public class LearningCardNotFoundException extends EntityNotFoundException {
    public LearningCardNotFoundException(UUID learningCardId) {
        super("learning-card-not-found", "Learning card %s not found".formatted(learningCardId));
    }
}
