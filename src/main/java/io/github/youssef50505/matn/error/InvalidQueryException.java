package io.github.youssef50505.matn.error;

/**
 * The query itself cannot be searched, for example because it has no letters or digits.
 */
public class InvalidQueryException extends RuntimeException {

    public InvalidQueryException(String message) {
        super(message);
    }
}
