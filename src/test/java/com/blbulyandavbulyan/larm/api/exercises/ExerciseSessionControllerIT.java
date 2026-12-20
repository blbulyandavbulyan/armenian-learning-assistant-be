package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.dao.entities.AnswerType;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseAttemptMother;
import com.blbulyandavbulyan.larm.exercise.dao.ExerciseSessionMother;
import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseAttemptRepository;
import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseSessionRepository;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseAttemptRecord;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import com.blbulyandavbulyan.larm.exercise.evaluation.Evaluation;
import com.blbulyandavbulyan.larm.exercise.evaluation.TypingAnswerEvaluator;
import com.blbulyandavbulyan.larm.learning.dao.LearningCardMother;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.blbulyandavbulyan.larm.srs.SrsTestData.Fixtures;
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
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.ResultActions;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.CARD_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.COMPLETED_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.IN_PROGRESS_SESSION_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LEARNING_ENROLMENT_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_1_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_2_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LINE_3_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_CARD_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_SESSION_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({Fixtures.DIALOGUE, Fixtures.TEST_USER, Fixtures.ACTIVE_LEARNING_ENROLMENT})
@WithMockDatabaseUser
@ExtendWith(OutputCaptureExtension.class)
class ExerciseSessionControllerIT extends BaseIT {

    interface RequestMapping {
        String SESSIONS = "/exercises/sessions";
        String SESSION = "/exercises/sessions/{sessionId}";
        String ATTEMPTS = "/exercises/sessions/{sessionId}/attempts";
        String COMPLETE = "/exercises/sessions/{sessionId}/complete";
    }

    private static final int MAX_ATTEMPTS = 5;

    @Autowired
    private TestExerciseSessionRepository testExerciseSessionRepository;

    @Autowired
    private TestExerciseAttemptRepository testExerciseAttemptRepository;

    @MockitoSpyBean
    private TypingAnswerEvaluator typingAnswerEvaluator;

    // ======================== start ========================

