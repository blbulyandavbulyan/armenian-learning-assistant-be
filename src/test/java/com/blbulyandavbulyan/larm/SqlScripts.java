package com.blbulyandavbulyan.larm;

/**
 * Paths of the SQL scripts in {@code src/test/resources/sql-test-scripts}, usable in {@code @Sql}.
 */
public final class SqlScripts {

    public static final String DROP_ALL_DATA = "/sql-test-scripts/drop-all-data-after-test.sql";
    public static final String DIALOGUE = "/sql-test-scripts/insert-dialogue.sql";
    public static final String DIALOGUES_FOR_SEARCH = "/sql-test-scripts/insert-dialogues-for-search.sql";
    public static final String PHRASES_FOR_ASSETS = "/sql-test-scripts/insert-phrases-asset-controller.sql";
    public static final String PHRASES_FOR_ASSETS_PATH_TRAVERSAL = "/sql-test-scripts/insert-phrases-asset-controller-path-traversal.sql";
    public static final String PHRASES_FOR_DEDUPLICATION = "/sql-test-scripts/insert-phrases-for-deduplication.sql";
    public static final String USER_FOR_JWT = "/sql-test-scripts/insert-test-user-for-jwt.sql";
    public static final String USER_FOR_CHAT = "/sql-test-scripts/insert-user-for-chat-controller.sql";

    private SqlScripts() {
    }
}
