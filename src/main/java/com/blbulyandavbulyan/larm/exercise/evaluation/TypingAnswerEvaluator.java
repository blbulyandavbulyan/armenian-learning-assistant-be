package com.blbulyandavbulyan.larm.exercise.evaluation;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.exercise.Answer;
import com.blbulyandavbulyan.larm.exercise.TextAnswer;
import com.blbulyandavbulyan.larm.learning.ExpectedAnswer;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Component;

/**
 * Compares typed text with the expected phrase using normalized Levenshtein similarity.
 */
@Component
@RequiredArgsConstructor
public class TypingAnswerEvaluator implements AnswerEvaluator {

    private static final int MAX_QUALITY = 5;

    private static final Pattern PUNCTUATION = Pattern.compile("\\p{P}+");

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final LevenshteinDistance levenshteinDistance;

    @Override
    public ExerciseType supportedType() {
        return ExerciseType.TYPING;
    }

    @Override
    public Evaluation evaluate(ExpectedAnswer expected, Answer answer) {
        if (!(answer instanceof TextAnswer(String typedText))) {
            throw new UnsupportedAnswerTypeException(answer.type(), supportedType());
        }
        String expectedText = normalize(expected.text());
        String actualText = normalize(typedText);
        if (expectedText.equals(actualText)) {
            return new Evaluation(MAX_QUALITY, true);
        }
        if (actualText.isEmpty()) {
            return new Evaluation(0, false);
        }
        double similarity = 1.0 - (double) levenshteinDistance.apply(expectedText, actualText) / Math.max(expectedText.length(), actualText.length());
        return new Evaluation(qualityFor(similarity), false);
    }

    /**
     * Normalizes text: NFKC (maps the ligature "և" to "եւ"), lower case, no punctuation, single spaces.
     */
    static String normalize(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        normalized = PUNCTUATION.matcher(normalized).replaceAll("");
        return WHITESPACE.matcher(normalized).replaceAll(" ").trim();
    }

    private static int qualityFor(double similarity) {
        if (similarity > 0.8) {
            return 4;
        }
        if (similarity > 0.6) {
            return 3;
        }
        if (similarity > 0.4) {
            return 2;
        }
        if (similarity > 0.2) {
            return 1;
        }
        return 0;
    }

}
