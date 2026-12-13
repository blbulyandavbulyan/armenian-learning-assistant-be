package com.blbulyandavbulyan.larm.learning;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import lombok.Builder;

@Builder
public record LearningEnrolmentResource(UUID id, UUID learnableContentId, LearnableContentType learnableContentType, Instant enrolledAt) {

    static LearningEnrolmentResource from(LearningEnrolment enrolment) {
        return builder()
                .id(enrolment.getId())
                .learnableContentId(enrolment.getLearnableContentId())
                .learnableContentType(enrolment.getLearnableContentType())
                .enrolledAt(enrolment.getEnrolledAt())
                .build();
    }
}
