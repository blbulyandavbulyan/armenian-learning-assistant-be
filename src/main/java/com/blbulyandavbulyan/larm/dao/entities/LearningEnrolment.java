package com.blbulyandavbulyan.larm.dao.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * "I am studying this dialogue": created when a user adds a piece of content to their studies.
 *
 * <p>When the user stops studying it, the row is not deleted, only {@link #excludedAt} is set. It disappears from the
 * review queue, but the progress is kept, so the user continues where they left off if they add it again.
 *
 * <p>Each content type has its own subclass holding a reference to that content, for example
 * {@link DialogueLearningEnrolment}. Hibernate picks the subclass by the learnable_content_type column.
 *
 * <p>The progress itself is stored in {@link LearningCard}. The whole flow is described in docs/spaced-repetition.md.
 */
@Entity
@Table(name = "learning_enrolments")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "learnable_content_type")
@Getter
@Setter
@NoArgsConstructor
public abstract class LearningEnrolment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * Read-only: Hibernate writes this column itself, based on the subclass. It is mapped so that queries can filter by it.
     */
    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "learnable_content_type", nullable = false, insertable = false, updatable = false)
    private LearnableContentType learnableContentType;

    @Column(name = "enrolled_at", nullable = false)
    private Instant enrolledAt;

    /**
     * When the user stopped studying this content, null while they are still studying it.
     */
    @Column(name = "excluded_at")
    private Instant excludedAt;

    protected LearningEnrolment(LearnableContentType learnableContentType, UUID userId, Instant enrolledAt) {
        this.learnableContentType = learnableContentType;
        this.userId = userId;
        this.enrolledAt = enrolledAt;
    }

    /**
     * Id of the studied content, for example of the dialogue.
     */
    public abstract UUID getLearnableContentId();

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
                .formatted(id, userId, getLearnableContentId(), learnableContentType, enrolledAt, excludedAt);
    }
}
