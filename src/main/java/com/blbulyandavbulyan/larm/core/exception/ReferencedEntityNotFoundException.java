package com.blbulyandavbulyan.larm.core.exception;

/**
 * Thrown when the input of an operation references an entity which does not exist (HTTP 400),
 * as opposed to the entity the operation acts on being missing (HTTP 404).
 * Keeps the problem type and message of the wrapped exception.
 */
public class ReferencedEntityNotFoundException extends InvalidInputException {
    public ReferencedEntityNotFoundException(EntityNotFoundException cause) {
        super(cause.getProblemType(), cause.getMessage(), cause);
    }
}
