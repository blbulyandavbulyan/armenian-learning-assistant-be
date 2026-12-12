package com.blbulyandavbulyan.larm.dao.repository;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseAttemptRepository extends JpaRepository<ExerciseAttempt, UUID> {
}
