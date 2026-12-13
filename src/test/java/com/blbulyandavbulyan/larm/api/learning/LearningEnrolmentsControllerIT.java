package com.blbulyandavbulyan.larm.api.learning;

import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.repository.LearningCardRepository;
import com.blbulyandavbulyan.larm.dao.repository.LearningEnrolmentRepository;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.blbulyandavbulyan.larm.srs.SrsTestData.Fixtures;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.CARD_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.CARD_B_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.DIALOGUE_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LEARNING_ENROLMENT_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_LEARNING_ENROLMENT_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.SPEAKER_A_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.SPEAKER_B_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.TEST_USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({Fixtures.DIALOGUE, Fixtures.TEST_USER})
@WithMockDatabaseUser
class LearningEnrolmentsControllerIT extends BaseIT {

    interface RequestMapping {
        String LEARNING_ENROLMENTS = "/learning-enrolments";
        String LEARNING_ENROLMENT = "/learning-enrolments/{learningEnrolmentId}";
        String LEARNING_ENROLMENT_CARDS = "/learning-enrolments/{learningEnrolmentId}/cards";
    }

    private static final String ENROL_DIALOGUE_REQUEST =
            """
            {"learnableContentId": "%s", "learnableContentType": "DIALOGUE"}
            """.formatted(DIALOGUE_ID);

    @Autowired
    private LearningEnrolmentRepository learningEnrolmentRepository;

    @Autowired
    private LearningCardRepository learningCardRepository;

    @Test
    void enrol() throws Exception {
        String response = mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ENROL_DIALOGUE_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID learningEnrolmentId = UUID.fromString(JsonPath.read(response, "$.id"));

        assertThat(learningEnrolmentRepository.findById(learningEnrolmentId)).hasValueSatisfying(enrolment -> {
            assertThat(enrolment.getUserId()).isEqualTo(TEST_USER_ID);
            assertThat(enrolment.getLearnableContentId()).isEqualTo(DIALOGUE_ID);
            assertThat(enrolment.getEnrolledAt()).isEqualTo(NOW);
            assertThat(enrolment.getExcludedAt()).isNull();
        });
        assertThat(learningCardRepository.findByLearningEnrolmentIdOrderByExerciseTypeAscSpeakerIdAsc(learningEnrolmentId))
                .extracting(LearningCard::getExerciseType, LearningCard::getVariantId, LearningCard::getNextReviewAt,
                        LearningCard::getIntervalDays, LearningCard::getEaseFactor, LearningCard::getRepetitionCount,
                        LearningCard::getCreatedAt, LearningCard::getUpdatedAt)
                .containsExactly(
                        tuple(ExerciseType.TYPING, SPEAKER_A_ID, NOW, 0, 2.5, 0, NOW, NOW),
                        tuple(ExerciseType.TYPING, SPEAKER_B_ID, NOW, 0, 2.5, 0, NOW, NOW));
    }

    @Test
    @Sql(Fixtures.EXCLUDED_LEARNING_ENROLMENT)
    void enrol_whenExcluded() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ENROL_DIALOGUE_REQUEST))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-already-enrolled-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(learningEnrolmentRepository.findById(LEARNING_ENROLMENT_ID)).hasValueSatisfying(enrolment ->
                assertThat(enrolment.getExcludedAt()).isNull());
        assertThatCardProgressIsUnchanged();
    }

    @Test
    @Sql(Fixtures.ACTIVE_LEARNING_ENROLMENT)
    void enrol_whenAlreadyActive() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ENROL_DIALOGUE_REQUEST))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-already-enrolled-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(learningEnrolmentRepository.count()).isEqualTo(1);
        assertThatCardProgressIsUnchanged();
    }

    @Test
    void enrol_whenLearnableContentNotFound() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"learnableContentId": "00000000-0000-0000-0000-000000000000", "learnableContentType": "DIALOGUE"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/learnable-content-not-found"))
                .andExpect(jsonPath("$.detail").value("Learnable content 00000000-0000-0000-0000-000000000000 of type DIALOGUE not found"));

        assertThat(learningEnrolmentRepository.count()).isZero();
        assertThat(learningCardRepository.count()).isZero();
    }

    @Test
    void enrol_withMissingFields() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        assertThat(learningEnrolmentRepository.count()).isZero();
    }

    @Test
    @Sql(Fixtures.ACTIVE_LEARNING_ENROLMENT)
    void exclude() throws Exception {
        mockMvc.perform(delete(RequestMapping.LEARNING_ENROLMENT, LEARNING_ENROLMENT_ID))
                .andExpect(status().isNoContent());

        assertThat(learningEnrolmentRepository.findById(LEARNING_ENROLMENT_ID)).hasValueSatisfying(enrolment ->
                assertThat(enrolment.getExcludedAt()).isEqualTo(NOW));
        assertThatCardProgressIsUnchanged();
    }

    @Test
    @Sql(Fixtures.OTHER_USER_LEARNING_ENROLMENT)
    void exclude_whenOwnedByOtherUser() throws Exception {
        mockMvc.perform(delete(RequestMapping.LEARNING_ENROLMENT, OTHER_USER_LEARNING_ENROLMENT_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s not found".formatted(OTHER_USER_LEARNING_ENROLMENT_ID)));

        assertThat(learningEnrolmentRepository.findById(OTHER_USER_LEARNING_ENROLMENT_ID)).hasValueSatisfying(enrolment ->
                assertThat(enrolment.getExcludedAt()).isNull());
    }

    @Test
    @Sql(Fixtures.ACTIVE_LEARNING_ENROLMENT)
    void findByContent() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENTS)
                        .param("learnableContentId", DIALOGUE_ID.toString())
                        .param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/find/find-by-content-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(Fixtures.EXCLUDED_LEARNING_ENROLMENT)
    void findByContent_whenExcluded() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENTS)
                        .param("learnableContentId", DIALOGUE_ID.toString())
                        .param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/active-learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail")
                        .value("No active learning enrolment for learnable content %s of type DIALOGUE".formatted(DIALOGUE_ID)));
    }

    @Test
    @Sql(Fixtures.OTHER_USER_LEARNING_ENROLMENT)
    void findByContent_whenNotEnrolled() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENTS)
                        .param("learnableContentId", DIALOGUE_ID.toString())
                        .param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/active-learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail")
                        .value("No active learning enrolment for learnable content %s of type DIALOGUE".formatted(DIALOGUE_ID)));
    }

    @Test
    @Sql(Fixtures.ACTIVE_LEARNING_ENROLMENT)
    void getCards() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENT_CARDS, LEARNING_ENROLMENT_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/cards/get-cards-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(Fixtures.OTHER_USER_LEARNING_ENROLMENT)
    void getCards_whenOwnedByOtherUser() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENT_CARDS, OTHER_USER_LEARNING_ENROLMENT_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s not found".formatted(OTHER_USER_LEARNING_ENROLMENT_ID)));
    }

    private void assertThatCardProgressIsUnchanged() {
        List<LearningCard> cards = learningCardRepository.findByLearningEnrolmentIdOrderByExerciseTypeAscSpeakerIdAsc(LEARNING_ENROLMENT_ID);
        assertThat(cards)
                .extracting(LearningCard::getId, LearningCard::getRepetitionCount, LearningCard::getIntervalDays,
                        LearningCard::getEaseFactor)
                .containsExactly(tuple(CARD_A_ID, 2, 6, 2.5), tuple(CARD_B_ID, 2, 6, 2.6));
    }
}
