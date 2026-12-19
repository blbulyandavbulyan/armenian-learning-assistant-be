package com.blbulyandavbulyan.larm.learning;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.DialogueLearningEnrolment;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import com.blbulyandavbulyan.larm.dao.repository.DialogueRepository;
import com.blbulyandavbulyan.larm.dao.repository.LearningEnrolmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Finds and creates enrolments, hiding that each content type has its own subclass and column.
 */
@Component
@RequiredArgsConstructor
class LearningEnrolmentStore {

    private final LearningEnrolmentRepository learningEnrolmentRepository;

    private final DialogueRepository dialogueRepository;

    /**
     * The user's enrolment for this content, including an excluded one.
     */
    Optional<LearningEnrolment> find(UUID userId, UUID learnableContentId, LearnableContentType learnableContentType) {
        return switch (learnableContentType) {
            case DIALOGUE -> learningEnrolmentRepository.findByUserIdAndDialogueId(userId, learnableContentId);
        };
    }

    /**
     * The user's enrolment for this content, unless it is excluded.
     */
    Optional<LearningEnrolment> findActive(UUID userId, UUID learnableContentId, LearnableContentType learnableContentType) {
        return switch (learnableContentType) {
            case DIALOGUE -> learningEnrolmentRepository.findActiveByUserIdAndDialogueId(userId, learnableContentId);
        };
    }

    /**
     * Saves a new enrolment; the content must exist.
     */
    LearningEnrolment create(UUID userId, UUID learnableContentId, LearnableContentType learnableContentType, Instant enrolledAt) {
        LearningEnrolment enrolment = switch (learnableContentType) {
            case DIALOGUE -> new DialogueLearningEnrolment(userId, dialogueRepository.getReferenceById(learnableContentId), enrolledAt);
        };
        return learningEnrolmentRepository.save(enrolment);
    }
}
