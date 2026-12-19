package com.blbulyandavbulyan.larm.api.exercises;

import java.time.Instant;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.advice.ApiProblemDetail;
import com.blbulyandavbulyan.larm.api.common.PageRequest;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.security.DatabaseUserJwtAuthenticationToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/exercises")
@Tag(name = "Exercises", description = "Spaced repetition queue, exercise sessions and history")
interface ExercisesApi {

    @GetMapping(value = "/queue", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Cards due for review, oldest due first", responses = {
            @ApiResponse(responseCode = "200", description = "Queue page",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = QueueResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    QueueResponse getQueue(DatabaseUserJwtAuthenticationToken auth,
                           @Parameter(description = "Return only cards of this exercise type; all types when omitted")
                           @RequestParam(name = "exerciseType", required = false) @Nullable ExerciseType exerciseType,
                           @Parameter(description = "Return only cards for this type of learnable content; all types when omitted")
                           @RequestParam(name = "learnableContentType", required = false) @Nullable LearnableContentType learnableContentType,
                           @ParameterObject @Valid PageRequest pageRequest);

    @PostMapping(value = "/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Start a session for a card, or resume its open session", responses = {
            @ApiResponse(responseCode = "201", description = "Session created",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SessionResponse.class))),
            @ApiResponse(responseCode = "200", description = "Open session resumed",
                    content = @Content(schema = @Schema(implementation = SessionResponse.class))),
            @ApiResponse(responseCode = "400",
                    description = "Validation failed, or card not found (problem type /problems/learning-card-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Learning enrolment is excluded (/problems/learning-enrolment-excluded)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    ResponseEntity<SessionResponse> startSession(DatabaseUserJwtAuthenticationToken auth, @Valid @RequestBody StartSessionRequest request);

    @GetMapping(value = "/sessions/{sessionId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Session state with all attempts, for resuming after a restart", responses = {
            @ApiResponse(responseCode = "200", description = "Found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SessionStatusResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found (/problems/exercise-session-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    SessionStatusResponse getSession(DatabaseUserJwtAuthenticationToken auth, @PathVariable("sessionId") UUID sessionId);

    @PostMapping(value = "/sessions/{sessionId}/attempts", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Evaluate one answer; retries of the same sub-item are allowed", responses = {
            @ApiResponse(responseCode = "200", description = "Evaluated",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AttemptResponse.class))),
            @ApiResponse(responseCode = "400",
                    description = "Validation failed, or sub-item not part of the session (/problems/sub-item-not-in-session)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Session not found (/problems/exercise-session-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Session completed (/problems/exercise-session-completed)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    AttemptResponse submitAttempt(DatabaseUserJwtAuthenticationToken auth, @PathVariable("sessionId") UUID sessionId,
                                  @Valid @RequestBody AttemptRequest request);

    @PostMapping(value = "/sessions/{sessionId}/complete", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Complete the session and schedule the next review", responses = {
            @ApiResponse(responseCode = "200", description = "Completed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CompleteSessionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found (/problems/exercise-session-not-found)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class))),
            @ApiResponse(responseCode = "409", description =
                    """
                    Sub-items without attempts (/problems/pending-sub-items), nothing to answer (/problems/nothing-to-answer), \
                    or already completed (/problems/exercise-session-completed)\
                    """,
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    CompleteSessionResponse completeSession(DatabaseUserJwtAuthenticationToken auth, @PathVariable("sessionId") UUID sessionId);

    @GetMapping(value = "/history", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Completed sessions, newest first", responses = {
            @ApiResponse(responseCode = "200", description = "History page",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = HistoryResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiProblemDetail.class)))
    })
    HistoryResponse getHistory(DatabaseUserJwtAuthenticationToken auth,
                               @Parameter(description = "Return only sessions completed at or after this time; no lower limit when omitted")
                               @RequestParam(name = "from", required = false) @Nullable Instant from,
                               @Parameter(description = "Return only sessions completed at or before this time; no upper limit when omitted")
                               @RequestParam(name = "to", required = false) @Nullable Instant to,
                               @Parameter(description = "Return only sessions of this exercise type; all types when omitted")
                               @RequestParam(name = "exerciseType", required = false) @Nullable ExerciseType exerciseType,
                               @Parameter(description = "Return only sessions for this type of learnable content; all types when omitted")
                               @RequestParam(name = "learnableContentType", required = false) @Nullable LearnableContentType learnableContentType,
                               @ParameterObject @Valid PageRequest pageRequest);
}
