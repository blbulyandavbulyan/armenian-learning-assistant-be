package com.blbulyandavbulyan.larm.core.exception;

/**
 * Thrown when the input of an operation is well-formed but semantically invalid (HTTP 400).
 */
public abstract class InvalidInputException extends DomainException {
    protected InvalidInputException(String problemType, String message) {
        super(problemType, message);
    }

    protected InvalidInputException(String problemType, String message, Throwable cause) {
        super(problemType, message, cause);
    }
}
