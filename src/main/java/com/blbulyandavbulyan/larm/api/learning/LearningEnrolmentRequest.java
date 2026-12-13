package com.blbulyandavbulyan.larm.api.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(name = "Learning Enrolment Request")
public record LearningEnrolmentRequest(
        @Schema(description = Descriptions.LEARNABLE_CONTENT_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        UUID learnableContentId,

        @Schema(description = Descriptions.LEARNABLE_CONTENT_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        LearnableContentType learnableContentType) {
}
