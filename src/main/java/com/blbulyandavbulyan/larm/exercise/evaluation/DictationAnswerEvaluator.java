package com.blbulyandavbulyan.larm.exercise.evaluation;

import java.util.regex.Pattern;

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
public class DictationAnswerEvaluator implements AnswerEvaluator {

    private static final int MAX_QUALITY = 5;

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final LevenshteinDistance levenshteinDistance;

    @Override
    public Evaluation evaluate(ExpectedAnswer expected, Answer answer) {
        if (!(answer instanceof TextAnswer(String typedText))) {
            throw new IllegalArgumentException("Unsupported answer type: " + answer.type());
        }
        String expectedText = removeExtraSpaces(expected.text());
        String actualText = removeExtraSpaces(typedText);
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
     * Removes leading, trailing and repeated spaces. Everything else counts, including case and punctuation.
     */
    private static String removeExtraSpaces(String text) {
        return WHITESPACE.matcher(text).replaceAll(" ").trim();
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
