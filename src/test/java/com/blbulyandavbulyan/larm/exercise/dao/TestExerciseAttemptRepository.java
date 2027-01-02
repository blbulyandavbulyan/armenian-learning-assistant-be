package com.blbulyandavbulyan.larm.exercise.dao;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads the database state in tests independently of the production repository.
 */
public interface TestExerciseAttemptRepository extends JpaRepository<ExerciseAttempt, UUID> {
}
