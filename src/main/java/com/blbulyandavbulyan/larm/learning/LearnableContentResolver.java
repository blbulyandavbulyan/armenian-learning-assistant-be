package com.blbulyandavbulyan.larm.learning;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;

/**
 * Gives the exercise engine access to one content type without it knowing that type's tables.
 */
public interface LearnableContentResolver {

    /**
     * Exercise types the user can choose from for this content type.
     */
    Set<ExerciseType> supportedExerciseTypes();

    boolean exists(UUID learnableContentId);

    /**
     * Ordered sub-items the user has to answer when practising this card.
     */
    List<UUID> resolveSubItemIds(LearningCard card);

    /**
     * Expected answer of a sub-item, empty when the sub-item does not belong to the learnable content.
     */
    Optional<ExpectedAnswer> resolveExpectedAnswer(UUID learnableContentId, UUID contentSubItemId);
}
