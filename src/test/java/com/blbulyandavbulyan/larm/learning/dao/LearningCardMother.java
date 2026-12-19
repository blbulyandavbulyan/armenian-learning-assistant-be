package com.blbulyandavbulyan.larm.learning.dao;

import java.time.Instant;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningCardRecord;

import static com.blbulyandavbulyan.larm.srs.SrsTestData.CARD_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.CARD_B_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_CARD_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_CARD_B_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.SPEAKER_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.SPEAKER_B_ID;

public interface LearningCardMother {

    /**
     * Never reviewed card of speaker A, without an id because the database generates it.
     */
    interface NewCardA {
        static LearningCardRecord.LearningCardRecordBuilder builder(Instant createdAt) {
            return LearningCardRecord.builder()
                    .withExerciseType(ExerciseType.TYPING)
                    .withSpeakerId(SPEAKER_A_ID)
                    .withNextReviewAt(createdAt)
                    .withIntervalDays(0)
                    .withEaseFactor(2.5)
                    .withRepetitionCount(0)
                    .withCreatedAt(createdAt)
                    .withUpdatedAt(createdAt);
        }

        static LearningCardRecord build(Instant createdAt) {
            return NewCardA.builder(createdAt).build();
        }
    }

    /**
     * Never reviewed card of speaker B, without an id because the database generates it.
     */
    interface NewCardB {
        static LearningCardRecord.LearningCardRecordBuilder builder(Instant createdAt) {
            return LearningCardRecord.builder()
                    .withExerciseType(ExerciseType.TYPING)
                    .withSpeakerId(SPEAKER_B_ID)
                    .withNextReviewAt(createdAt)
                    .withIntervalDays(0)
                    .withEaseFactor(2.5)
                    .withRepetitionCount(0)
                    .withCreatedAt(createdAt)
                    .withUpdatedAt(createdAt);
        }

        static LearningCardRecord build(Instant createdAt) {
            return NewCardB.builder(createdAt).build();
        }
    }

    /**
     * Card of speaker A from insert-active-learning-enrolment.sql.
     */
    interface CardA {
        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(CARD_A_ID)
                    .withExerciseType(ExerciseType.TYPING)
                    .withSpeakerId(SPEAKER_A_ID)
                    .withNextReviewAt(Instant.parse("2026-08-14T00:00:00Z"))
                    .withIntervalDays(6)
                    .withEaseFactor(2.5)
                    .withRepetitionCount(2)
                    .withCreatedAt(Instant.parse("2026-08-01T09:00:00Z"))
                    .withUpdatedAt(Instant.parse("2026-08-08T00:00:00Z"));
        }

        static LearningCardRecord build() {
            return CardA.builder().build();
        }
    }

    /**
     * Card of speaker B from insert-active-learning-enrolment.sql.
     */
    interface CardB {
        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(CARD_B_ID)
                    .withExerciseType(ExerciseType.TYPING)
                    .withSpeakerId(SPEAKER_B_ID)
                    .withNextReviewAt(Instant.parse("2026-08-20T09:10:00Z"))
                    .withIntervalDays(6)
                    .withEaseFactor(2.6)
                    .withRepetitionCount(2)
                    .withCreatedAt(Instant.parse("2026-08-01T09:00:00Z"))
                    .withUpdatedAt(Instant.parse("2026-08-14T09:10:00Z"));
        }

        static LearningCardRecord build() {
            return CardB.builder().build();
        }
    }

    /**
     * Card of speaker A from insert-other-user-learning-enrolment.sql.
     */
    interface OtherUserCardA {
        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(OTHER_USER_CARD_A_ID)
                    .withExerciseType(ExerciseType.TYPING)
                    .withSpeakerId(SPEAKER_A_ID)
                    .withNextReviewAt(Instant.parse("2026-08-02T09:00:00Z"))
                    .withIntervalDays(0)
                    .withEaseFactor(2.5)
                    .withRepetitionCount(0)
                    .withCreatedAt(Instant.parse("2026-08-02T09:00:00Z"))
                    .withUpdatedAt(Instant.parse("2026-08-02T09:00:00Z"));
        }

        static LearningCardRecord build() {
            return OtherUserCardA.builder().build();
        }
    }

    /**
     * Card of speaker B from insert-other-user-learning-enrolment.sql.
     */
    interface OtherUserCardB {
        static LearningCardRecord.LearningCardRecordBuilder builder() {
            return LearningCardRecord.builder()
                    .withId(OTHER_USER_CARD_B_ID)
                    .withExerciseType(ExerciseType.TYPING)
                    .withSpeakerId(SPEAKER_B_ID)
                    .withNextReviewAt(Instant.parse("2026-08-02T09:00:00Z"))
                    .withIntervalDays(0)
                    .withEaseFactor(2.5)
                    .withRepetitionCount(0)
                    .withCreatedAt(Instant.parse("2026-08-02T09:00:00Z"))
                    .withUpdatedAt(Instant.parse("2026-08-02T09:00:00Z"));
        }

        static LearningCardRecord build() {
            return OtherUserCardB.builder().build();
        }
    }
}
