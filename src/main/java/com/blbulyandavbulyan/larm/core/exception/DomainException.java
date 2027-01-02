package com.blbulyandavbulyan.larm.core.exception;

import lombok.Getter;

/**
 * Base of the exceptions the API layer turns into problem responses.
 * The problem type is a stable kebab-case identifier clients can branch on, independent of the message.
 */
@Getter
public abstract class DomainException extends RuntimeException {
    private final String problemType;

    protected DomainException(String problemType, String message) {
        super(message);
        this.problemType = problemType;
    }

    protected DomainException(String problemType, String message, Throwable cause) {
        super(message, cause);
        this.problemType = problemType;
    }
}
