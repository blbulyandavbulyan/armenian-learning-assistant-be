package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Duration;
import java.util.Set;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseAttemptMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.learning.dao.LearningCardMother;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.blbulyandavbulyan.larm.srs.SrsTestData;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.COMPLETED_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.IN_PROGRESS_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_3_ID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SrsTestData.Fixtures.DIALOGUE, SrsTestData.Fixtures.TEST_USER, SrsTestData.Fixtures.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerCompleteSessionIT extends BaseIT {

    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.FIRST_LINE_ATTEMPTS, SrsTestData.Fixtures.LAST_LINE_ATTEMPT})
    void completeSession() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/complete/complete-session-response.json"),
                        JsonCompareMode.STRICT));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(NOW)
                .withAggregateScore(75)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(3)
                        .withIntervalDays(15)
                        .withEaseFactor(2.5)
                        .withNextReviewAt(NOW.plus(Duration.ofDays(15)))
                        .withUpdatedAt(NOW)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineWrongAttempt.build(),
                        ExerciseAttemptMother.FirstLineCorrectAttempt.build(),
                        ExerciseAttemptMother.LastLineAttemptWithHint.build()))
                .build());
    }

    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.PERFECT_ATTEMPTS})
    void completeSession_withPerfectAnswersRaisesEaseFactor() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aggregateScore").value(100));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(NOW)
                .withAggregateScore(100)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(3)
                        .withIntervalDays(15)
                        .withEaseFactor(2.6)
                        .withNextReviewAt(NOW.plus(Duration.ofDays(15)))
                        .withUpdatedAt(NOW)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLinePerfectAttempt.build(),
                        ExerciseAttemptMother.LastLinePerfectAttempt.build()))
                .build());
    }

    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.FAILED_ATTEMPTS})
    void completeSession_withFailedAnswersResetsSchedule() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/complete/complete-session-failed-response.json"),
                        JsonCompareMode.STRICT));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(NOW)
                .withAggregateScore(30)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(0)
                        .withIntervalDays(1)
                        .withNextReviewAt(NOW.plus(Duration.ofDays(1)))
                        .withUpdatedAt(NOW)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineFailedAttempt.build(),
                        ExerciseAttemptMother.LastLineFailedAttempt.build()))
                .build());
    }

    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.DELETE_FIRST_SPEAKER_LINES})
    void completeSession_whenNothingToAnswer() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/nothing-to-answer"))
                .andExpect(jsonPath("$.detail").value("Session %s has nothing to answer".formatted(IN_PROGRESS_SESSION_ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.build());
    }

    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.FIRST_LINE_ATTEMPTS})
    void completeSession_whenSubItemsPending() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/pending-sub-items"))
                .andExpect(jsonPath("$.detail")
                        .value("Session %s has sub-items without attempts: [%s]".formatted(IN_PROGRESS_SESSION_ID, LINE_3_ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineWrongAttempt.build(),
                        ExerciseAttemptMother.FirstLineCorrectAttempt.build()))
                .build());
    }

    @Test
    @Sql(SrsTestData.Fixtures.COMPLETED_SESSION)
    void completeSession_whenAlreadyCompleted() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", COMPLETED_SESSION_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-completed"))
                .andExpect(jsonPath("$.detail").value("Session %s is already completed".formatted(COMPLETED_SESSION_ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.CompletedSession.build());
    }

    private void assertThatStoredSessionIsEqualTo(ExerciseSessionRecord expected) {
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }
}
