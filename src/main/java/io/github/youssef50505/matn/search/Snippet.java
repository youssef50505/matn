package io.github.youssef50505.matn.search;

import java.util.List;

/**
 * The text around a match, cut from the original document, plus the ranges a client should
 * emphasize. The flags say whether the window was cut at either side.
 */
public record Snippet(String text, List<Highlight> highlights, boolean truncatedStart, boolean truncatedEnd) {

    public Snippet {
        highlights = List.copyOf(highlights);
    }
}
