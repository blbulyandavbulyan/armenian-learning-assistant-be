package com.blbulyandavbulyan.larm.learning.dao;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads the database state in tests independently of the production repository.
 */
public interface TestLearningEnrolmentRepository extends JpaRepository<LearningEnrolment, UUID> {
}
