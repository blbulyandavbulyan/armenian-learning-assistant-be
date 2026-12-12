package com.blbulyandavbulyan.larm.api.advice;

import java.net.URI;
import java.util.List;
import java.util.Map;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/**
 * The one schema of all error responses in the API docs (RFC 9457). Errors without {@code validationErrors}
 * may be returned as a plain {@link ProblemDetail}: the JSON is the same, because the absent field is omitted.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
@Schema(name = "Problem Detail")
public class ApiProblemDetail extends ProblemDetail {

    @Schema(description = Descriptions.VALIDATION_ERRORS)
    @Nullable
    private final Map<String, List<String>> validationErrors;

    private ApiProblemDetail(HttpStatusCode status, @Nullable Map<String, List<String>> validationErrors) {
        super(status.value());
        this.validationErrors = validationErrors;
    }

    /**
     * Hides {@link ProblemDetail#forStatusAndDetail}, so that this factory returns the documented type as well.
     */
    public static ApiProblemDetail forStatusAndDetail(HttpStatusCode status, @Nullable String detail) {
        ApiProblemDetail problemDetail = new ApiProblemDetail(status, null);
        problemDetail.setDetail(detail);
        return problemDetail;
    }

    static ApiProblemDetail forValidationErrors(Map<String, List<String>> validationErrors) {
        ApiProblemDetail problemDetail = new ApiProblemDetail(HttpStatus.BAD_REQUEST, validationErrors);
        problemDetail.setType(URI.create("/problems/validation-failed"));
        problemDetail.setTitle("Validation Failed");
        problemDetail.setDetail("The request has invalid fields");
        return problemDetail;
    }
}
