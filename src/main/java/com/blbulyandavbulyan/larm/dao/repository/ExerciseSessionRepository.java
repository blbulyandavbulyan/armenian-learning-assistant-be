package com.blbulyandavbulyan.larm.dao.repository;

import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExerciseSessionRepository extends JpaRepository<ExerciseSession, UUID> {

    @EntityGraph(attributePaths = {"learningCard", "learningCard.learningEnrolment", "attempts"})
    Optional<ExerciseSession> findByIdAndUserId(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
            SELECT s FROM ExerciseSession s
            JOIN FETCH s.learningCard c
            JOIN FETCH c.learningEnrolment
            WHERE s.id = :id AND s.userId = :userId
            """)
    Optional<ExerciseSession> findByIdAndUserIdForUpdate(@Param("id") UUID id, @Param("userId") UUID userId);

    Optional<ExerciseSession> findByLearningCardIdAndCompletedAtIsNull(UUID learningCardId);
}
