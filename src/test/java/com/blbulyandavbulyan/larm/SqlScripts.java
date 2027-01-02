package com.blbulyandavbulyan.larm;

/**
 * Paths of the SQL scripts in {@code src/test/resources/sql-test-scripts}, usable in {@code @Sql}.
 */
public final class SqlScripts {

    public static final String DROP_ALL_DATA = "/sql-test-scripts/drop-all-data-after-test.sql";
    public static final String DIALOGUE = "/sql-test-scripts/insert-dialogue.sql";
    public static final String DIALOGUE_WITH_QUESTION = "/sql-test-scripts/insert-dialogue-with-question.sql";
    public static final String DIALOGUE_WITH_REPEATED_PHRASE = "/sql-test-scripts/insert-dialogue-with-repeated-phrase.sql";
    public static final String DIALOGUES_FOR_SEARCH = "/sql-test-scripts/insert-dialogues-for-search.sql";
    public static final String PHRASES_FOR_ASSETS = "/sql-test-scripts/insert-phrases-asset-controller.sql";
    public static final String PHRASES_FOR_ASSETS_PATH_TRAVERSAL = "/sql-test-scripts/insert-phrases-asset-controller-path-traversal.sql";
    public static final String PHRASES_FOR_DEDUPLICATION = "/sql-test-scripts/insert-phrases-for-deduplication.sql";
    public static final String USER_FOR_JWT = "/sql-test-scripts/insert-test-user-for-jwt.sql";
    public static final String USER_FOR_CHAT = "/sql-test-scripts/insert-user-for-chat-controller.sql";
    public static final String DELETE_FIRST_SPEAKER_LINES = "/sql-test-scripts/srs/delete-first-speaker-lines.sql";
    public static final String TEST_USER = "/sql-test-scripts/srs/insert-test-user.sql";
    public static final String ACTIVE_LEARNING_ENROLMENT = "/sql-test-scripts/srs/insert-active-learning-enrolment.sql";
    public static final String LEARNING_ENROLMENTS_WITH_ALTERNATING_REVIEWS =
            "/sql-test-scripts/srs/insert-learning-enrolments-with-alternating-reviews.sql";
    public static final String LEARNING_ENROLMENT_WITH_SAME_REVIEW_DATES =
            "/sql-test-scripts/srs/insert-learning-enrolment-with-same-review-dates.sql";
    public static final String EXCLUDED_LEARNING_ENROLMENT = "/sql-test-scripts/srs/insert-excluded-learning-enrolment.sql";
    public static final String EXCLUDE_ACTIVE_LEARNING_ENROLMENT = "/sql-test-scripts/srs/exclude-active-learning-enrolment.sql";
    public static final String OTHER_USER_LEARNING_ENROLMENT = "/sql-test-scripts/srs/insert-other-user-learning-enrolment.sql";
    public static final String IN_PROGRESS_SESSION = "/sql-test-scripts/srs/insert-in-progress-session.sql";
    public static final String QUESTION_DIALOGUE_SESSION = "/sql-test-scripts/srs/insert-question-dialogue-session.sql";
    public static final String REPEATED_PHRASE_DIALOGUE_SESSION =
            "/sql-test-scripts/srs/insert-repeated-phrase-dialogue-session.sql";
    public static final String PREVIOUS_SESSION = "/sql-test-scripts/srs/insert-previous-session.sql";
    public static final String FIRST_LINE_ATTEMPTS = "/sql-test-scripts/srs/insert-first-line-attempts.sql";
    public static final String FIRST_LINE_USED_UP_ATTEMPTS = "/sql-test-scripts/srs/insert-first-line-used-up-attempts.sql";
    public static final String FIRST_LINE_ATTEMPTS_ABOVE_LIMIT = "/sql-test-scripts/srs/insert-first-line-attempts-above-limit.sql";
    public static final String LAST_LINE_ATTEMPT = "/sql-test-scripts/srs/insert-last-line-attempt.sql";
    public static final String FAILED_ATTEMPTS = "/sql-test-scripts/srs/insert-failed-attempts.sql";
    public static final String PERFECT_ATTEMPTS = "/sql-test-scripts/srs/insert-perfect-attempts.sql";
    public static final String COMPLETED_SESSION = "/sql-test-scripts/srs/insert-completed-session.sql";
    public static final String OTHER_USER_SESSION = "/sql-test-scripts/srs/insert-other-user-session.sql";

    private SqlScripts() {
    }
}
