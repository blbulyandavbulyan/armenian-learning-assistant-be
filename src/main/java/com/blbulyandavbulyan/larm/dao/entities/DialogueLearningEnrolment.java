package com.blbulyandavbulyan.larm.dao.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * "I am studying this dialogue". A user can have only one for the same dialogue.
 */
@Entity
@DiscriminatorValue("DIALOGUE")
@Getter
@Setter
@NoArgsConstructor
public class DialogueLearningEnrolment extends LearningEnrolment {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dialogue_id")
    private Dialogue dialogue;

    public DialogueLearningEnrolment(UUID userId, Dialogue dialogue, Instant enrolledAt) {
        super(LearnableContentType.DIALOGUE, userId, enrolledAt);
        this.dialogue = dialogue;
    }

    @Override
    public UUID getLearnableContentId() {
        return dialogue.getId();
    }
}
