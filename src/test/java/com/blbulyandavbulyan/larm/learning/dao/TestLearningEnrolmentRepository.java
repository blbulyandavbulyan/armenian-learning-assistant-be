package com.blbulyandavbulyan.larm.learning.dao;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Verifies the database state in tests independently of the production repository.
 * Only the default Spring Data methods are allowed here, do not add custom queries.
 */
public interface TestLearningEnrolmentRepository extends JpaRepository<LearningEnrolment, UUID> {
}
