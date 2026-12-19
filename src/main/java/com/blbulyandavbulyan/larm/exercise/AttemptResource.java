package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.AnswerType;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseAttempt;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record AttemptResource(UUID attemptId, AnswerType answerType, @Nullable String answerText, boolean usedHint,
                              int quality, boolean correct, Instant evaluatedAt) {

    static AttemptResource from(ExerciseAttempt attempt) {
        return builder()
                .attemptId(attempt.getId())
                .answerType(attempt.getAnswerType())
                .answerText(attempt.getAnswerText())
                .usedHint(attempt.getUsedHint())
                .quality(attempt.getQuality())
                .correct(attempt.getCorrect())
                .evaluatedAt(attempt.getEvaluatedAt())
                .build();
    }
}
