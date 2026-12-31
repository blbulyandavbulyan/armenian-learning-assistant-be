package com.blbulyandavbulyan.larm.learning.dao.projections;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import lombok.Builder;

@Builder(setterPrefix = "with")
public record LearningCardRecord(
        UUID id,
        ExerciseType exerciseType,
        UUID speakerId,
        LocalDate nextReviewDate,
        int intervalDays,
        double easeFactor,
        int repetitionCount,
        Instant createdAt,
        Instant updatedAt) {

    public LearningCardRecord(LearningCard card) {
        this(card.getId(), card.getExerciseType(), card.getSpeakerId(), card.getNextReviewDate(), card.getIntervalDays(),
                card.getEaseFactor(), card.getRepetitionCount(), card.getCreatedAt(), card.getUpdatedAt());
    }
}
