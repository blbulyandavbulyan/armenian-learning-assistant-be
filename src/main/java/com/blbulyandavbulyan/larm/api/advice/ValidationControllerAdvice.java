package com.blbulyandavbulyan.larm.api.advice;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.blbulyandavbulyan.larm.ai.chat.UnfixableValidationException;
import jakarta.persistence.Entity;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class ValidationControllerAdvice {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationExceptions(MethodArgumentNotValidException ex) {
        return validationProblem(ex.getBindingResult().getAllErrors().stream()
                .map(InvalidField::fromObjectError));
    }

    /**
     * Requests are validated before they reach the entities, so an invalid entity is a bug on our side, not a bad request.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolationException(ConstraintViolationException ex) {
        if (ex.getConstraintViolations().stream().anyMatch(ValidationControllerAdvice::isOnEntity)) {
            log.error("Tried to save an invalid entity", ex);
            return internalServerError();
        }
        return validationProblem(ex.getConstraintViolations().stream().map(InvalidField::fromConstraintViolation));
    }

    @ExceptionHandler(UnfixableValidationException.class)
    public ResponseEntity<ProblemDetail> handleUnfixableValidationError() {
        return internalServerError();
    }

    private static boolean isOnEntity(ConstraintViolation<?> violation) {
        return violation.getRootBeanClass().isAnnotationPresent(Entity.class);
    }

    private static ResponseEntity<ProblemDetail> internalServerError() {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Sorry, we could not fulfill your request please try again later");
        return ResponseEntity.of(body)
                .build();
    }

    /**
     * Keeps every message of a field; they are sorted because the validator reports violations in no particular order.
     */
    private static ResponseEntity<ProblemDetail> validationProblem(Stream<InvalidField> invalidFields) {
        Map<String, List<String>> validationErrors = invalidFields
                .sorted(Comparator.comparing(InvalidField::message))
                .collect(Collectors.groupingBy(InvalidField::name,
                        Collectors.mapping(InvalidField::message, Collectors.toList())));
        return ResponseEntity.of(ApiProblemDetail.forValidationErrors(validationErrors)).build();
    }

    private record InvalidField(String name, String message) {
        private static InvalidField fromConstraintViolation(ConstraintViolation<?> violation) {
            String propertyPath = violation.getPropertyPath().toString();
            // propertyPath is usually something like "methodName.paramName", we just want the paramName
            return new InvalidField(propertyPath.substring(propertyPath.lastIndexOf('.') + 1), violation.getMessage());
        }

        private static InvalidField fromObjectError(ObjectError error) {
            return new InvalidField(((FieldError) error).getField(), error.getDefaultMessage());
        }
    }
}
