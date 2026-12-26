package com.blbulyandavbulyan.larm.api.exercises;

import com.blbulyandavbulyan.larm.exercise.Answer;
import com.blbulyandavbulyan.larm.exercise.AttemptCommand;
import com.blbulyandavbulyan.larm.exercise.TextAnswer;
import org.springframework.stereotype.Component;

@Component
public class ExerciseRequestMapper {
    AttemptCommand toCommand(AttemptRequest request) {
        return AttemptCommand.builder()
                .contentSubItemId(request.contentSubItemId())
                .usedHint(request.usedHint())
                .answer(toAnswer(request.answer()))
                .build();
    }

    private static Answer toAnswer(AnswerRequest request) {
        return switch (request) {
            case TextAnswerRequest(var text) -> new TextAnswer(text);
        };
    }
}
