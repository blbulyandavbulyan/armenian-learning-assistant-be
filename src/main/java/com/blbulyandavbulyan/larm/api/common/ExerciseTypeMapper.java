package com.blbulyandavbulyan.larm.api.common;

import java.util.Set;
import java.util.stream.Collectors;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import org.springframework.stereotype.Component;

@Component
public class ExerciseTypeMapper {

    public Set<ExerciseType> toDaoExerciseTypesSet(Set<ApiExerciseType> exerciseTypes) {
        return exerciseTypes.stream()
                .map(this::toDaoExerciseType)
                .collect(Collectors.toUnmodifiableSet());
    }

    public ExerciseType toDaoExerciseType(ApiExerciseType exerciseType) {
        return switch (exerciseType) {
            case DICTATION -> ExerciseType.DICTATION;
        };
    }

    public ApiExerciseType toApiExerciseType(ExerciseType exerciseType) {
        return switch (exerciseType) {
            case DICTATION -> ApiExerciseType.DICTATION;
        };
    }
}
