package com.blbulyandavbulyan.larm.dao.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import static com.blbulyandavbulyan.larm.dao.entities.LazyLoadingStringConstants.LAZY_LOADING;

/**
 * Remembers when the user should practise something again, and how well they know it so far.
 *
 * <p>It is not a flashcard with a question and an answer, it only holds the schedule. One enrolment has several cards,
 * one per exercise type and role. For a dialogue between Anna and Aram there is a card for typing Anna's lines and
 * another one for typing Aram's, because the user can know one role well and the other one badly.
 *
 * <p>The schedule fields are wrappers and not primitives on purpose: a forgotten value must fail, not be saved as 0.
 *
 * <p>The card is updated by the SM-2 algorithm each time an {@link ExerciseSession} is completed.
 */
@Entity
@Table(name = "learning_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningCard {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learning_enrolment_id", nullable = false)
    private LearningEnrolment learningEnrolment;

    @Enumerated(EnumType.STRING)
    @Column(name = "exercise_type", nullable = false)
    private ExerciseType exerciseType;

    /**
     * The speaker whose lines the user practises, null if the content has no speakers.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "speaker_id")
    private DialogueSpeaker speaker;

    @Column(name = "next_review_at", nullable = false)
    private Instant nextReviewAt;

    /**
     * Days between the last review and the next one, 0 if the card was never reviewed.
     */
    @NotNull
    @Min(0)
    @Column(name = "interval_days", nullable = false)
    private Integer intervalDays;

    /**
     * How fast the interval grows: after the first two successful reviews it is multiplied by this number.
     * Starts at 2.5, goes up after a perfect review and down after a barely passed one, but never below 1.3.
     */
    @NotNull
    @DecimalMin("1.3")
    @Column(name = "ease_factor", nullable = false)
    private Double easeFactor;

    /**
     * Successful reviews in a row, goes back to 0 after a failed one.
     */
    @NotNull
    @Min(0)
    @Column(name = "repetition_count", nullable = false)
    private Integer repetitionCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Id of the part of the content which is practised (the speaker), null if the content has no such parts.
     */
    public @Nullable UUID getVariantId() {
        return speaker == null ? null : speaker.getId();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LearningCard that)) {
            return false;
        }
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return "LearningCard".hashCode();
    }

    @Override
    public String toString() {
        return ("LearningCard{id=%s, learningEnrolment=%s, exerciseType=%s, speaker=%s, nextReviewAt=%s, intervalDays=%d, "
                + "easeFactor=%s, repetitionCount=%d, createdAt=%s, updatedAt=%s}")
                .formatted(id, LAZY_LOADING, exerciseType, LAZY_LOADING, nextReviewAt, intervalDays,
                        easeFactor, repetitionCount, createdAt, updatedAt);
    }
}
