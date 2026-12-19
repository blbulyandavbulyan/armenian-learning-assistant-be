package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class LearningEnrolmentExcludedException extends ConflictException {
    LearningEnrolmentExcludedException(UUID learningEnrolmentId) {
        super("learning-enrolment-excluded", "Learning enrolment %s is excluded".formatted(learningEnrolmentId));
    }
}
