package com.blbulyandavbulyan.larm.exercise.dao;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.TestTime;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.learning.dao.LearningCardMother;
import com.blbulyandavbulyan.larm.user.dao.UserMother;

public interface ExerciseSessionMother {

    /**
     * Just started session for the card of speaker A, without an id because the database generates it.
     */
    interface NewSession {
        Instant STARTED_AT = TestTime.NOW;

        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withUserId(UserMother.TestUser.ID)
                    .withLearningCard(LearningCardMother.CardA.build())
                    .withStartedAt(STARTED_AT)
                    .withAttempts(Set.of());
        }

        static ExerciseSessionRecord build() {
            return NewSession.builder().build();
        }
    }

    /**
     * Session from insert-in-progress-session.sql, it has no attempts.
     */
    interface InProgressSession {
        UUID ID = UUID.fromString("3c3c3c3c-0000-0000-0000-000000000001");
        Instant STARTED_AT = Instant.parse("2026-08-15T09:50:00Z");

        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withId(ID)
                    .withUserId(UserMother.TestUser.ID)
                    .withLearningCard(LearningCardMother.CardA.build())
                    .withStartedAt(STARTED_AT)
                    .withAttempts(Set.of());
        }

        static ExerciseSessionRecord build() {
            return InProgressSession.builder().build();
        }
    }

    /**
     * Session from insert-completed-session.sql.
     */
    interface CompletedSession {
        UUID ID = UUID.fromString("3c3c3c3c-0000-0000-0000-000000000002");
        int AGGREGATE_SCORE = 80;
        Instant STARTED_AT = Instant.parse("2026-08-14T09:00:00Z");
        Instant COMPLETED_AT = Instant.parse("2026-08-14T09:10:00Z");

        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withId(ID)
                    .withUserId(UserMother.TestUser.ID)
                    .withLearningCard(LearningCardMother.CardB.build())
                    .withAggregateScore(AGGREGATE_SCORE)
                    .withStartedAt(STARTED_AT)
                    .withCompletedAt(COMPLETED_AT)
                    .withAttempts(Set.of(ExerciseAttemptMother.CompletedSessionAttempt.build()));
        }

        static ExerciseSessionRecord build() {
            return CompletedSession.builder().build();
        }
    }

    /**
     * Session from insert-question-dialogue-session.sql, it has no attempts.
     */
    interface QuestionDialogueSession {
        UUID ID = UUID.fromString("3c3c3c3c-0000-0000-0000-000000000005");
        Instant STARTED_AT = Instant.parse("2026-08-15T09:50:00Z");

        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withId(ID)
                    .withUserId(UserMother.TestUser.ID)
                    .withLearningCard(LearningCardMother.AskingSpeakerCard.build())
                    .withStartedAt(STARTED_AT)
                    .withAttempts(Set.of());
        }

        static ExerciseSessionRecord build() {
            return QuestionDialogueSession.builder().build();
        }
    }

    /**
     * Session from insert-repeated-phrase-dialogue-session.sql, only the first line is answered.
     */
    interface RepeatedPhraseDialogueSession {
        UUID ID = UUID.fromString("3c3c3c3c-0000-0000-0000-000000000006");
        Instant STARTED_AT = Instant.parse("2026-08-15T09:50:00Z");

        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withId(ID)
                    .withUserId(UserMother.TestUser.ID)
                    .withLearningCard(LearningCardMother.RepeatingSpeakerCard.build())
                    .withStartedAt(STARTED_AT)
                    .withAttempts(Set.of(ExerciseAttemptMother.RepeatedPhraseFirstLineAttempt.build()));
        }

        static ExerciseSessionRecord build() {
            return RepeatedPhraseDialogueSession.builder().build();
        }
    }

    /**
     * Session from insert-other-user-session.sql.
     */
    interface OtherUserSession {
        UUID ID = UUID.fromString("3c3c3c3c-0000-0000-0000-000000000003");
    }
}
