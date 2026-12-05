package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.config.ApiLimits;
import io.github.youssef50505.matn.search.Document;
import java.time.Instant;

public record DocumentResponse(String id, String title, String text, Instant addedAt) {

    public static DocumentResponse from(Document document) {
        return new DocumentResponse(document.id(), document.title(), document.text(), document.addedAt());
    }
}
