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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import static com.blbulyandavbulyan.larm.dao.entities.LazyLoadingStringConstants.LAZY_LOADING;

/**
 * One answer the user gave for one line in an {@link ExerciseSession}.
 *
 * <p>The user can retry a line. Every try is a separate row, and all of them count: the line's grade is their average.
 *
 * <p>The grade fields and the flags are wrappers and not primitives on purpose: a forgotten value must fail, not be saved as
 * 0 or false.
 */
@Entity
@Table(name = "exercise_attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private ExerciseSession session;

    /**
     * The line which was answered.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dialogue_phrase_id", nullable = false)
    private DialoguePhrase dialoguePhrase;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "answer_type", nullable = false)
    private AnswerType answerType;

    @Column(name = "answer_text")
    private String answerText;

    @NotNull
    @Column(name = "used_hint", nullable = false)
    private Boolean usedHint;

    /**
     * Grade of the answer itself from 0 (wrong) to 5 (perfect), before the penalty for using a hint.
     */
    @NotNull
    @Min(0)
    @Max(5)
    @Column(name = "raw_quality", nullable = false)
    private Integer rawQuality;

    /**
     * Final grade from 0 to 5, after the penalty for using a hint. This is the one used for scheduling.
     */
    @NotNull
    @Min(0)
    @Max(5)
    @Column(name = "quality", nullable = false)
    private Integer quality;

    /**
     * True only if the answer matched the expected text, ignoring case and punctuation. Using a hint does not change it.
     */
    @NotNull
    @Column(name = "correct", nullable = false)
    private Boolean correct;

    @Column(name = "evaluated_at", nullable = false)
    private Instant evaluatedAt;

    /**
     * Id of the part of the content which was answered (the line).
     */
    public UUID getContentSubItemId() {
        return dialoguePhrase.getId();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExerciseAttempt that)) {
            return false;
        }
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return "ExerciseAttempt".hashCode();
    }

    @Override
    public String toString() {
        return ("ExerciseAttempt{id=%s, session=%s, dialoguePhrase=%s, answerType=%s, answerText=%s, usedHint=%s, "
                + "rawQuality=%d, quality=%d, correct=%s, evaluatedAt=%s}")
                .formatted(id, LAZY_LOADING, LAZY_LOADING, answerType, answerText, usedHint,
                        rawQuality, quality, correct, evaluatedAt);
    }
}
