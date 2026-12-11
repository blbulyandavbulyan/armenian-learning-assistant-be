package com.blbulyandavbulyan.larm.api.advice;

import java.net.URI;

import com.blbulyandavbulyan.larm.core.exception.ConflictException;
import com.blbulyandavbulyan.larm.core.exception.DomainException;
import com.blbulyandavbulyan.larm.core.exception.EntityNotFoundException;
import com.blbulyandavbulyan.larm.core.exception.InvalidInputException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Maps domain exceptions to RFC 9457 problem responses; the {@code type} is a relative,
 * non-resolvable URI such as {@code /problems/learning-card-not-found} which clients can branch on.
 */
@RestControllerAdvice
public class GlobalControllerAdvice {
    static final String PROBLEM_TYPE_PREFIX = "/problems/";

    @ExceptionHandler
    public ResponseEntity<ApiProblemDetail> handleNotFoundException(EntityNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler
    public ResponseEntity<ApiProblemDetail> handleInvalidInputException(InvalidInputException e) {
        return problem(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler
    public ResponseEntity<ApiProblemDetail> handleConflictException(ConflictException e) {
        return problem(HttpStatus.CONFLICT, e);
    }

    private static ResponseEntity<ApiProblemDetail> problem(HttpStatus status, DomainException e) {
        ApiProblemDetail problemDetail = ApiProblemDetail.forStatusAndDetail(status, e.getMessage());
        problemDetail.setType(URI.create(PROBLEM_TYPE_PREFIX + e.getProblemType()));
        return ResponseEntity.of(problemDetail).build();
    }
}
