package com.blbulyandavbulyan.larm.api.learning;

import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.JsonComparators;
import com.blbulyandavbulyan.larm.SqlScripts;
import com.blbulyandavbulyan.larm.TestTime;
import com.blbulyandavbulyan.larm.dialogue.DialogueLearnableContentResolver;
import com.blbulyandavbulyan.larm.dialogue.dao.DialogueMother;
import com.blbulyandavbulyan.larm.learning.dao.LearningEnrolmentMother;
import com.blbulyandavbulyan.larm.learning.dao.TestLearningCardRepository;
import com.blbulyandavbulyan.larm.learning.dao.TestLearningEnrolmentRepository;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningEnrolmentRecord;
import com.blbulyandavbulyan.larm.security.WithMockDatabaseUser;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.json.JsonCompareMode;

import static com.blbulyandavbulyan.larm.TestUtils.readResourceToString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Sql({SqlScripts.DIALOGUE, SqlScripts.TEST_USER})
@WithMockDatabaseUser
class LearningEnrolmentsControllerIT extends BaseIT {

    interface RequestMapping {
        String LEARNING_ENROLMENTS = "/learning-enrolments";
        String LEARNING_ENROLMENT = "/learning-enrolments/{learningEnrolmentId}";
        String LEARNING_ENROLMENT_CARDS = "/learning-enrolments/{learningEnrolmentId}/cards";
    }

    @Autowired
    private TestLearningEnrolmentRepository testLearningEnrolmentRepository;

    @Autowired
    private TestLearningCardRepository testLearningCardRepository;

    @MockitoSpyBean
    private DialogueLearnableContentResolver dialogueLearnableContentResolver;

