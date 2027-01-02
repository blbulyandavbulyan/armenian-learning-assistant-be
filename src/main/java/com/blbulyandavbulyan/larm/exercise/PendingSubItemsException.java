package com.blbulyandavbulyan.larm.exercise;

import java.util.List;
import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class PendingSubItemsException extends ConflictException {
    PendingSubItemsException(UUID sessionId, List<UUID> pendingSubItemIds) {
        super("pending-sub-items", "Session %s has sub-items without attempts: %s".formatted(sessionId, pendingSubItemIds));
    }
}
