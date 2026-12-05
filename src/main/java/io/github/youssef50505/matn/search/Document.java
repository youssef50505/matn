package io.github.youssef50505.matn.search;

import java.time.Instant;
import java.util.Objects;

/**
 * A document as the caller stored it: the original text, untouched.
 */
public record Document(String id, String title, String text, Instant addedAt) {

    public Document {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(addedAt, "addedAt");
    }
}
