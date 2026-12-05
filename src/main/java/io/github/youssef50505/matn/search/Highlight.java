package io.github.youssef50505.matn.search;

/**
 * A range inside a snippet, in snippet coordinates, that matched the query.
 */
public record Highlight(int start, int end) {

    public Highlight {
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("invalid highlight range " + start + ".." + end);
        }
    }
}
