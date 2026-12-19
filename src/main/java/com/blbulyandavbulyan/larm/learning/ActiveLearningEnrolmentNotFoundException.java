package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;

/**
 * Thrown when learnable content is not enrolled, or its learning enrolment is excluded.
 */
public class ActiveLearningEnrolmentNotFoundException extends EntityNotFoundException {
    public ActiveLearningEnrolmentNotFoundException(UUID learnableContentId, LearnableContentType learnableContentType) {
        super("active-learning-enrolment-not-found",
                "No active learning enrolment for learnable content %s of type %s".formatted(learnableContentId, learnableContentType));
    }
}
