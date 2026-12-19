package com.blbulyandavbulyan.larm.exercise.dao;

import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Reads the database state in tests independently of the production repository.
 */
public interface TestExerciseSessionRepository extends JpaRepository<ExerciseSession, UUID> {

    @EntityGraph(attributePaths = {"learningCard", "learningCard.speaker", "attempts", "attempts.dialoguePhrase"})
    @Query("SELECT s FROM ExerciseSession s WHERE s.id = :id")
    Optional<ExerciseSession> findByIdEagerly(@Param("id") UUID id);
}
