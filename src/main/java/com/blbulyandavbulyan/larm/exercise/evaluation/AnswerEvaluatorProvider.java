package com.blbulyandavbulyan.larm.exercise.evaluation;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Looks up the {@link AnswerEvaluator} bean for an exercise type.
 */
@Component
@RequiredArgsConstructor
public class AnswerEvaluatorProvider {
    private final DictationAnswerEvaluator dictationAnswerEvaluator;

    public AnswerEvaluator forType(ExerciseType exerciseType) {
        return switch (exerciseType) {
            case DICTATION -> dictationAnswerEvaluator;
        };
    }
}