    @Test
    void startSession() throws Exception {
        String response = startSessionFor(CARD_A_ID)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/start/start-session-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID sessionId = UUID.fromString(JsonPath.read(response, "$.sessionId"));
        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.NewSession.builder(NOW).withId(sessionId).build());
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void startSession_whenSessionInProgress() throws Exception {
        startSessionFor(CARD_A_ID)
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/start/start-session-in-progress-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testExerciseSessionRepository.count()).isEqualTo(1);
    }

    @Test
    @Sql(Fixtures.EXCLUDE_ACTIVE_LEARNING_ENROLMENT)
    void startSession_whenLearningEnrolmentExcluded() throws Exception {
        startSessionFor(CARD_A_ID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-excluded"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s is excluded".formatted(LEARNING_ENROLMENT_ID)));

        assertThat(testExerciseSessionRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.OTHER_USER_LEARNING_ENROLMENT)
    void startSession_whenCardOwnedByOtherUser() throws Exception {
        startSessionFor(OTHER_USER_CARD_A_ID)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/learning-card-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning card %s not found".formatted(OTHER_USER_CARD_A_ID)));

        assertThat(testExerciseSessionRepository.count()).isZero();
    }

    // ======================== attempts ========================

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt() throws Exception {
        // ligature "և" and lower case are accepted for "Բարեւ ձեզ"
        String response = submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "բարև ձեզ")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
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
                .build());
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withWrongAnswer() throws Exception {
        String response = submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_3_ID, false, "Ահա")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-wrong-answer-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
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
                .build());
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withHint() throws Exception {
        String response = submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_3_ID, true, "Ահա, խնդրեմ")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-with-hint-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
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
                .build());
    }

    /**
     * The other line has an attempt too, which must not be counted.
     */
    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.FAILED_ATTEMPTS})
    void submitAttempt_whenRetryingAfterWrongAnswer() throws Exception {
        String response = submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "Բարեւ ձեզ")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/exercises/session/attempt/submit-attempt-retry-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID attemptId = UUID.fromString(JsonPath.read(response, "$.attemptId"));
        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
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
                .build());
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_whenAttemptLimitReached() throws Exception {
        for (int attemptNumber = 1; attemptNumber <= MAX_ATTEMPTS; attemptNumber++) {
            submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "Բարև")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.attemptNumber").value(attemptNumber))
                    .andExpect(jsonPath("$.maxAttempts").value(MAX_ATTEMPTS));
        }

        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "Բարեւ ձեզ")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/attempt-limit-reached"))
                .andExpect(jsonPath("$.detail").value("All %d attempts for sub-item %s in session %s are used"
                        .formatted(MAX_ATTEMPTS, LINE_1_ID, IN_PROGRESS_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isEqualTo(MAX_ATTEMPTS);
    }

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.LAST_LINE_ATTEMPT})
    void submitAttempt_whenAlreadyAnsweredCorrectly() throws Exception {
        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_3_ID, false, "Ահա, խնդրեմ")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/sub-item-already-answered"))
                .andExpect(jsonPath("$.detail").value("Sub-item %s is already answered correctly in session %s"
                        .formatted(LINE_3_ID, IN_PROGRESS_SESSION_ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.builder()
                .withAttempts(Set.of(ExerciseAttemptMother.LastLineAttemptWithHint.build()))
                .build());
    }

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.PERFECT_ATTEMPTS})
    void submitAttempt_inNextSessionStartsCountingAgain() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk());
        String nextSession = startSessionFor(CARD_A_ID)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        submitTextAttempt(UUID.fromString(JsonPath.read(nextSession, "$.sessionId")), LINE_1_ID, false, "Բարեւ ձեզ")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptNumber").value(1));
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_forOtherSpeakersLine() throws Exception {
        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_2_ID, false, "Բարեւ ձեզ, խնդրում եմ մեկ հաց:")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/sub-item-not-in-session"))
                .andExpect(jsonPath("$.detail").value("Sub-item %s is not part of session %s".formatted(LINE_2_ID, IN_PROGRESS_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.COMPLETED_SESSION)
    void submitAttempt_whenSessionCompleted() throws Exception {
        submitTextAttempt(COMPLETED_SESSION_ID, LINE_2_ID, false, "Բարեւ ձեզ, խնդրում եմ մեկ հաց:")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-completed"))
                .andExpect(jsonPath("$.detail").value("Session %s is already completed".formatted(COMPLETED_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isEqualTo(1);
    }

    @Test
    @Sql({Fixtures.OTHER_USER_LEARNING_ENROLMENT, Fixtures.OTHER_USER_SESSION})
    void submitAttempt_whenSessionOwnedByOtherUser() throws Exception {
        submitTextAttempt(OTHER_USER_SESSION_ID, LINE_1_ID, false, "Բարեւ ձեզ")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-not-found"))
                .andExpect(jsonPath("$.detail").value("Exercise session %s not found".formatted(OTHER_USER_SESSION_ID)));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withoutAnswerText() throws Exception {
        postAttempt(IN_PROGRESS_SESSION_ID,
                """
                {"contentSubItemId": "%s", "usedHint": false, "answer": {"type": "TEXT"}}
                """.formatted(LINE_1_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("must not be blank")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withEmptyAnswerTextReturnsAllErrorsOfTheField() throws Exception {
        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']")
                        .value(Matchers.contains("must not be blank", "size must be between 1 and 1000")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withBlankAnswerText() throws Exception {
        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("must not be blank")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withTooLongAnswerText() throws Exception {
        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "ա".repeat(1001))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['answer.text']").value(Matchers.contains("size must be between 1 and 1000")));

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withHintOnCompletelyWrongAnswerKeepsQualityAtZero() throws Exception {
        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, true, "xyz")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quality").value(0))
                .andExpect(jsonPath("$.correct").value(false));
    }

    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_withUnknownAnswerType() throws Exception {
        postAttempt(IN_PROGRESS_SESSION_ID,
                """
                {"contentSubItemId": "%s", "usedHint": false, "answer": {"type": "AUDIO", "assetId": "%s"}}
                """.formatted(LINE_1_ID, UUID.randomUUID()))
                .andExpect(status().isBadRequest());

        assertThat(testExerciseAttemptRepository.count()).isZero();
    }

    /**
     * The evaluator never returns such a grade, so the only way to simulate this bug is to stub it.
     */
    @Test
    @Sql(Fixtures.IN_PROGRESS_SESSION)
    void submitAttempt_whenOurGradeIsOutOfRangeReturnsServerError(CapturedOutput output) throws Exception {
        doReturn(new Evaluation(6, false)).when(typingAnswerEvaluator).evaluate(any(), any());

        submitTextAttempt(IN_PROGRESS_SESSION_ID, LINE_1_ID, false, "Բարեւ ձեզ")
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Sorry, we could not fulfill your request please try again later"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());

        assertThat(testExerciseAttemptRepository.count()).isZero();
        assertThat(output).contains("Tried to save an invalid entity").contains("rawQuality");
    }

    // ======================== recovery ========================

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.FIRST_LINE_ATTEMPTS})
    void getSession() throws Exception {
        mockMvc.perform(get(RequestMapping.SESSION, IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.LAST_LINE_ATTEMPT})
    void getSession_whenHintWasUsed() throws Exception {
        mockMvc.perform(get(RequestMapping.SESSION, IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-with-hint-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(Fixtures.COMPLETED_SESSION)
    void getSession_whenSessionCompleted() throws Exception {
        mockMvc.perform(get(RequestMapping.SESSION, COMPLETED_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/exercises/session/get/get-session-completed-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql({Fixtures.OTHER_USER_LEARNING_ENROLMENT, Fixtures.OTHER_USER_SESSION})
    void getSession_whenSessionOwnedByOtherUser() throws Exception {
        mockMvc.perform(get(RequestMapping.SESSION, OTHER_USER_SESSION_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-not-found"))
                .andExpect(jsonPath("$.detail").value("Exercise session %s not found".formatted(OTHER_USER_SESSION_ID)));
    }

    // ======================== complete ========================

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.FIRST_LINE_ATTEMPTS, Fixtures.LAST_LINE_ATTEMPT})
    void completeSession() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, IN_PROGRESS_SESSION_ID))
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
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.PERFECT_ATTEMPTS})
    void completeSession_withPerfectAnswersRaisesEaseFactor() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, IN_PROGRESS_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aggregateScore").value(100))
                .andExpect(jsonPath("$.cardUpdate.easeFactor").value(2.6));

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
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.FAILED_ATTEMPTS})
    void completeSession_withFailedAnswersResetsSchedule() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, IN_PROGRESS_SESSION_ID))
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
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.DELETE_FIRST_SPEAKER_LINES})
    void completeSession_whenNothingToAnswer() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, IN_PROGRESS_SESSION_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/nothing-to-answer"))
                .andExpect(jsonPath("$.detail").value("Session %s has nothing to answer".formatted(IN_PROGRESS_SESSION_ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.InProgressSession.build());
    }

    @Test
    @Sql({Fixtures.IN_PROGRESS_SESSION, Fixtures.FIRST_LINE_ATTEMPTS})
    void completeSession_whenSubItemsPending() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, IN_PROGRESS_SESSION_ID))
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
    @Sql(Fixtures.COMPLETED_SESSION)
    void completeSession_whenAlreadyCompleted() throws Exception {
        mockMvc.perform(post(RequestMapping.COMPLETE, COMPLETED_SESSION_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/exercise-session-completed"))
                .andExpect(jsonPath("$.detail").value("Session %s is already completed".formatted(COMPLETED_SESSION_ID)));

        assertThatStoredSessionIsEqualTo(ExerciseSessionMother.CompletedSession.build());
    }

    // ======================== helpers ========================

    private ResultActions startSessionFor(UUID learningCardId) throws Exception {
        return mockMvc.perform(post(RequestMapping.SESSIONS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                        {"learningCardId": "%s"}
                        """.formatted(learningCardId)));
    }

    private ResultActions submitTextAttempt(UUID sessionId, UUID subItemId, boolean usedHint, String text) throws Exception {
        return postAttempt(sessionId,
                """
                {"contentSubItemId": "%s", "usedHint": %s, "answer": {"type": "TEXT", "text": "%s"}}
                """.formatted(subItemId, usedHint, text));
    }

    private ResultActions postAttempt(UUID sessionId, String body) throws Exception {
        return mockMvc.perform(post(RequestMapping.ATTEMPTS, sessionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private void assertThatStoredSessionIsEqualTo(ExerciseSessionRecord expected) {
        exerciseSessionRecordAssertHelper.assertThatExerciseSessionWithId(expected.id())
                .get()
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(expected);
    }
}
