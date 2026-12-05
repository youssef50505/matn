package io.github.youssef50505.matn.error;

/**
 * The index cannot take another document on this instance.
 */
public class IndexFullException extends RuntimeException {

    private final int maxDocuments;

    public IndexFullException(int maxDocuments) {
        super("the index already holds the maximum of " + maxDocuments + " documents");
        this.maxDocuments = maxDocuments;
    }

    public int maxDocuments() {
        return maxDocuments;
    }
}
