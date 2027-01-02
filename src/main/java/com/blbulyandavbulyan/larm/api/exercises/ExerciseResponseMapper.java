package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.api.common.ExerciseTypeMapper;
import com.blbulyandavbulyan.larm.api.common.PageResponse;
import com.blbulyandavbulyan.larm.exercise.AttemptResultResource;
import com.blbulyandavbulyan.larm.exercise.CompletionResource;
import com.blbulyandavbulyan.larm.exercise.DueCardResource;
import com.blbulyandavbulyan.larm.exercise.SessionResource;
import com.blbulyandavbulyan.larm.exercise.SubItemProgressResource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ExerciseResponseMapper {

    private final ExerciseTypeMapper exerciseTypeMapper;

    SessionResponse toSessionResponse(SessionResource session) {
        return SessionResponse.builder()
                .sessionId(session.sessionId())
                .learningCardId(session.learningCardId())
                .learningEnrolmentId(session.learningEnrolmentId())
                .learnableContentId(session.learnableContentId())
                .learnableContentType(session.learnableContentType())
                .exerciseType(exerciseTypeMapper.toApiExerciseType(session.exerciseType()))
                .speakerId(session.speakerId())
                .subItems(session.subItems().stream().map(this::toSubItemResponse).toList())
                .maxAttempts(session.maxAttempts())
                .startedAt(session.startedAt())
                .build();
    }

    private SessionResponse.SubItemResponse toSubItemResponse(SubItemProgressResource subItem) {
        return SessionResponse.SubItemResponse.builder()
                .contentSubItemId(subItem.contentSubItemId())
                .answeredCorrectly(subItem.answeredCorrectly())
                .attemptsLeft(subItem.attemptsLeft())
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
                .nextReviewDate(completion.nextReviewDate())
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
                .exerciseType(exerciseTypeMapper.toApiExerciseType(card.exerciseType()))
                .speakerId(card.speakerId())
                .nextReviewDate(card.nextReviewDate())
                .build();
    }
}
