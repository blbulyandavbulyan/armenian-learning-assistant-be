package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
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

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        CardUpdateResponse cardUpdate) {

    @Schema(name = "Card Update Response")
    @Builder
    public record CardUpdateResponse(
            @Schema(
                    description = Descriptions.PREVIOUS_INTERVAL_DAYS,
                    example = Examples.PREVIOUS_INTERVAL_DAYS,
                    minimum = Ranges.MIN_INTERVAL_DAYS,
                    maximum = Ranges.MAX_INTERVAL_DAYS,
                    requiredMode = Schema.RequiredMode.REQUIRED)
            int previousIntervalDays,

            @Schema(
                    description = Descriptions.NEXT_INTERVAL_DAYS,
                    example = Examples.INTERVAL_DAYS,
                    minimum = Ranges.MIN_NEXT_INTERVAL_DAYS,
                    maximum = Ranges.MAX_INTERVAL_DAYS,
                    requiredMode = Schema.RequiredMode.REQUIRED)
            int nextIntervalDays,

            @Schema(description = Descriptions.NEXT_REVIEW_AT, examples = Examples.NEXT_REVIEW_AT, requiredMode = Schema.RequiredMode.REQUIRED)
            Instant nextReviewAt,

            @Schema(
                    description = Descriptions.EASE_FACTOR,
                    example = Examples.EASE_FACTOR,
                    minimum = Ranges.MIN_EASE_FACTOR,
                    requiredMode = Schema.RequiredMode.REQUIRED)
            double easeFactor) {
    }
}
