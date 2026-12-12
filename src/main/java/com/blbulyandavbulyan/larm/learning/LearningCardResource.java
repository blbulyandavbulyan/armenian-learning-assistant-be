package com.blbulyandavbulyan.larm.learning;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record LearningCardResource(UUID id, UUID learningItemId, ExerciseType exerciseType, @Nullable UUID variantId,
                                   Instant nextReviewAt, int intervalDays, int repetitionCount, double easeFactor) {

    static LearningCardResource from(LearningCard card) {
        return builder()
                .id(card.getId())
                .learningItemId(card.getLearningItem().getId())
                .exerciseType(card.getExerciseType())
                .variantId(card.getVariantId())
                .nextReviewAt(card.getNextReviewAt())
                .intervalDays(card.getIntervalDays())
                .repetitionCount(card.getRepetitionCount())
                .easeFactor(card.getEaseFactor())
                .build();
    }
}
