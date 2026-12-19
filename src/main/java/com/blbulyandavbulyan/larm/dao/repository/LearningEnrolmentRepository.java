package com.blbulyandavbulyan.larm.dao.repository;

import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LearningEnrolmentRepository extends JpaRepository<LearningEnrolment, UUID> {

    @Query("SELECT e FROM DialogueLearningEnrolment e WHERE e.userId = :userId AND e.dialogue.id = :dialogueId")
    Optional<LearningEnrolment> findByUserIdAndDialogueId(@Param("userId") UUID userId, @Param("dialogueId") UUID dialogueId);

    @Query(
            """
            SELECT e FROM DialogueLearningEnrolment e
            WHERE e.userId = :userId AND e.dialogue.id = :dialogueId AND e.excludedAt IS NULL
            """)
    Optional<LearningEnrolment> findActiveByUserIdAndDialogueId(@Param("userId") UUID userId, @Param("dialogueId") UUID dialogueId);

    Optional<LearningEnrolment> findByIdAndUserId(UUID id, UUID userId);
}
