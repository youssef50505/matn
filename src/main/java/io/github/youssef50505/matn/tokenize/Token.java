package io.github.youssef50505.matn.tokenize;

/**
 * One word of a text: the slice itself and where it sits in the source string.
 */
public record Token(String text, int start, int end) {

    public Token {
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("invalid token range " + start + ".." + end);
        }
    }
}
