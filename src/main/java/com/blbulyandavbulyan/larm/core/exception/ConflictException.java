package com.blbulyandavbulyan.larm.core.exception;

/**
 * Thrown when a request is valid but conflicts with the current state of a resource (HTTP 409).
 */
public abstract class ConflictException extends DomainException {
    protected ConflictException(String problemType, String message) {
        super(problemType, message);
    }
}
