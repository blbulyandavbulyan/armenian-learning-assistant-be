package com.blbulyandavbulyan.larm.api.learning;

import java.util.List;

import com.blbulyandavbulyan.larm.learning.LearningCardResource;
import com.blbulyandavbulyan.larm.learning.LearningEnrolmentResource;
import org.springframework.stereotype.Component;

@Component
class LearningResponseMapper {

    LearningEnrolmentResponse toResponse(LearningEnrolmentResource enrolment) {
        return LearningEnrolmentResponse.builder()
                .id(enrolment.id())
                .learnableContentId(enrolment.learnableContentId())
                .learnableContentType(enrolment.learnableContentType())
                .exerciseTypes(enrolment.exerciseTypes())
                .enrolledAt(enrolment.enrolledAt())
                .build();
    }

    LearningCardsResponse toResponse(List<LearningCardResource> cards) {
        return new LearningCardsResponse(cards.stream()
                .map(card -> LearningCardsResponse.LearningCardResponse.builder()
                        .learningCardId(card.id())
                        .learningEnrolmentId(card.learningEnrolmentId())
                        .exerciseType(card.exerciseType())
                        .speakerId(card.speakerId())
                        .nextReviewAt(card.nextReviewAt())
                        .intervalDays(card.intervalDays())
                        .repetitionCount(card.repetitionCount())
                        .easeFactor(card.easeFactor())
                        .build())
                .toList());
    }
}
