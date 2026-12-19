package com.blbulyandavbulyan.larm.dao.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import jakarta.persistence.LockModeType;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LearningCardRepository extends JpaRepository<LearningCard, UUID> {

    List<LearningCard> findByLearningEnrolmentIdOrderByExerciseTypeAscIdAsc(UUID learningEnrolmentId);

    /**
     * Exercise types the user practises in this enrolment, the ones which have cards.
     */
    @Query("SELECT DISTINCT c.exerciseType FROM LearningCard c WHERE c.learningEnrolment.id = :learningEnrolmentId ORDER BY c.exerciseType")
    List<ExerciseType> findExerciseTypesByLearningEnrolmentId(@Param("learningEnrolmentId") UUID learningEnrolmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM LearningCard c JOIN FETCH c.learningEnrolment e WHERE c.id = :id AND e.userId = :userId")
    Optional<LearningCard> findByIdAndUserIdForUpdate(@Param("id") UUID id, @Param("userId") UUID userId);

    @EntityGraph(attributePaths = "learningEnrolment")
    @Query(value =
            """
            SELECT c FROM LearningCard c JOIN c.learningEnrolment e
            WHERE e.userId = :userId
              AND e.excludedAt IS NULL
              AND c.nextReviewAt <= :now
              AND (CAST(:exerciseType AS String) IS NULL OR c.exerciseType = :exerciseType)
              AND (CAST(:learnableContentType AS String) IS NULL OR e.learnableContentType = :learnableContentType)
            ORDER BY c.nextReviewAt ASC, c.id ASC
            """)
    Page<LearningCard> findDueCards(@Param("userId") UUID userId,
                                    @Param("now") Instant now,
                                    @Param("exerciseType") @Nullable ExerciseType exerciseType,
                                    @Param("learnableContentType") @Nullable LearnableContentType learnableContentType,
                                    Pageable pageable);
}
