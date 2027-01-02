package com.blbulyandavbulyan.larm.api.learning;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.common.ApiExerciseType;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(name = "Learning Enrolment Response")
@Builder
public record LearningEnrolmentResponse(
        @Schema(
                description = Descriptions.LEARNING_ENROLMENT_ID,
                examples = Examples.LEARNING_ENROLMENT_ID,
                requiredMode = Schema.RequiredMode.REQUIRED)
        UUID id,

        @Schema(description = Descriptions.LEARNABLE_CONTENT_ID, examples = Examples.DIALOGUE_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID learnableContentId,

        @Schema(description = Descriptions.LEARNABLE_CONTENT_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
        LearnableContentType learnableContentType,

        @Schema(description = Descriptions.ENROLLED_EXERCISE_TYPES, requiredMode = Schema.RequiredMode.REQUIRED)
        List<ApiExerciseType> exerciseTypes,

        @Schema(description = Descriptions.ENROLLED_AT, examples = Examples.ENROLLED_AT, requiredMode = Schema.RequiredMode.REQUIRED)
        Instant enrolledAt) {
}
