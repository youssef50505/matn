package io.github.youssef50505.matn.search;

import java.util.List;

/**
 * The answer to one search: how many documents matched in total and the page that was returned.
 */
public record SearchResult(String query, int totalMatched, int returned, List<SearchHit> hits) {

    public SearchResult {
        hits = List.copyOf(hits);
    }
}
