package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;
import com.blbulyandavbulyan.larm.dao.entities.ContentItemType;

public class ContentItemNotFoundException extends EntityNotFoundException {
    public ContentItemNotFoundException(UUID contentItemId, ContentItemType contentItemType) {
        super("content-item-not-found", "Content item %s of type %s not found".formatted(contentItemId, contentItemType));
    }
}
