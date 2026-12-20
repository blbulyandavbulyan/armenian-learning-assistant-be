package com.blbulyandavbulyan.larm.core.exception;

/**
 * Thrown when the entity an operation acts on does not exist (HTTP 404).
 */
public abstract class EntityNotFoundException extends DomainException {
    protected EntityNotFoundException(String problemType, String message) {
        super(problemType, message);
    }
}
