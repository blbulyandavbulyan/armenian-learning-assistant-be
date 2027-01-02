package com.blbulyandavbulyan.larm.learning;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import lombok.Builder;

@Builder
public record LearningEnrolmentResource(
        UUID id,
        UUID learnableContentId,
        LearnableContentType learnableContentType,
        List<ExerciseType> exerciseTypes,
        Instant enrolledAt) {

    static LearningEnrolmentResource from(LearningEnrolment enrolment, List<ExerciseType> exerciseTypes) {
        return builder()
                .id(enrolment.getId())
                .learnableContentId(enrolment.getLearnableContentId())
                .learnableContentType(enrolment.getLearnableContentType())
                .exerciseTypes(exerciseTypes)
                .enrolledAt(enrolment.getEnrolledAt())
                .build();
    }
}
