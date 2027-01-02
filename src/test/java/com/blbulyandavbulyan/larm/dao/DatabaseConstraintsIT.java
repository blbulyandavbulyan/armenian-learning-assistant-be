package com.blbulyandavbulyan.larm.dao;

import com.blbulyandavbulyan.larm.BaseIT;
import com.blbulyandavbulyan.larm.SqlScripts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks that the database itself refuses invalid data, whatever the application does. No JPA here, only plain SQL.
 */
@Sql({
        SqlScripts.DIALOGUE,
        SqlScripts.TEST_USER,
        SqlScripts.ACTIVE_LEARNING_ENROLMENT,
        SqlScripts.IN_PROGRESS_SESSION,
        SqlScripts.FIRST_LINE_ATTEMPTS
})
class DatabaseConstraintsIT extends BaseIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "exercise_attempts | raw_quality = -1",
            "exercise_attempts | raw_quality = 6",
            "exercise_attempts | quality = -1",
            "exercise_attempts | quality = 6",
            "exercise_sessions | aggregate_score = -1, completed_at = now()",
            "exercise_sessions | aggregate_score = 101, completed_at = now()",
            "learning_cards | interval_days = -1",
            "learning_cards | repetition_count = -1",
            "learning_cards | ease_factor = 1.29"
    })
    void rejectsValueOutOfRange(String table, String assignment) {
        String column = assignment.substring(0, assignment.indexOf(' '));

        String query = "UPDATE %s SET %s".formatted(table, assignment);
        assertThatThrownBy(() -> jdbcTemplate.update(query))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("%s_%s_check".formatted(table, column));
    }

    @ParameterizedTest
    @CsvSource({
            "learning_enrolments, learnable_content_type",
            "learning_cards, exercise_type",
            "exercise_attempts, answer_type"
    })
    void rejectsUnknownEnumValue(String table, String column) {
        String query = "UPDATE %s SET %s = 'UNKNOWN'".formatted(table, column);

        assertThatThrownBy(() -> jdbcTemplate.update(query))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("invalid input value for enum %s: \"UNKNOWN\"".formatted(column));
    }

    /**
     * These columns must have no default value, otherwise a forgotten one would be silently stored as if it was real data.
     */
    @ParameterizedTest
    @CsvSource({
            "learning_cards, interval_days",
            "learning_cards, ease_factor",
            "learning_cards, repetition_count",
            "exercise_attempts, raw_quality",
            "exercise_attempts, quality",
            "exercise_attempts, used_hint",
            "exercise_attempts, correct"
    })
    void rejectsMissingValue(String table, String column) {
        String query = "UPDATE %s SET %s = DEFAULT".formatted(table, column);

        assertThatThrownBy(() -> jdbcTemplate.update(query))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("null value in column \"%s\"".formatted(column));
    }

    @ParameterizedTest
    @CsvSource({
            "learning_enrolments, dialogue_id",
            "learning_cards, speaker_id",
            "exercise_attempts, dialogue_phrase_id"
    })
    void rejectsReferenceToMissingRow(String table, String column) {
        String query = "UPDATE %s SET %s = gen_random_uuid()".formatted(table, column);

        assertThatThrownBy(() -> jdbcTemplate.update(query))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("%s_%s_fkey".formatted(table, column));
    }

    @Test
    void rejectsDialogueEnrolmentWithoutDialogue() {
        assertThatThrownBy(() -> jdbcTemplate.update("UPDATE learning_enrolments SET dialogue_id = NULL"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_learning_enrolments_dialogue");
    }

    @Test
    void rejectsTextAnswerWithoutText() {
        assertThatThrownBy(() -> jdbcTemplate.update("UPDATE exercise_attempts SET answer_text = NULL WHERE answer_type = 'TEXT'"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_exercise_attempts_text_answer");
    }

    /**
     * The session is in progress, so it has neither a completion time nor a score. Setting only one of them is invalid.
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "completed_at = now()",
            "aggregate_score = 50"
    })
    void rejectsSessionWithOnlyCompletionTimeOrOnlyScore(String assignment) {
        String query = "UPDATE exercise_sessions SET %s".formatted(assignment);

        assertThatThrownBy(() -> jdbcTemplate.update(query))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_exercise_sessions_completed_has_score");
    }

    @Test
    void rejectsSecondEnrolmentForSameDialogue() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                """
                INSERT INTO learning_enrolments (id, user_id, dialogue_id, learnable_content_type, enrolled_at)
                SELECT gen_random_uuid(), user_id, dialogue_id, learnable_content_type, enrolled_at FROM learning_enrolments
                """))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uq_learning_enrolments_user_dialogue");
    }
}
