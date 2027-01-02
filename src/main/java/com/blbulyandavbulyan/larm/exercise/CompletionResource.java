package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Builder;

@Builder
public record CompletionResource(UUID sessionId, Instant completedAt, int aggregateScore, LocalDate nextReviewDate) {
}
