package com.blbulyandavbulyan.larm.api.exercises;

import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseSessionRepository;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.blbulyandavbulyan.larm.srs.SrsTestData;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LEARNING_ENROLMENT_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_CARD_A_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SrsTestData.Fixtures.DIALOGUE, SrsTestData.Fixtures.TEST_USER, SrsTestData.Fixtures.ACTIVE_LEARNING_ENROLMENT})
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
                .builder(NOW)
                .withId(sessionId)
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void startSession_whenSessionInProgress() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/start/start-session-in-progress-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
    }

    @Test
    @Sql(SrsTestData.Fixtures.EXCLUDE_ACTIVE_LEARNING_ENROLMENT)
    void startSession_whenLearningEnrolmentExcluded() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-excluded"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s is excluded".formatted(LEARNING_ENROLMENT_ID)));

        assertThat(testExerciseSessionRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.OTHER_USER_LEARNING_ENROLMENT)
    void startSession_whenCardOwnedByOtherUser() throws Exception {
        mockMvc.perform(post(SESSIONS_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/start/start-session-other-user-card-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/learning-card-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning card %s not found".formatted(OTHER_USER_CARD_A_ID)));

        assertThat(testExerciseSessionRepository.count()).isZero();
    }

}
