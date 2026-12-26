package com.blbulyandavbulyan.larm.learning.dao;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.TestTime;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dialogue.dao.DialogueMother;
import com.blbulyandavbulyan.larm.learning.dao.projections.LearningEnrolmentRecord;
import com.blbulyandavbulyan.larm.user.dao.UserMother;

public interface LearningEnrolmentMother {

    /**
     * Just created enrolment, without an id because the database generates it.
     */
    interface NewLearningEnrolment {
        LearnableContentType LEARNABLE_CONTENT_TYPE = LearnableContentType.DIALOGUE;
        Instant ENROLLED_AT = TestTime.NOW;

        static LearningEnrolmentRecord.LearningEnrolmentRecordBuilder builder() {
            return LearningEnrolmentRecord.builder()
                    .withUserId(UserMother.TestUser.ID)
                    .withLearnableContentType(LEARNABLE_CONTENT_TYPE)
                    .withLearnableContentId(DialogueMother.PersistedDialogue.ID)
                    .withEnrolledAt(ENROLLED_AT)
                    .withCards(Set.of(LearningCardMother.NewCardA.build(), LearningCardMother.NewCardB.build()));
        }

        static LearningEnrolmentRecord build() {
            return NewLearningEnrolment.builder().build();
        }
    }

    /**
     * Enrolment from insert-active-learning-enrolment.sql.
     */
    interface ActiveLearningEnrolment {
        UUID ID = UUID.fromString("1a1a1a1a-0000-0000-0000-000000000001");
        LearnableContentType LEARNABLE_CONTENT_TYPE = LearnableContentType.DIALOGUE;
        Instant ENROLLED_AT = Instant.parse("2026-08-01T09:00:00Z");

        static LearningEnrolmentRecord.LearningEnrolmentRecordBuilder builder() {
            return LearningEnrolmentRecord.builder()
                    .withId(ID)
                    .withUserId(UserMother.TestUser.ID)
                    .withLearnableContentType(LEARNABLE_CONTENT_TYPE)
                    .withLearnableContentId(DialogueMother.PersistedDialogue.ID)
                    .withEnrolledAt(ENROLLED_AT)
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
        UUID ID = UUID.fromString("1a1a1a1a-0000-0000-0000-000000000002");
        LearnableContentType LEARNABLE_CONTENT_TYPE = LearnableContentType.DIALOGUE;
        Instant ENROLLED_AT = Instant.parse("2026-08-02T09:00:00Z");

        static LearningEnrolmentRecord.LearningEnrolmentRecordBuilder builder() {
            return LearningEnrolmentRecord.builder()
                    .withId(ID)
                    .withUserId(UserMother.OtherUser.ID)
                    .withLearnableContentType(LEARNABLE_CONTENT_TYPE)
                    .withLearnableContentId(DialogueMother.PersistedDialogue.ID)
                    .withEnrolledAt(ENROLLED_AT)
                    .withCards(Set.of(LearningCardMother.OtherUserCardA.build(), LearningCardMother.OtherUserCardB.build()));
        }

        static LearningEnrolmentRecord build() {
            return OtherUserLearningEnrolment.builder().build();
        }
    }
}
