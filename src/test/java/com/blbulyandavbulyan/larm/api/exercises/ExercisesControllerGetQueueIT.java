package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER, SqlScripts.OTHER_USER_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerGetQueueIT extends BaseIT {

    private static final String QUEUE = "/exercises/queue";

    private static final String DUE_CARD = "/responses/exercises/queue/get-queue-response.json";

    private static final String EMPTY_PAGE = "/responses/exercises/queue/get-queue-empty-response.json";

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue() throws Exception {
        mockMvc.perform(get(QUEUE))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DUE_CARD), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue_filteredByExerciseType() throws Exception {
        mockMvc.perform(get(QUEUE).param("exerciseType", "DICTATION"))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DUE_CARD), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue_filteredByLearnableContentType() throws Exception {
        mockMvc.perform(get(QUEUE).param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DUE_CARD), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.EXCLUDED_LEARNING_ENROLMENT)
    void getQueue_whenLearningEnrolmentExcluded() throws Exception {
        mockMvc.perform(get(QUEUE))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(EMPTY_PAGE), JsonCompareMode.STRICT));
    }

    @Test
    void getQueue_withZeroPage() throws Exception {
        mockMvc.perform(get(QUEUE).param("page", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getQueue_withInvalidPageSize() throws Exception {
        mockMvc.perform(get(QUEUE).param("size", "0"))
                .andExpect(status().isBadRequest());
    }
}
