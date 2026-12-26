package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record SessionResource(UUID sessionId, UUID learningCardId, UUID learningEnrolmentId, UUID learnableContentId,
                              LearnableContentType learnableContentType, ExerciseType exerciseType, UUID speakerId,
                              List<UUID> subItemIds, int maxAttempts, Instant startedAt, @Nullable Instant completedAt) {
}
