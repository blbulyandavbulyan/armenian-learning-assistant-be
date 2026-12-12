package com.blbulyandavbulyan.larm.dialogue;

import java.util.List;

import com.blbulyandavbulyan.larm.validation.ValidDialogueSpeakers;
import com.blbulyandavbulyan.larm.validation.ValidIsoLanguageCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@SuppressWarnings("java:S1452") // out of my face sonar, without wildcard
@ValidDialogueSpeakers
public interface DraftGeneratedDialogue {
    @NotNull
    @Valid
    DraftDialogueTitle info();

    @NotEmpty
    List<@NotNull @Valid ? extends DraftSpeaker> speakers();

    @NotEmpty
    List<@NotNull @Valid ? extends DraftDialoguePhrase> dialoguePhrases();

    interface DraftDialogueTitle {
        @NotBlank
        String title();

        @NotBlank
        String transcription();

        @NotEmpty
        List<@NotNull @Valid ? extends DraftTranslation> translations();
    }

    interface DraftSpeaker {
        @NotBlank
        String id();

        @NotBlank
        String title();

        @NotBlank
        String transcription();

        @NotEmpty
        List<@NotNull @Valid ? extends  DraftTranslation> translations();
    }

    interface DraftTranslation {
        @NotBlank
        String translationText();

        @NotBlank
        @ValidIsoLanguageCode
        String isoLanguageCode();
    }

    interface DraftPhrase {
        int MIN_PHRASE_LENGTH = 1;
        int MAX_PHRASE_LENGTH = 1000;

        @NotBlank
        @Size(min = MIN_PHRASE_LENGTH, max = MAX_PHRASE_LENGTH)
        String phrase();

        @NotBlank
        @ValidIsoLanguageCode(supportedLanguages = "hy")
        String isoLanguageCode();

        @NotBlank
        String transcription();

        @NotEmpty
        List<@NotNull @Valid ? extends DraftTranslation> translations();
    }

    interface DraftDialoguePhrase {
        @NotBlank
        String speakerId();

        @NotNull
        @Valid
        DraftPhrase phrase();
    }
}
