package com.blbulyandavbulyan.larm.learning;

import java.util.Set;

import com.blbulyandavbulyan.larm.core.exception.InvalidInputException;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;

public class UnsupportedExerciseTypesException extends InvalidInputException {
    public UnsupportedExerciseTypesException(Set<ExerciseType> exerciseTypes, LearnableContentType learnableContentType,
                                             Set<ExerciseType> supportedExerciseTypes) {
        super("unsupported-exercise-types", "Exercise types %s are not supported for learnable content type %s, supported types: %s"
                .formatted(exerciseTypes, learnableContentType, supportedExerciseTypes));
    }
}
