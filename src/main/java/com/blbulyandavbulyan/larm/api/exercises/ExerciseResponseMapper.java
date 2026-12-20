package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.api.common.PageResponse;
import com.blbulyandavbulyan.larm.exercise.AttemptResource;
import com.blbulyandavbulyan.larm.exercise.AttemptResultResource;
import com.blbulyandavbulyan.larm.exercise.CompletionResource;
import com.blbulyandavbulyan.larm.exercise.DueCardResource;
import com.blbulyandavbulyan.larm.exercise.SessionResource;
import com.blbulyandavbulyan.larm.exercise.SessionStatusResource;
import com.blbulyandavbulyan.larm.exercise.SubItemAttemptsResource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
class ExerciseResponseMapper {

    SessionResponse toSessionResponse(SessionResource session) {
        return SessionResponse.builder()
                .sessionId(session.sessionId())
                .learningCardId(session.learningCardId())
                .learningEnrolmentId(session.learningEnrolmentId())
                .learnableContentId(session.learnableContentId())
                .learnableContentType(session.learnableContentType())
                .exerciseType(session.exerciseType())
                .speakerId(session.speakerId())
                .subItemIds(session.subItemIds())
                .maxAttempts(session.maxAttempts())
                .startedAt(session.startedAt())
                .completedAt(session.completedAt())
                .build();
    }

    SessionStatusResponse toSessionStatusResponse(SessionStatusResource status) {
        return SessionStatusResponse.builder()
                .session(toSessionResponse(status.session()))
                .attemptedSubItems(status.attemptedSubItems().stream()
                        .map(this::toAttemptedSubItemResponse)
                        .toList())
                .pendingSubItemIds(status.pendingSubItemIds())
                .build();
    }

    private SessionStatusResponse.AttemptedSubItemResponse toAttemptedSubItemResponse(SubItemAttemptsResource subItem) {
        return SessionStatusResponse.AttemptedSubItemResponse.builder()
                .contentSubItemId(subItem.contentSubItemId())
                .attempts(subItem.attempts().stream()
                        .map(this::toAttemptHistoryResponse)
                        .toList())
                .build();

    }

    private SessionStatusResponse.AttemptHistoryResponse toAttemptHistoryResponse(AttemptResource attempt) {
        return SessionStatusResponse.AttemptHistoryResponse.builder()
                .attemptId(attempt.attemptId())
                .answerType(attempt.answerType())
                .answerText(attempt.answerText())
                .usedHint(attempt.usedHint())
                .quality(attempt.quality())
                .correct(attempt.correct())
                .evaluatedAt(attempt.evaluatedAt())
                .build();
    }

    AttemptResponse toAttemptResponse(AttemptResultResource result) {
        return AttemptResponse.builder()
                .attemptId(result.attemptId())
                .contentSubItemId(result.contentSubItemId())
                .usedHint(result.usedHint())
                .quality(result.quality())
                .correct(result.correct())
                .attemptNumber(result.attemptNumber())
                .maxAttempts(result.maxAttempts())
                .build();
    }

    CompleteSessionResponse toCompleteSessionResponse(CompletionResource completion) {
        return CompleteSessionResponse.builder()
                .sessionId(completion.sessionId())
                .completedAt(completion.completedAt())
                .aggregateScore(completion.aggregateScore())
                .cardUpdate(CompleteSessionResponse.CardUpdateResponse.builder()
                        .previousIntervalDays(completion.previousIntervalDays())
                        .nextIntervalDays(completion.nextIntervalDays())
                        .nextReviewAt(completion.nextReviewAt())
                        .easeFactor(completion.easeFactor())
                        .build())
                .build();
    }

    QueueResponse toQueueResponse(Page<DueCardResource> page) {
        return new QueueResponse(page.getContent().stream().map(this::toQueueItemResponse).toList(), PageResponse.from(page));
    }

    private QueueResponse.QueueItemResponse toQueueItemResponse(DueCardResource card) {
        return QueueResponse.QueueItemResponse.builder()
                .learningCardId(card.learningCardId())
                .learningEnrolmentId(card.learningEnrolmentId())
                .learnableContentId(card.learnableContentId())
                .learnableContentType(card.learnableContentType())
                .exerciseType(card.exerciseType())
                .speakerId(card.speakerId())
                .nextReviewAt(card.nextReviewAt())
                .intervalDays(card.intervalDays())
                .repetitionCount(card.repetitionCount())
                .build();
    }
}
