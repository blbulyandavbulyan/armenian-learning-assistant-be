package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record HistoryItemResource(UUID sessionId, UUID learningCardId, UUID learningEnrolmentId, UUID learnableContentId,
                                  LearnableContentType learnableContentType, ExerciseType exerciseType, @Nullable UUID variantId,
                                  Instant startedAt, Instant completedAt, int aggregateScore) {

    static HistoryItemResource from(ExerciseSession session) {
        LearningCard card = session.getLearningCard();
        LearningEnrolment enrolment = card.getLearningEnrolment();
        return builder()
                .sessionId(session.getId())
                .learningCardId(card.getId())
                .learningEnrolmentId(enrolment.getId())
                .learnableContentId(enrolment.getLearnableContentId())
                .learnableContentType(enrolment.getLearnableContentType())
                .exerciseType(card.getExerciseType())
                .variantId(card.getVariantId())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .aggregateScore(session.getAggregateScore())
                .build();
    }
}
