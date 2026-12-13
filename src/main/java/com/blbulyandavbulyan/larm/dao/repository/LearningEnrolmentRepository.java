package com.blbulyandavbulyan.larm.dao.repository;

import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningEnrolmentRepository extends JpaRepository<LearningEnrolment, UUID> {

    Optional<LearningEnrolment> findByUserIdAndLearnableContentIdAndLearnableContentType(
            UUID userId, UUID learnableContentId, LearnableContentType learnableContentType);

    Optional<LearningEnrolment> findByIdAndUserId(UUID id, UUID userId);
}
