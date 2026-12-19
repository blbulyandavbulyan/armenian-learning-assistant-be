package com.blbulyandavbulyan.larm.exercise.dao;

import java.time.Instant;
import java.util.Set;

import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.learning.dao.LearningCardMother;

import static com.blbulyandavbulyan.larm.srs.SrsTestData.COMPLETED_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.IN_PROGRESS_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.TEST_USER_ID;

public interface ExerciseSessionMother {

    /**
     * Just started session for the card of speaker A, without an id because the database generates it.
     */
    interface NewSession {
        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder(Instant startedAt) {
            return ExerciseSessionRecord.builder()
                    .withUserId(TEST_USER_ID)
                    .withLearningCard(LearningCardMother.CardA.build())
                    .withStartedAt(startedAt)
                    .withAttempts(Set.of());
        }

        static ExerciseSessionRecord build(Instant startedAt) {
            return NewSession.builder(startedAt).build();
        }
    }

    /**
     * Session from insert-in-progress-session.sql, it has no attempts.
     */
    interface InProgressSession {
        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withId(IN_PROGRESS_SESSION_ID)
                    .withUserId(TEST_USER_ID)
                    .withLearningCard(LearningCardMother.CardA.build())
                    .withStartedAt(Instant.parse("2026-08-15T09:50:00Z"))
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
        static ExerciseSessionRecord.ExerciseSessionRecordBuilder builder() {
            return ExerciseSessionRecord.builder()
                    .withId(COMPLETED_SESSION_ID)
                    .withUserId(TEST_USER_ID)
                    .withLearningCard(LearningCardMother.CardB.build())
                    .withAggregateScore(80)
                    .withStartedAt(Instant.parse("2026-08-14T09:00:00Z"))
                    .withCompletedAt(Instant.parse("2026-08-14T09:10:00Z"))
                    .withAttempts(Set.of(ExerciseAttemptMother.CompletedSessionAttempt.build()));
        }

        static ExerciseSessionRecord build() {
            return CompletedSession.builder().build();
        }
    }
}
