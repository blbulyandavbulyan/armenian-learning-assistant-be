package com.blbulyandavbulyan.larm.learning.dao.projections;

import java.time.Instant;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import lombok.Builder;

@Builder(setterPrefix = "with")
public record LearningEnrolmentRecord(
        UUID id,
        UUID userId,
        LearnableContentType learnableContentType,
        UUID learnableContentId,
        Instant enrolledAt,
        Instant excludedAt,
        Set<LearningCardRecord> cards) {

    public LearningEnrolmentRecord(LearningEnrolment enrolment, Collection<LearningCard> cards) {
        this(enrolment.getId(), enrolment.getUserId(), enrolment.getLearnableContentType(), enrolment.getLearnableContentId(),
                enrolment.getEnrolledAt(), enrolment.getExcludedAt(),
                cards.stream().map(LearningCardRecord::new).collect(Collectors.toSet()));
    }
}
