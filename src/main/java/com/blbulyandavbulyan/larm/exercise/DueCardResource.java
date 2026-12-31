package com.blbulyandavbulyan.larm.exercise;

import java.time.LocalDate;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import lombok.Builder;

@Builder
public record DueCardResource(UUID learningCardId, UUID learningEnrolmentId, UUID learnableContentId, LearnableContentType learnableContentType,
                              ExerciseType exerciseType, UUID speakerId, LocalDate nextReviewDate) {

    static DueCardResource from(LearningCard card) {
        LearningEnrolment enrolment = card.getLearningEnrolment();
        return builder()
                .learningCardId(card.getId())
                .learningEnrolmentId(enrolment.getId())
                .learnableContentId(enrolment.getLearnableContentId())
                .learnableContentType(enrolment.getLearnableContentType())
                .exerciseType(card.getExerciseType())
                .speakerId(card.getSpeakerId())
                .nextReviewDate(card.getNextReviewDate())
                .build();
    }
}
