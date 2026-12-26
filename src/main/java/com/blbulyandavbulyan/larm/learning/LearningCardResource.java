package com.blbulyandavbulyan.larm.learning;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import lombok.Builder;

@Builder
public record LearningCardResource(
        UUID id,
        UUID learningEnrolmentId,
        ExerciseType exerciseType,
        UUID speakerId,
        Instant nextReviewAt) {

    static LearningCardResource from(LearningCard card) {
        return builder()
                .id(card.getId())
                .learningEnrolmentId(card.getLearningEnrolment().getId())
                .exerciseType(card.getExerciseType())
                .speakerId(card.getSpeakerId())
                .nextReviewAt(card.getNextReviewAt())
                .build();
    }
}
