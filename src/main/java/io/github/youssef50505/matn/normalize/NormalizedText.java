package io.github.youssef50505.matn.normalize;

import java.util.Arrays;
import java.util.Objects;

/**
 * Normalized text plus the map back to the source string.
 *
 * <p>Normalization deletes and rewrites characters, so an offset in the normalized text is
 * not an offset in the original. Keeping {@code originalIndexes} lets a search hit point at
 * the exact slice of the user's own text, which is what a highlighted snippet needs.</p>
 */
public final class NormalizedText {

    private static final int[] EMPTY = new int[0];

    private final String text;
    private final int[] originalIndexes;

    NormalizedText(String text, int[] originalIndexes) {
        this.text = Objects.requireNonNull(text, "text");
        this.originalIndexes = Objects.requireNonNull(originalIndexes, "originalIndexes");
        if (text.length() != originalIndexes.length) {
            throw new IllegalArgumentException("index map must match the normalized text length");
        }
    }

    static NormalizedText empty() {
        return new NormalizedText("", EMPTY);
    }

    public String text() {
        return text;
    }

    public int length() {
        return text.length();
    }

    public boolean isEmpty() {
        return text.isEmpty();
    }

    /** Index in the original string of the character at {@code normalizedIndex}. */
    public int originalIndexAt(int normalizedIndex) {
        if (normalizedIndex < 0 || normalizedIndex >= text.length()) {
            throw new IndexOutOfBoundsException("normalized index " + normalizedIndex + " outside 0.." + (text.length() - 1));
        }
        return originalIndexes[normalizedIndex];
    }

    /** End (exclusive) in the original string of the characters up to {@code normalizedEnd}. */
    public int originalEndAt(int normalizedEnd) {
        if (normalizedEnd <= 0) {
            return 0;
        }
        if (normalizedEnd >= text.length()) {
            return originalIndexes[text.length() - 1] + 1;
        }
        return originalIndexes[normalizedEnd - 1] + 1;
    }

    int[] copyOfOriginalIndexes() {
        return Arrays.copyOf(originalIndexes, originalIndexes.length);
    }

    @Override
    public String toString() {
        return text;
    }
}
