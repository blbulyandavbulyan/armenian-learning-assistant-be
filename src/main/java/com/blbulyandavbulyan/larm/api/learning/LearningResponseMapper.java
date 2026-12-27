package com.blbulyandavbulyan.larm.api.learning;

import com.blbulyandavbulyan.larm.api.common.ExerciseTypeMapper;
import com.blbulyandavbulyan.larm.learning.LearningEnrolmentResource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class LearningResponseMapper {

    private final ExerciseTypeMapper exerciseTypeMapper;

    LearningEnrolmentResponse toLearningEnrolmentResponse(LearningEnrolmentResource enrolment) {
        return LearningEnrolmentResponse.builder()
                .id(enrolment.id())
                .learnableContentId(enrolment.learnableContentId())
                .learnableContentType(enrolment.learnableContentType())
                .exerciseTypes(enrolment.exerciseTypes().stream()
                        .map(exerciseTypeMapper::toApiExerciseType)
                        .toList())
                .enrolledAt(enrolment.enrolledAt())
                .build();
    }
}
