package com.blbulyandavbulyan.larm.api.learning;

import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.common.ApiExerciseType;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(name = "Create Learning Enrolment Request")
public record CreateLearningEnrolmentRequest(
        @Schema(description = Descriptions.LEARNABLE_CONTENT_ID, examples = Examples.DIALOGUE_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        UUID learnableContentId,

        @Schema(description = Descriptions.LEARNABLE_CONTENT_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        LearnableContentType learnableContentType,

        @Schema(description = Descriptions.CHOSEN_EXERCISE_TYPES, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty
        Set<ApiExerciseType> exerciseTypes) {
}
