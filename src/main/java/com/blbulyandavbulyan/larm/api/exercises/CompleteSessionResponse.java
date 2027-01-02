package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Ranges;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(name = "Complete Session Response")
@Builder
public record CompleteSessionResponse(
        @Schema(description = Descriptions.SESSION_ID, examples = Examples.SESSION_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID sessionId,

        @Schema(description = Descriptions.COMPLETED_AT, examples = Examples.COMPLETED_AT, requiredMode = Schema.RequiredMode.REQUIRED)
        Instant completedAt,

        @Schema(
                description = Descriptions.AGGREGATE_SCORE,
                example = Examples.AGGREGATE_SCORE,
                minimum = Ranges.MIN_AGGREGATE_SCORE,
                maximum = Ranges.MAX_AGGREGATE_SCORE,
                requiredMode = Schema.RequiredMode.REQUIRED)
        int aggregateScore,

        @Schema(description = Descriptions.NEXT_REVIEW_DATE, examples = Examples.NEXT_REVIEW_DATE, requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate nextReviewDate) {
}
