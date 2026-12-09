package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ContentItemType;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningItem;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record DueCardResource(UUID learningCardId, UUID learningItemId, UUID contentItemId, ContentItemType contentItemType,
                              ExerciseType exerciseType, @Nullable UUID variantId, Instant nextReviewAt, int intervalDays,
                              int repetitionCount) {

    static DueCardResource from(LearningCard card) {
        LearningItem item = card.getLearningItem();
        return builder()
                .learningCardId(card.getId())
                .learningItemId(item.getId())
                .contentItemId(item.getContentItemId())
                .contentItemType(item.getContentItemType())
                .exerciseType(card.getExerciseType())
                .variantId(card.getVariantId())
                .nextReviewAt(card.getNextReviewAt())
                .intervalDays(card.getIntervalDays())
                .repetitionCount(card.getRepetitionCount())
                .build();
    }
}
