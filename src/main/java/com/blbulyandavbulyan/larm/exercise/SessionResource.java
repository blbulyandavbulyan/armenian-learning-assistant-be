package com.blbulyandavbulyan.larm.exercise;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import lombok.Builder;

@Builder
public record SessionResource(UUID sessionId, UUID learningCardId, UUID learningEnrolmentId, UUID learnableContentId,
                              LearnableContentType learnableContentType, ExerciseType exerciseType, UUID speakerId,
                              List<SubItemProgressResource> subItems, int maxAttempts, Instant startedAt) {
}
