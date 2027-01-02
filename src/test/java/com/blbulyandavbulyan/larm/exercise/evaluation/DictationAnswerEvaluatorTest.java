package com.blbulyandavbulyan.larm.exercise.evaluation;

import com.blbulyandavbulyan.larm.exercise.TextAnswer;
import com.blbulyandavbulyan.larm.learning.ExpectedAnswer;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class DictationAnswerEvaluatorTest {

    private final DictationAnswerEvaluator evaluator = new DictationAnswerEvaluator(LevenshteinDistance.getDefaultInstance());

    private Evaluation evaluate(String expected, String typed) {
        return evaluator.evaluate(new ExpectedAnswer(expected), new TextAnswer(typed));
    }

    @Test
    void evaluate_exactMatch() {
        assertThat(evaluate("Բարեւ ձեզ", "Բարեւ ձեզ")).isEqualTo(new Evaluation(5, true));
    }

    @Test
    void evaluate_isCaseSensitive() {
        // 1 edit out of 9 characters -> similarity 0.89
        assertThat(evaluate("Բարեւ ձեզ", "բարեւ ձեզ")).isEqualTo(new Evaluation(4, false));
    }

    @Test
    void evaluate_doesNotTreatLigatureEwAsEchYiwn() {
        // U+0587 "և" instead of the two letters "եւ": 2 edits out of 9 characters -> similarity 0.78
        assertThat(evaluate("Բարեւ ձեզ", "Բարև ձեզ")).isEqualTo(new Evaluation(3, false));
    }

    /**
     * Every wrong, missing or extra punctuation mark is one edit, the same as a wrong letter.
     */
    @ParameterizedTest
    @CsvSource({
        "Ինչպե՞ս եք։, Ինչպես եք։",   // missing Armenian question mark
        "Ինչպե՞ս եք։, Ինչպե՞ս եք",   // missing full stop
        "Ինչպե՞ս եք։, Ինչպե՞ս եք:",  // Latin colon instead of the Armenian full stop
        "Ինչպե՞ս եք։, Ինչպե՞ս եք?",  // Latin question mark instead of the full stop
        "Բարեւ ձեզ, Բարեւ ձեզ!",     // extra mark
        "Ինչպե՞ս եք։, Ինչպե?ս եք։"   // Latin questionnaire instead of Armenian question mark
    })
    void evaluate_countsPunctuationAsMistake(String expected, String typed) {
        assertThat(evaluate(expected, typed)).isEqualTo(new Evaluation(4, false));
    }

    @Test
    void evaluate_ignoresExtraWhitespace() {
        assertThat(evaluate("Ահա, խնդրեմ:", "  Ահա,   խնդրեմ: ")).isEqualTo(new Evaluation(5, true));
    }

    @Test
    void evaluate_withOneTypo() {
        // 1 edit out of 9 characters -> similarity 0.89
        assertThat(evaluate("Բարեւ ձեզ", "Բարեվ ձեզ")).isEqualTo(new Evaluation(4, false));
    }

    /**
     * The expected text has 10 letters, so every wrong letter lowers the similarity by 0.1.
     * A similarity which is exactly on a limit gets the lower grade.
     */
    @ParameterizedTest
    @CsvSource({
        "աբգդզէըթժօ, 4", // similarity 0.9
        "աբգդզէըթօօ, 3", // 0.8, on the limit
        "աբգդզէըօօօ, 3", // 0.7
        "աբգդզէօօօօ, 2", // 0.6, on the limit
        "աբգդզօօօօօ, 2", // 0.5
        "աբգդօօօօօօ, 1", // 0.4, on the limit
        "աբգօօօօօօօ, 1", // 0.3
        "աբօօօօօօօօ, 0", // 0.2, on the limit
        "աօօօօօօօօօ, 0"  // 0.1
    })
    void evaluate_gradesBySimilarity(String typed, int expectedQuality) {
        assertThat(evaluate("աբգդզէըթժի", typed)).isEqualTo(new Evaluation(expectedQuality, false));
    }

    @Test
    void evaluate_withIncompleteAnswer() {
        // 9 edits out of 12 characters -> similarity 0.25
        assertThat(evaluate("Ահա, խնդրեմ:", "Ահա")).isEqualTo(new Evaluation(1, false));
    }

    @Test
    void evaluate_withUnrelatedAnswer() {
        assertThat(evaluate("Բարեւ ձեզ", "Ահա, խնդրեմ:").rawQuality()).isLessThanOrEqualTo(1);
    }

    @Test
    void evaluate_withEmptyAnswer() {
        assertThat(evaluate("Բարեւ ձեզ", "   ")).isEqualTo(new Evaluation(0, false));
    }
}
