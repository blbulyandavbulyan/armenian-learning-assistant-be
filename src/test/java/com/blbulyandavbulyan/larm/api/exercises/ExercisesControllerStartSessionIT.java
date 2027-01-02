package com.blbulyandavbulyan.larm.api.exercises;

import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseAttemptMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseSessionRepository;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.learning.dao.LearningCardMother;
import com.blbulyandavbulyan.larm.learning.dao.LearningEnrolmentMother;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER, SqlScripts.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerStartSessionIT extends BaseIT {
    private static final String SESSIONS_ENDPOINT = "/exercises/sessions";

    @Autowired
    private TestExerciseSessionRepository testExerciseSessionRepository;

    @Test
    void startSession() throws Exception {
        String response = mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/start/start-session-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID sessionId = UUID.fromString(JsonPath.read(response, "$.sessionId"));

        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
        ExerciseSessionRecord expected = ExerciseSessionMother.NewSession
                .builder()
                .withId(sessionId)
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void startSession_whenSessionInProgressWithoutAttempts() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/start/start-session-in-progress-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.build());
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FIRST_LINE_ATTEMPTS})
    void startSession_whenSessionInProgressWithCorrectlyAnsweredLine() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(
                        "/responses/exercises/session/start/start-session-in-progress-answered-correctly-response.json"), JsonCompareMode.STRICT));

        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession
                .builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineWrongAttempt.build(),
                        ExerciseAttemptMother.FirstLineCorrectAttempt.build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FAILED_ATTEMPTS})
    void startSession_whenSessionInProgressWithWrongAttempts() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(
                        "/responses/exercises/session/start/start-session-in-progress-wrong-attempts-response.json"), JsonCompareMode.STRICT));

        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession
                .builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineFailedAttempt.build(),
                        ExerciseAttemptMother.LastLineFailedAttempt.build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FIRST_LINE_USED_UP_ATTEMPTS})
    void startSession_whenSessionInProgressWithUsedUpAttempts() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(
                        "/responses/exercises/session/start/start-session-in-progress-no-attempts-left-response.json"), JsonCompareMode.STRICT));
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FIRST_LINE_ATTEMPTS_ABOVE_LIMIT})
    void startSession_whenSessionInProgressWithMoreAttemptsThanAllowed() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(
                        "/responses/exercises/session/start/start-session-in-progress-no-attempts-left-response.json"), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.EXCLUDE_ACTIVE_LEARNING_ENROLMENT)
    void startSession_whenLearningEnrolmentExcluded() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-excluded"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s is excluded"
                        .formatted(LearningEnrolmentMother.ActiveLearningEnrolment.ID)));

        assertThat(testExerciseSessionRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.OTHER_USER_LEARNING_ENROLMENT)
    void startSession_whenCardOwnedByOtherUser() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-other-user-card-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/learning-card-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning card %s not found".formatted(LearningCardMother.OtherUserCardA.ID)));

        assertThat(testExerciseSessionRepository.count()).isZero();
    }

}
