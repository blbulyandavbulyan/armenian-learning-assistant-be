package com.blbulyandavbulyan.larm.exercise.dao;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.AnswerType;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseAttemptRecord;

import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_1_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_2_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_3_ID;

public interface ExerciseAttemptMother {

    /**
     * Earlier attempt from insert-first-line-attempts.sql.
     */
    interface FirstLineWrongAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000001"))
                    .withContentSubItemId(LINE_1_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Բարև")
                    .withUsedHint(false)
                    .withRawQuality(2)
                    .withQuality(2)
                    .withCorrect(false)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:51:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return FirstLineWrongAttempt.builder().build();
        }
    }

    /**
     * Later attempt from insert-first-line-attempts.sql.
     */
    interface FirstLineCorrectAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000002"))
                    .withContentSubItemId(LINE_1_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Բարեւ ձեզ")
                    .withUsedHint(false)
                    .withRawQuality(5)
                    .withQuality(5)
                    .withCorrect(true)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:52:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return FirstLineCorrectAttempt.builder().build();
        }
    }

    /**
     * Attempt from insert-last-line-attempt.sql.
     */
    interface LastLineAttemptWithHint {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000003"))
                    .withContentSubItemId(LINE_3_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Ահա, խնդրեմ")
                    .withUsedHint(true)
                    .withRawQuality(5)
                    .withQuality(4)
                    .withCorrect(true)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:53:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return LastLineAttemptWithHint.builder().build();
        }
    }

    /**
     * Attempt from insert-completed-session.sql.
     */
    interface CompletedSessionAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000004"))
                    .withContentSubItemId(LINE_2_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Բարեւ ձեզ, խնդրում եմ մեկ հայ")
                    .withUsedHint(false)
                    .withRawQuality(4)
                    .withQuality(4)
                    .withCorrect(false)
                    .withEvaluatedAt(Instant.parse("2026-08-14T09:05:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return CompletedSessionAttempt.builder().build();
        }
    }

    /**
     * Attempt for the first line from insert-perfect-attempts.sql.
     */
    interface FirstLinePerfectAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000005"))
                    .withContentSubItemId(LINE_1_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Բարեւ ձեզ")
                    .withUsedHint(false)
                    .withRawQuality(5)
                    .withQuality(5)
                    .withCorrect(true)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:51:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return FirstLinePerfectAttempt.builder().build();
        }
    }

    /**
     * Attempt for the last line from insert-perfect-attempts.sql.
     */
    interface LastLinePerfectAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000006"))
                    .withContentSubItemId(LINE_3_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Ահա, խնդրեմ")
                    .withUsedHint(false)
                    .withRawQuality(5)
                    .withQuality(5)
                    .withCorrect(true)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:52:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return LastLinePerfectAttempt.builder().build();
        }
    }

    /**
     * Attempt for the first line from insert-failed-attempts.sql.
     */
    interface FirstLineFailedAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000007"))
                    .withContentSubItemId(LINE_1_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Բարև")
                    .withUsedHint(false)
                    .withRawQuality(2)
                    .withQuality(2)
                    .withCorrect(false)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:51:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return FirstLineFailedAttempt.builder().build();
        }
    }

    /**
     * Attempt for the last line from insert-failed-attempts.sql.
     */
    interface LastLineFailedAttempt {
        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(UUID.fromString("4d4d4d4d-0000-0000-0000-000000000008"))
                    .withContentSubItemId(LINE_3_ID)
                    .withAnswerType(AnswerType.TEXT)
                    .withAnswerText("Ահա")
                    .withUsedHint(false)
                    .withRawQuality(1)
                    .withQuality(1)
                    .withCorrect(false)
                    .withEvaluatedAt(Instant.parse("2026-08-15T09:52:00Z"));
        }

        static ExerciseAttemptRecord build() {
            return LastLineFailedAttempt.builder().build();
        }
    }
}
