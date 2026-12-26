package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER, SqlScripts.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerGetSessionIT extends BaseIT {

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FIRST_LINE_ATTEMPTS})
    void getSession() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.LAST_LINE_ATTEMPT})
    void getSession_whenHintWasUsed() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", ExerciseSessionMother.InProgressSession.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-with-hint-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.COMPLETED_SESSION)
    void getSession_whenSessionCompleted() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", ExerciseSessionMother.CompletedSession.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-completed-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql({SqlScripts.OTHER_USER_LEARNING_ENROLMENT, SqlScripts.OTHER_USER_SESSION})
    void getSession_whenSessionOwnedByOtherUser() throws Exception {
        mockMvc.perform(get("/exercises/sessions/{sessionId}", ExerciseSessionMother.OtherUserSession.ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-not-found"))
                .andExpect(jsonPath("$.detail").value("Exercise session %s not found".formatted(ExerciseSessionMother.OtherUserSession.ID)));
    }
}
