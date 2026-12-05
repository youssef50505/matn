package io.github.youssef50505.matn.search;

/**
 * One ranked result.
 */
public record SearchHit(String id, String title, double score, Snippet snippet) {
}
