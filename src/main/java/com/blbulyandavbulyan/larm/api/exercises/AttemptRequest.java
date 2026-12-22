package com.blbulyandavbulyan.larm.api.exercises;

import java.util.UUID;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Examples;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Schema(name = "Attempt Request")
public record AttemptRequest(
        @Schema(description = Descriptions.SUB_ITEM_ID, examples = Examples.DIALOGUE_PHRASE_ID, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        UUID contentSubItemId,

        @Schema(description = Descriptions.USED_HINT, requiredMode = Schema.RequiredMode.REQUIRED)
        boolean usedHint,

        @Schema(description = Descriptions.ANSWER, oneOf = TextAnswerRequest.class, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Valid
        AnswerRequest answer) {
}
