package io.github.youssef50505.matn.config;

/**
 * The limits the HTTP layer enforces. They are constants so they can be used inside
 * validation annotations, which only accept compile time values.
 */
public final class ApiLimits {

    public static final int MAX_TEXT_LENGTH = 200_000;
    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_QUERY_LENGTH = 1_000;
    public static final int MAX_ID_LENGTH = 64;
    public static final int MAX_SEARCH_LIMIT = 50;
    public static final int DEFAULT_SEARCH_LIMIT = 10;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    private ApiLimits() {
    }
}
