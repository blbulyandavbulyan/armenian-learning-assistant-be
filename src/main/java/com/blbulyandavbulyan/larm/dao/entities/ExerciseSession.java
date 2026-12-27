package com.blbulyandavbulyan.larm.dao.entities;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.blbulyandavbulyan.larm.dao.entities.LazyLoadingStringConstants.LAZY_LOADING;

/**
 * One run through a {@link LearningCard}, for example the dictation of all Anna's lines once.
 *
 * <p>The user can leave in the middle and come back later: a card has at most one unfinished session, and starting it
 * again returns that session. It can be completed only when every line has at least one {@link ExerciseAttempt}.
 * Completing it calculates the score and schedules the next review of the card.
 */
@Entity
@Table(name = "exercise_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseSession {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learning_card_id", nullable = false)
    private LearningCard learningCard;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * Overall result from 0 to 100, null until the session is completed.
     */
    @Min(0)
    @Max(100)
    @Column(name = "aggregate_score")
    private Integer aggregateScore;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    /**
     * Read side only: new attempts are saved through their own repository, so that saving one never loads the others.
     */
    @OneToMany(mappedBy = "session")
    @OrderBy("evaluatedAt ASC, id ASC")
    @Builder.Default
    private List<ExerciseAttempt> attempts = new ArrayList<>();

    public boolean isCompleted() {
        return completedAt != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExerciseSession that)) {
            return false;
        }
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return "ExerciseSession".hashCode();
    }

    @Override
    public String toString() {
        return "ExerciseSession{id=%s, learningCard=%s, userId=%s, aggregateScore=%s, startedAt=%s, completedAt=%s, attempts=%s}"
                .formatted(id, LAZY_LOADING, userId, aggregateScore, startedAt, completedAt, LAZY_LOADING);
    }
}
