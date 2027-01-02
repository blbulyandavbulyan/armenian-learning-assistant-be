package com.blbulyandavbulyan.larm.api.exercises;

import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.dialogue.dao.DialoguePhraseMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseAttemptMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseAttemptRepository;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.exercise.evaluation.DictationAnswerEvaluator;
import com.blbulyandavbulyan.larm.exercise.evaluation.Evaluation;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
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
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER, SqlScripts.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
@ExtendWith(OutputCaptureExtension.class)
class ExercisesControllerSubmitAttemptIT extends BaseIT {
    private static final String ATTEMPTS_ENDPOINT = "/exercises/sessions/{sessionId}/attempts";

    private static final int MAX_ATTEMPTS = 5;

    @Autowired
    private TestExerciseAttemptRepository testExerciseAttemptRepository;

    @MockitoSpyBean
    private DictationAnswerEvaluator dictationAnswerEvaluator;

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewFirstLineCorrectAttempt.builder()
                        .withId(attemptId)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withWrongAnswer() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-wrong-answer-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-wrong-answer-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewLastLineWrongAttempt.builder()
                        .withId(attemptId)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * All words are correct, only the comma and the full stop are missing.
     */
    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withoutPunctuation() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-without-punctuation-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(
                        readResourceToString("/responses/exercises/session/attempt/submit-attempt-without-punctuation-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewLastLineWrongAttempt.builder()
                        .withId(attemptId)
                        .withAnswerText("Ահա խնդրեմ")
                        .withRawQuality(4)
                        .withQuality(4)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * Expected "Ե՞րբ ես գալիս, հիմա՞:", typed "Ե?րբ ես գալիս, հիմա՞:".
     */
    @Test
    @Sql({SqlScripts.DIALOGUE_WITH_QUESTION, SqlScripts.QUESTION_DIALOGUE_SESSION})
    void submitAttempt_withLatinQuestionMarkInsideWord() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.QuestionDialogueSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-latin-question-mark-inside-word-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(
                        readResourceToString("/responses/exercises/session/attempt/submit-attempt-latin-question-mark-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.QuestionDialogueSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewLatinQuestionMarkAttempt.builder()
                        .withId(attemptId)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * Expected "Ե՞րբ ես գալիս, հիմա՞:", typed "Ե՞րբ ես գալիս, հիմա?:".
     */
    @Test
    @Sql({SqlScripts.DIALOGUE_WITH_QUESTION, SqlScripts.QUESTION_DIALOGUE_SESSION})
    void submitAttempt_withLatinQuestionMarkAtTheEnd() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.QuestionDialogueSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-latin-question-mark-at-end-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(
                        readResourceToString("/responses/exercises/session/attempt/submit-attempt-latin-question-mark-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.QuestionDialogueSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewLatinQuestionMarkAttempt.builder()
                        .withId(attemptId)
                        .withAnswerText("Ե՞րբ ես գալիս, հիմա?:")
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withHint() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-with-hint-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-with-hint-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewLastLineAttemptWithHint.builder()
                        .withId(attemptId)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * The other line has an attempt too, which must not be counted.
     */
    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.FAILED_ATTEMPTS})
    void submitAttempt_whenRetryingAfterWrongAnswer() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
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
                        ExerciseAttemptMother.NewFirstLineCorrectAttempt.builder()
                                .withId(attemptId)
                                .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_whenAttemptLimitReached() throws Exception {
        for (int attemptNumber = 1; attemptNumber <= MAX_ATTEMPTS; attemptNumber++) {
            mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(readResourceToString(
                                    "/requests/exercises/session/attempt/submit-attempt-first-line-wrong-answer-request.json")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.attemptNumber").value(attemptNumber))
                    .andExpect(jsonPath("$.maxAttempts").value(MAX_ATTEMPTS));
        }

        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/attempt-limit-reached"))
                .andExpect(jsonPath("$.detail").value("All %d attempts for sub-item %s in session %s are used"
                        .formatted(MAX_ATTEMPTS, DialoguePhraseMother.PersistedDialoguePhrase1.ID, ExerciseSessionMother.InProgressSession.ID)));

        assertThat(testExerciseAttemptRepository.count()).isEqualTo(MAX_ATTEMPTS);
    }

    @Test
    @Sql({SqlScripts.IN_PROGRESS_SESSION, SqlScripts.LAST_LINE_ATTEMPT})
    void submitAttempt_whenAlreadyAnsweredCorrectly() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-last-line-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/sub-item-already-answered"))
                .andExpect(jsonPath("$.detail").value("Sub-item %s is already answered correctly in session %s"
                        .formatted(DialoguePhraseMother.PersistedDialoguePhrase3.ID, ExerciseSessionMother.InProgressSession.ID)));

        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.LastLineAttemptWithHint.build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * Attempts are counted per session, so the line can be answered again when the dialogue is repeated.
     */
    @Test
    @Sql({SqlScripts.PREVIOUS_SESSION, SqlScripts.IN_PROGRESS_SESSION})
    void submitAttempt_whenAnsweredCorrectlyInPreviousSession() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.NewFirstLineCorrectAttempt.builder()
                        .withId(attemptId)
                        .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * The speaker says "Բարեւ:" in two lines, the correct answer in the first one does not close the last one.
     */
    @Test
    @Sql({SqlScripts.DIALOGUE_WITH_REPEATED_PHRASE, SqlScripts.REPEATED_PHRASE_DIALOGUE_SESSION})
    void submitAttempt_withCorrectAnswerWhenSamePhraseAnsweredCorrectlyInAnotherLine() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.RepeatedPhraseDialogueSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-repeated-phrase-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(
                        readResourceToString("/responses/exercises/session/attempt/submit-attempt-repeated-phrase-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.RepeatedPhraseDialogueSession.builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.RepeatedPhraseFirstLineAttempt.build(),
                        ExerciseAttemptMother.NewRepeatedPhraseLastLineCorrectAttempt.builder()
                                .withId(attemptId)
                                .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    /**
     * The speaker says "Բարեւ:" in two lines, the first one keeps its grade 5 and the wrong answer in the last one gets its own grade.
     */
    @Test
    @Sql({SqlScripts.DIALOGUE_WITH_REPEATED_PHRASE, SqlScripts.REPEATED_PHRASE_DIALOGUE_SESSION})
    void submitAttempt_withWrongAnswerWhenSamePhraseAnsweredCorrectlyInAnotherLine() throws Exception {
        String response = mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.RepeatedPhraseDialogueSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-repeated-phrase-wrong-answer-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(
                        readResourceToString(
                                "/responses/exercises/session/attempt/submit-attempt-repeated-phrase-wrong-answer-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        ExerciseSessionRecord expected = ExerciseSessionMother.RepeatedPhraseDialogueSession.builder()
                .withAttempts(Set.of(
                        ExerciseAttemptMother.RepeatedPhraseFirstLineAttempt.build(),
                        ExerciseAttemptMother.NewRepeatedPhraseLastLineWrongAttempt.builder()
                                .withId(attemptId)
                                .build()))
                .build();
        exerciseSessionRecordAssertHelper.assertThatStoredSessionIsEqualTo(expected);
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_forOtherSpeakersLine() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-second-line-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/sub-item-not-in-session"))
                .andExpect(jsonPath("$.detail").value("Sub-item %s is not part of session %s"
                        .formatted(DialoguePhraseMother.PersistedDialoguePhrase2.ID, ExerciseSessionMother.InProgressSession.ID)));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.COMPLETED_SESSION)
    void submitAttempt_whenSessionCompleted() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.CompletedSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-second-line-request.json")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-completed"))
                .andExpect(jsonPath("$.detail").value("Session %s is already completed".formatted(ExerciseSessionMother.CompletedSession.ID)));

        assertThat(testExerciseAttemptRepository.count()).isEqualTo(1);
    }

    @Test
    @Sql({SqlScripts.OTHER_USER_LEARNING_ENROLMENT, SqlScripts.OTHER_USER_SESSION})
    void submitAttempt_whenSessionOwnedByOtherUser() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.OtherUserSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-not-found"))
                .andExpect(jsonPath("$.detail").value("Exercise session %s not found".formatted(ExerciseSessionMother.OtherUserSession.ID)));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withoutAnswerText() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-without-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("must not be blank")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withEmptyAnswerTextReturnsAllErrorsOfTheField() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-empty-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']")
                        .value(Matchers.contains("must not be blank", "size must be between 1 and 1000")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withBlankAnswerText() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-blank-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("must not be blank")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withTooLongAnswerText() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-too-long-answer-text-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("size must be between 1 and 1000")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withHintOnCompletelyWrongAnswerKeepsQualityAtZero() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString(
                                "/requests/exercises/session/attempt/submit-attempt-with-hint-completely-wrong-answer-request.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quality").value(0))
                .andExpect(jsonPath("$.correct").value(false));
    }

    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_withUnknownAnswerType() throws Exception {
        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-unknown-answer-type-request.json")))
                .andExpect(status().isBadRequest());

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    /**
     * The evaluator never returns such a grade, so the only way to simulate this bug is to stub it.
     */
    @Test
    @Sql(SqlScripts.IN_PROGRESS_SESSION)
    void submitAttempt_whenOurGradeIsOutOfRangeReturnsServerError(CapturedOutput output) throws Exception {
        doReturn(new Evaluation(6, false)).when(dictationAnswerEvaluator).evaluate(any(), any());

        mockMvc.perform(post(ATTEMPTS_ENDPOINT, ExerciseSessionMother.InProgressSession.ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/exercises/session/attempt/submit-attempt-request.json")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Sorry, we could not fulfill your request please try again later"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());

        assertThat(testExerciseAttemptRepository.count()).isZero();
        assertThat(output).contains("Tried to save an invalid entity").contains("rawQuality");
    }

}
