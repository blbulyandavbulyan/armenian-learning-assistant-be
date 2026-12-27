package com.blbulyandavbulyan.larm.api.learning;

import com.blbulyandavbulyan.larm.learning.LearningEnrolmentResource;
import org.springframework.stereotype.Component;

@Component
class LearningResponseMapper {

    LearningEnrolmentResponse toLearningEnrolmentResponse(LearningEnrolmentResource enrolment) {
        return LearningEnrolmentResponse.builder()
                .id(enrolment.id())
                .learnableContentId(enrolment.learnableContentId())
                .learnableContentType(enrolment.learnableContentType())
                .exerciseTypes(enrolment.exerciseTypes())
                .enrolledAt(enrolment.enrolledAt())
                .build();
    }
}
