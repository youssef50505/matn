package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.search.Document;
import java.time.Instant;

public record DocumentSummary(String id, String title, int characterCount, Instant addedAt) {

    public static DocumentSummary from(Document document) {
        return new DocumentSummary(document.id(), document.title(), document.text().length(), document.addedAt());
    }
}
