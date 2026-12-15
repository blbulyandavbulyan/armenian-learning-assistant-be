package com.blbulyandavbulyan.larm.exercise.dao;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Verifies the database state in tests independently of the production repository.
 * Only the default Spring Data methods are allowed here, do not add custom queries.
 */
public interface TestExerciseSessionRepository extends JpaRepository<ExerciseSession, UUID> {
}
