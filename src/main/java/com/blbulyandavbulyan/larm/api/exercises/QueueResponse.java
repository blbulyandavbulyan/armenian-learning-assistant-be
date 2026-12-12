package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.common.PageResponse;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.dao.entities.ContentItemType;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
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
            @Schema(description = Descriptions.LEARNING_CARD_ID, requiredMode = Schema.RequiredMode.REQUIRED)
            UUID learningCardId,

            @Schema(description = Descriptions.LEARNING_ITEM_ID, requiredMode = Schema.RequiredMode.REQUIRED)
            UUID learningItemId,

            @Schema(description = Descriptions.CONTENT_ITEM_ID, requiredMode = Schema.RequiredMode.REQUIRED)
            UUID contentItemId,

            @Schema(description = Descriptions.CONTENT_ITEM_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
            ContentItemType contentItemType,

            @Schema(description = Descriptions.EXERCISE_TYPE, requiredMode = Schema.RequiredMode.REQUIRED)
            ExerciseType exerciseType,

            @Schema(description = Descriptions.VARIANT_ID)
            @Nullable
            UUID variantId,

            @Schema(description = Descriptions.NEXT_REVIEW_AT, requiredMode = Schema.RequiredMode.REQUIRED)
            Instant nextReviewAt,

            @Schema(description = Descriptions.INTERVAL_DAYS, requiredMode = Schema.RequiredMode.REQUIRED)
            int intervalDays,

            @Schema(description = Descriptions.REPETITION_COUNT, requiredMode = Schema.RequiredMode.REQUIRED)
            int repetitionCount) {
    }
}
