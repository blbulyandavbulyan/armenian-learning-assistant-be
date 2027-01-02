package com.blbulyandavbulyan.larm.exercise.dao.projections;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningCardRecord;
import lombok.Builder;

@Builder(setterPrefix = "with")
public record ExerciseSessionRecord(
        UUID id,
        UUID userId,
        LearningCardRecord learningCard,
        Integer aggregateScore,
        Instant startedAt,
        Instant completedAt,
        Set<ExerciseAttemptRecord> attempts) {

    public ExerciseSessionRecord(ExerciseSession session) {
        this(session.getId(), session.getUserId(), new LearningCardRecord(session.getLearningCard()), session.getAggregateScore(),
                session.getStartedAt(), session.getCompletedAt(),
                session.getAttempts().stream().map(ExerciseAttemptRecord::new).collect(Collectors.toSet()));
    }
}
