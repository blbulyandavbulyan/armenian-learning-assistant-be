package com.blbulyandavbulyan.larm.dialogue.dao;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.phrase.dao.PhraseMother;
import com.blbulyandavbulyan.larm.phrase.dao.projections.DialogueSpeakerRecord;
import com.blbulyandavbulyan.larm.phrase.dao.projections.PhraseRecord;

public interface DialogueSpeakerMother {

    interface DefaultDialogueSpeaker1 {
        UUID ID = UUID.fromString("22222222-2222-2222-2222-222222222221");

        static Builder builder() {
            return DialogueSpeakerMother.builder()
                    .withId(ID)
                    .withNamePhrase(PhraseMother.DialogueSpeaker1NamePhrase.build());
        }

        static DialogueSpeakerRecord build() {
            return DefaultDialogueSpeaker1.builder().build();
        }
    }

    interface DefaultDialogueSpeaker2 {
        UUID ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

        static Builder builder() {
            return DialogueSpeakerMother.builder()
                    .withId(ID)
                    .withNamePhrase(PhraseMother.DialogueSpeaker2NamePhrase.build());
        }

        static DialogueSpeakerRecord build() {
            return DefaultDialogueSpeaker2.builder().build();
        }
    }

    interface RealisticDialogueSpeaker1 {
        UUID ID = UUID.fromString("32222222-2222-2222-2222-222222222221");

        static Builder builder() {
            return DialogueSpeakerMother.builder()
                    .withId(ID)
                    .withNamePhrase(PhraseMother.RealisticDialogueSpeaker1NamePhrase.build());
        }

        static DialogueSpeakerRecord build() {
            return RealisticDialogueSpeaker1.builder().build();
        }
    }

    interface RealisticDialogueSpeaker2 {
        UUID ID = UUID.fromString("32222222-2222-2222-2222-222222222222");

        static Builder builder() {
            return DialogueSpeakerMother.builder()
                    .withId(ID)
                    .withNamePhrase(PhraseMother.RealisticDialogueSpeaker2NamePhrase.build());
        }

        static DialogueSpeakerRecord build() {
            return RealisticDialogueSpeaker2.builder().build();
        }
    }

    /**
     * Speaker of the first and the last line in insert-dialogue.sql.
     */
    interface PersistedDialogueSpeakerA {
        UUID ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    }

    /**
     * Speaker of the second line in insert-dialogue.sql.
     */
    interface PersistedDialogueSpeakerB {
        UUID ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    }

    /**
     * Speaker who asks the question in insert-dialogue-with-question.sql.
     */
    interface AskingSpeaker {
        UUID ID = UUID.fromString("d2d2d2d2-0000-0000-0000-000000000001");
    }

    /**
     * Speaker who says the same phrase twice in insert-dialogue-with-repeated-phrase.sql.
     */
    interface RepeatingSpeaker {
        UUID ID = UUID.fromString("e2e2e2e2-0000-0000-0000-000000000001");
    }

    static Builder builder() {
        return new Builder();
    }

    class Builder {
        private UUID id;
        private PhraseRecord namePhrase;
        private Instant createdAt;

        public Builder withId(UUID id) {
            this.id = id;
            return this;
        }

        public Builder withNamePhrase(PhraseRecord namePhrase) {
            this.namePhrase = namePhrase;
            return this;
        }

        public DialogueSpeakerRecord build() {
            return new DialogueSpeakerRecord(id, namePhrase, createdAt);
        }
    }
}
