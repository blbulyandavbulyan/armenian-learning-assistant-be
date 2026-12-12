package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ContentItemType;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningItem;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record HistoryItemResource(UUID sessionId, UUID learningCardId, UUID learningItemId, UUID contentItemId,
                                  ContentItemType contentItemType, ExerciseType exerciseType, @Nullable UUID variantId,
                                  Instant startedAt, Instant completedAt, int aggregateScore) {

    static HistoryItemResource from(ExerciseSession session) {
        LearningCard card = session.getLearningCard();
        LearningItem item = card.getLearningItem();
        return builder()
                .sessionId(session.getId())
                .learningCardId(card.getId())
                .learningItemId(item.getId())
                .contentItemId(item.getContentItemId())
                .contentItemType(item.getContentItemType())
                .exerciseType(card.getExerciseType())
                .variantId(card.getVariantId())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .aggregateScore(session.getAggregateScore())
                .build();
    }
}
