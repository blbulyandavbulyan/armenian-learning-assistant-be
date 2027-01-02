package com.blbulyandavbulyan.larm.core.exception;

/**
 * Thrown when the entity an operation acts on does not exist (HTTP 404).
 * When the missing entity is only referenced by the operation's input, wrap it in {@link ReferencedEntityNotFoundException}.
 */
public abstract class EntityNotFoundException extends DomainException {
    protected EntityNotFoundException(String problemType, String message) {
        super(problemType, message);
    }
}
