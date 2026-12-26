package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.blbulyandavbulyan.larm.srs.SrsTestData.Fixtures;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.COMPLETED_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.IN_PROGRESS_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_SESSION_ID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({Fixtures.DIALOGUE, Fixtures.TEST_USER, Fixtures.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerGetSessionIT extends BaseIT {

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.FIRST_LINE_ATTEMPTS})
    void getSession() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.LAST_LINE_ATTEMPT})
    void getSession_whenHintWasUsed() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-with-hint-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(Fixtures.COMPLETED_SESSION)
    void getSession_whenSessionCompleted() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", COMPLETED_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-completed-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql({Fixtures.OTHER_USER_LEARNING_ENROLMENT, Fixtures.OTHER_USER_SESSION})
    void getSession_whenSessionOwnedByOtherUser() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", OTHER_USER_SESSION_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-not-found"))
                .andExpect(jsonPath("$.detail").value("Exercise session %s not found".formatted(OTHER_USER_SESSION_ID)));
    }
}
