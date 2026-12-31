package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
import java.time.ZoneId;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER, SqlScripts.OTHER_USER_LEARNING_ENROLMENT})
@WithMockDatabaseUser
class ExercisesControllerGetQueueIT extends BaseIT {

    private static final String QUEUE_ENDPOINT = "/exercises/queue";

    private static final String DUE_CARD = "/responses/exercises/queue/get-queue-response.json";

    private static final String CARD_DUE_TODAY = "/responses/exercises/queue/get-queue-card-due-today-response.json";

    private static final String DIFFERENT_REVIEW_DATES = "/responses/exercises/queue/get-queue-different-review-dates-response.json";

    private static final String SAME_REVIEW_DATE = "/responses/exercises/queue/get-queue-same-review-date-response.json";

    private static final String EMPTY_PAGE = "/responses/exercises/queue/get-queue-empty-response.json";

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DUE_CARD), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue_filteredByExerciseType() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT).param("exerciseType", "DICTATION"))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DUE_CARD), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue_filteredByLearnableContentType() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT).param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DUE_CARD), JsonCompareMode.STRICT));
    }

    @DisplayName(
            """
            getQueue_whenReviewDateHasJustStartedInLocalTimezone()
                -> It is 2026-08-20 00:30 in Yerevan, but still 2026-08-19 in UTC. The review of speaker B is planned for 2026-08-20.
            """)
    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getQueue_whenReviewDateHasJustStartedInLocalTimezone() throws Exception {
        when(clock.instant()).thenReturn(Instant.parse("2026-08-19T20:30:00Z"));
        when(clock.getZone()).thenReturn(ZoneId.of("Asia/Yerevan"));

        mockMvc.perform(get(QUEUE_ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(CARD_DUE_TODAY), JsonCompareMode.STRICT));
    }

    @Test
    @Sql({SqlScripts.DIALOGUE_WITH_QUESTION, SqlScripts.LEARNING_ENROLMENTS_WITH_ALTERNATING_REVIEWS})
    void getQueue_returnsOldestReviewFirst() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(DIFFERENT_REVIEW_DATES), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.LEARNING_ENROLMENT_WITH_SAME_REVIEW_DATES)
    void getQueue_whenItemsHaveSameReviewDateMatchingTodaySortsInStableOrder() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(SAME_REVIEW_DATE), JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.EXCLUDED_LEARNING_ENROLMENT)
    void getQueue_whenLearningEnrolmentExcluded() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString(EMPTY_PAGE), JsonCompareMode.STRICT));
    }

    @Test
    void getQueue_withZeroPage() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT).param("page", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getQueue_withInvalidPageSize() throws Exception {
        mockMvc.perform(get(QUEUE_ENDPOINT).param("size", "0"))
                .andExpect(status().isBadRequest());
    }
}
