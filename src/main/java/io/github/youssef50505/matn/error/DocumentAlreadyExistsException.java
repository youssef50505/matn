package io.github.youssef50505.matn.error;

/**
 * A document with this id is already in the index.
 */
public class DocumentAlreadyExistsException extends RuntimeException {

    public DocumentAlreadyExistsException(String id) {
        super("a document with id '" + id + "' already exists; use PUT to replace it");
    }
}
