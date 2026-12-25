package com.blbulyandavbulyan.larm.api.exercises;

import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.dao.entities.AnswerType;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseAttemptMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseAttemptRepository;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseAttemptRecord;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.exercise.evaluation.Evaluation;
import com.blbulyandavbulyan.larm.exercise.evaluation.TypingAnswerEvaluator;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.blbulyandavbulyan.larm.srs.SrsTestData;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.COMPLETED_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.IN_PROGRESS_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_1_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_2_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_3_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_SESSION_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SrsTestData.Fixtures.DIALOGUE, SrsTestData.Fixtures.TEST_USER, SrsTestData.Fixtures.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
@ExtendWith(OutputCaptureExtension.class)
class ExercisesControllerSubmitAttemptIT extends BaseIT {
    private static final String ATTEMPTS_ENDPOINT = "/exercises/sessions/{sessionId}/attempts";

    private static final int MAX_ATTEMPTS = 5;

    @Autowired
    private TestExerciseAttemptRepository testExerciseAttemptRepository;

    @MockitoSpyBean
    private TypingAnswerEvaluator typingAnswerEvaluator;

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt() throws Exception {
        // ligature "և" and lower case are accepted for "Բարեւ ձեզ"
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-with-ligature-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptRecord.builder()
                        .withId(attemptId)
                        .withContentSubItemId(LINE_1_ID)
                        .withAnswerType(AnswerType.TEXT)
                        .withAnswerText("բարև ձեզ")
                        .withUsedHint(false)
                        .withRawQuality(5)
                        .withQuality(5)
                        .withCorrect(true)
                        .withEvaluatedAt(NOW)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withWrongAnswer() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-wrong-answer-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-wrong-answer-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptRecord.builder()
                        .withId(attemptId)
                        .withContentSubItemId(LINE_3_ID)
                        .withAnswerType(AnswerType.TEXT)
                        .withAnswerText("Ահա")
                        .withUsedHint(false)
                        .withRawQuality(1)
                        .withQuality(1)
                        .withCorrect(false)
                        .withEvaluatedAt(NOW)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withHint() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-with-hint-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-with-hint-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptRecord.builder()
                        .withId(attemptId)
                        .withContentSubItemId(LINE_3_ID)
                        .withAnswerType(AnswerType.TEXT)
                        .withAnswerText("Ահա, խնդրեմ")
                        .withUsedHint(true)
                        .withRawQuality(5)
                        .withQuality(4)
                        .withCorrect(true)
                        .withEvaluatedAt(NOW)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * The other line has an attempt too, which must not be counted.
     */
    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.FAILED_ATTEMPTS})
    void submitAttempt_whenRetryingAfterWrongAnswer() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-retry-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.FirstLineFailedAttempt.build(),
                        ExerciseAttemptMother.LastLineFailedAttempt.build(),
                        ExerciseAttemptRecord.builder()
                                .withId(attemptId)
                                .withContentSubItemId(LINE_1_ID)
                                .withAnswerType(AnswerType.TEXT)
                                .withAnswerText("Բարեւ ձեզ")
                                .withUsedHint(false)
                                .withRawQuality(5)
                                .withQuality(5)
                                .withCorrect(true)
                                .withEvaluatedAt(NOW)
                                .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_whenAttemptLimitReached() throws Exception {
        for (int attemptNumber = 1; attemptNumber <= MAX_ATTEMPTS; attemptNumber++) {
            mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(readResourceToString(
                                    "/requests/exercises/session/attempt/submit-attempt-first-line-wrong-answer-request.json")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.attemptNumber").value(attemptNumber))
                    .andExpect(jsonPath("$.maxAttempts").value(MAX_ATTEMPTS));
        }

        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/attempt-limit-reached"))
                .andExpect(jsonPath("$.detail").value("All %d attempts for sub-item %s in session %s are used"
                        .formatted(MAX_ATTEMPTS, LINE_1_ID, IN_PROGRESS_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isEqualTo(MAX_ATTEMPTS);
    }

    @Test
    @Sql({SrsTestData.Fixtures.IN_PROGRESS_SESSION, SrsTestData.Fixtures.LAST_LINE_ATTEMPT})
    void submitAttempt_whenAlreadyAnsweredCorrectly() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-last-line-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/sub-item-already-answered"))
                .andExpect(jsonPath("$.detail").value("Sub-item %s is already answered correctly in session %s"
                        .formatted(LINE_3_ID, IN_PROGRESS_SESSION_ID)));

        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.LastLineAttemptWithHint.build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * Attempts are counted per session, so the line can be answered again when the dialogue is repeated.
     */
    @Test
    @Sql({SrsTestData.Fixtures.PREVIOUS_SESSION, SrsTestData.Fixtures.IN_PROGRESS_SESSION})
    void submitAttempt_whenAnsweredCorrectlyInPreviousSession() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptRecord.builder()
                        .withId(attemptId)
                        .withContentSubItemId(LINE_1_ID)
                        .withAnswerType(AnswerType.TEXT)
                        .withAnswerText("Բարեւ ձեզ")
                        .withUsedHint(false)
                        .withRawQuality(5)
                        .withQuality(5)
                        .withCorrect(true)
                        .withEvaluatedAt(NOW)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_forOtherSpeakersLine() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-second-line-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/sub-item-not-in-session"))
                .andExpect(jsonPath("$.detail").value("Sub-item %s is not part of session %s".formatted(LINE_2_ID, IN_PROGRESS_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.COMPLETED_SESSION)
    void submitAttempt_whenSessionCompleted() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.COMPLETED_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-second-line-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-completed"))
                .andExpect(jsonPath("$.detail").value("Session %s is already completed".formatted(COMPLETED_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isEqualTo(1);
    }

    @Test
    @Sql({SrsTestData.Fixtures.OTHER_USER_LEARNING_ENROLMENT, SrsTestData.Fixtures.OTHER_USER_SESSION})
    void submitAttempt_whenSessionOwnedByOtherUser() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.OTHER_USER_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-not-found"))
                .andExpect(jsonPath("$.detail").value("Exercise session %s not found".formatted(OTHER_USER_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withoutAnswerText() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-without-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("must not be blank")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withEmptyAnswerTextReturnsAllErrorsOfTheField() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-empty-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']")
                        .value(Matchers.contains("must not be blank", "size must be between 1 and 1000")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withBlankAnswerText() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-blank-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("must not be blank")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withTooLongAnswerText() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-too-long-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("size must be between 1 and 1000")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withHintOnCompletelyWrongAnswerKeepsQualityAtZero() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-with-hint-completely-wrong-answer-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quality").value(0))
                .andExpect(jsonPath("$.correct").value(false));
    }

    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withUnknownAnswerType() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-unknown-answer-type-request.json")))
                .andExpect(status().isBadRequest());

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    /**
     * The evaluator never returns such a grade, so the only way to simulate this bug is to stub it.
     */
    @Test
    @Sql(SrsTestData.Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_whenOurGradeIsOutOfRangeReturnsServerError(CapturedOutput output) throws Exception {
        doReturn(new Evaluation(6, false)).when(typingAnswerEvaluator).evaluate(any(), any());

        mockMvc.perform(post(ATTEMPTS_ENDPOINT, SrsTestData.IN_PROGRESS_SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Sorry, we could not fulfill your request please try again later"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());

        assertThat(testExerciseAttemptRepository.count()).isZero();
        assertThat(output).contains("Tried to save an invalid entity").contains("rawQuality");
    }

}
