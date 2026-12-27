package com.blbulyandavbulyan.larm.api.exercises;

import java.util.Optional;
import java.util.UUID;

import com.blbulyandavbulyan.larm.api.common.ApiExerciseType;
import com.blbulyandavbulyan.larm.api.common.ExerciseTypeMapper;
import com.blbulyandavbulyan.larm.api.common.PageRequest;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.exercise.AttemptCommand;
import com.blbulyandavbulyan.larm.exercise.AttemptResultResource;
import com.blbulyandavbulyan.larm.exercise.CompletionResource;
import com.blbulyandavbulyan.larm.exercise.DueCardResource;
import com.blbulyandavbulyan.larm.exercise.ExerciseQueueService;
import com.blbulyandavbulyan.larm.exercise.ExerciseSessionService;
import com.blbulyandavbulyan.larm.exercise.SessionStartResult;
import com.blbulyandavbulyan.larm.exercise.SessionStatusResource;
import com.blbulyandavbulyan.larm.security.DatabaseUserJwtAuthenticationToken;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
class ExercisesController implements ExercisesApi {

    private final ExerciseQueueService exerciseQueueService;

    private final ExerciseSessionService exerciseSessionService;

    private final ExerciseResponseMapper responseMapper;
    private final ExerciseRequestMapper requestMapper;
    private final ExerciseTypeMapper exerciseTypeMapper;

    @Override
    public QueueResponse getQueue(DatabaseUserJwtAuthenticationToken auth, @Nullable ApiExerciseType exerciseType,
                                  @Nullable LearnableContentType learnableContentType, PageRequest pageRequest) {
        ExerciseType daoExerciseType = Optional.ofNullable(exerciseType)
                .map(exerciseTypeMapper::toDaoExerciseType)
                .orElse(null);
        final Page<DueCardResource> dueCards = exerciseQueueService.getDueCards(auth.getUserId(),
                daoExerciseType, learnableContentType, pageRequest.toPageable());
        return responseMapper.toQueueResponse(dueCards);
    }

    @Override
    public ResponseEntity<SessionResponse> startSession(DatabaseUserJwtAuthenticationToken auth, StartSessionRequest request) {
        final SessionStartResult result = exerciseSessionService.startSession(auth.getUserId(), request.learningCardId());
        return ResponseEntity
                .status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(responseMapper.toSessionResponse(result.session()));
    }

    @Override
    public SessionStatusResponse getSession(DatabaseUserJwtAuthenticationToken auth, UUID sessionId) {
        final SessionStatusResource session = exerciseSessionService.getSession(auth.getUserId(), sessionId);
        return responseMapper.toSessionStatusResponse(session);
    }

    @Override
    public AttemptResponse submitAttempt(DatabaseUserJwtAuthenticationToken auth, UUID sessionId, AttemptRequest request) {
        final AttemptCommand command = requestMapper.toCommand(request);
        final AttemptResultResource result = exerciseSessionService.submitAttempt(auth.getUserId(), sessionId, command);
        return responseMapper.toAttemptResponse(result);
    }

    @Override
    public CompleteSessionResponse completeSession(DatabaseUserJwtAuthenticationToken auth, UUID sessionId) {
        final CompletionResource completion = exerciseSessionService.completeSession(auth.getUserId(), sessionId);
        return responseMapper.toCompleteSessionResponse(completion);
    }
}
