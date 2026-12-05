package io.github.youssef50505.matn.web;

import java.util.List;

public record DocumentPage(int total, int offset, int limit, List<DocumentSummary> items) {

    public DocumentPage {
        items = List.copyOf(items);
    }
}
