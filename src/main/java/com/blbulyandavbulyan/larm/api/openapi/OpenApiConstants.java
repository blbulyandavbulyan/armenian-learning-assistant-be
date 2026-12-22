package com.blbulyandavbulyan.larm.api.openapi;

/**
 * Holds constants used across OpenAPI annotations to ensure consistency
 * in schema names, descriptions, examples, and property names.
 */
public interface OpenApiConstants {

    /**
     * Holds descriptions for OpenAPI, which are used in {@link io.swagger.v3.oas.annotations.media.Schema}
     * and {@link io.swagger.v3.oas.annotations.Parameter}.
     */
    @SuppressWarnings("java:S1214")
    interface Descriptions {

        String CHAT_REQUEST_MESSAGE = "Request message, to tell the AI what to do";
        String CHAT_ID = "Id of the conversation (chat), to preserve the memory in context";
        String ISO_LANGUAGE_CODE = "ISO 639-1 language code";
        String GENERATED_PHRASE = "Generated phrase";
        String GENERATED_TRANSCRIPTION = "Generated transcription (in English letters)";
        String GENERATED_TRANSLATION_TEXT = "Generated translation text";
        String CHAT_RESPONSE_MESSAGE = "Response message (description of the results) from AI model";
        String APPROVED_TRANSLATION_TEXT = "Approved translation text";
        String APPROVED_TRANSCRIPTION = "Approved transcription";
        String APPROVED_PHRASE = "Approved phrase";
        String PHRASE_ID = "Id of the phrase";
        String CONTENT_TYPE = "Content type";
        String ASSET_URL = "Asset URL";
        String TRANSLATION_ID = "Translation ID";
        String VALIDATION_ERRORS = "Map of field names to all their validation error messages; present only if the request failed validation";
        String SPEAKER_TITLE = "Speaker title";
        String DIALOGUE_TITLE = "Dialogue title";
        String SPEAKER_ID = "Identifier linking a phrase to a specific speaker";
        String DIALOGUE_TITLE_INFO = "Dialogue title information";
        String DIALOGUE_ID = "The UUID of the saved dialogue";
        String SPEAKERS_LIST = "List of speakers in the dialogue";
        String DIALOGUE_PHRASES = "List of phrases spoken in the dialogue in chronological order";
        String DIALOGUE_PHRASE_ID = "Id of this line of the dialogue (dialogue phrase), used as sub-item id in exercises";
        String LEARNABLE_CONTENT_ID = "Id of the learnable content, e.g. the dialogue id";
        String LEARNABLE_CONTENT_TYPE = "Type of the learnable content";
        String LEARNING_ENROLMENT_ID = "Id of the user's enrolment of learnable content";
        String LEARNING_CARD_ID = "Id of the spaced repetition card (one per exercise type and speaker)";
        String ENROLLED_AT = "When the user first enrolled the learnable content";
        String EXERCISE_TYPE = "Type of exercise, defines how answers are given and evaluated";
        String CHOSEN_EXERCISE_TYPES =
                """
                Complete list of exercise types the user wants to practise; must be supported by the learnable content type. \
                When enrolling again, types left out are no longer practised, but their progress is saved \
                in case the user chooses them again.\
                """;
        String ENROLLED_EXERCISE_TYPES = "Exercise types the user practises for this learnable content";
        String PRACTISED_SPEAKER_ID = "Id of the speaker the user plays, present only for content with speakers (dialogues)";
        String NEXT_REVIEW_AT = "When the card is due for its next review";
        String INTERVAL_DAYS = "Current review interval in days";
        String REPETITION_COUNT = "Number of successful reviews in a row; 0 for a card never reviewed successfully or whose last review failed";
        String EASE_FACTOR = "SM-2 ease factor (minimum 1.3); higher means intervals grow faster";
        String SESSION_ID = "Id of the exercise session";
        String SUB_ITEM_ID = "Id of the sub-item being answered; for dialogues the dialogue phrase id";
        String SUB_ITEM_IDS = "Sub-items the user has to answer in this session, in order";
        String PENDING_SUB_ITEM_IDS = "Sub-items of the session without any attempt yet";
        String STARTED_AT = "When the session was started";
        String COMPLETED_AT = "When the session was completed; null while in progress";
        String USED_HINT = "Whether the user looked at a hint; lowers the quality by one";
        String ANSWER = "The answer; the type field selects the kind of answer";
        String ANSWER_TYPE = "Kind of answer";
        String ANSWER_TEXT = "The typed text";
        String ATTEMPT_ID = "Id of the attempt";
        String QUALITY = "SM-2 quality 0-5 after the hint penalty";
        String CORRECT = "Whether the answer matched the expected answer exactly (independent of hints)";
        String ATTEMPT_NUMBER = "Number of this attempt for the sub-item within the session, starting from 1";
        String MAX_ATTEMPTS = "How many attempts are allowed per sub-item within the session";
        String EVALUATED_AT = "When the attempt was evaluated";
        String AGGREGATE_SCORE = "Session score 0-100";
        String PREVIOUS_INTERVAL_DAYS = "Review interval in days before this session";
        String NEXT_INTERVAL_DAYS = "Review interval in days after this session";
        String PAGE = "One-based page number, the first page is 1";
        String PAGE_SIZE = "Page size";
        String TOTAL_ELEMENTS = "Total number of matching elements";
    }

