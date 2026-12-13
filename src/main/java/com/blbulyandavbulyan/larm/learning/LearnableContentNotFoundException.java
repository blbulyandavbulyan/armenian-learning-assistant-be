package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;

public class LearnableContentNotFoundException extends EntityNotFoundException {
    public LearnableContentNotFoundException(UUID learnableContentId, LearnableContentType learnableContentType) {
        super("learnable-content-not-found", "Learnable content %s of type %s not found".formatted(learnableContentId, learnableContentType));
    }
}
