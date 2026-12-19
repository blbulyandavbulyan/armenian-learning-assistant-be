package com.blbulyandavbulyan.larm.learning.dao;

import java.time.Instant;
import java.util.Set;

import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningEnrolmentRecord;

import static com.blbulyandavbulyan.larm.srs.SrsTestData.DIALOGUE_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.LEARNING_ENROLMENT_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.OTHER_USER_LEARNING_ENROLMENT_ID;
import static com.blbulyandavbulyan.larm.srs.SrsTestData.TEST_USER_ID;

public interface LearningEnrolmentMother {

    /**
     * Just created enrolment, without an id because the database generates it.
     */
    interface NewLearningEnrolment {
        static LearningEnrolmentRecord.LearningEnrolmentRecordBuilder builder(Instant enrolledAt) {
            return LearningEnrolmentRecord.builder()
                    .withUserId(TEST_USER_ID)
                    .withLearnableContentType(LearnableContentType.DIALOGUE)
                    .withLearnableContentId(DIALOGUE_ID)
                    .withEnrolledAt(enrolledAt)
                    .withCards(Set.of(LearningCardMother.NewCardA.build(enrolledAt), LearningCardMother.NewCardB.build(enrolledAt)));
        }

        static LearningEnrolmentRecord build(Instant enrolledAt) {
            return NewLearningEnrolment.builder(enrolledAt).build();
        }
    }

    /**
     * Enrolment from insert-active-learning-enrolment.sql.
     */
    interface ActiveLearningEnrolment {
        static LearningEnrolmentRecord.LearningEnrolmentRecordBuilder builder() {
            return LearningEnrolmentRecord.builder()
                    .withId(LEARNING_ENROLMENT_ID)
                    .withUserId(TEST_USER_ID)
                    .withLearnableContentType(LearnableContentType.DIALOGUE)
                    .withLearnableContentId(DIALOGUE_ID)
                    .withEnrolledAt(Instant.parse("2026-08-01T09:00:00Z"))
                    .withCards(Set.of(LearningCardMother.CardA.build(), LearningCardMother.CardB.build()));
        }

        static LearningEnrolmentRecord build() {
            return ActiveLearningEnrolment.builder().build();
        }
    }

    /**
     * Enrolment from insert-other-user-learning-enrolment.sql.
     */
    interface OtherUserLearningEnrolment {
        static LearningEnrolmentRecord.LearningEnrolmentRecordBuilder builder() {
            return LearningEnrolmentRecord.builder()
                    .withId(OTHER_USER_LEARNING_ENROLMENT_ID)
                    .withUserId(OTHER_USER_ID)
                    .withLearnableContentType(LearnableContentType.DIALOGUE)
                    .withLearnableContentId(DIALOGUE_ID)
                    .withEnrolledAt(Instant.parse("2026-08-02T09:00:00Z"))
                    .withCards(Set.of(LearningCardMother.OtherUserCardA.build(), LearningCardMother.OtherUserCardB.build()));
        }

        static LearningEnrolmentRecord build() {
            return OtherUserLearningEnrolment.builder().build();
        }
    }
}
