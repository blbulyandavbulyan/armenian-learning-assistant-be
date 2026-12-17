package com.blbulyandavbulyan.larm.learning;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import org.jspecify.annotations.Nullable;

/**
 * Gives the exercise engine access to one content type without it knowing that type's tables.
 */
public interface LearnableContentResolver {

    /**
     * Exercise types the user can choose from for this content type; enrolment creates one card per chosen type and variant.
     */
    Set<ExerciseType> supportedExerciseTypes();

    boolean exists(UUID learnableContentId);

    /**
     * Variants that are practised separately (speakers of a dialogue); empty means a single card without variant.
     */
    List<UUID> resolveVariantIds(UUID learnableContentId);

    /**
     * Ordered sub-items to answer for the variant, or all sub-items when the variant is null.
     */
    List<UUID> resolveSubItemIds(UUID learnableContentId, @Nullable UUID variantId);

    /**
     * Expected answer of a sub-item, empty when the sub-item does not belong to the learnable content.
     */
    Optional<ExpectedAnswer> resolveExpectedAnswer(UUID learnableContentId, UUID contentSubItemId);
}
