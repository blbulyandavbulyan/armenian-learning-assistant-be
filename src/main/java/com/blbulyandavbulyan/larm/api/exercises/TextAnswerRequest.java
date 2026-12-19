package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.dialogue.DraftGeneratedDialogue.DraftPhrase;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "Text Answer Request")
public record TextAnswerRequest(
        @Schema(description = Descriptions.ANSWER_TEXT, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(min = DraftPhrase.MIN_PHRASE_LENGTH, max = DraftPhrase.MAX_PHRASE_LENGTH)
        String text) implements AnswerRequest {
}
