package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.TestTime;
import com.blbulyandavbulyan.larm.dialogue.dao.DialoguePhraseMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseAttemptMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.learning.dao.LearningCardMother;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER, SqlScripts.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerCompleteSessionIT extends BaseIT {

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FIRST_LINE_ATTEMPTS, SqlScripts.LAST_LINE_ATTEMPT})
    void completeSession() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/complete/complete-session-response.json"),
                        JsonCompareMode.STRICT));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(TestTime.NOW)
                .withAggregateScore(75)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(3)
                        .withIntervalDays(15)
                        .withEaseFactor(2.5)
                        .withNextReviewDate(TestTime.TODAY.plusDays(15))
                        .withUpdatedAt(TestTime.NOW)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineWrongAttempt.build(),
                        ExerciseAttemptMother.FirstLineCorrectAttempt.build(),
                        ExerciseAttemptMother.LastLineAttemptWithHint.build()))
                .build());
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.PERFECT_ATTEMPTS})
    void completeSession_withPerfectAnswersRaisesEaseFactor() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aggregateScore").value(100));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(TestTime.NOW)
                .withAggregateScore(100)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(3)
                        .withIntervalDays(15)
                        .withEaseFactor(2.6)
                        .withNextReviewDate(TestTime.TODAY.plusDays(15))
                        .withUpdatedAt(TestTime.NOW)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLinePerfectAttempt.build(),
                        ExerciseAttemptMother.LastLinePerfectAttempt.build()))
                .build());
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FAILED_ATTEMPTS})
    void completeSession_withFailedAnswersResetsSchedule() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/complete/complete-session-failed-response.json"),
                        JsonCompareMode.STRICT));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(TestTime.NOW)
                .withAggregateScore(30)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(0)
                        .withIntervalDays(1)
                        .withNextReviewDate(TestTime.TODAY.plusDays(1))
                        .withUpdatedAt(TestTime.NOW)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineFailedAttempt.build(),
                        ExerciseAttemptMother.LastLineFailedAttempt.build()))
                .build());
    }

    @DisplayName(
            """
            completeSession_afterMidnightInLocalTimezone()
                -> Complete session when it is 2026-08-16 00:30 in Yerevan, but still 2026-08-15 in UTC.
                    nextReviewDate must be 2026-08-17.
            """)
    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FAILED_ATTEMPTS})
    void completeSession_afterMidnightInLocalTimezone() throws Exception {
        Instant now = Instant.parse("2026-08-15T20:30:00Z");
        when(clock.instant()).thenReturn(now);
        when(clock.getZone()).thenReturn(ZoneId.of("Asia/Yerevan"));

        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        readResourceToString("/responses/exercises/session/complete/complete-session-after-midnight-response.json"),
                        JsonCompareMode.STRICT));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withCompletedAt(now)
                .withAggregateScore(30)
                .withLearningCard(LearningCardMother.CardA.builder()
                        .withRepetitionCount(0)
                        .withIntervalDays(1)
                        .withNextReviewDate(LocalDate.parse("2026-08-17"))
                        .withUpdatedAt(now)
                        .build())
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineFailedAttempt.build(),
                        ExerciseAttemptMother.LastLineFailedAttempt.build()))
                .build());
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.DELETE_FIRST_SPEAKER_LINES})
    void completeSession_whenNothingToAnswer() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/nothing-to-answer"))
                .andExpect(jsonPath("$.detail").value("Session %s has nothing to answer".formatted(ExerciseSessionMother.InProgressSession.ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.build());
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FIRST_LINE_ATTEMPTS})
    void completeSession_whenSubItemsPending() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/pending-sub-items"))
                .andExpect(jsonPath("$.detail")
                        .value("Session %s has sub-items without attempts: [%s]"
                                .formatted(ExerciseSessionMother.InProgressSession.ID, DialoguePhraseMother.PersistedDialoguePhrase3.ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineWrongAttempt.build(),
                        ExerciseAttemptMother.FirstLineCorrectAttempt.build()))
                .build());
    }

    /**
     * The speaker says "Բարեւ:" in two lines, only the first of them is answered.
     */
    @Test
    @Sql({SqlScripts.DIALOGUE_WITH_REPEATED_PHRASE, SqlScripts.REPEATED_PHRASE_DIALOGUE_SESSION})
    void completeSession_whenSamePhrasePendingInAnotherLine() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.RepeatedPhraseDialogueSession.ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/pending-sub-items"))
                .andExpect(jsonPath("$.detail")
                        .value("Session %s has sub-items without attempts: [%s]"
                                .formatted(ExerciseSessionMother.RepeatedPhraseDialogueSession.ID,
                                        DialoguePhraseMother.RepeatedPhraseLastLine.ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.RepeatedPhraseDialogueSession.build());
    }

    @Test
    @Sql(SqlScripts.COMPLETED_SESSION)
    void completeSession_whenAlreadyCompleted() throws Exception {
        mockMvc.perform(post("/exercises/sessions/{sessionId}/complete", ExerciseSessionMother.CompletedSession.ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-completed"))
                .andExpect(jsonPath("$.detail").value("Session %s is already completed".formatted(ExerciseSessionMother.CompletedSession.ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.CompletedSession.build());
    }

    private void assertThatStoredSessionIsEqualTo(ExerciseSessionRecord expected) {
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }
}
