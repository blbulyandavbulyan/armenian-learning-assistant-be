package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record DueCardResource(UUID learningCardId, UUID learningEnrolmentId, UUID learnableContentId, LearnableContentType learnableContentType,
                              ExerciseType exerciseType, @Nullable UUID variantId, Instant nextReviewAt, int intervalDays,
                              int repetitionCount) {

    static DueCardResource from(LearningCard card) {
        LearningEnrolment enrolment = card.getLearningEnrolment();
        return builder()
                .learningCardId(card.getId())
                .learningEnrolmentId(enrolment.getId())
                .learnableContentId(enrolment.getLearnableContentId())
                .learnableContentType(enrolment.getLearnableContentType())
                .exerciseType(card.getExerciseType())
                .variantId(card.getVariantId())
                .nextReviewAt(card.getNextReviewAt())
                .intervalDays(card.getIntervalDays())
                .repetitionCount(card.getRepetitionCount())
                .build();
    }
}
