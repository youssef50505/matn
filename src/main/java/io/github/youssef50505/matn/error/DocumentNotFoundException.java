package io.github.youssef50505.matn.error;

/**
 * No document is stored under the requested id.
 */
public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(String id) {
        super("no document with id '" + id + "'");
    }
}
