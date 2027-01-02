package com.blbulyandavbulyan.larm.exercise.dao;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.TestTime;
import com.blbulyandavbulyan.larm.dao.entities.AnswerType;
import com.blbulyandavbulyan.larm.dialogue.dao.DialoguePhraseMother;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseAttemptRecord;

public interface ExerciseAttemptMother {

    /**
     * Just submitted correct attempt for the first line, without an id because the database generates it.
     */
    interface NewFirstLineCorrectAttempt {
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ ձեզ";
        boolean USED_HINT = false;
        int RAW_QUALITY = 5;
        int QUALITY = 5;
        boolean CORRECT = true;
        Instant EVALUATED_AT = TestTime.NOW;

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase1.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }
    }

    /**
     * Just submitted wrong attempt for the question in insert-dialogue-with-question.sql: Latin question mark instead
     * of the Armenian one inside a word. Without an id because the database generates it.
     */
    interface NewLatinQuestionMarkAttempt {
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Ե?րբ ես գալիս, հիմա՞:";
        boolean USED_HINT = false;
        int RAW_QUALITY = 4;
        int QUALITY = 4;
        boolean CORRECT = false;
        Instant EVALUATED_AT = TestTime.NOW;

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withContentSubItemId(DialoguePhraseMother.QuestionLine.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }
    }

    /**
     * Just submitted correct attempt for the last line in insert-dialogue-with-repeated-phrase.sql,
     * without an id because the database generates it.
     */
    interface NewRepeatedPhraseLastLineCorrectAttempt {
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ:";
        boolean USED_HINT = false;
        int RAW_QUALITY = 5;
        int QUALITY = 5;
        boolean CORRECT = true;
        Instant EVALUATED_AT = TestTime.NOW;

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withContentSubItemId(DialoguePhraseMother.RepeatedPhraseLastLine.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }
    }

    /**
     * Just submitted wrong attempt for the last line in insert-dialogue-with-repeated-phrase.sql,
     * without an id because the database generates it.
     */
    interface NewRepeatedPhraseLastLineWrongAttempt {
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարի";
        boolean USED_HINT = false;
        int RAW_QUALITY = 2;
        int QUALITY = 2;
        boolean CORRECT = false;
        Instant EVALUATED_AT = TestTime.NOW;

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withContentSubItemId(DialoguePhraseMother.RepeatedPhraseLastLine.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }
    }

    /**
     * Just submitted wrong attempt for the last line, without an id because the database generates it.
     */
    interface NewLastLineWrongAttempt {
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Ահա";
        boolean USED_HINT = false;
        int RAW_QUALITY = 1;
        int QUALITY = 1;
        boolean CORRECT = false;
        Instant EVALUATED_AT = TestTime.NOW;

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase3.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }
    }

    /**
     * Just submitted correct attempt for the last line, the hint was used, without an id because the database generates it.
     */
    interface NewLastLineAttemptWithHint {
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Ահա, խնդրեմ:";
        boolean USED_HINT = true;
        int RAW_QUALITY = 5;
        int QUALITY = 4;
        boolean CORRECT = true;
        Instant EVALUATED_AT = TestTime.NOW;

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase3.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }
    }

    /**
     * Earlier attempt from insert-first-line-attempts.sql.
     */
    interface FirstLineWrongAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000001");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ";
        boolean USED_HINT = false;
        int RAW_QUALITY = 2;
        int QUALITY = 2;
        boolean CORRECT = false;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:51:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase1.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return FirstLineWrongAttempt.builder().build();
        }
    }

    /**
     * Later attempt from insert-first-line-attempts.sql.
     */
    interface FirstLineCorrectAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000002");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ ձեզ";
        boolean USED_HINT = false;
        int RAW_QUALITY = 5;
        int QUALITY = 5;
        boolean CORRECT = true;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:52:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase1.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return FirstLineCorrectAttempt.builder().build();
        }
    }

    /**
     * Attempt from insert-last-line-attempt.sql.
     */
    interface LastLineAttemptWithHint {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000003");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Ահա, խնդրեմ:";
        boolean USED_HINT = true;
        int RAW_QUALITY = 5;
        int QUALITY = 4;
        boolean CORRECT = true;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:53:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase3.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return LastLineAttemptWithHint.builder().build();
        }
    }

    /**
     * Attempt from insert-completed-session.sql.
     */
    interface CompletedSessionAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000004");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ ձեզ, խնդրում եմ մեկ հայ";
        boolean USED_HINT = false;
        int RAW_QUALITY = 4;
        int QUALITY = 4;
        boolean CORRECT = false;
        Instant EVALUATED_AT = Instant.parse("2026-08-14T09:05:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase2.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return CompletedSessionAttempt.builder().build();
        }
    }

    /**
     * Attempt for the first line from insert-perfect-attempts.sql.
     */
    interface FirstLinePerfectAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000005");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ ձեզ";
        boolean USED_HINT = false;
        int RAW_QUALITY = 5;
        int QUALITY = 5;
        boolean CORRECT = true;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:51:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase1.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return FirstLinePerfectAttempt.builder().build();
        }
    }

    /**
     * Attempt for the last line from insert-perfect-attempts.sql.
     */
    interface LastLinePerfectAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000006");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Ահա, խնդրեմ:";
        boolean USED_HINT = false;
        int RAW_QUALITY = 5;
        int QUALITY = 5;
        boolean CORRECT = true;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:52:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase3.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return LastLinePerfectAttempt.builder().build();
        }
    }

    /**
     * Attempt for the first line from insert-failed-attempts.sql.
     */
    interface FirstLineFailedAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000007");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ";
        boolean USED_HINT = false;
        int RAW_QUALITY = 2;
        int QUALITY = 2;
        boolean CORRECT = false;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:51:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase1.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return FirstLineFailedAttempt.builder().build();
        }
    }

    /**
     * Attempt for the last line from insert-failed-attempts.sql.
     */
    interface LastLineFailedAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000008");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Ահա";
        boolean USED_HINT = false;
        int RAW_QUALITY = 1;
        int QUALITY = 1;
        boolean CORRECT = false;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:52:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.PersistedDialoguePhrase3.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return LastLineFailedAttempt.builder().build();
        }
    }

    /**
     * Attempt from insert-repeated-phrase-dialogue-session.sql.
     */
    interface RepeatedPhraseFirstLineAttempt {
        UUID ID = UUID.fromString("4d4d4d4d-0000-0000-0000-000000000011");
        AnswerType ANSWER_TYPE = AnswerType.TEXT;
        String ANSWER_TEXT = "Բարեւ:";
        boolean USED_HINT = false;
        int RAW_QUALITY = 5;
        int QUALITY = 5;
        boolean CORRECT = true;
        Instant EVALUATED_AT = Instant.parse("2026-08-15T09:51:00Z");

        static ExerciseAttemptRecord.ExerciseAttemptRecordBuilder builder() {
            return ExerciseAttemptRecord.builder()
                    .withId(ID)
                    .withContentSubItemId(DialoguePhraseMother.RepeatedPhraseFirstLine.ID)
                    .withAnswerType(ANSWER_TYPE)
                    .withAnswerText(ANSWER_TEXT)
                    .withUsedHint(USED_HINT)
                    .withRawQuality(RAW_QUALITY)
                    .withQuality(QUALITY)
                    .withCorrect(CORRECT)
                    .withEvaluatedAt(EVALUATED_AT);
        }

        static ExerciseAttemptRecord build() {
            return RepeatedPhraseFirstLineAttempt.builder().build();
        }
    }
}
