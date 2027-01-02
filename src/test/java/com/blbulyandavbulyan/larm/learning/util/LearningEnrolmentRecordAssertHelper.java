package com.blbulyandavbulyan.larm.learning.util;

import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.learning.dao.TestLearningCardRepository;
import com.blbulyandavbulyan.larm.learning.dao.TestLearningEnrolmentRepository;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningEnrolmentRecord;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.OptionalAssert;
import org.springframework.boot.test.context.TestComponent;

@TestComponent
@RequiredArgsConstructor
public class LearningEnrolmentRecordAssertHelper {

    private final TestLearningEnrolmentRepository testLearningEnrolmentRepository;

    private final TestLearningCardRepository testLearningCardRepository;

    /**
     * The enrolment together with all its cards.
     */
    public OptionalAssert<LearningEnrolmentRecord> assertThatLearningEnrolmentWithId(UUID learningEnrolmentId) {
        return Assertions.assertThat(testLearningEnrolmentRepository.findById(learningEnrolmentId)
                .map(enrolment -> new LearningEnrolmentRecord(enrolment, findCards(learningEnrolmentId))));
    }

    private List<LearningCard> findCards(UUID learningEnrolmentId) {
        return testLearningCardRepository.findAllEagerly().stream()
                .filter(card -> card.getLearningEnrolment().getId().equals(learningEnrolmentId))
                .toList();
    }
}
