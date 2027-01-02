package com.blbulyandavbulyan.larm.learning.dao;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.blbulyandavbulyan.larm.TestTime;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dialogue.dao.DialogueSpeakerMother;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningCardRecord;

public interface LearningCardMother {

    /**
     * Never reviewed card of speaker A, without an id because the database generates it.
     */
    interface NewCardA {
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = TestTime.TODAY;
        int INTERVAL_DAYS = 0;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 0;
        Instant CREATED_AT = TestTime.NOW;
        Instant UPDATED_AT = TestTime.NOW;

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.PersistedDialogueSpeakerA.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return NewCardA.builder().build();
        }
    }

    /**
     * Never reviewed card of speaker B, without an id because the database generates it.
     */
    interface NewCardB {
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = TestTime.TODAY;
        int INTERVAL_DAYS = 0;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 0;
        Instant CREATED_AT = TestTime.NOW;
        Instant UPDATED_AT = TestTime.NOW;

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.PersistedDialogueSpeakerB.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return NewCardB.builder().build();
        }
    }

    /**
     * Card of speaker A from insert-active-learning-enrolment.sql.
     */
    interface CardA {
        UUID ID = UUID.fromString("2b2b2b2b-0000-0000-0000-0000000000aa");
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = LocalDate.parse("2026-08-14");
        int INTERVAL_DAYS = 6;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 2;
        Instant CREATED_AT = Instant.parse("2026-08-01T09:00:00Z");
        Instant UPDATED_AT = Instant.parse("2026-08-08T00:00:00Z");

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(ID)
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.PersistedDialogueSpeakerA.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return CardA.builder().build();
        }
    }

    /**
     * Card of speaker B from insert-active-learning-enrolment.sql.
     */
    interface CardB {
        UUID ID = UUID.fromString("2b2b2b2b-0000-0000-0000-0000000000bb");
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = LocalDate.parse("2026-08-20");
        int INTERVAL_DAYS = 6;
        double EASE_FACTOR = 2.6;
        int REPETITION_COUNT = 2;
        Instant CREATED_AT = Instant.parse("2026-08-01T09:00:00Z");
        Instant UPDATED_AT = Instant.parse("2026-08-14T09:10:00Z");

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(ID)
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.PersistedDialogueSpeakerB.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return CardB.builder().build();
        }
    }

    /**
     * Never reviewed card of the asking speaker from insert-question-dialogue-session.sql.
     */
    interface AskingSpeakerCard {
        UUID ID = UUID.fromString("2b2b2b2b-0000-0000-0000-0000000003aa");
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = LocalDate.parse("2026-08-15");
        int INTERVAL_DAYS = 0;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 0;
        Instant CREATED_AT = Instant.parse("2026-08-15T09:00:00Z");
        Instant UPDATED_AT = Instant.parse("2026-08-15T09:00:00Z");

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(ID)
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.AskingSpeaker.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return AskingSpeakerCard.builder().build();
        }
    }

    /**
     * Never reviewed card of the repeating speaker from insert-repeated-phrase-dialogue-session.sql.
     */
    interface RepeatingSpeakerCard {
        UUID ID = UUID.fromString("2b2b2b2b-0000-0000-0000-0000000004aa");
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = LocalDate.parse("2026-08-15");
        int INTERVAL_DAYS = 0;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 0;
        Instant CREATED_AT = Instant.parse("2026-08-15T09:00:00Z");
        Instant UPDATED_AT = Instant.parse("2026-08-15T09:00:00Z");

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(ID)
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.RepeatingSpeaker.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return RepeatingSpeakerCard.builder().build();
        }
    }

    /**
     * Card of speaker A from insert-other-user-learning-enrolment.sql.
     */
    interface OtherUserCardA {
        UUID ID = UUID.fromString("2b2b2b2b-0000-0000-0000-0000000002aa");
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = LocalDate.parse("2026-08-02");
        int INTERVAL_DAYS = 0;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 0;
        Instant CREATED_AT = Instant.parse("2026-08-02T09:00:00Z");
        Instant UPDATED_AT = Instant.parse("2026-08-02T09:00:00Z");

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(ID)
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.PersistedDialogueSpeakerA.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return OtherUserCardA.builder().build();
        }
    }

    /**
     * Card of speaker B from insert-other-user-learning-enrolment.sql.
     */
    interface OtherUserCardB {
        UUID ID = UUID.fromString("2b2b2b2b-0000-0000-0000-0000000002bb");
        ExerciseType EXERCISE_TYPE = ExerciseType.DICTATION;
        LocalDate NEXT_REVIEW_DATE = LocalDate.parse("2026-08-02");
        int INTERVAL_DAYS = 0;
        double EASE_FACTOR = 2.5;
        int REPETITION_COUNT = 0;
        Instant CREATED_AT = Instant.parse("2026-08-02T09:00:00Z");
        Instant UPDATED_AT = Instant.parse("2026-08-02T09:00:00Z");

        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(ID)
                    .withExerciseType(EXERCISE_TYPE)
                    .withSpeakerId(DialogueSpeakerMother.PersistedDialogueSpeakerB.ID)
                    .withNextReviewDate(NEXT_REVIEW_DATE)
                    .withIntervalDays(INTERVAL_DAYS)
                    .withEaseFactor(EASE_FACTOR)
                    .withRepetitionCount(REPETITION_COUNT)
                    .withCreatedAt(CREATED_AT)
                    .withUpdatedAt(UPDATED_AT);
        }

        static LearningCardRecord build() {
            return OtherUserCardB.builder().build();
        }
    }
}
