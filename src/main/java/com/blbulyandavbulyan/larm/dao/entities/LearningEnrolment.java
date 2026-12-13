package com.blbulyandavbulyan.larm.dao.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * "I am studying this dialogue": created when a user adds a piece of content to their studies.
 *
 * <p>When the user stops studying it, the row is not deleted, only {@link #excludedAt} is set. It disappears from the
 * review queue, but the progress is kept, so the user continues where they left off if they add it again.
 *
 * <p>The progress itself is stored in {@link LearningCard}. The whole flow is described in docs/spaced-repetition.md.
 */
@Entity
@Table(name = "learning_enrolments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningEnrolment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "learnable_content_id", nullable = false)
    private UUID learnableContentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "learnable_content_type", nullable = false)
    private LearnableContentType learnableContentType;

    @Column(name = "enrolled_at", nullable = false)
    private Instant enrolledAt;

    /**
     * When the user stopped studying this content, null while they are still studying it.
     */
    @Column(name = "excluded_at")
    private Instant excludedAt;

    public boolean isExcluded() {
        return excludedAt != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LearningEnrolment that)) {
            return false;
        }
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return "LearningEnrolment".hashCode();
    }

    @Override
    public String toString() {
        return "LearningEnrolment{id=%s, userId=%s, learnableContentId=%s, learnableContentType=%s, enrolledAt=%s, excludedAt=%s}"
                .formatted(id, userId, learnableContentId, learnableContentType, enrolledAt, excludedAt);
    }
}
