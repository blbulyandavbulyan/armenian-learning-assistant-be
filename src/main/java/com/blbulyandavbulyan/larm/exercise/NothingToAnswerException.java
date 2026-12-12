package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;

public class NothingToAnswerException extends ConflictException {
    NothingToAnswerException(UUID sessionId) {
        super("nothing-to-answer", "Session %s has nothing to answer".formatted(sessionId));
    }
}
