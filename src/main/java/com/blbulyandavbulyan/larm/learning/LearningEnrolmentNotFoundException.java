package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;

public class LearningEnrolmentNotFoundException extends EntityNotFoundException {
    public LearningEnrolmentNotFoundException(UUID learningEnrolmentId) {
        super("learning-enrolment-not-found", "Learning enrolment %s not found".formatted(learningEnrolmentId));
    }
}
