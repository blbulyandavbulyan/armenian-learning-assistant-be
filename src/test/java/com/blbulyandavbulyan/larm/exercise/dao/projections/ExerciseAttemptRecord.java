package com.blbulyandavbulyan.larm.exercise.dao.projections;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.AnswerType;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseAttempt;
import lombok.Builder;

@Builder(setterPrefix = "with")
public record ExerciseAttemptRecord(
        UUID id,
        UUID contentSubItemId,
        AnswerType answerType,
        String answerText,
        boolean usedHint,
        int rawQuality,
        int quality,
        boolean correct,
        Instant evaluatedAt) {

    public ExerciseAttemptRecord(ExerciseAttempt attempt) {
        this(attempt.getId(), attempt.getContentSubItemId(), attempt.getAnswerType(), attempt.getAnswerText(), attempt.getUsedHint(),
                attempt.getRawQuality(), attempt.getQuality(), attempt.getCorrect(), attempt.getEvaluatedAt());
    }
}
