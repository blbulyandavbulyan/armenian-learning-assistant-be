package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;
import com.blbulyandavbulyan.larm.dao.entities.ContentItemType;

/**
 * Thrown when a content item is not enrolled, or its learning item is excluded.
 */
public class ActiveLearningItemNotFoundException extends EntityNotFoundException {
    public ActiveLearningItemNotFoundException(UUID contentItemId, ContentItemType contentItemType) {
        super("active-learning-item-not-found",
                "No active learning item for content item %s of type %s".formatted(contentItemId, contentItemType));
    }
}
