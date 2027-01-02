package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.common.ApiExerciseType;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Ranges;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Schema(name = "Session Response")
@Builder
public record SessionResponse(
        @Schema(description = Descriptions.SESSION_ID, examples = Examples.SESSION_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID sessionId,

        @Schema(description = Descriptions.LEARNING_CARD_ID, examples = Examples.LEARNING_CARD_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID learningCardId,

        @Schema(
                description = Descriptions.LEARNING_ENROLMENT_ID,
                examples = Examples.LEARNING_ENROLMENT_ID,
                requiredMode = Schema.RequiredMode.REQUIRED)
        UUID learningEnrolmentId,

        @Schema(description = Descriptions.LEARNABLE_CONTENT_ID, examples = Examples.DIALOGUE_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        UUID learnableContentId,

        @Schema(description = Descriptions.LEARNABLE_CONTENT_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
        LearnableContentType learnableContentType,

        @Schema(description = Descriptions.EXERCISE_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
        ApiExerciseType exerciseType,

        @Schema(description = Descriptions.PRACTISED_SPEAKER_ID, examples = Examples.SPEAKER_ID)
        @Nullable
        UUID speakerId,

        @Schema(description = Descriptions.SUB_ITEMS, requiredMode = Schema.RequiredMode.REQUIRED)
        List<SubItemResponse> subItems,

        @Schema(
                description = Descriptions.MAX_ATTEMPTS,
                example = Examples.MAX_ATTEMPTS,
                minimum = Ranges.MINIMUM_VALUE_FOR_MAX_ATTEMPTS,
                requiredMode = Schema.RequiredMode.REQUIRED)
        int maxAttempts,

        @Schema(description = Descriptions.STARTED_AT, examples = Examples.STARTED_AT, requiredMode = Schema.RequiredMode.REQUIRED)
        Instant startedAt) {

    @Schema(name = "Session Sub Item Response")
    @Builder
    public record SubItemResponse(
            @Schema(description = Descriptions.SUB_ITEM_ID, examples = Examples.DIALOGUE_PHRASE_ID, requiredMode = Schema.RequiredMode.REQUIRED)
            UUID contentSubItemId,

            @Schema(description = Descriptions.ANSWERED_CORRECTLY, requiredMode = Schema.RequiredMode.REQUIRED)
            boolean answeredCorrectly,

            @Schema(
                    description = Descriptions.ATTEMPTS_LEFT,
                    example = Examples.ATTEMPTS_LEFT,
                    minimum = Ranges.MIN_ATTEMPTS_LEFT,
                    requiredMode = Schema.RequiredMode.REQUIRED)
            int attemptsLeft) {
    }
}
