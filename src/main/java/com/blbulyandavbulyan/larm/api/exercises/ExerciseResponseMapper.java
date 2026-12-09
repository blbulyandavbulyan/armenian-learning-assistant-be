package com.blbulyandavbulyan.larm.api.exercises;

import java.util.List;
import java.util.function.Function;

import com.blbulyandavbulyan.larm.exercise.AttemptResource;
import com.blbulyandavbulyan.larm.exercise.AttemptResultResource;
import com.blbulyandavbulyan.larm.exercise.CompletionResource;
import com.blbulyandavbulyan.larm.exercise.DueCardResource;
import com.blbulyandavbulyan.larm.exercise.HistoryItemResource;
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
                .learningItemId(session.learningItemId())
                .contentItemId(session.contentItemId())
                .contentItemType(session.contentItemType())
                .exerciseType(session.exerciseType())
                .variantId(session.variantId())
                .subItemIds(session.subItemIds())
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
                .expectedText(result.expectedText())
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
        return new QueueResponse(mapContent(page, this::toQueueItemResponse), page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private QueueResponse.QueueItemResponse toQueueItemResponse(DueCardResource card) {
        return QueueResponse.QueueItemResponse.builder()
                .learningCardId(card.learningCardId())
                .learningItemId(card.learningItemId())
                .contentItemId(card.contentItemId())
                .contentItemType(card.contentItemType())
                .exerciseType(card.exerciseType())
                .variantId(card.variantId())
                .nextReviewAt(card.nextReviewAt())
                .intervalDays(card.intervalDays())
                .repetitionCount(card.repetitionCount())
                .build();
    }

    HistoryResponse toHistoryResponse(Page<HistoryItemResource> page) {
        return new HistoryResponse(mapContent(page, this::toHistoryItemResponse),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private HistoryResponse.HistoryItemResponse toHistoryItemResponse(HistoryItemResource item) {
        return HistoryResponse.HistoryItemResponse.builder()
                .sessionId(item.sessionId())
                .learningCardId(item.learningCardId())
                .learningItemId(item.learningItemId())
                .contentItemId(item.contentItemId())
                .contentItemType(item.contentItemType())
                .exerciseType(item.exerciseType())
                .variantId(item.variantId())
                .startedAt(item.startedAt())
                .completedAt(item.completedAt())
                .aggregateScore(item.aggregateScore())
                .build();
    }

    private static <T, R> List<R> mapContent(Page<T> page, Function<T, R> mapper) {
        return page.getContent().stream().map(mapper).toList();
    }
}
