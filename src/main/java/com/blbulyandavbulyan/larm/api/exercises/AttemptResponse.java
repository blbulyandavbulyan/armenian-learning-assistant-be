package com.blbulyandavbulyan.larm.api.exercises;

import java.util.UUID;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Ranges;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(name = "Attempt Response")
@Builder
public record AttemptResponse(
        @Schema(description = Descriptions.ATTEMPT_ID, examples = Examples.ATTEMPT_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID attemptId,

        @Schema(description = Descriptions.SUB_ITEM_ID, examples = Examples.DIALOGUE_PHRASE_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID contentSubItemId,

        @Schema(description = Descriptions.USED_HINT, requiredMode = Schema.RequiredMode.REQUIRED)
        boolean usedHint,

        @Schema(
                description = Descriptions.QUALITY,
                example = Examples.QUALITY,
                minimum = Ranges.MIN_QUALITY,
                maximum = Ranges.MAX_QUALITY,
                requiredMode = Schema.RequiredMode.REQUIRED)
        int quality,

        @Schema(description = Descriptions.CORRECT, requiredMode = Schema.RequiredMode.REQUIRED)
        boolean correct,

        @Schema(
                description = Descriptions.ATTEMPT_NUMBER,
                example = Examples.ATTEMPT_NUMBER,
                minimum = Ranges.MIN_ATTEMPT_NUMBER,
                requiredMode = Schema.RequiredMode.REQUIRED)
        int attemptNumber,

        @Schema(
                description = Descriptions.MAX_ATTEMPTS,
                example = Examples.MAX_ATTEMPTS,
                minimum = Ranges.MINIMUM_VALUE_FOR_MAX_ATTEMPTS,
                requiredMode = Schema.RequiredMode.REQUIRED)
        int maxAttempts) {
}