    /**
     * Holds examples which are used in {@link io.swagger.v3.oas.annotations.media.Schema} and in {@link OpenApiConfiguration}.
     */
    @SuppressWarnings("java:S1214")
    interface Examples {

        String CHAT_REQUEST_MESSAGE = "Hello, could you please generate phrases for going into groceries store?";
        String CHAT_ID = "5d9e3e04-c848-44a0-8d25-103aaecf1856";
        String PHRASE = "Որտե՞ղ է հացի բաժինը:";
        String TRANSCRIPTION = "Vortegh e hatsi bazhiny?";
        String TRANSLATION_ISO_LANGUAGE_CODE = "ru";
        String TRANSLATION_TEXT = "Где находится отдел хлеба?";
        String CHAT_RESPONSE_MESSAGE = "Here are the phrases for grocery store";
        String PHRASE_ID = "54c6f12c-4201-48fc-80e4-299bae5b75db";
        String CONTENT_TYPE = "audio/wav";
        String ASSET_URL = "http://localhost:8080/assets/c9b251f7-0824-4675-854d-354c063f8045";
        String TRANSLATION_ID = "1ae940f2-1798-4b64-8f04-2f845df8dfe5";
        String PHRASE_ISO_LANGUAGE_CODE = "hy";
        String SPEAKER_TITLE = "Գնորդ";
        String SPEAKER_TRANSCRIPTION = "Gnord";
        String SPEAKER_TRANSLATION_TEXT = "Покупатель";
        String DIALOGUE_TITLE = "Խանութում";
        String DIALOGUE_TRANSCRIPTION = "Khanutum";
        String SPEAKER_ID = "519f4266-17c2-46fc-a761-f0ef0021e4f1";
        String DIALOGUE_TRANSLATION_TEXT = "В магазине";
        String DIALOGUE_ID = "831a5d64-74c5-4a1e-989e-ab1c310c17f2";
        String DIALOGUE_PHRASE_ID = "e3b7c9a2-5f14-4d8e-9a61-2c7f0b8d4e15";
        String LEARNING_ENROLMENT_ID = "7f2c1e8a-3b5d-4c9f-8e6a-1d4b7a9c2e30";
        String LEARNING_CARD_ID = "b4e8d2f6-9a1c-4e7b-8d3f-6c2a5e9b1f47";
        String SESSION_ID = "2a9f6c3e-8d1b-4f5a-9c7e-4b8d1e6a3f92";
        String ATTEMPT_ID = "c6d1a8e4-2f7b-4a3c-9e5d-8b1f4c7a2d63";
        String ENROLLED_AT = "2026-01-10T09:00:00Z";
        String STARTED_AT = "2026-01-15T10:00:00Z";
        String EVALUATED_AT = "2026-01-15T10:01:30Z";
        String COMPLETED_AT = "2026-01-15T10:05:00Z";
        String NEXT_REVIEW_AT = "2026-01-21T10:05:00Z";
        String PREVIOUS_INTERVAL_DAYS = "1";
        String INTERVAL_DAYS = "6";
        String REPETITION_COUNT = "2";
        String EASE_FACTOR = "2.5";
        String QUALITY = "4";
        String AGGREGATE_SCORE = "80";
        String ATTEMPT_NUMBER = "1";
        String MAX_ATTEMPTS = "5";
    }

    /**
     * Holds the bounds of numeric values, which are used in {@link io.swagger.v3.oas.annotations.media.Schema#minimum()}
     * and {@link io.swagger.v3.oas.annotations.media.Schema#maximum()}.
     * They document the bounds the application guarantees (SM-2 algorithm, database constraints, configuration validation).
     */
    @SuppressWarnings("java:S1214")
    interface Ranges {
        String MIN_QUALITY = "0";
        String MAX_QUALITY = "5";
        String MIN_AGGREGATE_SCORE = "0";
        String MAX_AGGREGATE_SCORE = "100";
        String MIN_INTERVAL_DAYS = "0";
        String MIN_NEXT_INTERVAL_DAYS = "1";
        String MAX_INTERVAL_DAYS = "3650";
        String MIN_REPETITION_COUNT = "0";
        String MIN_EASE_FACTOR = "1.3";
        String MIN_ATTEMPT_NUMBER = "1";
        String MIN_MAX_ATTEMPTS = "1";
    }

    /**
     * Holds schema names, which are used in {@link io.swagger.v3.oas.annotations.media.Schema}.
     * Constants should be put here only if they are used in {@link OpenApiConfiguration}.
     */
    @SuppressWarnings("java:S1214")
    interface SchemaNames {
        String DIALOGUE_TITLE_RESPONSE = "Dialogue Title Response";
        String SPEAKER_RESPONSE = "Speaker Response";
        String DRAFT_PHRASES_RESPONSE = "Draft Phrases Response";
        String SAVE_DIALOGUE_TITLE_REQUEST = "Save Dialogue Title Request";
        String SAVE_SPEAKER_REQUEST = "Save Speaker Request";
        String SAVE_DIALOGUE_PHRASE_INNER_REQUEST = "Save Dialogue Phrase Inner Request";
    }

    /**
     * Holds property names which are used in {@link OpenApiConfiguration}.
     */
    @SuppressWarnings("java:S1214")
    interface PropertyNames {
        String TRANSLATIONS = "translations";
    }
}