    @Test
    void enrol() throws Exception {
        String response = mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-request.json")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", Matchers.notNullValue()))
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-response.json"),
                        JsonComparators.STRICT_ORDER))
                .andReturn().getResponse().getContentAsString();

        UUID learningEnrolmentId = UUID.fromString(JsonPath.read(response, "$.id"));

        assertThat(testLearningEnrolmentRepository.count()).isEqualTo(1);
        learningEnrolmentRecordAssertHelper.assertThatLearningEnrolmentWithId(learningEnrolmentId)
                .get()
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .ignoringFields("cards.id")
                .isEqualTo(LearningEnrolmentMother.NewLearningEnrolment.builder().withId(learningEnrolmentId).build());
    }

    @Test
    @Sql(SqlScripts.EXCLUDED_LEARNING_ENROLMENT)
    void enrol_whenExcluded() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-already-enrolled-response.json"),
                        JsonCompareMode.STRICT));

        assertThatStoredLearningEnrolmentIsEqualTo(LearningEnrolmentMother.ActiveLearningEnrolment.build());
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void enrol_whenAlreadyActive() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-already-enrolled-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testLearningEnrolmentRepository.count()).isEqualTo(1);
        assertThatStoredLearningEnrolmentIsEqualTo(LearningEnrolmentMother.ActiveLearningEnrolment.build());
    }

    @Test
    void enrol_whenLearnableContentNotFound() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-unknown-learnable-content-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/learnable-content-not-found"))
                .andExpect(jsonPath("$.detail").value("Learnable content 00000000-0000-0000-0000-000000000000 of type DIALOGUE not found"));

        assertThat(testLearningEnrolmentRepository.count()).isZero();
        assertThat(testLearningCardRepository.count()).isZero();
    }

    /**
     * Dialogues support every exercise type there is so far, so the supported types have to be stubbed to get this error.
     */
    @Test
    void enrol_withUnsupportedExerciseType() throws Exception {
        doReturn(Set.of()).when(dialogueLearnableContentResolver).supportedExerciseTypes();

        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-unsupported-exercise-type-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testLearningEnrolmentRepository.count()).isZero();
        assertThat(testLearningCardRepository.count()).isZero();
    }

    @Test
    void enrol_withMissingFields() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-missing-fields-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-missing-fields-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testLearningEnrolmentRepository.count()).isZero();
        assertThat(testLearningCardRepository.count()).isZero();
    }

    @Test
    void enrol_withEmptyExerciseTypes() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-empty-exercise-types-request.json")))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/enrol/enrol-empty-exercise-types-response.json"),
                        JsonCompareMode.STRICT));

        assertThat(testLearningEnrolmentRepository.count()).isZero();
        assertThat(testLearningCardRepository.count()).isZero();
    }

    /**
     * Rejected while the JSON is parsed, before the validation, so there is no response body.
     */
    @Test
    void enrol_withNullExerciseType() throws Exception {
        mockMvc.perform(post(RequestMapping.LEARNING_ENROLMENTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readResourceToString("/requests/learning-enrolments/enrol/enrol-null-exercise-type-request.json")))
                .andExpect(status().isBadRequest());

        assertThat(testLearningEnrolmentRepository.count()).isZero();
        assertThat(testLearningCardRepository.count()).isZero();
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void exclude() throws Exception {
        mockMvc.perform(delete(RequestMapping.LEARNING_ENROLMENT, LearningEnrolmentMother.ActiveLearningEnrolment.ID))
                .andExpect(status().isNoContent());

        assertThatStoredLearningEnrolmentIsEqualTo(LearningEnrolmentMother.ActiveLearningEnrolment.builder().withExcludedAt(TestTime.NOW).build());
    }

    @Test
    @Sql(SqlScripts.OTHER_USER_LEARNING_ENROLMENT)
    void exclude_whenOwnedByOtherUser() throws Exception {
        mockMvc.perform(delete(RequestMapping.LEARNING_ENROLMENT, LearningEnrolmentMother.OtherUserLearningEnrolment.ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s not found"
                        .formatted(LearningEnrolmentMother.OtherUserLearningEnrolment.ID)));

        assertThatStoredLearningEnrolmentIsEqualTo(LearningEnrolmentMother.OtherUserLearningEnrolment.build());
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void findByContent() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENTS)
                        .param("learnableContentId", DialogueMother.PersistedDialogue.ID.toString())
                        .param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/find/find-by-content-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.EXCLUDED_LEARNING_ENROLMENT)
    void findByContent_whenExcluded() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENTS)
                        .param("learnableContentId", DialogueMother.PersistedDialogue.ID.toString())
                        .param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/active-learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail")
                        .value("No active learning enrolment for learnable content %s of type DIALOGUE"
                                .formatted(DialogueMother.PersistedDialogue.ID)));
    }

    @Test
    @Sql(SqlScripts.OTHER_USER_LEARNING_ENROLMENT)
    void findByContent_whenNotEnrolled() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENTS)
                        .param("learnableContentId", DialogueMother.PersistedDialogue.ID.toString())
                        .param("learnableContentType", "DIALOGUE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/active-learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail")
                        .value("No active learning enrolment for learnable content %s of type DIALOGUE"
                                .formatted(DialogueMother.PersistedDialogue.ID)));
    }

    @Test
    @Sql(SqlScripts.ACTIVE_LEARNING_ENROLMENT)
    void getCards() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENT_CARDS, LearningEnrolmentMother.ActiveLearningEnrolment.ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readResourceToString("/responses/learning-enrolments/cards/get-cards-response.json"),
                        JsonCompareMode.STRICT));
    }

    @Test
    @Sql(SqlScripts.OTHER_USER_LEARNING_ENROLMENT)
    void getCards_whenOwnedByOtherUser() throws Exception {
        mockMvc.perform(get(RequestMapping.LEARNING_ENROLMENT_CARDS, LearningEnrolmentMother.OtherUserLearningEnrolment.ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/learning-enrolment-not-found"))
                .andExpect(jsonPath("$.detail").value("Learning enrolment %s not found"
                        .formatted(LearningEnrolmentMother.OtherUserLearningEnrolment.ID)));
    }

    private void assertThatStoredLearningEnrolmentIsEqualTo(LearningEnrolmentRecord expected) {
        learningEnrolmentRecordAssertHelper.assertThatLearningEnrolmentWithId(expected.id())
                .get()
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(expected);
    }
}
