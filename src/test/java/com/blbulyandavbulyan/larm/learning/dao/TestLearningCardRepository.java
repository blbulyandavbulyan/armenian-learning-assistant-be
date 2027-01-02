package com.blbulyandavbulyan.larm.learning.dao;

import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Reads the database state in tests independently of the production repository.
 */
public interface TestLearningCardRepository extends JpaRepository<LearningCard, UUID> {

    @EntityGraph(attributePaths = {"learningEnrolment", "speaker"})
    @Query("SELECT c FROM LearningCard c")
    List<LearningCard> findAllEagerly();
}
