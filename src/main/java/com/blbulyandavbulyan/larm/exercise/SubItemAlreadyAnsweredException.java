package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class SubItemAlreadyAnsweredException extends ConflictException {
    SubItemAlreadyAnsweredException(UUID subItemId, UUID sessionId) {
        super("sub-item-already-answered", "Sub-item %s is already answered correctly in session %s".formatted(subItemId, sessionId));
    }
}
