package com.blbulyandavbulyan.larm.api.exercises;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.common.ApiExerciseType;
import com.blbulyandavbulyan.larm.api.common.PageResponse;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Schema(name = "Queue Response")
public record QueueResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        List<QueueItemResponse> items,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        PageResponse page) {

    @Schema(name = "Queue Item Response")
    @Builder
    public record QueueItemResponse(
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

            @Schema(description = Descriptions.NEXT_REVIEW_DATE, examples = Examples.NEXT_REVIEW_DATE, requiredMode = Schema.RequiredMode.REQUIRED)
            LocalDate nextReviewDate) {
    }
}
