package com.blbulyandavbulyan.larm.api.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.api.advice.ApiProblemDetail;
import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.security.DatabaseUserJwtAuthenticationToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/learning-enrolments")
@Tag(name = "Learning enrolments", description = "Enrol content (dialogues) for spaced repetition study")
interface LearningEnrolmentsApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Enrol learnable content",
            description =
                    """
                    Enrols the learnable content and creates one card per chosen exercise type and speaker, due immediately. \
                    Enrolling again updates the existing enrolment, and re-activates it if it was excluded.\
                    """,
            responses = {
                    @ApiResponse(responseCode = "201", description = "Enrolled",
                            content = @Content(schema = @Schema(implementation = LearningEnrolmentResponse.class))),
                    @ApiResponse(responseCode = "200", description = "Already enrolled, re-activated",
                            content = @Content(schema = @Schema(implementation = LearningEnrolmentResponse.class))),
                    @ApiResponse(responseCode = "400",
                            description =
                                    """
                                    Validation failed, learnable content not found (/problems/learnable-content-not-found), \
                                    or exercise types not supported by it (/problems/unsupported-exercise-types)\
                                    """,
                            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                    schema = @Schema(implementation = ApiProblemDetail.class)))
            })
    ResponseEntity<LearningEnrolmentResponse> enrol(DatabaseUserJwtAuthenticationToken auth,
                                               @Valid @RequestBody CreateLearningEnrolmentRequest request);

    @DeleteMapping("/{learningEnrolmentId}")
    @Operation(summary = "Exclude a learning enrolment from studying; progress is kept", responses = {
            @ApiResponse(responseCode = "204", description = "Excluded", content = @Content),
            @ApiResponse(responseCode = "404", description = "Learning enrolment not found (/problems/learning-enrolment-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    ResponseEntity<Void> exclude(DatabaseUserJwtAuthenticationToken auth, @PathVariable("learningEnrolmentId") UUID learningEnrolmentId);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Find the active learning enrolment of learnable content", responses = {
            @ApiResponse(responseCode = "200", description = "Found",
                    content = @Content(schema = @Schema(implementation = LearningEnrolmentResponse.class))),
            @ApiResponse(responseCode = "404", description = "Not enrolled or excluded (/problems/active-learning-enrolment-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    LearningEnrolmentResponse findByContent(DatabaseUserJwtAuthenticationToken auth,
                                       @Parameter(description = Descriptions.LEARNABLE_CONTENT_ID)
                                       @RequestParam("learnableContentId") UUID learnableContentId,
                                       @Parameter(description = Descriptions.LEARNABLE_CONTENT_TYPE)
                                       @RequestParam("learnableContentType") LearnableContentType learnableContentType);

    @GetMapping(value = "/{learningEnrolmentId}/cards", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get the spaced repetition cards of a learning enrolment", responses = {
            @ApiResponse(responseCode = "200", description = "Found",
                    content = @Content(schema = @Schema(implementation = LearningCardsResponse.class))),
            @ApiResponse(responseCode = "404", description = "Learning enrolment not found (/problems/learning-enrolment-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    LearningCardsResponse getCards(DatabaseUserJwtAuthenticationToken auth, @PathVariable("learningEnrolmentId") UUID learningEnrolmentId);
}
