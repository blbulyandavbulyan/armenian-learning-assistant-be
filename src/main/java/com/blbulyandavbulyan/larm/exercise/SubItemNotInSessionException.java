package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.InvalidInputException;

public class SubItemNotInSessionException extends InvalidInputException {
    SubItemNotInSessionException(UUID subItemId, UUID sessionId) {
        super("sub-item-not-in-session", "Sub-item %s is not part of session %s".formatted(subItemId, sessionId));
    }
}
